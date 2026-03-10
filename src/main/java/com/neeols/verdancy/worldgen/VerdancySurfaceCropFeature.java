package com.neeols.verdancy.worldgen;

import com.mojang.serialization.Codec;
import com.neeols.verdancy.crop.CropKind;
import com.neeols.verdancy.crop.SpecialCropDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.ArrayList;
import java.util.List;

public class VerdancySurfaceCropFeature extends Feature<NoneFeatureConfiguration> {
    public VerdancySurfaceCropFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        ServerLevel serverLevel = level.getLevel();
        var dimension = serverLevel.dimension();
        RandomSource random = context.random();
        BlockPos origin = context.origin();

        int originY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, origin.getX(), origin.getZ());
        var biome = level.getBiome(new BlockPos(origin.getX(), originY, origin.getZ()));
        List<SpecialCropDefinition> all = SpecialCropBiomeCache.get(CropKind.SURFACE_CROP, dimension, biome);
        if (all.isEmpty()) return false;

        List<SpecialCropDefinition> candidates = new ArrayList<>();
        for (SpecialCropDefinition definition : all) {
            if (SpecialCropWorldgenSupport.matchesFilters(definition, biome, dimension, originY)
                    && random.nextFloat() <= definition.worldgen().chance()) {
                candidates.add(definition);
            }
        }
        if (candidates.isEmpty()) return false;

        for (int i = candidates.size() - 1; i > 0; i--) {
            int swap = random.nextInt(i + 1);
            SpecialCropDefinition tmp = candidates.get(i);
            candidates.set(i, candidates.get(swap));
            candidates.set(swap, tmp);
        }

        boolean anyPlaced = false;
        for (SpecialCropDefinition chosen : candidates) {
            int featureTries = Math.min(6, Math.max(1, chosen.worldgen().tries()));
            int placed = 0;
            for (int featureTry = 0; featureTry < featureTries && placed < Math.max(1, chosen.worldgen().density()); featureTry++) {
                placed += SpecialCropPlacementHelper.tryPlaceSurfaceCropPatch(level, origin, random, chosen, true, false);
            }
            if (placed > 0) {
                anyPlaced = true;
            }
        }

        return anyPlaced;
    }
}
