package com.neeols.verdancy.registry;

import com.neeols.verdancy.Verdancy;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ModBlocks {

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Verdancy.MOD_ID);

    private ModBlocks() {}

    public static void register(IEventBus modEventBus) {
        Verdancy.LOGGER.info("[Verdancy] Registering block deferred register.");
        BLOCKS.register(modEventBus);
    }
}