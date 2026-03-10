package com.neeols.verdancy.crop;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;

public class VerdancySurfaceCropBlock extends HorizontalDirectionalBlock implements BonemealableBlock {
    public static final IntegerProperty AGE = BlockStateProperties.AGE_2;
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    private static final VoxelShape[] EAST_AABB = new VoxelShape[]{
            Block.box(11.0D, 7.0D, 6.0D, 15.0D, 12.0D, 10.0D),
            Block.box(9.0D, 5.0D, 5.0D, 15.0D, 12.0D, 11.0D),
            Block.box(7.0D, 3.0D, 4.0D, 15.0D, 12.0D, 12.0D)
    };
    private static final VoxelShape[] WEST_AABB = new VoxelShape[]{
            Block.box(1.0D, 7.0D, 6.0D, 5.0D, 12.0D, 10.0D),
            Block.box(1.0D, 5.0D, 5.0D, 7.0D, 12.0D, 11.0D),
            Block.box(1.0D, 3.0D, 4.0D, 9.0D, 12.0D, 12.0D)
    };
    private static final VoxelShape[] NORTH_AABB = new VoxelShape[]{
            Block.box(6.0D, 7.0D, 1.0D, 10.0D, 12.0D, 5.0D),
            Block.box(5.0D, 5.0D, 1.0D, 11.0D, 12.0D, 7.0D),
            Block.box(4.0D, 3.0D, 1.0D, 12.0D, 12.0D, 9.0D)
    };
    private static final VoxelShape[] SOUTH_AABB = new VoxelShape[]{
            Block.box(6.0D, 7.0D, 11.0D, 10.0D, 12.0D, 15.0D),
            Block.box(5.0D, 5.0D, 9.0D, 11.0D, 12.0D, 15.0D),
            Block.box(4.0D, 3.0D, 7.0D, 12.0D, 12.0D, 15.0D)
    };

    private final SpecialCropDefinition definition;

    public VerdancySurfaceCropBlock(SpecialCropDefinition definition, BlockBehaviour.Properties properties) {
        super(properties.noCollission().noOcclusion().randomTicks());
        this.definition = definition;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(AGE, 0));
    }

    public int getMaxAge() {
        return 2;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState();
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();

        for (Direction direction : context.getNearestLookingDirections()) {
            if (!direction.getAxis().isHorizontal()) {
                continue;
            }

            BlockState candidate = state.setValue(FACING, direction);
            if (candidate.canSurvive(level, pos)) {
                return candidate;
            }
        }

        return null;
    }

    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos supportPos = pos.relative(facing);
        BlockState supportState = level.getBlockState(supportPos);

        if (!definition.allowedSurfaceBlocks().isEmpty()) {
            String id = String.valueOf(ForgeRegistries.BLOCKS.getKey(supportState.getBlock()));
            return definition.allowedSurfaceBlocks().contains(id);
        }

        return supportState.is(Blocks.JUNGLE_LOG)
                || supportState.is(Blocks.STRIPPED_JUNGLE_LOG)
                || supportState.isFaceSturdy(level, supportPos, facing.getOpposite());
    }

    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return direction == state.getValue(FACING) && !state.canSurvive(level, pos)
                ? Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(AGE) >= getMaxAge()) {
            return;
        }
        if (level.getRawBrightness(pos.above(), 0) < 9) {
            return;
        }
        if (random.nextInt(Math.max(1, definition.growth().randomTickChance())) != 0) {
            return;
        }
        level.setBlock(pos, state.setValue(AGE, state.getValue(AGE) + 1), 2);
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        return state.getValue(AGE) < getMaxAge();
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
        int nextAge = Math.min(getMaxAge(), state.getValue(AGE) + 1);
        level.setBlock(pos, state.setValue(AGE, nextAge), 2);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.getItemInHand(hand).is(Items.BONE_MEAL) && state.getValue(AGE) < getMaxAge()) {
            return InteractionResult.PASS;
        }

        if (state.getValue(AGE) < getMaxAge()) {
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
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int age = state.getValue(AGE);
        return switch (state.getValue(FACING)) {
            case SOUTH -> SOUTH_AABB[age];
            case WEST -> WEST_AABB[age];
            case EAST -> EAST_AABB[age];
            default -> NORTH_AABB[age];
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, AGE);
    }
}
