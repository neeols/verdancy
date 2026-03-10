package com.neeols.verdancy;

import com.mojang.logging.LogUtils;
import com.neeols.verdancy.datagen.GeneratedAssetBootstrap;
import com.neeols.verdancy.registry.ModRegistries;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Verdancy.MOD_ID)
public final class Verdancy {

    public static final String MOD_ID = "verdancy";
    public static final Logger LOGGER = LogUtils.getLogger();

    public Verdancy() {
        System.out.println("[Verdancy][BOOT] Verdancy constructor entered.");
        LOGGER.info("[Verdancy] Starting Verdancy.");

        final IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        System.out.println("[Verdancy][BOOT] About to register mod registries.");
        ModRegistries.register(modEventBus);

        System.out.println("[Verdancy][BOOT] About to run GeneratedAssetBootstrap.");
        LOGGER.info("[Verdancy] Running early generated asset bootstrap.");
        GeneratedAssetBootstrap.run();

        System.out.println("[Verdancy][BOOT] Verdancy bootstrap complete.");
        LOGGER.info("[Verdancy] Registry setup complete.");
    }

    public static void diag(String msg) {
        LOGGER.info("[Verdancy][DIAG] {}", msg);
        System.out.println("[Verdancy][DIAG] " + msg);
    }

    public static void diagErr(String msg, Throwable t) {
        LOGGER.error("[Verdancy][DIAG] " + msg, t);
        System.err.println("[Verdancy][DIAG][ERROR] " + msg);
        if (t != null) {
            t.printStackTrace(System.err);
        }
    }
}
