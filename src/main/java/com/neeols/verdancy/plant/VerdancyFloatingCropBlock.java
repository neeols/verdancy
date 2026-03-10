package com.neeols.verdancy.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

import java.util.function.Supplier;

public class VerdancyFloatingCropBlock extends CropBlock {

    private final Supplier<Item> seedItemSupplier;
    private final int maxAge;

    public VerdancyFloatingCropBlock(Properties properties, Supplier<Item> seedItemSupplier, int maxAge) {
        super(properties);
        this.seedItemSupplier = seedItemSupplier;
        this.maxAge = maxAge;
    }

    @Override
    protected Item getBaseSeedId() {
        return seedItemSupplier.get();
    }

    @Override
    public int getMaxAge() {
        return maxAge;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);

        return belowState.getFluidState().is(FluidTags.WATER)
                && belowState.getFluidState().getType() == Fluids.WATER
                && belowState.getFluidState().isSource();
    }
}