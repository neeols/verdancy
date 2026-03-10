package com.neeols.verdancy.registry;

import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.content.DebugContent;
import com.neeols.verdancy.content.DebugPlants;
import com.neeols.verdancy.crop.CropRegistry;
import net.minecraftforge.eventbus.api.IEventBus;

public final class ModRegistries {

    private ModRegistries() {}

    public static void register(IEventBus modEventBus) {
        System.out.println("[Verdancy][BOOT] ModRegistries.register entered.");
        Verdancy.LOGGER.info("[Verdancy] Bootstrapping content before DeferredRegister hookup...");

        System.out.println("[Verdancy][BOOT] Calling DebugContent.bootstrap()");
        DebugContent.bootstrap();

        System.out.println("[Verdancy][BOOT] Calling DebugPlants.bootstrap()");
        DebugPlants.bootstrap();

        System.out.println("[Verdancy][BOOT] Calling CropRegistry.bootstrap()");
        CropRegistry.bootstrap();

        System.out.println("[Verdancy][BOOT] Registering DeferredRegisters...");
        Verdancy.LOGGER.info("[Verdancy] Registering all registries...");

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        ModFeatures.register(modEventBus);

        System.out.println("[Verdancy][BOOT] DeferredRegisters hooked.");
        Verdancy.LOGGER.info("[Verdancy] All registries registered.");
    }
}
