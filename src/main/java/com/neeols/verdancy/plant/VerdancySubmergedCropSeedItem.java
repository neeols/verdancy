package com.neeols.verdancy.plant;

import com.neeols.verdancy.util.UnderwaterPlacementHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class VerdancySubmergedCropSeedItem extends Item {

    private final Block block;

    public VerdancySubmergedCropSeedItem(Block block, Properties properties) {
        super(properties);
        this.block = block;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        BlockHitResult waterHit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (waterHit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.fail(stack);
        }

        BlockHitResult solidHit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);
        if (solidHit.getType() != HitResult.Type.BLOCK) {
            solidHit = null;
        }

        UnderwaterPlacementHelper.Placement placement = UnderwaterPlacementHelper.resolveFloorPlacement(level, waterHit, solidHit);
        if (placement == null) {
            return InteractionResultHolder.fail(stack);
        }

        BlockPos placePos = placement.placePos();

        if (!level.mayInteract(player, placePos) || !player.mayUseItemAt(placePos, waterHit.getDirection(), stack)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.getFluidState(placePos).is(FluidTags.WATER) || !level.getFluidState(placePos).isSource()) {
            return InteractionResultHolder.fail(stack);
        }

        BlockState existingState = level.getBlockState(placePos);
        if (!existingState.canBeReplaced() && !level.getFluidState(placePos).is(FluidTags.WATER)) {
            return InteractionResultHolder.fail(stack);
        }

        BlockState newState = block.defaultBlockState();
        if (!newState.canSurvive(level, placePos)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.isClientSide) {
            level.setBlock(placePos, newState, 11);
            level.gameEvent(player, GameEvent.BLOCK_PLACE, placePos);

            BlockState placedState = level.getBlockState(placePos);
            var soundType = placedState.getSoundType(level, placePos, player);

            level.playSound(
                    null,
                    placePos,
                    soundType.getPlaceSound(),
                    SoundSource.BLOCKS,
                    (soundType.getVolume() + 1.0F) / 2.0F,
                    soundType.getPitch() * 0.8F
            );

            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
