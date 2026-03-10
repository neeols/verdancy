package com.neeols.verdancy.worldgen;

import com.neeols.verdancy.crop.SpecialCropDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public final class SpecialCropWorldgenSupport {
    private SpecialCropWorldgenSupport() {}

    public static boolean matchesStaticFilters(SpecialCropDefinition definition, Holder<Biome> biome, ResourceKey<Level> dimension) {
        var worldgen = definition.worldgen();
        if (!worldgen.enabled()) return false;

        if (!worldgen.dimensions().isEmpty()) {
            String dim = String.valueOf(dimension.location());
            if (!worldgen.dimensions().contains(dim)) return false;
        }

        if (!worldgen.biomes().isEmpty()) {
            ResourceLocation biomeId = biome.unwrapKey().map(ResourceKey::location).orElse(null);
            if (biomeId == null || !worldgen.biomes().contains(String.valueOf(biomeId))) return false;
        }

        if (!worldgen.biomeTags().isEmpty()) {
            boolean matched = false;
            for (String tagString : worldgen.biomeTags()) {
                TagKey<Biome> tag = TagKey.create(net.minecraft.core.registries.Registries.BIOME, ResourceLocation.parse(tagString));
                if (biome.is(tag)) {
                    matched = true;
                    break;
                }
            }
            if (!matched) return false;
        }

        return true;
    }

    public static boolean matchesFilters(SpecialCropDefinition definition, Holder<Biome> biome, ResourceKey<Level> dimension, int y) {
        return matchesStaticFilters(definition, biome, dimension)
                && y >= definition.worldgen().minY()
                && y <= definition.worldgen().maxY();
    }

    public static boolean isAllowedSupport(BlockState state, List<String> allowedBlocks) {
        if (allowedBlocks == null || allowedBlocks.isEmpty()) {
            return true;
        }
        String id = String.valueOf(ForgeRegistries.BLOCKS.getKey(state.getBlock()));
        return allowedBlocks.contains(id);
    }

    public static boolean hasWaterAdjacent(LevelAccessor level, BlockPos pos) {
        for (var direction : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            if (!level.getFluidState(pos.relative(direction)).isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
