package com.neeols.verdancy.datagen;

import com.google.gson.JsonObject;
import com.neeols.verdancy.Verdancy;

import java.io.IOException;
import java.nio.file.Path;

public final class GeneratedPackMetadataWriter {

    private GeneratedPackMetadataWriter() {}

    public static void writePackMetadata() throws IOException {
        JsonObject root = new JsonObject();

        JsonObject pack = new JsonObject();
        pack.addProperty("pack_format", 15);
        pack.addProperty("description", "Verdancy generated development pack");

        root.add("pack", pack);

        Path output = GeneratedAssetPaths.getRoot().resolve("pack.mcmeta");
        JsonUtil.writeJson(output, root);

        Verdancy.LOGGER.info("[Verdancy] Wrote generated pack metadata: {}", output);
    }
}