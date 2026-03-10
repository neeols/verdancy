package com.neeols.verdancy.content;

import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.registry.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.RegistryObject;

public final class DebugContent {

    private DebugContent() {}

    public static void bootstrap() {

        Verdancy.LOGGER.info("[Verdancy] Bootstrapping DebugContent.");
    }
}