package com.neeols.verdancy.plant;

import net.minecraft.resources.ResourceLocation;

public record PlantDropDefinition(
        ResourceLocation itemId,
        float chance,
        int minCount,
        int maxCount,
        boolean requiresMaturity
) {
    public PlantDropDefinition {
        if (chance < 0.0f || chance > 1.0f) {
            throw new IllegalArgumentException("chance must be between 0 and 1");
        }
        if (minCount < 0 || maxCount < minCount) {
            throw new IllegalArgumentException("invalid min/max counts");
        }
    }
}