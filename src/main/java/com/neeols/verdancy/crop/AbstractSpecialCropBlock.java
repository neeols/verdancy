package com.neeols.verdancy.crop;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;

public abstract class AbstractSpecialCropBlock extends BushBlock implements BonemealableBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

    protected final SpecialCropDefinition definition;

    protected AbstractSpecialCropBlock(SpecialCropDefinition definition, BlockBehaviour.Properties properties) {
        super(properties);
        this.definition = definition;
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    public SpecialCropDefinition definition() {
        return definition;
    }

    public int getMaxAge() {
        return definition.maxAge();
    }

    public boolean isMature(BlockState state) {
        return state.getValue(AGE) >= getMaxAge();
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) < getMaxAge();
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(AGE) >= getMaxAge()) return;
        if (random.nextInt(Math.max(1, definition.growth().randomTickChance())) != 0) return;
        if (level.getRawBrightness(pos.above(), 0) < 9) return;
        level.setBlock(pos, state.setValue(AGE, Math.min(getMaxAge(), state.getValue(AGE) + 1)), 2);
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean isClient) {
        return definition.growth().bonemealable() && state.getValue(AGE) < getMaxAge();
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int growth = 1 + random.nextInt(2);
        level.setBlock(pos, state.setValue(AGE, Math.min(getMaxAge(), state.getValue(AGE) + growth)), 2);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!isMature(state)) {
            if (player.getItemInHand(hand).is(Items.BONE_MEAL)) {
                return InteractionResult.PASS;
            }
            return InteractionResult.PASS;
        }

        if (!level.isClientSide) {
            int min = definition.growth().minHarvestCount();
            int max = definition.growth().maxHarvestCount();
            int count = min + level.random.nextInt(Math.max(1, max - min + 1));

            Item item = ForgeRegistries.ITEMS.getValue(ResourceLocation.parse(definition.growth().harvestItemId()));
            if (item != null && item != Items.AIR) {
                popResource(level, pos, new ItemStack(item, count));
            }

            level.removeBlock(pos, false);
            level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(player, state));
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState();
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    protected float currentScale(BlockState state) {
        return definition.growth().scaleAtAge(Math.min(getMaxAge(), state.getValue(AGE)));
    }

    protected VoxelShape columnShape(BlockState state) {
        float scale = currentScale(state);
        float half = Mth.clamp(8.0f * scale, 2.0f, 8.0f);
        double min = 8.0d - half;
        double max = 8.0d + half;
        double height = Mth.clamp(16.0f * scale, 4.0f, 16.0f);
        return box(min, 0.0d, min, max, height, max);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return columnShape(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(AGE);
    }
}
