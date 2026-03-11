package com.neeols.verdancy.datagen;

import com.google.gson.JsonObject;
import com.neeols.verdancy.Verdancy;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class GeneratedPackMetadataWriter {

    private GeneratedPackMetadataWriter() {}

    public static void writePackMetadata() throws IOException {
        JsonObject root = new JsonObject();

        JsonObject pack = new JsonObject();
        pack.addProperty("pack_format", 15);
        pack.addProperty("description", "generated assets");
        root.add("pack", pack);

        Path output = GeneratedAssetPaths.getRoot().resolve("pack.mcmeta");
        JsonUtil.writeJson(output, root);

        copyGeneratedPackIcon();

        Verdancy.LOGGER.info("[Verdancy] Wrote generated pack metadata: {}", output);
    }

    private static void copyGeneratedPackIcon() throws IOException {
        try (InputStream in = GeneratedPackMetadataWriter.class.getResourceAsStream("/logo.png")) {
            if (in == null) {
                Verdancy.LOGGER.warn("[Verdancy] No /logo.png found in main resources; generated pack will have no icon.");
                return;
            }

            Path output = GeneratedAssetPaths.getRoot().resolve("pack.png");
            Files.createDirectories(output.getParent());
            Files.copy(in, output, StandardCopyOption.REPLACE_EXISTING);

            Verdancy.LOGGER.info("[Verdancy] Copied generated pack icon to {}", output);
        }
    }
}