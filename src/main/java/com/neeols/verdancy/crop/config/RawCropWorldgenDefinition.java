package com.neeols.verdancy.crop.config;

import java.util.List;

public class RawCropWorldgenDefinition {
    public boolean enabled;
    public List<String> biomes;
    public List<String> biomeTags;
    public List<String> dimensions;
    public int tries = 1;
    public float chance = 0.1f;
    public int clusterRadius = 2;
    public int density = 8;
    public int minY = Integer.MIN_VALUE;
    public int maxY = Integer.MAX_VALUE;
    public boolean requireSkyAccess = false;
    public List<String> supportBlocks;
    public List<String> canopyLeafBlocks;
    public int canopySearchHeight = 4;
    public int canopyGapMin = 0;
    public int canopyGapMax = 3;
    public List<String> attachmentBlocks;
    public boolean requireWaterAdjacent = false;
    public int minColumnHeight = 1;
    public int maxColumnHeight = 1;
}
