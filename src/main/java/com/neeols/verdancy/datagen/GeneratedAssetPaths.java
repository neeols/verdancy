package com.neeols.verdancy.datagen;

import com.neeols.verdancy.Verdancy;

import java.nio.file.Path;

public final class GeneratedAssetPaths {

    private GeneratedAssetPaths() {}

    /**
     * The dev run working directory is already "run", so generated packs should live in
     * "run/verdancy_generated" relative to the project root, which is simply
     * "verdancy_generated" relative to the active working directory.
     */
    public static Path getRoot() {
        return Path.of("verdancy_generated");
    }

    /**
     * Legacy location created by older builds when getRoot() incorrectly returned
     * Path.of("run", "verdancy_generated") while the run working directory was already "run".
     */
    public static Path getLegacyNestedRoot() {
        return Path.of("run", "verdancy_generated");
    }

    public static Path getAssetsRoot() {
        return getRoot().resolve("assets").resolve(Verdancy.MOD_ID);
    }

    public static Path getDataRoot() {
        return getRoot().resolve("data").resolve(Verdancy.MOD_ID);
    }

    public static Path getBlockstatesDir() {
        return getAssetsRoot().resolve("blockstates");
    }

    public static Path getBlockModelsDir() {
        return getAssetsRoot().resolve("models").resolve("block");
    }

    public static Path getItemModelsDir() {
        return getAssetsRoot().resolve("models").resolve("item");
    }

    public static Path getLangDir() {
        return getAssetsRoot().resolve("lang");
    }

    public static Path getBlockLootTablesDir() {
        return getDataRoot().resolve("loot_tables").resolve("blocks");
    }

    public static Path getRecipesDir() {
        return getDataRoot().resolve("recipes");
    }

    public static Path getConfiguredFeaturesDir() {
        return getDataRoot().resolve("worldgen").resolve("configured_feature");
    }

    public static Path getPlacedFeaturesDir() {
        return getDataRoot().resolve("worldgen").resolve("placed_feature");
    }

    public static Path getBiomeModifiersDir() {
        return getDataRoot().resolve("forge").resolve("biome_modifier");
    }
}
