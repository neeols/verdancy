package com.neeols.verdancy.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VerdancyFloatingPlantBlock extends BushBlock {

    private static final VoxelShape PAD_SHAPE = box(0.0D, 0.0D, 0.0D, 16.0D, 1.5D, 16.0D);

    private final boolean walkable;

    public VerdancyFloatingPlantBlock(Properties properties, boolean walkable) {
        super(properties);
        this.walkable = walkable;
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos belowPos = pos.below();
        BlockState belowState = level.getBlockState(belowPos);

        return belowState.getFluidState().is(FluidTags.WATER)
                && belowState.getFluidState().getType() == Fluids.WATER
                && belowState.getFluidState().isSource();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return PAD_SHAPE;
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return walkable ? PAD_SHAPE : Shapes.empty();
    }
}