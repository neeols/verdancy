package com.neeols.verdancy.crop;

import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.crop.config.CropConfigLoader;
import com.neeols.verdancy.worldgen.SpecialCropBiomeCache;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class CropRegistry {
    private static final List<RegisteredSpecialCrop> REGISTERED = new ArrayList<>();
    private static final List<SpecialCropDefinition> WORLDGEN = new ArrayList<>();
    private static final Map<String, RegisteredSpecialCrop> BY_ID = new LinkedHashMap<>();
    private static boolean loaded = false;

    private CropRegistry() {}

    public static synchronized void bootstrap() {
        if (loaded) return;

        SpecialCropBiomeCache.clear();
        REGISTERED.clear();
        WORLDGEN.clear();
        BY_ID.clear();

        for (SpecialCropDefinition definition : CropConfigLoader.loadAll()) {
            if (definition.kind() == CropKind.TREE_CROP || definition.kind() == CropKind.TALL_CROP) {
                Verdancy.LOGGER.info("[Verdancy] Skipping disabled crop kind '{}' for '{}'.", definition.kind(), definition.id());
                continue;
            }
            RegisteredSpecialCrop crop = CropRegistrar.register(definition);
            REGISTERED.add(crop);
            BY_ID.put(definition.id(), crop);
            if (definition.hasWorldgen()) {
                WORLDGEN.add(definition);
            }
        }

        Verdancy.LOGGER.info("[Verdancy] Loaded {} special crops.", REGISTERED.size());
        loaded = true;
    }

    public static void loadCropsFromConfig() {
        bootstrap();
    }

    public static List<RegisteredSpecialCrop> getRegistered() {
        return Collections.unmodifiableList(REGISTERED);
    }

    public static List<SpecialCropDefinition> getWorldgen() {
        return Collections.unmodifiableList(WORLDGEN);
    }

    public static RegisteredSpecialCrop get(String id) {
        return BY_ID.get(id);
    }

}
