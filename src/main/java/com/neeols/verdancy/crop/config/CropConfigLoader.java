package com.neeols.verdancy.crop.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.crop.*;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public final class CropConfigLoader {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static final String EX_SURFACE = """
            {
              "id": "test_surface_crop",
              "displayName": "Test Surface Crop",
              "kind": "surface_crop",
              "textures": {
                "seedTexture": "verdancy:item/test_surface_crop_seeds",
                "cropTexture": "verdancy:block/test_surface_crop",
                "surfaceTexture": "verdancy:block/test_surface_crop"
              },
              "growth": {
                "stages": 4,
                "baseScale": 0.45,
                "maxScale": 0.95,
                "matureScale": 1.0,
                "useEaseScaling": true,
                "randomTickChance": 4,
                "bonemealable": true,
                "minHarvestCount": 1,
                "maxHarvestCount": 2,
                "harvestItemId": "minecraft:cocoa_beans"
              },
              "allowedSurfaceBlocks": [
                "minecraft:jungle_log",
                "minecraft:stripped_jungle_log"
              ],
              "recipe": {
                "enabled": false,
                "outputItemIds": ["minecraft:brown_dye"]
              },
              "worldgen": {
                "enabled": true,
                "chance": 0.20,
                "tries": 3,
                "clusterRadius": 4,
                "density": 10,
                "biomeTags": ["minecraft:is_jungle"],
                "attachmentBlocks": [
                  "minecraft:jungle_log",
                  "minecraft:stripped_jungle_log"
                ]
              }
            }
            """;

    private static final String EX_GOURD = """
            {
              "id": "test_gourd_crop",
              "displayName": "Test Gourd Crop",
              "kind": "gourd_crop",
              "textures": {
                "seedTexture": "verdancy:item/test_gourd_crop_seeds",
                "cropTexture": "verdancy:block/test_gourd_crop_stem",
                "surfaceTexture": "verdancy:block/test_gourd_crop_stem"
              },
              "growth": {
                "stages": 4,
                "baseScale": 0.35,
                "maxScale": 0.85,
                "matureScale": 0.85,
                "useEaseScaling": true,
                "randomTickChance": 4,
                "bonemealable": true,
                "minHarvestCount": 1,
                "maxHarvestCount": 2,
                "harvestItemId": "minecraft:pumpkin_seeds",
                "fruitBlockId": "minecraft:pumpkin"
              },
              "allowedGroundBlocks": [
                "minecraft:grass_block",
                "minecraft:dirt",
                "minecraft:coarse_dirt",
                "minecraft:podzol",
                "minecraft:farmland"
              ],
              "recipe": {
                "enabled": true,
                "outputItemIds": [
                  "verdancy:test_gourd_crop_seeds",
                  "verdancy:test_gourd_crop_seeds",
                  "verdancy:test_gourd_crop_seeds",
                  "verdancy:test_gourd_crop_seeds"
                ]
              },
              "worldgen": {
                "enabled": true,
                "chance": 0.15,
                "tries": 3,
                "clusterRadius": 4,
                "density": 8,
                "biomeTags": ["minecraft:is_overworld"]
              }
            }
            """;

    private CropConfigLoader() {}

    public static List<SpecialCropDefinition> loadAll() {
        List<Path> candidateDirs = candidateDirectories();

        Map<String, SpecialCropDefinition> byId = new LinkedHashMap<>();
        List<Path> jsonFiles = discoverJsonFiles(candidateDirs);

        if (jsonFiles.isEmpty()) {
            Verdancy.LOGGER.info("[Verdancy] No special crop configs found in any supported directory: {}. Skipping special crop bootstrap; example configs are not written automatically at runtime.",
                    candidateDirs.stream().map(Path::toString).collect(Collectors.joining(", ")));
            return List.of();
        }

        Verdancy.LOGGER.info("[Verdancy] Loading special crop configs from {} file(s): {}",
                jsonFiles.size(),
                jsonFiles.stream().map(Path::toString).collect(Collectors.joining(", ")));

        for (Path path : jsonFiles) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                RawSpecialCropDefinition raw = GSON.fromJson(reader, RawSpecialCropDefinition.class);
                SpecialCropDefinition converted = convert(raw);
                if (converted != null) {
                    if (byId.containsKey(converted.id())) {
                        Verdancy.LOGGER.warn("[Verdancy] Duplicate crop id '{}' found in '{}'. Replacing previous definition.", converted.id(), path);
                    }
                    byId.put(converted.id(), converted);
                }
            } catch (Exception e) {
                Verdancy.LOGGER.error("[Verdancy] Failed loading crop config '{}'", path, e);
            }
        }

        return new ArrayList<>(byId.values());
    }

    private static List<Path> candidateDirectories() {
        List<Path> dirs = new ArrayList<>();
        dirs.addAll(ConfigPathResolver.candidateDirectories("config", "verdancy", "crops"));
        dirs.addAll(ConfigPathResolver.candidateDirectories("config", "verdancy", "special_crops"));
        return dirs.stream().distinct().toList();
    }

    private static List<Path> discoverJsonFiles(List<Path> dirs) {
        List<Path> files = new ArrayList<>();
        for (Path dir : dirs) {
            if (!Files.isDirectory(dir)) {
                continue;
            }
            try (var stream = Files.list(dir)) {
                stream.filter(path -> path.toString().endsWith(".json"))
                        .sorted()
                        .forEach(files::add);
            } catch (IOException e) {
                Verdancy.LOGGER.error("[Verdancy] Failed scanning crop config directory '{}'.", dir, e);
            }
        }
        return files;
    }

    private static SpecialCropDefinition convert(RawSpecialCropDefinition raw) {
        if (raw == null || raw.id == null || raw.id.isBlank()) {
            return null;
        }

        CropKind kind = parseKind(raw.kind);
        if (kind == CropKind.TREE_CROP || kind == CropKind.TALL_CROP) {
            Verdancy.LOGGER.info("[Verdancy] Ignoring disabled crop kind '{}' from config '{}'.", raw.kind, raw.id);
            return null;
        }

        RawSpecialCropDefinition.RawCropTextureSet tex = raw.textures == null ? new RawSpecialCropDefinition.RawCropTextureSet() : raw.textures;
        RawSpecialCropDefinition.RawCropGrowthDefinition growth = raw.growth == null ? new RawSpecialCropDefinition.RawCropGrowthDefinition() : raw.growth;

        CropTextureSet textures = new CropTextureSet(
                parseRl(tex.seedTexture, "verdancy:item/" + raw.id + "_seeds"),
                parseRl(tex.cropTexture, "verdancy:block/" + raw.id),
                parseRl(tex.surfaceTexture, tex.cropTexture != null ? tex.cropTexture : "verdancy:block/" + raw.id)
        );

        CropGrowthDefinition cropGrowth = new CropGrowthDefinition(
                Math.max(1, growth.stages),
                growth.baseScale,
                growth.maxScale,
                growth.matureScale,
                growth.useEaseScaling,
                Math.max(1, growth.randomTickChance),
                growth.bonemealable,
                Math.max(0, growth.minHarvestCount),
                Math.max(Math.max(0, growth.minHarvestCount), growth.maxHarvestCount),
                growth.harvestItemId == null || growth.harvestItemId.isBlank() ? "minecraft:wheat" : growth.harvestItemId,
                growth.fruitBlockId
        );

        RawCropWorldgenDefinition world = raw.worldgen;
        CropWorldgenDefinition worldgen = world == null || !world.enabled
                ? CropWorldgenDefinition.disabled()
                : new CropWorldgenDefinition(
                        true,
                        world.biomes == null ? List.of() : List.copyOf(world.biomes),
                        world.biomeTags == null ? List.of() : List.copyOf(world.biomeTags),
                        world.dimensions == null ? List.of() : List.copyOf(world.dimensions),
                        Math.max(1, world.tries),
                        Math.max(0.0f, world.chance),
                        Math.max(0, world.clusterRadius),
                        Math.max(1, world.density),
                        world.minY,
                        world.maxY,
                        world.requireSkyAccess,
                        world.supportBlocks == null ? List.of() : List.copyOf(world.supportBlocks),
                        world.canopyLeafBlocks == null ? List.of() : List.copyOf(world.canopyLeafBlocks),
                        Math.max(0, world.canopySearchHeight),
                        Math.max(0, world.canopyGapMin),
                        Math.max(0, world.canopyGapMax),
                        world.attachmentBlocks == null ? List.of() : List.copyOf(world.attachmentBlocks),
                        world.requireWaterAdjacent,
                        Math.max(1, world.minColumnHeight),
                        Math.max(Math.max(1, world.minColumnHeight), world.maxColumnHeight)
                );

        ItemConversionRecipeDefinition recipe = createRecipeDefinition(raw.id, kind, growth, raw.recipe);

        return new SpecialCropDefinition(
                raw.id,
                raw.displayName == null || raw.displayName.isBlank() ? humanize(raw.id) : raw.displayName,
                kind,
                textures,
                cropGrowth,
                worldgen,
                raw.allowedGroundBlocks == null ? List.of() : List.copyOf(raw.allowedGroundBlocks),
                raw.allowedSurfaceBlocks == null ? List.of() : List.copyOf(raw.allowedSurfaceBlocks),
                raw.maxTallHeight,
                raw.fruitSearchRadius,
                recipe
        );
    }

    private static ItemConversionRecipeDefinition createRecipeDefinition(
            String cropId,
            CropKind kind,
            RawSpecialCropDefinition.RawCropGrowthDefinition growth,
            RawItemConversionRecipeDefinition rawRecipe
    ) {
        if (rawRecipe != null) {
            if (!rawRecipe.enabled) {
                return ItemConversionRecipeDefinition.disabled();
            }
            return new ItemConversionRecipeDefinition(
                    true,
                    rawRecipe.inputItemId,
                    rawRecipe.outputItemIds == null ? List.of() : List.copyOf(rawRecipe.outputItemIds)
            );
        }

        if (kind == CropKind.GOURD_CROP && growth != null && growth.fruitBlockId != null && !growth.fruitBlockId.isBlank()) {
            return new ItemConversionRecipeDefinition(true, growth.fruitBlockId, List.of(
                    "verdancy:" + cropId + "_seeds",
                    "verdancy:" + cropId + "_seeds",
                    "verdancy:" + cropId + "_seeds",
                    "verdancy:" + cropId + "_seeds"
            ));
        }

        return ItemConversionRecipeDefinition.disabled();
    }

    private static CropKind parseKind(String raw) {
        if (raw == null) return CropKind.SURFACE_CROP;
        String normalized = raw.trim().toUpperCase(Locale.ROOT).replace('-', '_').replace(' ', '_');
        return CropKind.valueOf(normalized);
    }

    private static ResourceLocation parseRl(String raw, String fallback) {
        return ResourceLocation.parse(raw == null || raw.isBlank() ? fallback : raw);
    }

    private static String humanize(String id) {
        String[] parts = id.split("_");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) continue;
            if (builder.length() > 0) builder.append(' ');
            builder.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) builder.append(part.substring(1));
        }
        return builder.toString();
    }

    private static void ensureExamples(Path defaultDir, List<Path> candidateDirs) {
        try {
            boolean anyExisting = !discoverJsonFiles(candidateDirs).isEmpty();
            if (anyExisting) {
                return;
            }
            Files.createDirectories(defaultDir);
            writeIfMissing(defaultDir.resolve("test_surface_crop.json"), EX_SURFACE);
            writeIfMissing(defaultDir.resolve("test_gourd_crop.json"), EX_GOURD);
            Verdancy.LOGGER.info("[Verdancy] No special crop configs found. Wrote example configs to '{}'.", defaultDir);
        } catch (IOException e) {
            Verdancy.LOGGER.error("[Verdancy] Failed to create crop example configs.", e);
        }
    }

    private static void writeIfMissing(Path path, String contents) throws IOException {
        if (!Files.exists(path)) {
            Files.writeString(path, contents, StandardCharsets.UTF_8);
        }
    }
}
