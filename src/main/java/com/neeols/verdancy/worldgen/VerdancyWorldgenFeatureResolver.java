package com.neeols.verdancy.worldgen;

import com.neeols.verdancy.plant.PlantDefinition;
import com.neeols.verdancy.plant.PlantPlacementMode;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;

import java.util.ArrayList;
import java.util.List;

public final class VerdancyWorldgenFeatureResolver {

    private VerdancyWorldgenFeatureResolver() {}

    public static List<PlantDefinition> collectCandidates(
            List<PlantDefinition> plants,
            WorldGenLevel level,
            BlockPos baseOrigin,
            RandomSource random,
            PlantPlacementMode placementMode
    ) {
        List<PlantDefinition> candidates = new ArrayList<>();
        BlockPos resolvedOrigin = resolveOrigin(level, baseOrigin, placementMode);
        int resolvedY = resolvedOrigin.getY();

        for (PlantDefinition definition : plants) {
            if (resolvedY < definition.worldgen().minY() || resolvedY > definition.worldgen().maxY()) {
                continue;
            }
            if (!PlantWorldgenMatcher.matchesLocationFilters(definition, level, resolvedOrigin)) {
                continue;
            }
            if (random.nextFloat() > definition.worldgen().chance()) {
                continue;
            }
            candidates.add(definition);
        }

        for (int i = candidates.size() - 1; i > 0; i--) {
            int swapIndex = random.nextInt(i + 1);
            PlantDefinition tmp = candidates.get(i);
            candidates.set(i, candidates.get(swapIndex));
            candidates.set(swapIndex, tmp);
        }

        return candidates;
    }

    public static BlockPos resolveOrigin(
            WorldGenLevel level,
            BlockPos baseOrigin,
            PlantPlacementMode placementMode
    ) {
        int x = baseOrigin.getX();
        int z = baseOrigin.getZ();

        int y = switch (placementMode) {
            case ON_GROUND -> PlantWorldgenSupport.getGroundPlacementY(level, x, z);
            case WATER_SURFACE, ABOVE_WATER -> PlantWorldgenSupport.resolveStableSurfaceOrigin(level, baseOrigin).getY();
            case UNDERWATER -> Math.max(
                    level.getMinBuildHeight() + 1,
                    level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, x, z) + 1
            );
        };

        return new BlockPos(x, y, z);
    }
}
