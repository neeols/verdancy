package com.neeols.verdancy.crop;

import java.util.List;

public record CropWorldgenDefinition(
        boolean enabled,
        List<String> biomes,
        List<String> biomeTags,
        List<String> dimensions,
        int tries,
        float chance,
        int clusterRadius,
        int density,
        int minY,
        int maxY,
        boolean requireSkyAccess,
        List<String> supportBlocks,
        List<String> canopyLeafBlocks,
        int canopySearchHeight,
        int canopyGapMin,
        int canopyGapMax,
        List<String> attachmentBlocks,
        boolean requireWaterAdjacent,
        int minColumnHeight,
        int maxColumnHeight
) {
    public static CropWorldgenDefinition disabled() {
        return new CropWorldgenDefinition(false, List.of(), List.of(), List.of(), 1, 0.0f, 2, 4, Integer.MIN_VALUE, Integer.MAX_VALUE,
                false, List.of(), List.of(), 4, 0, 3, List.of(), false, 1, 1);
    }
}
