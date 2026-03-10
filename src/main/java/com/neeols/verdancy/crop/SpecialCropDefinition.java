package com.neeols.verdancy.crop;

import com.neeols.verdancy.recipe.ItemConversionRecipeDefinition;

import java.util.List;

public record SpecialCropDefinition(
        String id,
        String displayName,
        CropKind kind,
        CropTextureSet textures,
        CropGrowthDefinition growth,
        CropWorldgenDefinition worldgen,
        List<String> allowedGroundBlocks,
        List<String> allowedSurfaceBlocks,
        int maxTallHeight,
        int fruitSearchRadius,
        ItemConversionRecipeDefinition recipe
) {
    public SpecialCropDefinition {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("id must not be blank");
        if (kind == null) throw new IllegalArgumentException("kind must not be null");
        if (textures == null) throw new IllegalArgumentException("textures must not be null");
        if (growth == null) throw new IllegalArgumentException("growth must not be null");
        if (worldgen == null) worldgen = CropWorldgenDefinition.disabled();
        if (allowedGroundBlocks == null) allowedGroundBlocks = List.of();
        if (allowedSurfaceBlocks == null) allowedSurfaceBlocks = List.of();
        if (recipe == null) recipe = ItemConversionRecipeDefinition.disabled();
    }

    public boolean hasWorldgen() { return worldgen.enabled(); }
    public int maxAge() { return growth.maxAge(); }
    public boolean isTreeCrop() { return kind == CropKind.TREE_CROP; }
    public boolean isTallCrop() { return kind == CropKind.TALL_CROP; }
    public boolean isSurfaceCrop() { return kind == CropKind.SURFACE_CROP; }
    public boolean isGourdCrop() { return kind == CropKind.GOURD_CROP; }
}
