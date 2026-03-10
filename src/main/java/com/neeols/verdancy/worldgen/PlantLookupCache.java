package com.neeols.verdancy.worldgen;

import net.minecraft.world.level.block.Block;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public final class PlantLookupCache {

    private static final Map<String, Block> CACHE = new ConcurrentHashMap<>();

    private PlantLookupCache() {}

    public static Block get(String key, Supplier<Block> supplier) {
        return CACHE.computeIfAbsent(key, ignored -> supplier.get());
    }

    public static void clear() {
        CACHE.clear();
    }
}
