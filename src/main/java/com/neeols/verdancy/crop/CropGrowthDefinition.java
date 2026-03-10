package com.neeols.verdancy.crop;

public record CropGrowthDefinition(
        int stages,
        float baseScale,
        float maxScale,
        float matureScale,
        boolean useEaseScaling,
        int randomTickChance,
        boolean bonemealable,
        int minHarvestCount,
        int maxHarvestCount,
        String harvestItemId,
        String fruitBlockId
) {
    public int maxAge() {
        return Math.max(0, stages - 1);
    }

    public float scaleAtAge(int age) {
        int maxAge = Math.max(1, maxAge());
        float t = Math.min(maxAge, Math.max(0, age)) / (float) maxAge;
        if (useEaseScaling) {
            t = t * t * (3.0f - 2.0f * t);
        }
        float scaled = baseScale + (maxScale - baseScale) * t;
        if (age >= maxAge) {
            return Math.max(matureScale, scaled);
        }
        return scaled;
    }

    public boolean hasFruitBlock() {
        return fruitBlockId != null && !fruitBlockId.isBlank();
    }
}
