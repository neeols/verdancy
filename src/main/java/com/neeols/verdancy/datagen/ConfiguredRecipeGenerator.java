package com.neeols.verdancy.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.crop.CropRegistry;
import com.neeols.verdancy.crop.RegisteredSpecialCrop;
import com.neeols.verdancy.crop.SpecialCropDefinition;
import com.neeols.verdancy.plant.PlantDefinition;
import com.neeols.verdancy.plant.PlantDropDefinition;
import com.neeols.verdancy.plant.PlantRegistry;
import com.neeols.verdancy.plant.RegisteredBushCropPlant;
import com.neeols.verdancy.plant.RegisteredCropPlant;
import com.neeols.verdancy.plant.RegisteredEmergentPlant;
import com.neeols.verdancy.plant.RegisteredFloatingCropPlant;
import com.neeols.verdancy.plant.RegisteredFloatingPlant;
import com.neeols.verdancy.plant.RegisteredGroundPlant;
import com.neeols.verdancy.plant.RegisteredSubmergedCropPlant;
import com.neeols.verdancy.plant.RegisteredSubmergedPlant;
import com.neeols.verdancy.plant.RegisteredTallPlant;
import com.neeols.verdancy.recipe.ItemConversionRecipeDefinition;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ConfiguredRecipeGenerator {

    private ConfiguredRecipeGenerator() {}

    public static void generateAll() throws IOException {
        Set<String> written = new LinkedHashSet<>();

        for (PlantDefinition definition : allPlantDefinitions()) {
            writePlantRecipe(definition, written);
        }
        for (RegisteredSpecialCrop crop : CropRegistry.getRegistered()) {
            writeSpecialCropRecipe(crop.definition(), written);
        }
    }

    private static List<PlantDefinition> allPlantDefinitions() {
        List<PlantDefinition> definitions = new ArrayList<>();
        for (RegisteredCropPlant plant : PlantRegistry.getRegisteredCropPlants()) {
            definitions.add(plant.definition());
        }
        for (RegisteredGroundPlant plant : PlantRegistry.getRegisteredGroundPlants()) {
            definitions.add(plant.definition());
        }
        for (RegisteredBushCropPlant plant : PlantRegistry.getRegisteredBushCropPlants()) {
            definitions.add(plant.definition());
        }
        for (RegisteredTallPlant plant : PlantRegistry.getRegisteredTallPlants()) {
            definitions.add(plant.definition());
        }
        for (RegisteredFloatingPlant plant : PlantRegistry.getRegisteredFloatingPlants()) {
            definitions.add(plant.definition());
        }
        for (RegisteredFloatingCropPlant plant : PlantRegistry.getRegisteredFloatingCropPlants()) {
            definitions.add(plant.definition());
        }
        for (RegisteredSubmergedPlant plant : PlantRegistry.getRegisteredSubmergedPlants()) {
            definitions.add(plant.definition());
        }
        for (RegisteredEmergentPlant plant : PlantRegistry.getRegisteredEmergentPlants()) {
            definitions.add(plant.definition());
        }
        for (RegisteredSubmergedCropPlant plant : PlantRegistry.getRegisteredSubmergedCropPlants()) {
            definitions.add(plant.definition());
        }
        return definitions;
    }

    private static void writePlantRecipe(PlantDefinition definition, Set<String> written) throws IOException {
        ItemConversionRecipeDefinition recipe = definition.recipe();
        if (!recipe.enabled() || !recipe.hasOutputs()) {
            return;
        }

        String inputItemId = recipe.hasInputOverride() ? recipe.inputItemId() : inferPlantInputItem(definition);
        if (inputItemId == null || inputItemId.isBlank()) {
            Verdancy.LOGGER.warn("[Verdancy] Skipping plant recipe for '{}' because no input item could be inferred.", definition.id());
            return;
        }

        writeRecipe(definition.id() + "_conversion", inputItemId, recipe.outputItemIds(), written);
    }

    private static void writeSpecialCropRecipe(SpecialCropDefinition definition, Set<String> written) throws IOException {
        ItemConversionRecipeDefinition recipe = definition.recipe();
        if (!recipe.enabled() || !recipe.hasOutputs()) {
            return;
        }

        String inputItemId = recipe.hasInputOverride() ? recipe.inputItemId() : inferSpecialCropInputItem(definition);
        if (inputItemId == null || inputItemId.isBlank()) {
            Verdancy.LOGGER.warn("[Verdancy] Skipping crop recipe for '{}' because no input item could be inferred.", definition.id());
            return;
        }

        writeRecipe(definition.id() + "_conversion", inputItemId, recipe.outputItemIds(), written);
    }

    private static String inferPlantInputItem(PlantDefinition definition) {
        if (definition.isCrop() || definition.isFloatingCrop() || definition.isSubmergedCrop()) {
            for (PlantDropDefinition drop : definition.drops()) {
                if (drop.requiresMaturity()) {
                    return drop.itemId().toString();
                }
            }
            if (!definition.drops().isEmpty()) {
                return definition.drops().get(0).itemId().toString();
            }
        }
        return Verdancy.MOD_ID + ":" + definition.id();
    }

    private static String inferSpecialCropInputItem(SpecialCropDefinition definition) {
        if (definition.isGourdCrop() && definition.growth().hasFruitBlock()) {
            return definition.growth().fruitBlockId();
        }
        return definition.growth().harvestItemId();
    }

    private static void writeRecipe(String recipeId, String inputItemId, List<String> outputItemIds, Set<String> written) throws IOException {
        Map<String, Integer> counts = collapseOutputs(outputItemIds);
        if (counts.isEmpty()) {
            return;
        }
        if (counts.size() > 1) {
            Verdancy.LOGGER.warn("[Verdancy] Skipping recipe '{}' because vanilla crafting cannot output multiple different item ids: {}", recipeId, counts.keySet());
            return;
        }
        if (!written.add(recipeId)) {
            Verdancy.LOGGER.warn("[Verdancy] Duplicate generated recipe id '{}'. Keeping the first one.", recipeId);
            return;
        }

        Map.Entry<String, Integer> output = counts.entrySet().iterator().next();
        JsonObject root = new JsonObject();
        root.addProperty("type", "minecraft:crafting_shapeless");

        JsonArray ingredients = new JsonArray();
        JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", inputItemId);
        ingredients.add(ingredient);
        root.add("ingredients", ingredients);

        JsonObject result = new JsonObject();
        result.addProperty("item", output.getKey());
        result.addProperty("count", output.getValue());
        root.add("result", result);

        JsonUtil.writeJson(GeneratedAssetPaths.getRecipesDir().resolve(recipeId + ".json"), root);
    }

    private static Map<String, Integer> collapseOutputs(List<String> outputItemIds) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String id : outputItemIds) {
            if (id == null || id.isBlank()) {
                continue;
            }
            counts.merge(id, 1, Integer::sum);
        }
        return counts;
    }
}
