package com.neeols.verdancy.worldgen;

import com.neeols.verdancy.crop.CropKind;
import com.neeols.verdancy.crop.CropRegistry;
import com.neeols.verdancy.crop.SpecialCropDefinition;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class SpecialCropBiomeCache {
    private static final Map<String, List<SpecialCropDefinition>> CACHE = new HashMap<>();

    private SpecialCropBiomeCache() {}

    public static void clear() {
        CACHE.clear();
    }

    public static List<SpecialCropDefinition> get(CropKind kind, ResourceKey<Level> dimension, Holder<Biome> biome) {
        String key = kind.name() + "|" + dimension.location() + "|" + biome.unwrapKey().map(k -> k.location().toString()).orElse("unknown");
        return CACHE.computeIfAbsent(key, ignored -> build(kind, dimension, biome));
    }

    private static List<SpecialCropDefinition> build(CropKind kind, ResourceKey<Level> dimension, Holder<Biome> biome) {
        List<SpecialCropDefinition> result = new ArrayList<>();
        for (SpecialCropDefinition definition : CropRegistry.getWorldgen()) {
            if (definition.kind() != kind) continue;
            if (SpecialCropWorldgenSupport.matchesStaticFilters(definition, biome, dimension)) {
                result.add(definition);
            }
        }
        return result;
    }
}
