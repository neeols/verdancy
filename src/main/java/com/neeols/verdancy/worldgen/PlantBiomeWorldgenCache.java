package com.neeols.verdancy.worldgen;

import com.neeols.verdancy.plant.PlantDefinition;
import com.neeols.verdancy.plant.PlantPlacementMode;
import com.neeols.verdancy.plant.PlantRegistry;
import com.neeols.verdancy.plant.PlantType;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class PlantBiomeWorldgenCache {

    private static final Map<PlantPlacementMode, List<PlantDefinition>> MODE_CACHE = new EnumMap<>(PlantPlacementMode.class);
    private static final Map<String, List<PlantDefinition>> BIOME_CACHE = new HashMap<>();

    private PlantBiomeWorldgenCache() {}

    public static void rebuild() {
        MODE_CACHE.clear();
        BIOME_CACHE.clear();

        for (PlantPlacementMode mode : PlantPlacementMode.values()) {
            MODE_CACHE.put(mode, new ArrayList<>());
        }

        for (PlantDefinition definition : PlantRegistry.getWorldgenPlants()) {
            MODE_CACHE.get(definition.worldgen().placement()).add(definition);
        }
    }

    public static List<PlantDefinition> getForMode(PlantPlacementMode mode) {
        return MODE_CACHE.getOrDefault(mode, List.of());
    }

    public static List<PlantDefinition> getForBiomeModeAndTypes(
            PlantPlacementMode mode,
            ResourceKey<Level> dimension,
            Holder<Biome> biomeHolder,
            Set<PlantType> allowedTypes
    ) {
        ResourceLocation biomeId = biomeHolder.unwrapKey().map(ResourceKey::location).orElse(null);
        String biomeKey = biomeId == null ? "unknown" : biomeId.toString();
        String cacheKey = dimension.location() + "|" + biomeKey + "|" + mode.name() + "|" + allowedTypes;
        return BIOME_CACHE.computeIfAbsent(cacheKey, ignored -> buildFilteredList(mode, dimension, biomeHolder, allowedTypes));
    }

    private static List<PlantDefinition> buildFilteredList(
            PlantPlacementMode mode,
            ResourceKey<Level> dimension,
            Holder<Biome> biomeHolder,
            Set<PlantType> allowedTypes
    ) {
        List<PlantDefinition> result = new ArrayList<>();
        List<PlantDefinition> base = MODE_CACHE.getOrDefault(mode, List.of());
        Set<PlantType> allowed = new HashSet<>(allowedTypes);

        for (PlantDefinition definition : base) {
            if (!allowed.contains(definition.type())) {
                continue;
            }
            if (matchesStaticFilters(definition, dimension, biomeHolder)) {
                result.add(definition);
            }
        }

        return result;
    }

    private static boolean matchesStaticFilters(
            PlantDefinition definition,
            ResourceKey<Level> dimension,
            Holder<Biome> biomeHolder
    ) {
        var worldgen = definition.worldgen();

        if (!worldgen.enabled()) {
            return false;
        }

        if (!worldgen.dimensions().isEmpty()) {
            String dim = dimension.location().toString();
            if (!worldgen.dimensions().contains(dim)) {
                return false;
            }
        }

        if (worldgen.requireNaturalBiomes() && !dimension.equals(Level.OVERWORLD)) {
            return false;
        }

        if (!worldgen.biomes().isEmpty()) {
            ResourceLocation biomeId = biomeHolder.unwrapKey().map(ResourceKey::location).orElse(null);
            if (biomeId == null || !worldgen.biomes().contains(biomeId.toString())) {
                return false;
            }
        }

        if (!worldgen.biomeTags().isEmpty()) {
            boolean matchedAnyTag = false;
            for (String tagString : worldgen.biomeTags()) {
                TagKey<Biome> tag = TagKey.create(net.minecraft.core.registries.Registries.BIOME, ResourceLocation.parse(tagString));
                if (biomeHolder.is(tag)) {
                    matchedAnyTag = true;
                    break;
                }
            }
            if (!matchedAnyTag) {
                return false;
            }
        }

        float temperature = biomeHolder.value().getBaseTemperature();
        float downfall = biomeHolder.value().getModifiedClimateSettings().downfall();

        if (temperature < worldgen.minTemperature() || temperature > worldgen.maxTemperature()) {
            return false;
        }
        if (downfall < worldgen.minDownfall() || downfall > worldgen.maxDownfall()) {
            return false;
        }

        return true;
    }
}
