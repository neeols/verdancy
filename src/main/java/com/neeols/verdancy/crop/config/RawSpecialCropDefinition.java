package com.neeols.verdancy.crop.config;

import com.neeols.verdancy.recipe.RawItemConversionRecipeDefinition;

import java.util.List;

public class RawSpecialCropDefinition {
    public String id;
    public String displayName;
    public String kind;
    public RawCropTextureSet textures;
    public RawCropGrowthDefinition growth;
    public RawCropWorldgenDefinition worldgen;
    public RawCropBreedingTag breeding;
    public List<String> allowedGroundBlocks;
    public List<String> allowedSurfaceBlocks;
    public int maxTallHeight = 3;
    public int fruitSearchRadius = 4;
    public RawItemConversionRecipeDefinition recipe;

    public static class RawCropTextureSet {
        public String seedTexture;
        public String cropTexture;
        public String surfaceTexture;
    }

    public static class RawCropGrowthDefinition {
        public int stages = 4;
        public float baseScale = 0.35f;
        public float maxScale = 0.95f;
        public float matureScale = 1.0f;
        public boolean useEaseScaling = true;
        public int randomTickChance = 5;
        public boolean bonemealable = true;
        public int minHarvestCount = 1;
        public int maxHarvestCount = 2;
        public String harvestItemId = "minecraft:wheat";
        public String fruitBlockId;
    }

    public static class RawCropBreedingTag {
        public String primary;
        public String secondary;
    }
}
