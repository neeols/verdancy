package com.neeols.verdancy.crop;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;

public class VerdancyGourdCropBlock extends Block implements BonemealableBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_7;
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty HAS_FRUIT = BooleanProperty.create("has_fruit");

    private static final VoxelShape[] STEM_SHAPES = new VoxelShape[]{
            Block.box(7.0D, 0.0D, 7.0D, 9.0D, 2.0D, 9.0D),
            Block.box(7.0D, 0.0D, 7.0D, 9.0D, 4.0D, 9.0D),
            Block.box(7.0D, 0.0D, 7.0D, 9.0D, 6.0D, 9.0D),
            Block.box(7.0D, 0.0D, 7.0D, 9.0D, 8.0D, 9.0D),
            Block.box(7.0D, 0.0D, 7.0D, 9.0D, 10.0D, 9.0D),
            Block.box(7.0D, 0.0D, 7.0D, 9.0D, 12.0D, 9.0D),
            Block.box(7.0D, 0.0D, 7.0D, 9.0D, 14.0D, 9.0D),
            Block.box(7.0D, 0.0D, 7.0D, 9.0D, 16.0D, 9.0D)
    };

    private final SpecialCropDefinition definition;

    public VerdancyGourdCropBlock(SpecialCropDefinition definition, BlockBehaviour.Properties properties) {
        super(properties.noCollission().randomTicks().sound(SoundType.CROP));
        this.definition = definition;
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(AGE, 0)
                .setValue(FACING, Direction.NORTH)
                .setValue(HAS_FRUIT, false));
    }

    public int getMaxAge() {
        return 7;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(HAS_FRUIT, false);
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (!definition.allowedGroundBlocks().isEmpty()) {
            String id = String.valueOf(ForgeRegistries.BLOCKS.getKey(below.getBlock()));
            return definition.allowedGroundBlocks().contains(id);
        }
        return below.isFaceSturdy(level, pos.below(), Direction.UP);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!state.canSurvive(level, pos)) {
            return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        }

        if (state.getValue(HAS_FRUIT) && direction == state.getValue(FACING) && !isFruitBlock(neighborState)) {
            return state.setValue(HAS_FRUIT, false);
        }

        return state;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getRawBrightness(pos.above(), 0) < 9) {
            return;
        }

        int age = state.getValue(AGE);
        if (age < getMaxAge()) {
            if (random.nextInt(Math.max(1, definition.growth().randomTickChance())) == 0) {
                level.setBlock(pos, state.setValue(AGE, age + 1), 2);
            }
            return;
        }

        trySpawnFruit(level, pos, state, random);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return true;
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
        int grow = 2 + random.nextInt(4);
        int newAge = Math.min(getMaxAge(), state.getValue(AGE) + grow);
        BlockState newState = state.setValue(AGE, newAge);
        level.setBlock(pos, newState, 2);
        if (newAge >= getMaxAge()) {
            trySpawnFruit(level, pos, newState, random);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.getItemInHand(hand).is(Items.BONE_MEAL)) {
            return InteractionResult.PASS;
        }
        return InteractionResult.PASS;
    }

    public BlockPos findFruit(Level level, BlockPos pos) {
        if (!level.getBlockState(pos).is(this)) {
            return null;
        }
        BlockState state = level.getBlockState(pos);
        if (!state.getValue(HAS_FRUIT)) {
            return null;
        }
        BlockPos fruitPos = pos.relative(state.getValue(FACING));
        return isFruitBlock(level.getBlockState(fruitPos)) ? fruitPos : null;
    }

    public void trySpawnFruit(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        ResourceLocation fruitId = ResourceLocation.tryParse(definition.growth().fruitBlockId());
        if (fruitId == null) {
            return;
        }

        Block fruitBlock = ForgeRegistries.BLOCKS.getValue(fruitId);
        if (fruitBlock == null || fruitBlock == net.minecraft.world.level.block.Blocks.AIR) {
            return;
        }

        BlockState workingState = state;
        if (workingState.getValue(HAS_FRUIT)) {
            BlockPos ownedFruitPos = pos.relative(workingState.getValue(FACING));
            if (level.getBlockState(ownedFruitPos).is(fruitBlock)) {
                return;
            }
            workingState = workingState.setValue(HAS_FRUIT, false);
            level.setBlock(pos, workingState, 2);
        }

        Direction[] directions = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
        for (int i = 0; i < directions.length; i++) {
            int swap = random.nextInt(directions.length);
            Direction tmp = directions[i];
            directions[i] = directions[swap];
            directions[swap] = tmp;
        }

        for (Direction direction : directions) {
            BlockPos fruitPos = pos.relative(direction);
            if (!level.getBlockState(fruitPos).canBeReplaced()) {
                continue;
            }
            if (!level.getFluidState(fruitPos).isEmpty()) {
                continue;
            }
            if (!level.getBlockState(fruitPos.below()).isFaceSturdy(level, fruitPos.below(), Direction.UP)) {
                continue;
            }

            BlockState fruitState = fruitBlock.defaultBlockState();
            if (!fruitState.canSurvive(level, fruitPos)
                    && !level.getBlockState(fruitPos.below()).isFaceSturdy(level, fruitPos.below(), Direction.UP)) {
                continue;
            }

            level.setBlock(fruitPos, fruitState, 2);
            level.setBlock(pos, workingState.setValue(FACING, direction).setValue(HAS_FRUIT, true), 2);
            return;
        }
    }

    private boolean isFruitBlock(BlockState state) {
        ResourceLocation fruitId = ResourceLocation.tryParse(definition.growth().fruitBlockId());
        if (fruitId == null) {
            return false;
        }
        Block fruitBlock = ForgeRegistries.BLOCKS.getValue(fruitId);
        return fruitBlock != null && state.is(fruitBlock);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return STEM_SHAPES[state.getValue(AGE)];
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE, FACING, HAS_FRUIT);
    }
}
