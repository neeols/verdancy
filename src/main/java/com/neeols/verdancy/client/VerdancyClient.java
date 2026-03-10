package com.neeols.verdancy.client;

import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.crop.VerdancyGourdCropBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = Verdancy.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class VerdancyClient {

    private VerdancyClient() {}

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        Verdancy.LOGGER.info("[Verdancy] Registering block color handlers.");

        for (Block block : ForgeRegistries.BLOCKS.getValues()) {
            if (!(block instanceof VerdancyGourdCropBlock)) {
                continue;
            }
            event.register((state, level, pos, tintIndex) -> stemTint(state, tintIndex), block);
        }
    }

    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        Verdancy.LOGGER.info("[Verdancy] Registering item color handlers.");
    }

    private static int stemTint(BlockState state, int tintIndex) {
        if (tintIndex != 0 || !(state.getBlock() instanceof VerdancyGourdCropBlock)) {
            return 0xFFFFFFFF;
        }

        int age = state.getValue(VerdancyGourdCropBlock.AGE);
        int red = Math.max(0, Math.min(255, age * 32));
        int green = Math.max(0, Math.min(255, 255 - age * 8));
        int blue = Math.max(0, Math.min(255, age * 4));
        return (red << 16) | (green << 8) | blue;
    }
}
