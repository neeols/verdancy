package com.neeols.verdancy.plant;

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
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class VerdancyFloatingCropSeedItem extends Item {

    private final Block block;

    public VerdancyFloatingCropSeedItem(Block block, Properties properties) {
        super(properties);
        this.block = block;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        BlockHitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hitResult.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.fail(stack);
        }

        BlockPos waterPos = hitResult.getBlockPos();
        BlockPos placePos = waterPos.above();

        if (!level.mayInteract(player, waterPos) || !player.mayUseItemAt(placePos, hitResult.getDirection(), stack)) {
            return InteractionResultHolder.fail(stack);
        }

        FluidState fluidState = level.getFluidState(waterPos);
        if (!fluidState.is(FluidTags.WATER) || !fluidState.isSource()) {
            return InteractionResultHolder.fail(stack);
        }

        BlockState existingAtPlacePos = level.getBlockState(placePos);
        if (!existingAtPlacePos.canBeReplaced()) {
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