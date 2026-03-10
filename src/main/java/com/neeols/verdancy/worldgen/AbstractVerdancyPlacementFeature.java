package com.neeols.verdancy.worldgen;

import com.mojang.serialization.Codec;
import com.neeols.verdancy.plant.PlantDefinition;
import com.neeols.verdancy.plant.PlantPlacementMode;
import com.neeols.verdancy.plant.PlantType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.List;
import java.util.Set;

public abstract class AbstractVerdancyPlacementFeature extends Feature<NoneFeatureConfiguration> {

    private static final int MAX_FEATURE_TRIES = 6;
    private static final int MAX_TARGET_PLACEMENTS = 6;

    protected AbstractVerdancyPlacementFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    protected abstract PlantPlacementMode placementMode();

    protected abstract Set<PlantType> supportedTypes();

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        RandomSource random = context.random();
        BlockPos baseOrigin = context.origin();
        ServerLevel serverLevel = level.getLevel();
        ResourceKey<Level> dimension = serverLevel.dimension();

        BlockPos resolvedOrigin = VerdancyWorldgenFeatureResolver.resolveOrigin(level, baseOrigin, placementMode());

        List<PlantDefinition> plants = PlantBiomeWorldgenCache.getForBiomeModeAndTypes(
                placementMode(),
                dimension,
                level.getBiome(resolvedOrigin),
                supportedTypes()
        );

        if (plants.isEmpty()) {
            return false;
        }

        List<PlantDefinition> candidates = VerdancyWorldgenFeatureResolver.collectCandidates(
                plants,
                level,
                baseOrigin,
                random,
                placementMode()
        );

        if (candidates.isEmpty()) {
            return false;
        }

        boolean anyPlaced = false;
        for (PlantDefinition chosen : candidates) {
            int targetPlacements = Math.min(MAX_TARGET_PLACEMENTS, Math.max(1, chosen.worldgen().patchSize()));
            int tries = Math.min(MAX_FEATURE_TRIES, Math.max(1, chosen.worldgen().tries()));

            int totalPlaced = 0;
            for (int i = 0; i < tries && totalPlaced < targetPlacements; i++) {
                totalPlaced += PlantPatchPlacer.tryPlacePatch(level, resolvedOrigin, random, chosen);
            }

            if (totalPlaced > 0) {
                anyPlaced = true;
            }
        }

        return anyPlaced;
    }

    protected static int surfaceY(WorldGenLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
    }

    protected static int oceanFloorY(WorldGenLevel level, int x, int z) {
        return level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z);
    }
}
