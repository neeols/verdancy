package com.neeols.verdancy.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;

public class VerdancyEmergentPlantBlock extends BushBlock {

    public VerdancyEmergentPlantBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos waterPos = pos.below();
        if (!level.getFluidState(waterPos).is(FluidTags.WATER)) {
            return false;
        }

        BlockPos cursor = waterPos.below();
        for (int depth = 0; depth < 8; depth++) {
            BlockState supportState = level.getBlockState(cursor);
            if (!level.getFluidState(cursor).is(FluidTags.WATER)) {
                return isValidSupport(supportState);
            }
            cursor = cursor.below();
        }
        return false;
    }

    private static boolean isValidSupport(BlockState state) {
        return state.is(BlockTags.DIRT)
                || state.is(Blocks.SAND)
                || state.is(Blocks.RED_SAND)
                || state.is(Blocks.CLAY)
                || state.is(Blocks.GRAVEL)
                || state.is(Blocks.MUD)
                || state.is(Blocks.MUDDY_MANGROVE_ROOTS)
                || state.is(Blocks.FARMLAND);
    }
}
