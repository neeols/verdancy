package com.neeols.verdancy.plant;

import com.neeols.verdancy.recipe.ItemConversionRecipeDefinition;

import java.util.List;

public record PlantDefinition(
        String id,
        String displayName,
        PlantType type,
        int maxAge,
        PlantTextureSet textures,
        List<PlantDropDefinition> drops,
        boolean walkable,
        PlantWorldgenDefinition worldgen,
        BushDamageDefinition bushDamage,
        ItemConversionRecipeDefinition recipe
) {
    public PlantDefinition {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (maxAge < 0) {
            throw new IllegalArgumentException("maxAge must not be negative");
        }
        if (textures == null) {
            throw new IllegalArgumentException("textures must not be null");
        }
        if (drops == null) {
            throw new IllegalArgumentException("drops must not be null");
        }
        if (worldgen == null) {
            throw new IllegalArgumentException("worldgen must not be null");
        }
        if (bushDamage == null) {
            bushDamage = BushDamageDefinition.disabled();
        }
        if (recipe == null) {
            recipe = ItemConversionRecipeDefinition.disabled();
        }
    }

    public boolean isCrop() {
        return type == PlantType.CROP;
    }

    public boolean isGround() {
        return type == PlantType.GROUND;
    }

    public boolean isBushCrop() {
        return type == PlantType.BUSH_CROP;
    }

    public boolean isTall() {
        return type == PlantType.TALL;
    }

    public boolean isFloating() {
        return type == PlantType.FLOATING;
    }

    public boolean isFloatingCrop() {
        return type == PlantType.FLOATING_CROP;
    }

    public boolean isSubmerged() {
        return type == PlantType.SUBMERGED;
    }

    public boolean isEmergent() {
        return type == PlantType.EMERGENT;
    }

    public boolean isSubmergedCrop() {
        return type == PlantType.SUBMERGED_CROP;
    }

    public boolean hasWorldgen() {
        return worldgen.enabled();
    }
}
