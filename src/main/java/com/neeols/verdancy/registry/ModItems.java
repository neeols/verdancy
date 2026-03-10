package com.neeols.verdancy.registry;

import com.neeols.verdancy.Verdancy;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Verdancy.MOD_ID);

    private ModItems() {}

    public static RegistryObject<Item> registerBlockItem(String id, RegistryObject<? extends Block> block) {
        return ITEMS.register(id, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus modEventBus) {
        Verdancy.LOGGER.info("[Verdancy] Registering item deferred register.");
        ITEMS.register(modEventBus);
    }
}
