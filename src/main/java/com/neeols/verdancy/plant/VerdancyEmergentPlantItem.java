package com.neeols.verdancy.plant;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class VerdancyEmergentPlantItem extends Item {

    private final Block block;

    public VerdancyEmergentPlantItem(Block block, Properties properties) {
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
        BlockPos supportPos = waterPos.below();

        if (!level.mayInteract(player, waterPos) || !player.mayUseItemAt(placePos, hitResult.getDirection(), stack)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!level.getFluidState(waterPos).is(FluidTags.WATER)) {
            return InteractionResultHolder.fail(stack);
        }

        if (!isValidSupport(level.getBlockState(supportPos))) {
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