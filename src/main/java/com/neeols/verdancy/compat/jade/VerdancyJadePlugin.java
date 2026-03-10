/**

package com.neeols.verdancy.compat.jade;

import com.neeols.verdancy.crop.AbstractSpecialCropBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;

@WailaPlugin
public class VerdancyJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(new CropProgressProvider(), AbstractSpecialCropBlock.class);
    }

    public static class CropProgressProvider implements IBlockComponentProvider {
        private static final ResourceLocation UID = ResourceLocation.parse("verdancy:crop_progress");
        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            BlockState state = accessor.getBlockState();
            if (state.getBlock() instanceof AbstractSpecialCropBlock crop) {
                int age = state.getValue(AbstractSpecialCropBlock.AGE);
                int max = crop.getMaxAge();
                int pct = max <= 0 ? 100 : Math.round((age * 100.0f) / max);
                tooltip.add(Component.literal("Growth: " + pct + "%"));
            }
        }
        @Override
        public ResourceLocation getUid() { return UID; }
    }
}
 **/
