package com.neeols.verdancy.plant;

import com.neeols.verdancy.Verdancy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VerdancyBushCropBlock extends BushBlock implements BonemealableBlock {

    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

    private final BushDamageDefinition bushDamage;

    public VerdancyBushCropBlock(BlockBehaviour.Properties properties, BushDamageDefinition bushDamage) {
        super(properties);
        this.bushDamage = bushDamage == null ? BushDamageDefinition.vanillaDefault() : bushDamage;
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.DIRT)
                || state.is(net.minecraft.world.level.block.Blocks.SAND)
                || state.is(net.minecraft.world.level.block.Blocks.RED_SAND)
                || state.is(net.minecraft.world.level.block.Blocks.CLAY)
                || state.is(net.minecraft.world.level.block.Blocks.GRAVEL)
                || state.is(net.minecraft.world.level.block.Blocks.MUD)
                || state.is(net.minecraft.world.level.block.Blocks.MUDDY_MANGROVE_ROOTS)
                || state.is(net.minecraft.world.level.block.Blocks.FARMLAND);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) < 3;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int age = state.getValue(AGE);
        if (age < 3 && random.nextInt(5) == 0 && level.getRawBrightness(pos.above(), 0) >= 9) {
            level.setBlock(pos, state.setValue(AGE, age + 1), 2);
        }
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity.getType() == EntityType.FOX
                || entity.getType().is(EntityTypeTags.BEEHIVE_INHABITORS)) {
            return;
        }

        entity.makeStuckInBlock(state, new Vec3(0.8D, 0.75D, 0.8D));

        if (level.isClientSide || !bushDamage.enabled()) {
            return;
        }

        if (!hasMovedEnough(entity)) {
            return;
        }

        boolean damaged = entity.hurt(level.damageSources().sweetBerryBush(), bushDamage.damage());
        if (damaged) {
            applyConfiguredEffect(entity, level.random);
        }
    }

    private boolean hasMovedEnough(Entity entity) {
        if (!bushDamage.requireMovement()) {
            return true;
        }

        double movedX = Math.abs(entity.getX() - entity.xOld);
        double movedZ = Math.abs(entity.getZ() - entity.zOld);
        return movedX >= bushDamage.minMovementDelta() || movedZ >= bushDamage.minMovementDelta();
    }

    private void applyConfiguredEffect(Entity entity, RandomSource random) {
        BushDamageEffectDefinition effectConfig = bushDamage.effect();
        if (!effectConfig.enabled() || !(entity instanceof LivingEntity livingEntity)) {
            return;
        }

        if (effectConfig.effectId() == null) {
            Verdancy.LOGGER.warn("[Verdancy] Bush damage effect is enabled but no effectId was set.");
            return;
        }

        if (random.nextFloat() > effectConfig.chance()) {
            return;
        }

        MobEffect effect = BuiltInRegistries.MOB_EFFECT.get(effectConfig.effectId());
        if (effect == null) {
            Verdancy.LOGGER.warn("[Verdancy] Unknown bush damage effect '{}'.", effectConfig.effectId());
            return;
        }

        livingEntity.addEffect(new MobEffectInstance(effect, effectConfig.duration(), effectConfig.amplifier()));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        int age = state.getValue(AGE);
        boolean mature = age == 3;

        if (!mature && player.getItemInHand(hand).is(Items.BONE_MEAL)) {
            return InteractionResult.PASS;
        }

        if (age > 1) {
            int berryCount = 1 + level.random.nextInt(2) + (mature ? 1 : 0);
            popResource(level, pos, new ItemStack(Items.SWEET_BERRIES, berryCount));
            level.playSound(null, pos, net.minecraft.sounds.SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES,
                    net.minecraft.sounds.SoundSource.BLOCKS, 1.0F,
                    0.8F + level.random.nextFloat() * 0.4F);
            level.setBlock(pos, state.setValue(AGE, 1), 2);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, state));
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        return super.use(state, level, pos, player, hand, hit);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return state.getValue(AGE) < 3;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int age = Math.min(3, state.getValue(AGE) + 1 + random.nextInt(2));
        level.setBlock(pos, state.setValue(AGE, age), 2);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(AGE);
    }
}