package com.neeols.verdancy.plant.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.plant.*;
import com.neeols.verdancy.recipe.ItemConversionRecipeDefinition;
import com.neeols.verdancy.recipe.RawItemConversionRecipeDefinition;
import com.neeols.verdancy.util.ConfigPathResolver;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

public final class PlantConfigLoader {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private PlantConfigLoader() {}

    public static List<PlantDefinition> loadAllPlantDefinitions() {
        List<PlantDefinition> loaded = new ArrayList<>();
        List<Path> candidateDirs = new ArrayList<>(new LinkedHashSet<>(ConfigPathResolver.candidateDirectories("config", "verdancy", "plants")));

        Verdancy.diag("PlantConfigLoader.loadAllPlantDefinitions() entered.");
        Verdancy.diag("Current working dir absolute path: " + Path.of("").toAbsolutePath());

        ensureExamplesIfMissing(candidateDirs);

        for (Path dir : candidateDirs) {
            try {
                Verdancy.diag("Inspecting plant config dir: " + dir.toAbsolutePath());
                Verdancy.diag("Exists=" + Files.exists(dir) + ", isDirectory=" + Files.isDirectory(dir));

                if (!Files.exists(dir) || !Files.isDirectory(dir)) {
                    continue;
                }

                try (Stream<Path> stream = Files.list(dir)) {
                    List<Path> jsons = stream
                            .filter(path -> path.toString().endsWith(".json"))
                            .sorted()
                            .toList();

                    Verdancy.diag("Found " + jsons.size() + " json config(s) in " + dir.toAbsolutePath());

                    for (Path path : jsons) {
                        Verdancy.diag("About to load plant config file: " + path.toAbsolutePath());
                        try {
                            PlantDefinition definition = loadPlantDefinition(path);
                            if (definition == null) {
                                Verdancy.diag("Skipping non-plant config file in plant directory: " + path.toAbsolutePath());
                                continue;
                            }
                            loaded.add(definition);
                            Verdancy.diag("SUCCESS loading plant config: id=" + definition.id() + ", type=" + definition.type());
                        } catch (Exception e) {
                            Verdancy.diagErr("FAILED loading plant config file: " + path.toAbsolutePath(), e);
                        }
                    }
                }
            } catch (IOException e) {
                Verdancy.diagErr("FAILED scanning plant config directory: " + dir.toAbsolutePath(), e);
            }
        }

        Verdancy.diag("PlantConfigLoader finished with total definitions loaded=" + loaded.size());
        return loaded;
    }

    private static PlantDefinition loadPlantDefinition(Path path) throws IOException {
        String json = Files.readString(path, StandardCharsets.UTF_8);
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();

        if (isMisplacedSpecialCropConfig(root)) {
            return null;
        }

        RawPlantDefinition raw = GSON.fromJson(root, RawPlantDefinition.class);
        Verdancy.diag("Parsed raw json from " + path.getFileName() + ": id=" + (raw == null ? "<null>" : raw.id)
                + ", type=" + (raw == null ? "<null>" : raw.type));
        PlantConfigValidator.validate(raw);
        PlantDefinition converted = convert(raw, path);
        Verdancy.diag("Converted plant definition from " + path.getFileName() + ": " + converted.id());
        return converted;
    }

    private static boolean isMisplacedSpecialCropConfig(JsonObject root) {
        if (root == null) {
            return false;
        }

        if (!root.has("type") && root.has("kind")) {
            return true;
        }

        if (!root.has("type")) {
            return false;
        }

        String rawType = root.get("type").getAsString();
        if (rawType == null) {
            return false;
        }

        String normalized = rawType.trim().toLowerCase();
        return normalized.equals("surface_crop")
                || normalized.equals("gourd_crop")
                || normalized.equals("tree_crop")
                || normalized.equals("tall_crop");
    }

    private static PlantDefinition convert(RawPlantDefinition raw, Path sourcePath) {
        if (raw == null) {
            throw new IllegalArgumentException("Config file is empty: " + sourcePath);
        }
        if (raw.textures == null) {
            throw new IllegalArgumentException("Missing textures section in: " + sourcePath);
        }
        if (raw.drops == null) {
            throw new IllegalArgumentException("Missing drops section in: " + sourcePath);
        }

        PlantType plantType = PlantType.valueOf(raw.type.toUpperCase());
        StageMappingMode mappingMode = StageMappingMode.valueOf(raw.textures.stageMappingMode.toUpperCase());

        ResourceLocation seedTexture = ResourceLocation.parse(raw.textures.seedTexture);
        ResourceLocation[] cropTextures = raw.textures.cropStageTextures == null
                ? new ResourceLocation[0]
                : raw.textures.cropStageTextures.stream().map(ResourceLocation::parse).toArray(ResourceLocation[]::new);
        ResourceLocation lowerTexture = raw.textures.lowerTexture == null ? null : ResourceLocation.parse(raw.textures.lowerTexture);
        ResourceLocation upperTexture = raw.textures.upperTexture == null ? null : ResourceLocation.parse(raw.textures.upperTexture);

        List<PlantDropDefinition> drops = raw.drops.stream()
                .map(drop -> new PlantDropDefinition(ResourceLocation.parse(drop.itemId), drop.chance, drop.minCount, drop.maxCount, drop.requiresMaturity))
                .toList();

        PlantWorldgenDefinition worldgen;
        if (raw.worldgen == null || !raw.worldgen.enabled) {
            worldgen = PlantWorldgenDefinition.disabled();
        } else {
            List<String> biomeFilters = raw.worldgen.biomes == null ? List.of() : raw.worldgen.biomes;
            List<String> biomeTagFilters = raw.worldgen.biomeTags == null ? List.of() : raw.worldgen.biomeTags;
            List<String> dimensionFilters = raw.worldgen.dimensions == null ? List.of() : raw.worldgen.dimensions;
            List<String> allowedSupportBlocks = raw.worldgen.allowedSupportBlocks == null ? List.of() : raw.worldgen.allowedSupportBlocks;
            List<String> forbiddenSupportBlocks = raw.worldgen.forbiddenSupportBlocks == null ? List.of() : raw.worldgen.forbiddenSupportBlocks;
            PlantPlacementMode placementMode = PlantPlacementMode.valueOf(raw.worldgen.placement.toUpperCase());
            worldgen = new PlantWorldgenDefinition(true, biomeFilters, biomeTagFilters, dimensionFilters, raw.worldgen.patchSize,
                    raw.worldgen.tries, raw.worldgen.chance, raw.worldgen.clusterRadius, raw.worldgen.minY, raw.worldgen.maxY,
                    raw.worldgen.minWaterDepth, raw.worldgen.maxWaterDepth, placementMode, allowedSupportBlocks,
                    forbiddenSupportBlocks, raw.worldgen.requireSkyAccess, raw.worldgen.requireNaturalBiomes,
                    raw.worldgen.requireShoreProximity, raw.worldgen.minTemperature, raw.worldgen.maxTemperature,
                    raw.worldgen.minDownfall, raw.worldgen.maxDownfall);
        }

        BushDamageDefinition bushDamage = createBushDamageDefinition(raw, plantType);
        ItemConversionRecipeDefinition recipe = createRecipeDefinition(raw.recipe);
        return new PlantDefinition(raw.id, raw.displayName, plantType, raw.maxAge,
                new PlantTextureSet(seedTexture, cropTextures, lowerTexture, upperTexture, mappingMode),
                drops, raw.walkable, worldgen, bushDamage, recipe);
    }

    private static ItemConversionRecipeDefinition createRecipeDefinition(RawItemConversionRecipeDefinition rawRecipe) {
        if (rawRecipe == null || !rawRecipe.enabled) {
            return ItemConversionRecipeDefinition.disabled();
        }
        return new ItemConversionRecipeDefinition(
                true,
                rawRecipe.inputItemId,
                rawRecipe.outputItemIds == null ? List.of() : List.copyOf(rawRecipe.outputItemIds)
        );
    }

    private static BushDamageDefinition createBushDamageDefinition(RawPlantDefinition raw, PlantType plantType) {
        if (plantType != PlantType.BUSH_CROP) {
            return BushDamageDefinition.disabled();
        }
        if (raw.bushDamage == null) {
            return BushDamageDefinition.vanillaDefault();
        }
        RawBushDamageEffectDefinition rawEffect = raw.bushDamage.effect;
        BushDamageEffectDefinition effect = rawEffect == null
                ? BushDamageEffectDefinition.disabled()
                : new BushDamageEffectDefinition(rawEffect.enabled,
                rawEffect.effectId == null || rawEffect.effectId.isBlank() ? null : ResourceLocation.parse(rawEffect.effectId),
                rawEffect.duration, rawEffect.amplifier, rawEffect.chance);
        return new BushDamageDefinition(raw.bushDamage.enabled, raw.bushDamage.damage, raw.bushDamage.requireMovement,
                raw.bushDamage.minMovementDelta, effect);
    }

    private static void ensureExamplesIfMissing(List<Path> candidateDirs) {
        boolean anyExisting = candidateDirs.stream().anyMatch(dir -> {
            if (!Files.isDirectory(dir)) {
                return false;
            }
            try (Stream<Path> stream = Files.list(dir)) {
                return stream.anyMatch(path -> path.toString().endsWith(".json"));
            } catch (IOException e) {
                return false;
            }
        });

        if (anyExisting || candidateDirs.isEmpty()) {
            return;
        }

        ensureExampleConfigsExist(candidateDirs.get(0));
    }

    private static void ensureExampleConfigsExist(Path configDir) {
        try {
            Files.createDirectories(configDir);
            writeExampleIfMissing(configDir.resolve("test_crop.json"), """
                    {
                      \"id\": \"test_crop\",
                      \"type\": \"crop\",
                      \"maxAge\": 7,
                      \"textures\": {
                        \"seedTexture\": \"minecraft:item/wheat_seeds\",
                        \"cropStageTextures\": [
                          \"minecraft:block/wheat_stage0\",
                          \"minecraft:block/wheat_stage1\",
                          \"minecraft:block/wheat_stage2\",
                          \"minecraft:block/wheat_stage3\",
                          \"minecraft:block/wheat_stage4\",
                          \"minecraft:block/wheat_stage5\",
                          \"minecraft:block/wheat_stage6\",
                          \"minecraft:block/wheat_stage7\"
                        ],
                        \"stageMappingMode\": \"direct\"
                      },
                      \"drops\": [
                        {
                          \"itemId\": \"minecraft:wheat\",
                          \"chance\": 1.0,
                          \"minCount\": 1,
                          \"maxCount\": 1,
                          \"requiresMaturity\": true
                        },
                        {
                          \"itemId\": \"verdancy:test_crop_seeds\",
                          \"chance\": 1.0,
                          \"minCount\": 1,
                          \"maxCount\": 3,
                          \"requiresMaturity\": false
                        }
                      ]
                    }
                    """);
        } catch (IOException e) {
            Verdancy.diagErr("Failed to ensure example plant configs exist in: " + configDir.toAbsolutePath(), e);
        }
    }

    private static void writeExampleIfMissing(Path path, String json) throws IOException {
        if (!Files.exists(path)) {
            Files.writeString(path, json, StandardCharsets.UTF_8);
            Verdancy.diag("Wrote missing example plant config: " + path.toAbsolutePath());
        }
    }
}
