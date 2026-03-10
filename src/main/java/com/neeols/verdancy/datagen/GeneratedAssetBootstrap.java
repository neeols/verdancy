package com.neeols.verdancy.datagen;

import com.neeols.verdancy.Verdancy;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public final class GeneratedAssetBootstrap {

    private GeneratedAssetBootstrap() {}

    public static void run() {
        try {
            Verdancy.LOGGER.info("[Verdancy] Running generated asset bootstrap...");

            cleanGeneratedRoots();

            GeneratedPackMetadataWriter.writePackMetadata();
            GeneratedLangGenerator.generateEnUs();
            PlantAssetGenerator.generateAll();
            PlantLootTableGenerator.generateAll();
            SpecialCropAssetGenerator.generateAll();
            SpecialCropLootTableGenerator.generateAll();
            ConfiguredRecipeGenerator.generateAll();
            GeneratedWorldgenGenerator.generateAll();

            Verdancy.LOGGER.info("[Verdancy] Generated asset bootstrap completed at {}", GeneratedAssetPaths.getRoot().toAbsolutePath());
        } catch (Exception e) {
            Verdancy.LOGGER.error("[Verdancy] Generated asset bootstrap failed.", e);
        }
    }

    private static void cleanGeneratedRoots() throws IOException {
        deleteDirectoryIfExists(GeneratedAssetPaths.getRoot());

        Path legacyRoot = GeneratedAssetPaths.getLegacyNestedRoot();
        if (!legacyRoot.normalize().equals(GeneratedAssetPaths.getRoot().normalize())) {
            deleteDirectoryIfExists(legacyRoot);
        }
    }

    private static void deleteDirectoryIfExists(Path root) throws IOException {
        if (!Files.exists(root)) {
            return;
        }

        Verdancy.LOGGER.info("[Verdancy] Deleting stale generated pack directory {}", root.toAbsolutePath());
        try (Stream<Path> walk = Files.walk(root)) {
            walk.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            throw new RuntimeException("Failed to delete stale generated path: " + path, e);
                        }
                    });
        } catch (RuntimeException e) {
            if (e.getCause() instanceof IOException io) {
                throw io;
            }
            throw e;
        }
    }
}
