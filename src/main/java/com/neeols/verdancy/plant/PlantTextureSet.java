package com.neeols.verdancy.plant;

import net.minecraft.resources.ResourceLocation;

public record PlantTextureSet(
        ResourceLocation seedTexture,
        ResourceLocation[] cropStageTextures,
        ResourceLocation lowerTexture,
        ResourceLocation upperTexture,
        StageMappingMode stageMappingMode
) {
    public PlantTextureSet {
        if (seedTexture == null) {
            throw new IllegalArgumentException("seedTexture must not be null");
        }

        if (stageMappingMode == null) {
            throw new IllegalArgumentException("stageMappingMode must not be null");
        }
    }

    public int textureCount() {
        return cropStageTextures == null ? 0 : cropStageTextures.length;
    }

    public boolean hasCropTextures() {
        return cropStageTextures != null && cropStageTextures.length > 0;
    }

    public boolean hasTallTextures() {
        return lowerTexture != null && upperTexture != null;
    }
}