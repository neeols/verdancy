package com.neeols.verdancy.worldgen;

import com.neeols.verdancy.plant.PlantPlacementMode;

import java.util.List;

public final class PlantWorldgenCache {

    private PlantWorldgenCache() {}

    public static void rebuild() {
        PlantBiomeWorldgenCache.rebuild();
    }

    public static List<com.neeols.verdancy.plant.PlantDefinition> get(PlantPlacementMode mode) {
        return PlantBiomeWorldgenCache.getForMode(mode);
    }
}