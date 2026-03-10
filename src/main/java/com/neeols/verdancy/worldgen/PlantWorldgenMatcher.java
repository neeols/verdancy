package com.neeols.verdancy.worldgen;

import com.neeols.verdancy.plant.PlantDefinition;
import com.neeols.verdancy.plant.PlantWorldgenDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;

public final class PlantWorldgenMatcher {

    private PlantWorldgenMatcher() {}

    public static boolean matches(
            PlantDefinition definition,
            ResourceKey<Level> dimensionKey,
            Holder<Biome> biomeHolder,
            int y
    ) {
        PlantWorldgenDefinition worldgen = definition.worldgen();

        if (!worldgen.enabled()) {
            return false;
        }

        if (!worldgen.dimensions().isEmpty()) {
            String dim = dimensionKey.location().toString();
            if (!worldgen.dimensions().contains(dim)) {
                return false;
            }
        }

        if (worldgen.requireNaturalBiomes()) {
            if (!dimensionKey.equals(Level.OVERWORLD)) {
                return false;
            }
        }

        if (y < worldgen.minY() || y > worldgen.maxY()) {
            return false;
        }

        if (!worldgen.biomes().isEmpty()) {
            ResourceLocation biomeId = biomeHolder.unwrapKey()
                    .map(ResourceKey::location)
                    .orElse(null);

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

    public static boolean matchesLocationFilters(
            PlantDefinition definition,
            LevelAccessor level,
            BlockPos pos
    ) {
        PlantWorldgenDefinition worldgen = definition.worldgen();

        if (worldgen.requireShoreProximity() && !PlantWorldgenSupport.isNearShore(level, pos, 3)) {
            return false;
        }

        return true;
    }
}
