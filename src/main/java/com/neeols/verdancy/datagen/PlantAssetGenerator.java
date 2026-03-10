package com.neeols.verdancy.datagen;

import com.google.gson.JsonObject;
import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.plant.*;

import java.io.IOException;
import java.nio.file.Path;

public final class PlantAssetGenerator {

    private PlantAssetGenerator() {}

    public static void generateAll() {
        Verdancy.LOGGER.info("[Verdancy] Starting generated asset export...");

        for (RegisteredCropPlant plant : PlantRegistry.getRegisteredCropPlants()) {
            try {
                generateCropAssets(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate crop assets for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredTallPlant plant : PlantRegistry.getRegisteredTallPlants()) {
            try {
                generateTallPlantAssets(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate tall plant assets for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredFloatingPlant plant : PlantRegistry.getRegisteredFloatingPlants()) {
            try {
                generateFloatingPlantAssets(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate floating plant assets for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredFloatingCropPlant plant : PlantRegistry.getRegisteredFloatingCropPlants()) {
            try {
                generateCropAssets(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate floating crop assets for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredSubmergedPlant plant : PlantRegistry.getRegisteredSubmergedPlants()) {
            try {
                generateSubmergedPlantAssets(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate submerged plant assets for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredEmergentPlant plant : PlantRegistry.getRegisteredEmergentPlants()) {
            try {
                generateSubmergedPlantAssets(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate emergent plant assets for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredSubmergedCropPlant plant : PlantRegistry.getRegisteredSubmergedCropPlants()) {
            try {
                generateCropAssets(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate submerged crop assets for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredGroundPlant plant : PlantRegistry.getRegisteredGroundPlants()) {
            try {
                generateSubmergedPlantAssets(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate ground plant assets for plant '{}'.", plant.id(), e);
            }
        }

        for (RegisteredBushCropPlant plant : PlantRegistry.getRegisteredBushCropPlants()) {
            try {
                generateSubmergedPlantAssets(plant.definition());
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed to generate bush crop assets for plant '{}'.", plant.id(), e);
            }
        }

        Verdancy.LOGGER.info("[Verdancy] Generated asset export complete.");
    }

    private static void generateCropAssets(PlantDefinition definition) throws IOException {
        Verdancy.LOGGER.info("[Verdancy] Generating crop assets for plant '{}'.", definition.id());

        generateCropBlockstate(definition);
        generateCropBlockModels(definition);
        generateSeedItemModel(definition);
    }

    private static void generateTallPlantAssets(PlantDefinition definition) throws IOException {
        Verdancy.LOGGER.info("[Verdancy] Generating tall plant assets for plant '{}'.", definition.id());

        generateTallBlockstate(definition);
        generateTallBlockModels(definition);
        generateTallItemModel(definition);
    }

    private static void generateFloatingPlantAssets(PlantDefinition definition) throws IOException {
        Verdancy.LOGGER.info("[Verdancy] Generating floating plant assets for plant '{}'.", definition.id());

        generateFloatingBlockstate(definition);
        generateFloatingBlockModel(definition);
        generateFloatingItemModel(definition);
    }
    private static void generateSubmergedPlantAssets(PlantDefinition definition) throws IOException {
        Verdancy.LOGGER.info("[Verdancy] Generating submerged plant assets for plant '{}'.", definition.id());

        generateSubmergedBlockstate(definition);
        generateSubmergedBlockModel(definition);
        generateSubmergedItemModel(definition);
    }

    private static void generateSubmergedBlockstate(PlantDefinition definition) throws IOException {
        JsonObject root = new JsonObject();
        JsonObject variants = new JsonObject();

        JsonObject variant = new JsonObject();
        variant.addProperty("model", Verdancy.MOD_ID + ":block/" + definition.id());

        variants.add("", variant);
        root.add("variants", variants);

        Path output = GeneratedAssetPaths.getBlockstatesDir().resolve(definition.id() + ".json");
        JsonUtil.writeJson(output, root);

        Verdancy.LOGGER.info("[Verdancy] Wrote submerged blockstate: {}", output);
    }

    private static void generateSubmergedBlockModel(PlantDefinition definition) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/cross");
        root.addProperty("render_type", "cutout");

        JsonObject textures = new JsonObject();
        textures.addProperty("cross", definition.textures().lowerTexture().toString());
        root.add("textures", textures);

        Path output = GeneratedAssetPaths.getBlockModelsDir().resolve(definition.id() + ".json");
        JsonUtil.writeJson(output, root);

        Verdancy.LOGGER.info("[Verdancy] Wrote submerged block model: {}", output);
    }

    private static void generateSubmergedItemModel(PlantDefinition definition) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:item/generated");

        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", definition.textures().seedTexture().toString());
        root.add("textures", textures);

        Path output = GeneratedAssetPaths.getItemModelsDir().resolve(definition.id() + ".json");
        JsonUtil.writeJson(output, root);

        Verdancy.LOGGER.info("[Verdancy] Wrote submerged item model: {}", output);
    }

    private static void generateFloatingBlockstate(PlantDefinition definition) throws IOException {
        JsonObject root = new JsonObject();
        JsonObject variants = new JsonObject();

        JsonObject variant = new JsonObject();
        variant.addProperty("model", Verdancy.MOD_ID + ":block/" + definition.id());

        variants.add("", variant);
        root.add("variants", variants);

        Path output = GeneratedAssetPaths.getBlockstatesDir().resolve(definition.id() + ".json");
        JsonUtil.writeJson(output, root);

        Verdancy.LOGGER.info("[Verdancy] Wrote floating blockstate: {}", output);
    }

    private static void generateFloatingBlockModel(PlantDefinition definition) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:block/lily_pad");
        root.addProperty("render_type", "cutout");

        JsonObject textures = new JsonObject();
        textures.addProperty("particle", definition.textures().lowerTexture().toString());
        root.add("textures", textures);

        Path output = GeneratedAssetPaths.getBlockModelsDir().resolve(definition.id() + ".json");
        JsonUtil.writeJson(output, root);

        Verdancy.LOGGER.info("[Verdancy] Wrote floating block model: {}", output);
    }

    private static void generateFloatingItemModel(PlantDefinition definition) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:item/generated");

        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", definition.textures().seedTexture().toString());

        root.add("textures", textures);

        Path output = GeneratedAssetPaths.getItemModelsDir().resolve(definition.id() + ".json");
        JsonUtil.writeJson(output, root);

        Verdancy.LOGGER.info("[Verdancy] Wrote floating item model: {}", output);
    }

    private static void generateCropBlockstate(PlantDefinition definition) throws IOException {
        JsonObject root = new JsonObject();
        JsonObject variants = new JsonObject();

        for (int age = 0; age <= definition.maxAge(); age++) {
            int textureIndex = PlantTextureResolver.resolveTextureIndex(definition, age);

            JsonObject variant = new JsonObject();
            variant.addProperty("model", Verdancy.MOD_ID + ":block/" + definition.id() + "_stage" + textureIndex);

            variants.add("age=" + age, variant);
        }

        root.add("variants", variants);

        Path output = GeneratedAssetPaths.getBlockstatesDir().resolve(definition.id() + ".json");
        JsonUtil.writeJson(output, root);

        Verdancy.LOGGER.info("[Verdancy] Wrote crop blockstate: {}", output);
    }

    private static void generateCropBlockModels(PlantDefinition definition) throws IOException {
        for (int textureIndex = 0; textureIndex < definition.textures().textureCount(); textureIndex++) {
            JsonObject root = new JsonObject();
            root.addProperty("parent", "minecraft:block/crop");
            root.addProperty("render_type", "cutout");

            JsonObject textures = new JsonObject();
            textures.addProperty("crop", definition.textures().cropStageTextures()[textureIndex].toString());

            root.add("textures", textures);

            Path output = GeneratedAssetPaths.getBlockModelsDir()
                    .resolve(definition.id() + "_stage" + textureIndex + ".json");

            JsonUtil.writeJson(output, root);

            Verdancy.LOGGER.info("[Verdancy] Wrote crop block model: {}", output);
        }
    }

    private static void generateSeedItemModel(PlantDefinition definition) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:item/generated");

        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", definition.textures().seedTexture().toString());

        root.add("textures", textures);

        Path output = GeneratedAssetPaths.getItemModelsDir()
                .resolve(definition.id() + "_seeds.json");

        JsonUtil.writeJson(output, root);

        Verdancy.LOGGER.info("[Verdancy] Wrote seed item model: {}", output);
    }

    private static void generateTallBlockstate(PlantDefinition definition) throws IOException {
        JsonObject root = new JsonObject();
        JsonObject variants = new JsonObject();

        JsonObject lower = new JsonObject();
        lower.addProperty("model", Verdancy.MOD_ID + ":block/" + definition.id() + "_bottom");

        JsonObject upper = new JsonObject();
        upper.addProperty("model", Verdancy.MOD_ID + ":block/" + definition.id() + "_top");

        variants.add("half=lower", lower);
        variants.add("half=upper", upper);

        root.add("variants", variants);

        Path output = GeneratedAssetPaths.getBlockstatesDir().resolve(definition.id() + ".json");
        JsonUtil.writeJson(output, root);

        Verdancy.LOGGER.info("[Verdancy] Wrote tall blockstate: {}", output);
    }

    private static void generateTallBlockModels(PlantDefinition definition) throws IOException {
        JsonObject bottom = new JsonObject();
        bottom.addProperty("parent", "minecraft:block/cross");
        bottom.addProperty("render_type", "cutout");

        JsonObject bottomTextures = new JsonObject();
        bottomTextures.addProperty("cross", definition.textures().lowerTexture().toString());
        bottom.add("textures", bottomTextures);

        Path bottomOutput = GeneratedAssetPaths.getBlockModelsDir()
                .resolve(definition.id() + "_bottom.json");
        JsonUtil.writeJson(bottomOutput, bottom);

        Verdancy.LOGGER.info("[Verdancy] Wrote tall bottom block model: {}", bottomOutput);

        JsonObject top = new JsonObject();
        top.addProperty("parent", "minecraft:block/cross");
        top.addProperty("render_type", "cutout");

        JsonObject topTextures = new JsonObject();
        topTextures.addProperty("cross", definition.textures().upperTexture().toString());
        top.add("textures", topTextures);

        Path topOutput = GeneratedAssetPaths.getBlockModelsDir()
                .resolve(definition.id() + "_top.json");
        JsonUtil.writeJson(topOutput, top);

        Verdancy.LOGGER.info("[Verdancy] Wrote tall top block model: {}", topOutput);
    }

    private static void generateTallItemModel(PlantDefinition definition) throws IOException {
        JsonObject root = new JsonObject();
        root.addProperty("parent", "minecraft:item/generated");

        JsonObject textures = new JsonObject();
        textures.addProperty("layer0", definition.textures().seedTexture().toString());

        root.add("textures", textures);

        Path output = GeneratedAssetPaths.getItemModelsDir()
                .resolve(definition.id() + ".json");

        JsonUtil.writeJson(output, root);

        Verdancy.LOGGER.info("[Verdancy] Wrote tall item model: {}", output);
    }
}