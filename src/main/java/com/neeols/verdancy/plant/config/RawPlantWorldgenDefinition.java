package com.neeols.verdancy.plant.config;

import java.util.List;

public class RawPlantWorldgenDefinition {
    public boolean enabled = false;
    public List<String> biomes;
    public List<String> biomeTags;
    public List<String> dimensions;
    public int patchSize = 8;
    public int tries = 16;
    public float chance = 0.25f;
    public int clusterRadius = 4;
    public int minY = -64;
    public int maxY = 320;
    public int minWaterDepth = 0;
    public int maxWaterDepth = 64;
    public String placement = "on_ground";
    public List<String> allowedSupportBlocks;
    public List<String> forbiddenSupportBlocks;
    public boolean requireSkyAccess = false;
    public boolean requireNaturalBiomes = false;
    public boolean requireShoreProximity = false;
    public float minTemperature = 0.0f;
    public float maxTemperature = 2.0f;
    public float minDownfall = 0.0f;
    public float maxDownfall = 1.0f;
}