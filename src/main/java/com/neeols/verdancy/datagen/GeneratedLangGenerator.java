package com.neeols.verdancy.datagen;

import com.google.gson.JsonObject;
import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.crop.CropRegistry;
import com.neeols.verdancy.crop.RegisteredSpecialCrop;
import com.neeols.verdancy.plant.*;

import java.io.IOException;
import java.nio.file.Path;

public final class GeneratedLangGenerator {
    private GeneratedLangGenerator() {}
    public static void generateEnUs() throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("itemGroup.verdancy", "Verdancy");
        root.addProperty("item.verdancy.test_item", "Test Item");
        root.addProperty("block.verdancy.test_block", "Test Block");
        root.addProperty("item.verdancy.pollination_brush", "Pollination Brush");
        root.addProperty("item.verdancy.fruit_harvester", "Fruit Harvester");
        root.addProperty("item.verdancy.tree_fertilizer", "Tree Fertilizer");
        for (RegisteredCropPlant plant : PlantRegistry.getRegisteredCropPlants()) addSeededCrop(root, plant.id(), resolveDisplayName(plant.definition()));
        for (RegisteredGroundPlant plant : PlantRegistry.getRegisteredGroundPlants()) addBlockAndItem(root, plant.id(), resolveDisplayName(plant.definition()));
        for (RegisteredBushCropPlant plant : PlantRegistry.getRegisteredBushCropPlants()) addBlockAndItem(root, plant.id(), resolveDisplayName(plant.definition()));
        for (RegisteredTallPlant plant : PlantRegistry.getRegisteredTallPlants()) addBlockAndItem(root, plant.id(), resolveDisplayName(plant.definition()));
        for (RegisteredFloatingPlant plant : PlantRegistry.getRegisteredFloatingPlants()) addBlockAndItem(root, plant.id(), resolveDisplayName(plant.definition()));
        for (RegisteredFloatingCropPlant plant : PlantRegistry.getRegisteredFloatingCropPlants()) addSeededCrop(root, plant.id(), resolveDisplayName(plant.definition()));
        for (RegisteredSubmergedPlant plant : PlantRegistry.getRegisteredSubmergedPlants()) addBlockAndItem(root, plant.id(), resolveDisplayName(plant.definition()));
        for (RegisteredEmergentPlant plant : PlantRegistry.getRegisteredEmergentPlants()) addBlockAndItem(root, plant.id(), resolveDisplayName(plant.definition()));
        for (RegisteredSubmergedCropPlant plant : PlantRegistry.getRegisteredSubmergedCropPlants()) addSeededCrop(root, plant.id(), resolveDisplayName(plant.definition()));
        for (RegisteredSpecialCrop crop : CropRegistry.getRegistered()) addSeededCrop(root, crop.id(), crop.definition().displayName());
        Path output = GeneratedAssetPaths.getLangDir().resolve("en_us.json");
        JsonUtil.writeJson(output, root);
    }
    private static void addSeededCrop(JsonObject root, String id, String displayName) { root.addProperty("block." + Verdancy.MOD_ID + "." + id, displayName); root.addProperty("item." + Verdancy.MOD_ID + "." + id + "_seeds", displayName + " Seeds"); }
    private static void addBlockAndItem(JsonObject root, String id, String displayName) { root.addProperty("block." + Verdancy.MOD_ID + "." + id, displayName); root.addProperty("item." + Verdancy.MOD_ID + "." + id, displayName); }
    private static String resolveDisplayName(PlantDefinition definition) { return definition.displayName() != null && !definition.displayName().isBlank() ? definition.displayName() : humanize(definition.id()); }
    private static String humanize(String id) { String[] parts = id.split("_"); StringBuilder b = new StringBuilder(); for (String part : parts) { if (part.isEmpty()) continue; if (b.length() > 0) b.append(' '); b.append(Character.toUpperCase(part.charAt(0))); if (part.length() > 1) b.append(part.substring(1)); } return b.toString(); }
}
