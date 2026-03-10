package com.neeols.verdancy.plant;

import com.neeols.verdancy.Verdancy;
import net.minecraft.resources.ResourceLocation;

public final class PlantTextureResolver {

    private PlantTextureResolver() {}

    public static int resolveTextureIndex(PlantDefinition definition, int cropAge) {
        if (cropAge < 0) {
            throw new IllegalArgumentException("cropAge must be >= 0");
        }

        final int maxAge = definition.maxAge();
        final PlantTextureSet textures = definition.textures();
        final int textureCount = textures.textureCount();

        if (textureCount <= 0) {
            throw new IllegalStateException("Plant has no crop textures: " + definition.id());
        }

        return switch (textures.stageMappingMode()) {
            case DIRECT -> resolveDirect(definition, cropAge, textureCount);
            case CLAMP -> resolveClamp(cropAge, textureCount);
            case SCALE -> resolveScale(cropAge, maxAge, textureCount);
            case FINAL_STAGE_RESERVED -> resolveFinalStageReserved(cropAge, maxAge, textureCount);
        };
    }

    public static ResourceLocation resolveCropTexture(PlantDefinition definition, int cropAge) {
        int index = resolveTextureIndex(definition, cropAge);
        return definition.textures().cropStageTextures()[index];
    }

    private static int resolveDirect(PlantDefinition definition, int cropAge, int textureCount) {
        if (cropAge >= textureCount) {
            throw new IllegalStateException(
                    "DIRECT stage mapping requires at least maxAge + 1 textures. Plant '" +
                            definition.id() + "' has cropAge=" + cropAge +
                            " but only " + textureCount + " textures."
            );
        }

        return cropAge;
    }

    private static int resolveClamp(int cropAge, int textureCount) {
        return Math.min(cropAge, textureCount - 1);
    }

    private static int resolveScale(int cropAge, int maxAge, int textureCount) {
        if (textureCount == 1 || maxAge <= 0) {
            return 0;
        }

        double normalized = (double) cropAge / (double) maxAge;
        int mapped = (int) Math.floor(normalized * (textureCount - 1));

        if (mapped < 0) {
            return 0;
        }

        if (mapped >= textureCount) {
            return textureCount - 1;
        }

        return mapped;
    }

    private static int resolveFinalStageReserved(int cropAge, int maxAge, int textureCount) {
        if (textureCount == 1 || maxAge <= 0) {
            return 0;
        }

        if (cropAge >= maxAge) {
            return textureCount - 1;
        }

        int nonFinalTextureCount = textureCount - 1;
        if (nonFinalTextureCount <= 0) {
            return 0;
        }

        double normalized = (double) cropAge / (double) maxAge;
        int mapped = (int) Math.floor(normalized * nonFinalTextureCount);

        if (mapped >= nonFinalTextureCount) {
            mapped = nonFinalTextureCount - 1;
        }

        if (mapped < 0) {
            mapped = 0;
        }

        return mapped;
    }

    public static void logTextureMapping(PlantDefinition definition) {
        Verdancy.LOGGER.info("[Verdancy] Texture mapping for plant '{}':", definition.id());

        for (int age = 0; age <= definition.maxAge(); age++) {
            int index = resolveTextureIndex(definition, age);
            ResourceLocation texture = resolveCropTexture(definition, age);

            Verdancy.LOGGER.info(
                    "[Verdancy]   age={} -> textureIndex={} -> {}",
                    age,
                    index,
                    texture
            );
        }
    }
}