package com.neeols.verdancy.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.crop.CropKind;
import com.neeols.verdancy.crop.CropRegistry;
import com.neeols.verdancy.crop.SpecialCropDefinition;
import com.neeols.verdancy.plant.PlantDefinition;
import com.neeols.verdancy.plant.PlantPlacementMode;
import com.neeols.verdancy.plant.PlantRegistry;
import com.neeols.verdancy.plant.PlantType;
import net.minecraft.world.level.Level;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class GeneratedWorldgenGenerator {

    private GeneratedWorldgenGenerator() {}

    public static void generateAll() throws IOException {
        List<String> activeFeatures = collectActiveFeatures();
        if (activeFeatures.isEmpty()) {
            Verdancy.LOGGER.info("[Verdancy] No active worldgen feature groups detected. Skipping generated worldgen data.");
            return;
        }

        for (String id : activeFeatures) {
            writeConfiguredFeature(id);
            writePlacedFeature(id, placementCountForFeature(id));
            writeBiomeModifier(id, biomeSelectorForFeature(id));
        }
    }

    private static List<String> collectActiveFeatures() {
        List<String> active = new ArrayList<>();

        if (hasPlantGroup(PlantPlacementMode.ON_GROUND, PlantType.CROP, PlantType.GROUND, PlantType.BUSH_CROP)) {
            active.add("ground_plants");
        }
        if (hasPlantGroup(PlantPlacementMode.ON_GROUND, PlantType.TALL)) {
            active.add("tall_plants");
        }
        if (hasPlantGroup(PlantPlacementMode.WATER_SURFACE, PlantType.FLOATING, PlantType.FLOATING_CROP)) {
            active.add("floating_plants");
        }
        if (hasPlantGroup(PlantPlacementMode.UNDERWATER, PlantType.SUBMERGED, PlantType.SUBMERGED_CROP)) {
            active.add("submerged_plants");
        }
        if (hasPlantGroup(PlantPlacementMode.ABOVE_WATER, PlantType.EMERGENT)) {
            active.add("emergent_plants");
        }
        if (CropRegistry.getWorldgen().stream().anyMatch(definition -> definition.kind() == CropKind.SURFACE_CROP && definition.worldgen().enabled())) {
            active.add("surface_crops");
        }
        if (CropRegistry.getWorldgen().stream().anyMatch(definition -> definition.kind() == CropKind.GOURD_CROP && definition.worldgen().enabled())) {
            active.add("gourd_crops");
        }

        return active;
    }

    private static boolean hasPlantGroup(PlantPlacementMode placementMode, PlantType... types) {
        List<PlantType> wanted = List.of(types);
        return PlantRegistry.getWorldgenPlants().stream().anyMatch(definition ->
                definition.worldgen().enabled()
                        && definition.worldgen().placement() == placementMode
                        && wanted.contains(definition.type()));
    }

    private static int placementCountForFeature(String id) {
        return switch (id) {
            case "ground_plants" -> dynamicCount(countPlants(PlantPlacementMode.ON_GROUND, PlantType.CROP, PlantType.GROUND, PlantType.BUSH_CROP), 1, 3);
            case "tall_plants" -> dynamicCount(countPlants(PlantPlacementMode.ON_GROUND, PlantType.TALL), 1, 2);
            case "floating_plants" -> dynamicCount(countPlants(PlantPlacementMode.WATER_SURFACE, PlantType.FLOATING, PlantType.FLOATING_CROP), 1, 3);
            case "submerged_plants" -> dynamicCount(countPlants(PlantPlacementMode.UNDERWATER, PlantType.SUBMERGED, PlantType.SUBMERGED_CROP), 1, 3);
            case "emergent_plants" -> dynamicCount(countPlants(PlantPlacementMode.ABOVE_WATER, PlantType.EMERGENT), 1, 2);
            case "surface_crops" -> Math.max(2, dynamicCount(countCrops(CropKind.SURFACE_CROP), 1, 3));
            case "gourd_crops" -> dynamicCount(countCrops(CropKind.GOURD_CROP), 1, 2);
            default -> 1;
        };
    }

    private static int dynamicCount(int activeDefinitions, int min, int max) {
        if (activeDefinitions <= 0) {
            return 0;
        }
        return Math.max(min, Math.min(max, (activeDefinitions + 1) / 2));
    }

    private static int countPlants(PlantPlacementMode placementMode, PlantType... types) {
        Set<PlantType> wanted = Set.of(types);
        int count = 0;
        for (PlantDefinition definition : PlantRegistry.getWorldgenPlants()) {
            if (!definition.worldgen().enabled()) {
                continue;
            }
            if (definition.worldgen().placement() != placementMode) {
                continue;
            }
            if (!wanted.contains(definition.type())) {
                continue;
            }
            count++;
        }
        return count;
    }

    private static int countCrops(CropKind kind) {
        int count = 0;
        for (SpecialCropDefinition definition : CropRegistry.getWorldgen()) {
            if (definition.worldgen().enabled() && definition.kind() == kind) {
                count++;
            }
        }
        return count;
    }

    private static void writeConfiguredFeature(String id) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("type", Verdancy.MOD_ID + ":" + id);
        root.add("config", new JsonObject());

        JsonUtil.writeJson(GeneratedAssetPaths.getConfiguredFeaturesDir().resolve(id + ".json"), root);
    }

    private static void writePlacedFeature(String id, int count) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("feature", Verdancy.MOD_ID + ":" + id);

        JsonArray placement = new JsonArray();

        JsonObject countModifier = new JsonObject();
        countModifier.addProperty("type", "minecraft:count");
        countModifier.addProperty("count", Math.max(1, count));
        placement.add(countModifier);

        JsonObject inSquare = new JsonObject();
        inSquare.addProperty("type", "minecraft:in_square");
        placement.add(inSquare);

        JsonObject biome = new JsonObject();
        biome.addProperty("type", "minecraft:biome");
        placement.add(biome);

        root.add("placement", placement);

        JsonUtil.writeJson(GeneratedAssetPaths.getPlacedFeaturesDir().resolve(id + ".json"), root);
    }

    private static void writeBiomeModifier(String featureId, JsonElement biomeSelector) throws IOException {
        if (biomeSelector == null) {
            return;
        }

        JsonObject root = new JsonObject();
        root.addProperty("type", "forge:add_features");
        root.add("biomes", biomeSelector);
        root.addProperty("features", Verdancy.MOD_ID + ":" + featureId);
        root.addProperty("step", "vegetal_decoration");

        JsonUtil.writeJson(GeneratedAssetPaths.getBiomeModifiersDir().resolve("add_" + featureId + ".json"), root);
    }

    private static JsonElement biomeSelectorForFeature(String featureId) {
        return switch (featureId) {
            case "ground_plants" -> biomeSelectorForPlantGroup(PlantPlacementMode.ON_GROUND, PlantType.CROP, PlantType.GROUND, PlantType.BUSH_CROP);
            case "tall_plants" -> biomeSelectorForPlantGroup(PlantPlacementMode.ON_GROUND, PlantType.TALL);
            case "floating_plants" -> biomeSelectorForPlantGroup(PlantPlacementMode.WATER_SURFACE, PlantType.FLOATING, PlantType.FLOATING_CROP);
            case "submerged_plants" -> biomeSelectorForPlantGroup(PlantPlacementMode.UNDERWATER, PlantType.SUBMERGED, PlantType.SUBMERGED_CROP);
            case "emergent_plants" -> biomeSelectorForPlantGroup(PlantPlacementMode.ABOVE_WATER, PlantType.EMERGENT);
            case "surface_crops" -> biomeSelectorForCropGroup(CropKind.SURFACE_CROP);
            case "gourd_crops" -> biomeSelectorForCropGroup(CropKind.GOURD_CROP);
            default -> new JsonPrimitive("#minecraft:is_overworld");
        };
    }

    private static JsonElement biomeSelectorForPlantGroup(PlantPlacementMode placementMode, PlantType... types) {
        Set<PlantType> wanted = Set.of(types);
        LinkedHashSet<String> selectors = new LinkedHashSet<>();
        boolean unrestrictedOverworld = false;
        boolean foundOverworldEligible = false;

        for (PlantDefinition definition : PlantRegistry.getWorldgenPlants()) {
            if (!definition.worldgen().enabled()) {
                continue;
            }
            if (definition.worldgen().placement() != placementMode || !wanted.contains(definition.type())) {
                continue;
            }
            if (!targetsOverworld(definition.worldgen().dimensions(), definition.worldgen().requireNaturalBiomes())) {
                continue;
            }

            foundOverworldEligible = true;

            if (definition.worldgen().biomes().isEmpty() && definition.worldgen().biomeTags().isEmpty()) {
                unrestrictedOverworld = true;
                continue;
            }

            definition.worldgen().biomes().forEach(selectors::add);
            definition.worldgen().biomeTags().forEach(tag -> selectors.add(asBiomeTagSelector(tag)));
        }

        return buildBiomeSelector(foundOverworldEligible, unrestrictedOverworld, selectors);
    }

    private static JsonElement biomeSelectorForCropGroup(CropKind kind) {
        LinkedHashSet<String> selectors = new LinkedHashSet<>();
        boolean unrestrictedOverworld = false;
        boolean foundOverworldEligible = false;

        for (SpecialCropDefinition definition : CropRegistry.getWorldgen()) {
            if (!definition.worldgen().enabled() || definition.kind() != kind) {
                continue;
            }
            if (!targetsOverworld(definition.worldgen().dimensions(), false)) {
                continue;
            }

            foundOverworldEligible = true;

            if (definition.worldgen().biomes().isEmpty() && definition.worldgen().biomeTags().isEmpty()) {
                unrestrictedOverworld = true;
                continue;
            }

            definition.worldgen().biomes().forEach(selectors::add);
            definition.worldgen().biomeTags().forEach(tag -> selectors.add(asBiomeTagSelector(tag)));
        }

        return buildBiomeSelector(foundOverworldEligible, unrestrictedOverworld, selectors);
    }

    private static JsonElement buildBiomeSelector(boolean foundOverworldEligible, boolean unrestrictedOverworld, LinkedHashSet<String> selectors) {
        if (!foundOverworldEligible) {
            return null;
        }

        if (unrestrictedOverworld || selectors.isEmpty()) {
            return new JsonPrimitive("#minecraft:is_overworld");
        }

        if (selectors.size() == 1) {
            return new JsonPrimitive(selectors.iterator().next());
        }

        JsonObject orSelector = new JsonObject();
        orSelector.addProperty("type", "forge:or");

        JsonArray values = new JsonArray();
        for (String selector : selectors) {
            values.add(selector);
        }
        orSelector.add("values", values);
        return orSelector;
    }

    private static boolean targetsOverworld(List<String> dimensions, boolean requireNaturalBiomes) {
        if (requireNaturalBiomes) {
            return true;
        }
        return dimensions.isEmpty() || dimensions.contains(Level.OVERWORLD.location().toString());
    }

    private static String asBiomeTagSelector(String tag) {
        return tag.startsWith("#") ? tag : "#" + tag;
    }
}
