package com.neeols.verdancy.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.neeols.verdancy.crop.CropRegistry;
import com.neeols.verdancy.crop.RegisteredSpecialCrop;

import java.io.IOException;

public final class SpecialCropLootTableGenerator {
    private SpecialCropLootTableGenerator() {}

    public static void generateAll() {
        for (RegisteredSpecialCrop crop : CropRegistry.getRegistered()) {
            try {
                JsonUtil.writeJson(GeneratedAssetPaths.getBlockLootTablesDir().resolve(crop.id() + ".json"), simpleSeedDrop(crop.id() + "_seeds"));
            } catch (IOException ignored) {}
        }
    }

    private static JsonObject simpleSeedDrop(String itemId) {
        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:block");
        JsonArray pools = new JsonArray();
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1);
        JsonArray entries = new JsonArray();
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", "verdancy:" + itemId);
        entries.add(entry); pool.add("entries", entries); pools.add(pool); root.add("pools", pools); return root;
    }
}
