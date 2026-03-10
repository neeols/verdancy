package com.neeols.verdancy.plant;

import java.util.List;

public record PlantWorldgenDefinition(
        boolean enabled,
        List<String> biomes,
        List<String> biomeTags,
        List<String> dimensions,
        int patchSize,
        int tries,
        float chance,
        int clusterRadius,
        int minY,
        int maxY,
        int minWaterDepth,
        int maxWaterDepth,
        PlantPlacementMode placement,
        List<String> allowedSupportBlocks,
        List<String> forbiddenSupportBlocks,
        boolean requireSkyAccess,
        boolean requireNaturalBiomes,
        boolean requireShoreProximity,
        float minTemperature,
        float maxTemperature,
        float minDownfall,
        float maxDownfall
) {
    public PlantWorldgenDefinition {
        if (biomes == null) biomes = List.of();
        if (biomeTags == null) biomeTags = List.of();
        if (dimensions == null) dimensions = List.of();
        if (allowedSupportBlocks == null) allowedSupportBlocks = List.of();
        if (forbiddenSupportBlocks == null) forbiddenSupportBlocks = List.of();

        if (patchSize < 1) {
            throw new IllegalArgumentException("patchSize must be at least 1");
        }

        if (tries < 1) {
            throw new IllegalArgumentException("tries must be at least 1");
        }

        if (chance < 0.0f || chance > 1.0f) {
            throw new IllegalArgumentException("chance must be between 0 and 1");
        }

        if (clusterRadius < 0) {
            throw new IllegalArgumentException("clusterRadius must be >= 0");
        }

        if (maxY < minY) {
            throw new IllegalArgumentException("maxY must be >= minY");
        }

        if (minWaterDepth < 0 || maxWaterDepth < minWaterDepth) {
            throw new IllegalArgumentException("invalid water depth range");
        }

        if (placement == null) {
            throw new IllegalArgumentException("placement must not be null");
        }

        if (minTemperature > maxTemperature) {
            throw new IllegalArgumentException("minTemperature must be <= maxTemperature");
        }

        if (minDownfall > maxDownfall) {
            throw new IllegalArgumentException("minDownfall must be <= maxDownfall");
        }
    }

    public static PlantWorldgenDefinition disabled() {
        return new PlantWorldgenDefinition(
                false,
                List.of(),
                List.of(),
                List.of(),
                1,
                1,
                0.0f,
                0,
                -64,
                320,
                0,
                64,
                PlantPlacementMode.ON_GROUND,
                List.of(),
                List.of(),
                false,
                false,
                false,
                0.0f,
                2.0f,
                0.0f,
                1.0f
        );
    }
}