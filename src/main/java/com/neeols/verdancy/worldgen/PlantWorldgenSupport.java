package com.neeols.verdancy.worldgen;

import com.neeols.verdancy.plant.PlantSupportRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;

public final class PlantWorldgenSupport {

    private PlantWorldgenSupport() {}

    public static boolean isValidConfiguredSupport(
            LevelAccessor level,
            BlockPos pos,
            List<String> allowed,
            List<String> forbidden
    ) {
        BlockState state = level.getBlockState(pos);

        if (!forbidden.isEmpty()) {
            String id = getBlockId(state);
            if (forbidden.contains(id)) {
                return false;
            }
        }

        if (!allowed.isEmpty()) {
            String id = getBlockId(state);
            return allowed.contains(id);
        }

        return PlantSupportRules.isValidGroundSupport(state);
    }

    public static int getWaterDepth(LevelAccessor level, BlockPos waterPos) {
        int depth = 0;
        BlockPos.MutableBlockPos cursor = waterPos.mutable();
        while (depth < 64 && level.getFluidState(cursor).is(FluidTags.WATER)) {
            depth++;
            cursor.move(Direction.DOWN);
        }
        return depth;
    }

    public static BlockPos findTopWater(BlockPos origin, LevelAccessor level, int minY, int maxY) {
        int x = origin.getX();
        int z = origin.getZ();

        int startY = Math.min(maxY, level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1);
        int floorY = Math.max(minY, level.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z));

        if (startY < floorY) {
            return null;
        }

        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos(x, startY, z);
        for (int y = startY; y >= floorY; y--) {
            cursor.set(x, y, z);

            if (!level.getFluidState(cursor).is(FluidTags.WATER)) {
                continue;
            }

            if (!level.getFluidState(cursor.above()).is(FluidTags.WATER)) {
                return cursor.immutable();
            }
        }

        return null;
    }

    public static BlockPos resolveStableSurfaceOrigin(LevelAccessor level, BlockPos baseOrigin) {
        int x = baseOrigin.getX();
        int z = baseOrigin.getZ();
        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
        return new BlockPos(x, y, z);
    }

    public static boolean hasSkyAccess(LevelAccessor level, BlockPos pos) {
        return level.canSeeSky(pos);
    }

    public static boolean isNearShore(LevelAccessor level, BlockPos pos, int radius) {
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx == 0 && dz == 0) {
                    continue;
                }

                cursor.set(pos.getX() + dx, pos.getY(), pos.getZ() + dz);

                boolean hereWater = level.getFluidState(cursor).is(FluidTags.WATER);
                boolean belowWater = level.getFluidState(cursor.below()).is(FluidTags.WATER);
                boolean hereSolid = !level.getBlockState(cursor).canBeReplaced();
                boolean belowSolidSupport = PlantSupportRules.isValidGroundSupport(level.getBlockState(cursor.below()));

                if ((hereWater && belowSolidSupport) || (belowWater && hereSolid)) {
                    return true;
                }
            }
        }

        return false;
    }

    public static boolean isWithinOriginChunk(BlockPos origin, int x, int z) {
        return x >= minChunkX(origin)
                && x <= maxChunkX(origin)
                && z >= minChunkZ(origin)
                && z <= maxChunkZ(origin);
    }

    public static boolean isWithinOriginChunk(BlockPos origin, BlockPos pos) {
        return isWithinOriginChunk(origin, pos.getX(), pos.getZ());
    }

    public static int clampXToOriginChunk(BlockPos origin, int x) {
        return Math.max(minChunkX(origin), Math.min(maxChunkX(origin), x));
    }

    public static int clampZToOriginChunk(BlockPos origin, int z) {
        return Math.max(minChunkZ(origin), Math.min(maxChunkZ(origin), z));
    }

    public static int getGroundPlacementY(LevelAccessor level, int x, int z) {
        return level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
    }

    private static int minChunkX(BlockPos origin) {
        return (origin.getX() >> 4) << 4;
    }

    private static int maxChunkX(BlockPos origin) {
        return minChunkX(origin) + 15;
    }

    private static int minChunkZ(BlockPos origin) {
        return (origin.getZ() >> 4) << 4;
    }

    private static int maxChunkZ(BlockPos origin) {
        return minChunkZ(origin) + 15;
    }

    private static String getBlockId(BlockState state) {
        return net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(state.getBlock()).toString();
    }
}
