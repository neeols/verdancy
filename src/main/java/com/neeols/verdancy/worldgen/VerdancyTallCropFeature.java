package com.neeols.verdancy.worldgen;

import com.mojang.serialization.Codec;
import com.neeols.verdancy.crop.CropKind;
import com.neeols.verdancy.crop.CropRegistry;
import com.neeols.verdancy.crop.SpecialCropDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

public class VerdancyTallCropFeature extends Feature<NoneFeatureConfiguration> {

    private static final int MAX_ATTEMPTS = 12;
    private static final int MAX_FEATURE_TRIES = 3;
    private static final int MAX_TARGET_PLACEMENTS = 4;

    public VerdancyTallCropFeature(Codec<NoneFeatureConfiguration> codec) { super(codec); }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ServerLevel server = level.getLevel();
        ResourceKey<Level> dim = server.dimension();
        RandomSource random = context.random();
        BlockPos origin = context.origin();
        int y = PlantWorldgenSupport.getGroundPlacementY(level, origin.getX(), origin.getZ());
        var biome = level.getBiome(new BlockPos(origin.getX(), y, origin.getZ()));

        List<SpecialCropDefinition> pool = SpecialCropBiomeCache.get(CropKind.TALL_CROP, dim, biome);
        if (pool.isEmpty()) return false;
        List<SpecialCropDefinition> candidates = new ArrayList<>();
        for (SpecialCropDefinition def : pool) {
            if (y < def.worldgen().minY() || y > def.worldgen().maxY()) continue;
            if (random.nextFloat() <= def.worldgen().chance()) candidates.add(def);
        }
        if (candidates.isEmpty()) return false;

        SpecialCropDefinition chosen = candidates.get(random.nextInt(candidates.size()));
        var registered = CropRegistry.get(chosen.id());
        if (registered == null) return false;
        var block = registered.block().get();
        int placed = 0;
        int radius = Math.min(5, Math.max(2, chosen.worldgen().clusterRadius()));
        int targetPlacements = Math.min(MAX_TARGET_PLACEMENTS, Math.max(1, chosen.worldgen().density()));
        int attempts = Math.min(MAX_ATTEMPTS, Math.max(targetPlacements * 3, chosen.worldgen().density() * 2));
        int featureTries = Math.min(MAX_FEATURE_TRIES, Math.max(1, chosen.worldgen().tries()));

        for (int featureTry = 0; featureTry < featureTries && placed < targetPlacements; featureTry++) {
            for (int i = 0; i < attempts && placed < targetPlacements; i++) {
                int x = PlantWorldgenSupport.clampXToOriginChunk(origin, origin.getX() + random.nextInt(radius * 2 + 1) - radius);
                int z = PlantWorldgenSupport.clampZToOriginChunk(origin, origin.getZ() + random.nextInt(radius * 2 + 1) - radius);
                int sy = PlantWorldgenSupport.getGroundPlacementY(level, x, z);
                BlockPos pos = new BlockPos(x, sy, z);
                BlockPos ground = pos.below();
                if (!level.getFluidState(pos).isEmpty() || !level.getFluidState(ground).isEmpty()) continue;
                if (!level.getBlockState(pos).canBeReplaced()) continue;
                String id = String.valueOf(ForgeRegistries.BLOCKS.getKey(level.getBlockState(ground).getBlock()));
                if (!chosen.allowedGroundBlocks().isEmpty() && !chosen.allowedGroundBlocks().contains(id)) continue;
                if (chosen.worldgen().requireWaterAdjacent() && !SpecialCropWorldgenSupport.hasWaterAdjacent(level, ground)) continue;
                int height = chosen.worldgen().minColumnHeight() + random.nextInt(chosen.worldgen().maxColumnHeight() - chosen.worldgen().minColumnHeight() + 1);
                int actual = 0;
                for (int h = 0; h < height; h++) {
                    BlockPos placePos = pos.above(h);
                    BlockState state = block.defaultBlockState();
                    if (!level.getFluidState(placePos).isEmpty()) break;
                    if (!level.getBlockState(placePos).canBeReplaced()) break;
                    if (!state.canSurvive(level, placePos)) break;
                    level.setBlock(placePos, state, 2);
                    actual++;
                }
                if (actual > 0) placed++;
            }
        }
        return placed > 0;
    }
}
