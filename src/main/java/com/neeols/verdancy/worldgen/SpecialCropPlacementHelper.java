package com.neeols.verdancy.worldgen;

import com.neeols.verdancy.crop.CropRegistry;
import com.neeols.verdancy.crop.RegisteredSpecialCrop;
import com.neeols.verdancy.crop.SpecialCropDefinition;
import com.neeols.verdancy.crop.VerdancyGourdCropBlock;
import com.neeols.verdancy.crop.VerdancySurfaceCropBlock;
import com.neeols.verdancy.debug.VerdancyDiagnosticReason;
import com.neeols.verdancy.debug.VerdancyDiagnosticStage;
import com.neeols.verdancy.debug.VerdancyDiagnostics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;

public final class SpecialCropPlacementHelper {
    private SpecialCropPlacementHelper() {}

    public static int tryPlaceSurfaceCropPatch(LevelAccessor level, BlockPos origin, net.minecraft.util.RandomSource random, SpecialCropDefinition chosen, boolean doPlace, boolean force) {
        RegisteredSpecialCrop registered = CropRegistry.get(chosen.id());
        if (registered == null) {
            VerdancyDiagnostics.fail(chosen.id(), "surface", VerdancyDiagnosticStage.ROUTING, VerdancyDiagnosticReason.UNKNOWN_FAILURE, origin, "Surface crop is not registered.");
            return 0;
        }
        Block cropBlock = registered.block().get();
        if (!(cropBlock instanceof VerdancySurfaceCropBlock surfaceBlock)) {
            VerdancyDiagnostics.fail(chosen.id(), "surface", VerdancyDiagnosticStage.ROUTING, VerdancyDiagnosticReason.UNKNOWN_FAILURE, origin, "Registered block is not a surface crop block.");
            return 0;
        }

        int radius = Math.min(8, Math.max(2, chosen.worldgen().clusterRadius()));
        int searchAttempts = Math.min(96, Math.max(24, chosen.worldgen().density() * 6));
        List<String> attachments = chosen.worldgen().attachmentBlocks().isEmpty() ? chosen.allowedSurfaceBlocks() : chosen.worldgen().attachmentBlocks();
        int placed = 0;

        for (int attempt = 0; attempt < searchAttempts; attempt++) {
            int x = PlantWorldgenSupport.clampXToOriginChunk(origin, origin.getX() + random.nextInt(radius * 2 + 1) - radius);
            int z = PlantWorldgenSupport.clampZToOriginChunk(origin, origin.getZ() + random.nextInt(radius * 2 + 1) - radius);
            int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);

            for (int dy = -4; dy <= 6; dy++) {
                BlockPos supportPos = new BlockPos(x, surfaceY + dy, z);
                BlockState supportState = level.getBlockState(supportPos);

                if (!attachments.isEmpty() && !SpecialCropWorldgenSupport.isAllowedSupport(supportState, attachments)) {
                    continue;
                }
                if (attachments.isEmpty()) {
                    boolean hasAnyHorizontalFace = false;
                    for (Direction outward : Direction.Plane.HORIZONTAL) {
                        if (supportState.isFaceSturdy(level, supportPos, outward)) {
                            hasAnyHorizontalFace = true;
                            break;
                        }
                    }
                    if (!hasAnyHorizontalFace) {
                        continue;
                    }
                }

                Direction[] directions = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
                for (int dirIndex = 0; dirIndex < directions.length; dirIndex++) {
                    int swap = random.nextInt(directions.length);
                    Direction tmp = directions[dirIndex];
                    directions[dirIndex] = directions[swap];
                    directions[swap] = tmp;
                }

                for (Direction outward : directions) {
                    BlockPos placePos = supportPos.relative(outward);
                    if (!level.getBlockState(placePos).canBeReplaced()) {
                        continue;
                    }
                    if (!level.getFluidState(placePos).isEmpty()) {
                        continue;
                    }
                    if (chosen.worldgen().requireSkyAccess() && !level.canSeeSky(placePos)) {
                        continue;
                    }

                    BlockState placeState = surfaceBlock.defaultBlockState().setValue(VerdancySurfaceCropBlock.FACING, outward.getOpposite());
                    if (!force && !placeState.canSurvive(level, placePos)) {
                        continue;
                    }

                    VerdancyDiagnostics.candidate(chosen.id(), "surface", placePos, "Found attachable surface face.");
                    if (doPlace) {
                        level.setBlock(placePos, placeState, 2);
                    }
                    VerdancyDiagnostics.success(chosen.id(), "surface", placePos, "Placed surface crop.");
                    placed++;
                    if (placed >= Math.max(1, chosen.worldgen().density())) {
                        return placed;
                    }
                    break;
                }
            }
        }

        if (placed == 0) {
            VerdancyDiagnostics.fail(chosen.id(), "surface", VerdancyDiagnosticStage.ATTACHMENT, VerdancyDiagnosticReason.NO_ATTACHABLE_FACE_FOUND, origin, "No valid surface attachment was found.");
        }
        return placed;
    }

    public static int tryPlaceGourdCropPatch(LevelAccessor level, BlockPos origin, net.minecraft.util.RandomSource random, SpecialCropDefinition chosen, boolean doPlace, boolean force) {
        RegisteredSpecialCrop registered = CropRegistry.get(chosen.id());
        if (registered == null) {
            VerdancyDiagnostics.fail(chosen.id(), "gourd", VerdancyDiagnosticStage.ROUTING, VerdancyDiagnosticReason.UNKNOWN_FAILURE, origin, "Gourd crop is not registered.");
            return 0;
        }
        Block stemBlock = registered.block().get();
        if (!(stemBlock instanceof VerdancyGourdCropBlock stemCrop)) {
            VerdancyDiagnostics.fail(chosen.id(), "gourd", VerdancyDiagnosticStage.ROUTING, VerdancyDiagnosticReason.UNKNOWN_FAILURE, origin, "Registered block is not a gourd stem.");
            return 0;
        }

        Block fruitBlock = resolveFruitBlock(chosen);
        if (fruitBlock == null) {
            VerdancyDiagnostics.fail(chosen.id(), "gourd", VerdancyDiagnosticStage.ROUTING, VerdancyDiagnosticReason.UNKNOWN_FAILURE, origin, "Fruit block could not be resolved.");
            return 0;
        }

        int radius = Math.min(6, Math.max(2, chosen.worldgen().clusterRadius()));
        int attempts = Math.min(48, Math.max(12, chosen.worldgen().density() * 4));
        int placed = 0;

        for (int i = 0; i < attempts; i++) {
            int x = PlantWorldgenSupport.clampXToOriginChunk(origin, origin.getX() + random.nextInt(radius * 2 + 1) - radius);
            int z = PlantWorldgenSupport.clampZToOriginChunk(origin, origin.getZ() + random.nextInt(radius * 2 + 1) - radius);
            int startY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z);
            BlockPos stemPos = findGourdStemPlacement(level, new BlockPos(x, startY, z), chosen);
            if (stemPos == null) {
                continue;
            }

            Direction[] directions = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
            for (int dirIndex = 0; dirIndex < directions.length; dirIndex++) {
                int swap = random.nextInt(directions.length);
                Direction tmp = directions[dirIndex];
                directions[dirIndex] = directions[swap];
                directions[swap] = tmp;
            }

            for (Direction direction : directions) {
                BlockPos fruitPos = stemPos.relative(direction);
                if (!level.getBlockState(fruitPos).canBeReplaced()) {
                    if (level.getBlockState(fruitPos).is(fruitBlock)) {
                        VerdancyDiagnostics.fail(chosen.id(), "gourd", VerdancyDiagnosticStage.ATTACHMENT, VerdancyDiagnosticReason.GOURD_ADJACENT_FRUIT_CONFLICT, fruitPos, "Adjacent fruit already exists; new stem will not adopt it.");
                    }
                    continue;
                }
                if (!level.getFluidState(fruitPos).isEmpty()) {
                    continue;
                }
                if (!level.getBlockState(fruitPos.below()).isFaceSturdy(level, fruitPos.below(), Direction.UP)) {
                    continue;
                }

                BlockState fruitState = fruitBlock.defaultBlockState();
                if (!force && !fruitState.canSurvive(level, fruitPos)
                        && !level.getBlockState(fruitPos.below()).isFaceSturdy(level, fruitPos.below(), Direction.UP)) {
                    continue;
                }

                BlockState stemState = stemCrop.defaultBlockState()
                        .setValue(VerdancyGourdCropBlock.AGE, stemCrop.getMaxAge())
                        .setValue(VerdancyGourdCropBlock.FACING, direction)
                        .setValue(VerdancyGourdCropBlock.HAS_FRUIT, true);
                if (!force && !stemState.canSurvive(level, stemPos)) {
                    continue;
                }

                VerdancyDiagnostics.candidate(chosen.id(), "gourd", stemPos, "Found independent stem + fruit position.");
                if (doPlace) {
                    level.setBlock(stemPos, stemState, 2);
                    level.setBlock(fruitPos, fruitState, 2);
                }
                VerdancyDiagnostics.success(chosen.id(), "gourd", stemPos, "Placed gourd stem with owned fruit.");
                placed++;
                break;
            }
        }

        if (placed == 0) {
            VerdancyDiagnostics.fail(chosen.id(), "gourd", VerdancyDiagnosticStage.ATTACHMENT, VerdancyDiagnosticReason.NO_VALID_FRUIT_DIRECTION, origin, "No independent gourd fruit direction was available.");
        }
        return placed;
    }

    private static BlockPos findGourdStemPlacement(LevelAccessor level, BlockPos origin, SpecialCropDefinition chosen) {
        int x = origin.getX();
        int z = origin.getZ();
        int topY = Math.min(chosen.worldgen().maxY(), level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z));
        int bottomY = Math.max(chosen.worldgen().minY(), level.getMinBuildHeight() + 1);

        for (int y = topY; y >= bottomY; y--) {
            BlockPos stemPos = new BlockPos(x, y, z);
            BlockPos ground = stemPos.below();
            if (!level.getBlockState(stemPos).canBeReplaced()) {
                continue;
            }
            if (!level.getFluidState(stemPos).isEmpty() || !level.getFluidState(ground).isEmpty()) {
                continue;
            }
            if (!SpecialCropWorldgenSupport.isAllowedSupport(level.getBlockState(ground), chosen.allowedGroundBlocks())) {
                continue;
            }
            if (chosen.worldgen().requireSkyAccess() && !level.canSeeSky(stemPos)) {
                continue;
            }
            if (chosen.worldgen().requireWaterAdjacent() && !SpecialCropWorldgenSupport.hasWaterAdjacent(level, stemPos)) {
                continue;
            }
            return stemPos;
        }

        return null;
    }

    private static Block resolveFruitBlock(SpecialCropDefinition definition) {
        if (!definition.growth().hasFruitBlock()) {
            return null;
        }
        ResourceLocation fruitId = ResourceLocation.tryParse(definition.growth().fruitBlockId());
        if (fruitId == null) {
            return null;
        }
        Block fruitBlock = ForgeRegistries.BLOCKS.getValue(fruitId);
        if (fruitBlock == null || fruitBlock == Blocks.AIR) {
            return null;
        }
        return fruitBlock;
    }
}
