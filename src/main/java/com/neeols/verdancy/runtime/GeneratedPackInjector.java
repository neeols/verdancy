package com.neeols.verdancy.runtime;

import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.datagen.GeneratedAssetPaths;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.nio.file.Files;
import java.nio.file.Path;

@Mod.EventBusSubscriber(modid = Verdancy.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class GeneratedPackInjector {

    private static final String CLIENT_PACK_ID = Verdancy.MOD_ID + "_generated_client";
    private static final String SERVER_PACK_ID = Verdancy.MOD_ID + "_generated_server";

    private GeneratedPackInjector() {}

    @SubscribeEvent
    public static void onAddPackFinders(AddPackFindersEvent event) {
        Path root = GeneratedAssetPaths.getRoot();

        if (!Files.exists(root.resolve("pack.mcmeta"))) {
            Verdancy.LOGGER.warn("[Verdancy] Generated pack root does not contain pack.mcmeta yet: {}", root.toAbsolutePath());
            return;
        }

        if (event.getPackType() == PackType.CLIENT_RESOURCES) {
            Verdancy.LOGGER.info("[Verdancy] Registering generated CLIENT_RESOURCES pack from {}", root.toAbsolutePath());
            event.addRepositorySource(makeSource(
                    CLIENT_PACK_ID,
                    root,
                    PackType.CLIENT_RESOURCES,
                    Component.literal("Verdancy Generated Resources")
            ));
        }

        if (event.getPackType() == PackType.SERVER_DATA) {
            Verdancy.LOGGER.info("[Verdancy] Registering generated SERVER_DATA pack from {}", root.toAbsolutePath());
            event.addRepositorySource(makeSource(
                    SERVER_PACK_ID,
                    root,
                    PackType.SERVER_DATA,
                    Component.literal("Verdancy Generated Data")
            ));
        }
    }

    private static RepositorySource makeSource(
            String packId,
            Path root,
            PackType packType,
            Component title
    ) {
        return consumer -> {
            Pack pack = Pack.readMetaAndCreate(
                    packId,
                    title,
                    true,
                    (packId2) -> new PathPackResources(packId2, root, false),
                    packType,
                    Pack.Position.TOP,
                    PackSource.DEFAULT
            );

            if (pack != null) {
                Verdancy.LOGGER.info("[Verdancy] Added generated pack '{}' for {}", packId, packType);
                consumer.accept(pack);
            } else {
                Verdancy.LOGGER.warn("[Verdancy] Pack.readMetaAndCreate returned null for '{}' at {}", packId, root.toAbsolutePath());
            }
        };
    }
}
