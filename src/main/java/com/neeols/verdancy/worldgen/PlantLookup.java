package com.neeols.verdancy.worldgen;

import com.neeols.verdancy.plant.PlantRegistry;
import net.minecraft.world.level.block.Block;

public final class PlantLookup {

    private PlantLookup() {}

    public static Block getCropBlock(String id) {
        return PlantLookupCache.get(key("crop", id), () -> PlantRegistry.getRegisteredCropPlants().stream()
                .filter(p -> p.id().equals(id))
                .findFirst()
                .map(p -> p.cropBlock().get())
                .orElse(null));
    }

    public static Block getGroundBlock(String id) {
        return PlantLookupCache.get(key("ground", id), () -> PlantRegistry.getRegisteredGroundPlants().stream()
                .filter(p -> p.id().equals(id))
                .findFirst()
                .map(p -> p.block().get())
                .orElse(null));
    }

    public static Block getBushCropBlock(String id) {
        return PlantLookupCache.get(key("bush", id), () -> PlantRegistry.getRegisteredBushCropPlants().stream()
                .filter(p -> p.id().equals(id))
                .findFirst()
                .map(p -> p.block().get())
                .orElse(null));
    }

    public static Block getTallBlock(String id) {
        return PlantLookupCache.get(key("tall", id), () -> PlantRegistry.getRegisteredTallPlants().stream()
                .filter(p -> p.id().equals(id))
                .findFirst()
                .map(p -> p.block().get())
                .orElse(null));
    }

    public static Block getFloatingBlock(String id) {
        return PlantLookupCache.get(key("floating", id), () -> PlantRegistry.getRegisteredFloatingPlants().stream()
                .filter(p -> p.id().equals(id))
                .findFirst()
                .map(p -> p.block().get())
                .orElse(null));
    }

    public static Block getFloatingCropBlock(String id) {
        return PlantLookupCache.get(key("floating_crop", id), () -> PlantRegistry.getRegisteredFloatingCropPlants().stream()
                .filter(p -> p.id().equals(id))
                .findFirst()
                .map(p -> p.cropBlock().get())
                .orElse(null));
    }

    public static Block getSubmergedBlock(String id) {
        return PlantLookupCache.get(key("submerged", id), () -> PlantRegistry.getRegisteredSubmergedPlants().stream()
                .filter(p -> p.id().equals(id))
                .findFirst()
                .map(p -> p.block().get())
                .orElse(null));
    }

    public static Block getEmergentBlock(String id) {
        return PlantLookupCache.get(key("emergent", id), () -> PlantRegistry.getRegisteredEmergentPlants().stream()
                .filter(p -> p.id().equals(id))
                .findFirst()
                .map(p -> p.block().get())
                .orElse(null));
    }

    public static Block getSubmergedCropBlock(String id) {
        return PlantLookupCache.get(key("submerged_crop", id), () -> PlantRegistry.getRegisteredSubmergedCropPlants().stream()
                .filter(p -> p.id().equals(id))
                .findFirst()
                .map(p -> p.cropBlock().get())
                .orElse(null));
    }

    private static String key(String kind, String id) {
        return kind + "|" + id;
    }
}
