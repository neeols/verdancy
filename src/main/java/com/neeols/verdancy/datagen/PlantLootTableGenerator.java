package com.neeols.verdancy.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.plant.PlantDefinition;
import com.neeols.verdancy.plant.PlantDropDefinition;
import com.neeols.verdancy.plant.PlantRegistry;
import com.neeols.verdancy.plant.RegisteredCropPlant;
import com.neeols.verdancy.plant.RegisteredTallPlant;
import com.neeols.verdancy.plant.RegisteredFloatingPlant;
import com.neeols.verdancy.plant.RegisteredFloatingCropPlant;
import com.neeols.verdancy.plant.RegisteredSubmergedPlant;
import com.neeols.verdancy.plant.RegisteredEmergentPlant;
import com.neeols.verdancy.plant.RegisteredSubmergedCropPlant;
import com.neeols.verdancy.plant.RegisteredGroundPlant;
import com.neeols.verdancy.plant.RegisteredBushCropPlant;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public final class PlantLootTableGenerator {

    private PlantLootTableGenerator() {}

    public static void generateAll() {
        Verdancy.LOGGER.info("[Verdancy] Starting generated loot table export...");

        for (RegisteredCropPlant plant : PlantRegistry.getRegisteredCropPlants()) {
            try {
                generateCropLootTable(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate crop loot table for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredTallPlant plant : PlantRegistry.getRegisteredTallPlants()) {
            try {
                generateTallLootTable(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate tall plant loot table for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredFloatingPlant plant : PlantRegistry.getRegisteredFloatingPlants()) {
            try {
                generateSimpleSelfDropLootTable(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate floating plant loot table for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredFloatingCropPlant plant : PlantRegistry.getRegisteredFloatingCropPlants()) {
            try {
                generateCropLootTable(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate floating crop loot table for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredSubmergedPlant plant : PlantRegistry.getRegisteredSubmergedPlants()) {
            try {
                generateSimpleSelfDropLootTable(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate submerged plant loot table for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredEmergentPlant plant : PlantRegistry.getRegisteredEmergentPlants()) {
            try {
                generateSimpleSelfDropLootTable(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate emergent plant loot table for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredSubmergedCropPlant plant : PlantRegistry.getRegisteredSubmergedCropPlants()) {
            try {
                generateCropLootTable(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate submerged crop loot table for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredGroundPlant plant : PlantRegistry.getRegisteredGroundPlants()) {
            try {
                generateSimpleSelfDropLootTable(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate ground plant loot table for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredBushCropPlant plant : PlantRegistry.getRegisteredBushCropPlants()) {
            try {
                generateSimpleSelfDropLootTable(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate bush crop loot table for plant '{}'.", plant.id(), e);
            }
        }

        Verdancy.LOGGER.info("[Verdancy] Generated loot table export complete.");
    }

    private static void generateSimpleSelfDropLootTable(PlantDefinition definition) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:block");

        JsonArray functions = new JsonArray();
        JsonObject explosionDecay = new JsonObject();
        explosionDecay.addProperty("function", "minecraft:explosion_decay");
        functions.add(explosionDecay);
        root.add("functions", functions);

        JsonArray pools = new JsonArray();

        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1.0);
        pool.addProperty("bonus_rolls", 0.0);

        JsonArray entries = new JsonArray();
        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", Verdancy.MOD_ID + ":" + definition.id());
        entries.add(entry);

        pool.add("entries", entries);
        pools.add(pool);

        root.add("pools", pools);
        root.addProperty("random_sequence", Verdancy.MOD_ID + ":blocks/" + definition.id());

        Path output = GeneratedAssetPaths.getBlockLootTablesDir().resolve(definition.id() + ".json");
        JsonUtil.writeJson(output, root);

        Verdancy.LOGGER.info("[Verdancy] Wrote simple self-drop loot table: {}", output);
    }

    private static void generateCropLootTable(PlantDefinition definition) throws IOException {
        List<PlantDropDefinition> drops = definition.drops();

        if (drops.size() < 2) {
            throw new IllegalStateException(
                    "Crop loot generation currently expects at least 2 drops (produce + seeds) for plant '" +
                            definition.id() + "'."
            );
        }

        PlantDropDefinition produceDrop = null;
        PlantDropDefinition seedDrop = null;

        for (PlantDropDefinition drop : drops) {
            if (drop.requiresMaturity() && produceDrop == null) {
                produceDrop = drop;
            } else if (!drop.requiresMaturity() && seedDrop == null) {
                seedDrop = drop;
            }
        }

        if (produceDrop == null) {
            throw new IllegalStateException("Could not find mature produce drop for plant '" + definition.id() + "'.");
        }

        if (seedDrop == null) {
            throw new IllegalStateException("Could not find non-maturity seed drop for plant '" + definition.id() + "'.");
        }

        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:block");

        JsonArray functions = new JsonArray();
        JsonObject explosionDecay = new JsonObject();
        explosionDecay.addProperty("function", "minecraft:explosion_decay");
        functions.add(explosionDecay);
        root.add("functions", functions);

        JsonArray pools = new JsonArray();
        pools.add(createMainCropPool(definition, produceDrop, seedDrop));
        pools.add(createBonusSeedPool(definition, seedDrop));
        root.add("pools", pools);

        root.addProperty("random_sequence", Verdancy.MOD_ID + ":blocks/" + definition.id());

        Path output = GeneratedAssetPaths.getBlockLootTablesDir().resolve(definition.id() + ".json");
        JsonUtil.writeJson(output, root);

        Verdancy.LOGGER.info("[Verdancy] Wrote crop loot table: {}", output);
    }

    private static void generateTallLootTable(PlantDefinition definition) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:block");

        JsonArray functions = new JsonArray();
        JsonObject explosionDecay = new JsonObject();
        explosionDecay.addProperty("function", "minecraft:explosion_decay");
        functions.add(explosionDecay);
        root.add("functions", functions);

        JsonArray pools = new JsonArray();
        pools.add(createTallMainPool(definition));
        root.add("pools", pools);

        root.addProperty("random_sequence", Verdancy.MOD_ID + ":blocks/" + definition.id());

        Path output = GeneratedAssetPaths.getBlockLootTablesDir().resolve(definition.id() + ".json");
        JsonUtil.writeJson(output, root);

        Verdancy.LOGGER.info("[Verdancy] Wrote tall plant loot table: {}", output);
    }

    private static JsonObject createMainCropPool(
            PlantDefinition definition,
            PlantDropDefinition produceDrop,
            PlantDropDefinition seedDrop
    ) {
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1.0);
        pool.addProperty("bonus_rolls", 0.0);

        JsonArray entries = new JsonArray();
        JsonObject alternatives = new JsonObject();
        alternatives.addProperty("type", "minecraft:alternatives");

        JsonArray children = new JsonArray();

        JsonObject matureProduceEntry = new JsonObject();
        matureProduceEntry.addProperty("type", "minecraft:item");
        matureProduceEntry.addProperty("name", produceDrop.itemId().toString());

        JsonArray matureConditions = new JsonArray();
        matureConditions.add(createMaturityCondition(definition));
        if (produceDrop.chance() < 1.0f) {
            matureConditions.add(createChanceCondition(produceDrop.chance()));
        }
        matureProduceEntry.add("conditions", matureConditions);

        if (produceDrop.minCount() != 1 || produceDrop.maxCount() != 1) {
            matureProduceEntry.add("functions", createSetCountFunctions(produceDrop.minCount(), produceDrop.maxCount()));
        }

        JsonObject seedFallbackEntry = new JsonObject();
        seedFallbackEntry.addProperty("type", "minecraft:item");
        seedFallbackEntry.addProperty("name", seedDrop.itemId().toString());

        children.add(matureProduceEntry);
        children.add(seedFallbackEntry);

        alternatives.add("children", children);
        entries.add(alternatives);
        pool.add("entries", entries);

        return pool;
    }

    private static JsonObject createBonusSeedPool(PlantDefinition definition, PlantDropDefinition seedDrop) {
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1.0);
        pool.addProperty("bonus_rolls", 0.0);

        JsonArray conditions = new JsonArray();
        conditions.add(createMaturityCondition(definition));
        if (seedDrop.chance() < 1.0f) {
            conditions.add(createChanceCondition(seedDrop.chance()));
        }
        pool.add("conditions", conditions);

        JsonArray entries = new JsonArray();
        JsonObject seedEntry = new JsonObject();
        seedEntry.addProperty("type", "minecraft:item");
        seedEntry.addProperty("name", seedDrop.itemId().toString());

        int minExtraSeeds = Math.max(0, seedDrop.minCount() - 1);
        int maxExtraSeeds = Math.max(minExtraSeeds, seedDrop.maxCount() - 1);

        if (!(minExtraSeeds == 1 && maxExtraSeeds == 1)) {
            seedEntry.add("functions", createSetCountFunctions(minExtraSeeds, maxExtraSeeds));
        }

        entries.add(seedEntry);
        pool.add("entries", entries);

        return pool;
    }

    private static JsonObject createTallMainPool(PlantDefinition definition) {
        JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1.0);
        pool.addProperty("bonus_rolls", 0.0);

        JsonArray entries = new JsonArray();

        JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", Verdancy.MOD_ID + ":" + definition.id());

        JsonArray conditions = new JsonArray();
        conditions.add(createTallLowerHalfCondition(definition));
        entry.add("conditions", conditions);

        entries.add(entry);
        pool.add("entries", entries);

        return pool;
    }

    private static JsonObject createMaturityCondition(PlantDefinition definition) {
        JsonObject maturityCondition = new JsonObject();
        maturityCondition.addProperty("condition", "minecraft:block_state_property");
        maturityCondition.addProperty("block", Verdancy.MOD_ID + ":" + definition.id());

        JsonObject properties = new JsonObject();
        properties.addProperty("age", Integer.toString(definition.maxAge()));
        maturityCondition.add("properties", properties);

        return maturityCondition;
    }

    private static JsonObject createTallLowerHalfCondition(PlantDefinition definition) {
        JsonObject lowerHalfCondition = new JsonObject();
        lowerHalfCondition.addProperty("condition", "minecraft:block_state_property");
        lowerHalfCondition.addProperty("block", Verdancy.MOD_ID + ":" + definition.id());

        JsonObject properties = new JsonObject();
        properties.addProperty("half", "lower");
        lowerHalfCondition.add("properties", properties);

        return lowerHalfCondition;
    }

    private static JsonObject createChanceCondition(float chance) {
        JsonObject chanceCondition = new JsonObject();
        chanceCondition.addProperty("condition", "minecraft:random_chance");
        chanceCondition.addProperty("chance", chance);
        return chanceCondition;
    }

    private static JsonArray createSetCountFunctions(int minCount, int maxCount) {
        JsonArray functions = new JsonArray();

        JsonObject setCount = new JsonObject();
        setCount.addProperty("function", "minecraft:set_count");

        JsonObject count = new JsonObject();
        if (minCount == maxCount) {
            count.addProperty("type", "minecraft:constant");
            count.addProperty("value", (float) minCount);
        } else {
            count.addProperty("type", "minecraft:uniform");
            count.addProperty("min", (float) minCount);
            count.addProperty("max", (float) maxCount);
        }

        setCount.add("count", count);
        functions.add(setCount);

        return functions;
    }
}