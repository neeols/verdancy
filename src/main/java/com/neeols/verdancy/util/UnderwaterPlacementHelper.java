package com.neeols.verdancy.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public final class UnderwaterPlacementHelper {

    private UnderwaterPlacementHelper() {}

    public static Placement resolveFloorPlacement(Level level, BlockHitResult waterHit, BlockHitResult solidHit) {
        if (solidHit != null) {
            BlockPos solidPos = solidHit.getBlockPos();
            BlockPos directAbove = solidPos.above();
            if (level.getFluidState(directAbove).is(FluidTags.WATER)) {
                return new Placement(directAbove, solidPos);
            }

            BlockPos adjacent = solidPos.relative(solidHit.getDirection());
            if (level.getFluidState(adjacent).is(FluidTags.WATER)) {
                return new Placement(adjacent, solidPos);
            }
        }

        BlockPos hitPos = waterHit.getBlockPos();
        if (!level.getFluidState(hitPos).is(FluidTags.WATER)) {
            return null;
        }

        BlockPos.MutableBlockPos cursor = hitPos.mutable();
        int minY = level.getMinBuildHeight();
        while (cursor.getY() > minY && level.getFluidState(cursor).is(FluidTags.WATER)) {
            cursor.move(Direction.DOWN);
        }

        BlockPos supportPos = cursor.immutable();
        BlockPos placePos = supportPos.above();
        if (!level.getFluidState(placePos).is(FluidTags.WATER)) {
            return null;
        }

        return new Placement(placePos, supportPos);
    }

    public record Placement(BlockPos placePos, BlockPos supportPos) {}
}
