package com.neeols.verdancy.worldgen;

import com.neeols.verdancy.debug.VerdancyDiagnosticReason;
import com.neeols.verdancy.debug.VerdancyDiagnosticStage;
import com.neeols.verdancy.debug.VerdancyDiagnostics;
import com.neeols.verdancy.plant.PlantDefinition;
import com.neeols.verdancy.plant.VerdancyBushCropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

public final class PlantPatchPlacer {

    private static final int MAX_WORLDGEN_PATCH_SIZE = 6;
    private static final int MAX_WORLDGEN_RADIUS = 4;

    private PlantPatchPlacer() {}

    public static int tryPlacePatch(LevelAccessor level, BlockPos origin, net.minecraft.util.RandomSource random, PlantDefinition definition) {
        var worldgen = definition.worldgen();
        int patchSize = Math.min(worldgen.patchSize(), MAX_WORLDGEN_PATCH_SIZE);
        int radius = Math.min(worldgen.clusterRadius(), MAX_WORLDGEN_RADIUS);

        int placed = 0;
        for (int i = 0; i < patchSize; i++) {
            int dx = random.nextInt(radius * 2 + 1) - radius;
            int dz = random.nextInt(radius * 2 + 1) - radius;
            int targetX = PlantWorldgenSupport.clampXToOriginChunk(origin, origin.getX() + dx);
            int targetZ = PlantWorldgenSupport.clampZToOriginChunk(origin, origin.getZ() + dz);
            BlockPos target = new BlockPos(targetX, origin.getY(), targetZ);
            if (tryPlaceSingle(level, target, definition, random, true, false)) {
                placed++;
            }
        }
        return placed;
    }

    public static boolean debugEvaluate(LevelAccessor level, BlockPos origin, PlantDefinition definition, net.minecraft.util.RandomSource random, boolean place, boolean force) {
        return tryPlaceSingle(level, origin, definition, random, place, force);
    }

    private static boolean tryPlaceSingle(LevelAccessor level, BlockPos pos, PlantDefinition definition, net.minecraft.util.RandomSource random, boolean doPlace, boolean force) {
        String family = definition.type().name().toLowerCase();
        VerdancyDiagnostics.note(definition.id(), family, VerdancyDiagnosticStage.DISCOVERY, VerdancyDiagnosticReason.CONSIDERED, pos, "Entered plant placement probe.");
        return switch (definition.type()) {
            case CROP -> placeCrop(level, pos, definition, doPlace, force);
            case GROUND -> placeGround(level, pos, definition, doPlace, force);
            case BUSH_CROP -> placeBushCrop(level, pos, definition, random, doPlace, force);
            case FLOATING_CROP -> placeFloatingCrop(level, pos, definition, doPlace, force);
            case SUBMERGED_CROP -> placeSubmergedCrop(level, pos, definition, doPlace, force);
            case TALL -> placeTall(level, pos, definition, doPlace, force);
            case FLOATING -> placeFloating(level, pos, definition, doPlace, force);
            case SUBMERGED -> placeSubmerged(level, pos, definition, doPlace, force);
            case EMERGENT -> placeEmergent(level, pos, definition, doPlace, force);
        };
    }

    private static boolean placeCrop(LevelAccessor level, BlockPos pos, PlantDefinition definition, boolean doPlace, boolean force) {
        Block block = PlantLookup.getCropBlock(definition.id());
        if (block == null) {
            VerdancyDiagnostics.fail(definition.id(), "crop", VerdancyDiagnosticStage.ROUTING, VerdancyDiagnosticReason.UNKNOWN_FAILURE, pos, "No crop block registered.");
            return false;
        }
        GroundPlacement found = findCropPlacement(level, pos, definition);
        if (found == null) {
            if (!force) {
                return false;
            }
            BlockPos forcedPlace = new BlockPos(pos.getX(), PlantWorldgenSupport.getGroundPlacementY(level, pos.getX(), pos.getZ()), pos.getZ());
            found = new GroundPlacement(forcedPlace, forcedPlace.below(), false);
        }

        BlockState state = block.defaultBlockState();
        if (found.tillSupport() && doPlace) {
            level.setBlock(found.supportPos(), net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState(), 2);
        }
        if (!force && !state.canSurvive(level, found.placePos())) {
            VerdancyDiagnostics.fail(definition.id(), "crop", VerdancyDiagnosticStage.SURVIVAL, VerdancyDiagnosticReason.CAN_SURVIVE_FAILED, found.placePos(), "Crop blockstate failed canSurvive.");
            return false;
        }
        if (doPlace) {
            level.setBlock(found.placePos(), state, 2);
        }
        VerdancyDiagnostics.success(definition.id(), "crop", found.placePos(), found.tillSupport() ? "Placed after tilling support." : "Placed crop.");
        return true;
    }

    private static boolean placeGround(LevelAccessor level, BlockPos pos, PlantDefinition definition, boolean doPlace, boolean force) {
        Block block = PlantLookup.getGroundBlock(definition.id());
        if (block == null) {
            VerdancyDiagnostics.fail(definition.id(), "ground", VerdancyDiagnosticStage.ROUTING, VerdancyDiagnosticReason.UNKNOWN_FAILURE, pos, "No ground block registered.");
            return false;
        }
        BlockPos found = findGroundPlacement(level, pos, definition);
        if (found == null) {
            if (!force) {
                return false;
            }
            found = new BlockPos(pos.getX(), PlantWorldgenSupport.getGroundPlacementY(level, pos.getX(), pos.getZ()), pos.getZ());
        }
        BlockState state = block.defaultBlockState();
        if (!force && !state.canSurvive(level, found)) {
            VerdancyDiagnostics.fail(definition.id(), "ground", VerdancyDiagnosticStage.SURVIVAL, VerdancyDiagnosticReason.CAN_SURVIVE_FAILED, found, "Ground plant blockstate failed canSurvive.");
            return false;
        }
        if (doPlace) {
            level.setBlock(found, state, 2);
        }
        VerdancyDiagnostics.success(definition.id(), "ground", found, "Placed ground plant.");
        return true;
    }

    private static boolean placeBushCrop(LevelAccessor level, BlockPos pos, PlantDefinition definition, net.minecraft.util.RandomSource random, boolean doPlace, boolean force) {
        Block block = PlantLookup.getBushCropBlock(definition.id());
        if (block == null) {
            VerdancyDiagnostics.fail(definition.id(), "bush", VerdancyDiagnosticStage.ROUTING, VerdancyDiagnosticReason.UNKNOWN_FAILURE, pos, "No bush block registered.");
            return false;
        }
        BlockPos found = findGroundPlacement(level, pos, definition);
        if (found == null) {
            if (!force) {
                return false;
            }
            found = new BlockPos(pos.getX(), PlantWorldgenSupport.getGroundPlacementY(level, pos.getX(), pos.getZ()), pos.getZ());
        }
        BlockState state = block.defaultBlockState();
        if (state.hasProperty(VerdancyBushCropBlock.AGE)) {
            state = state.setValue(VerdancyBushCropBlock.AGE, random.nextInt(3));
        }
        if (!force && !state.canSurvive(level, found)) {
            VerdancyDiagnostics.fail(definition.id(), "bush", VerdancyDiagnosticStage.SURVIVAL, VerdancyDiagnosticReason.CAN_SURVIVE_FAILED, found, "Bush blockstate failed canSurvive.");
            return false;
        }
        if (doPlace) {
            level.setBlock(found, state, 2);
        }
        VerdancyDiagnostics.success(definition.id(), "bush", found, "Placed bush crop.");
        return true;
    }

    private static boolean placeTall(LevelAccessor level, BlockPos pos, PlantDefinition definition, boolean doPlace, boolean force) {
        Block block = PlantLookup.getTallBlock(definition.id());
        if (block == null) {
            VerdancyDiagnostics.fail(definition.id(), "tall", VerdancyDiagnosticStage.ROUTING, VerdancyDiagnosticReason.UNKNOWN_FAILURE, pos, "No tall block registered.");
            return false;
        }
        BlockPos found = findGroundPlacement(level, pos, definition);
        if (found == null) {
            if (!force) {
                return false;
            }
            found = new BlockPos(pos.getX(), PlantWorldgenSupport.getGroundPlacementY(level, pos.getX(), pos.getZ()), pos.getZ());
        }
        if (!force && (!level.getBlockState(found.above()).canBeReplaced() || !level.getFluidState(found).isEmpty() || !level.getFluidState(found.above()).isEmpty())) {
            VerdancyDiagnostics.fail(definition.id(), "tall", VerdancyDiagnosticStage.REPLACEABILITY, VerdancyDiagnosticReason.NO_VALID_VERTICAL_CLEARANCE, found, "Tall plant upper half lacks clearance.");
            return false;
        }
        BlockState state = block.defaultBlockState();
        if (!force && !state.canSurvive(level, found)) {
            VerdancyDiagnostics.fail(definition.id(), "tall", VerdancyDiagnosticStage.SURVIVAL, VerdancyDiagnosticReason.CAN_SURVIVE_FAILED, found, "Tall plant failed canSurvive.");
            return false;
        }
        if (doPlace) {
            if (block instanceof DoublePlantBlock) {
                DoublePlantBlock.placeAt(level, state, found, 2);
            } else {
                level.setBlock(found, state, 2);
            }
        }
        VerdancyDiagnostics.success(definition.id(), "tall", found, "Placed tall plant.");
        return true;
    }

    private static boolean placeFloating(LevelAccessor level, BlockPos pos, PlantDefinition definition, boolean doPlace, boolean force) {
        Block block = PlantLookup.getFloatingBlock(definition.id());
        if (block == null) {
            VerdancyDiagnostics.fail(definition.id(), "floating", VerdancyDiagnosticStage.ROUTING, VerdancyDiagnosticReason.UNKNOWN_FAILURE, pos, "No floating block registered.");
            return false;
        }
        BlockPos found = findWaterSurfacePlacement(level, pos, definition);
        if (found == null) {
            if (!force) {
                return false;
            }
            return false;
        }
        BlockState state = block.defaultBlockState();
        if (!force && !state.canSurvive(level, found)) {
            VerdancyDiagnostics.fail(definition.id(), "floating", VerdancyDiagnosticStage.SURVIVAL, VerdancyDiagnosticReason.CAN_SURVIVE_FAILED, found, "Floating plant failed canSurvive.");
            return false;
        }
        if (doPlace) {
            level.setBlock(found, state, 2);
        }
        VerdancyDiagnostics.success(definition.id(), "floating", found, "Placed floating plant.");
        return true;
    }

    private static boolean placeFloatingCrop(LevelAccessor level, BlockPos pos, PlantDefinition definition, boolean doPlace, boolean force) {
        Block block = PlantLookup.getFloatingCropBlock(definition.id());
        if (block == null) {
            VerdancyDiagnostics.fail(definition.id(), "floating_crop", VerdancyDiagnosticStage.ROUTING, VerdancyDiagnosticReason.UNKNOWN_FAILURE, pos, "No floating crop block registered.");
            return false;
        }
        BlockPos found = findWaterSurfacePlacement(level, pos, definition);
        if (found == null) {
            if (!force) {
                return false;
            }
            return false;
        }
        BlockState state = block.defaultBlockState();
        if (!force && !state.canSurvive(level, found)) {
            VerdancyDiagnostics.fail(definition.id(), "floating_crop", VerdancyDiagnosticStage.SURVIVAL, VerdancyDiagnosticReason.CAN_SURVIVE_FAILED, found, "Floating crop failed canSurvive.");
            return false;
        }
        if (doPlace) {
            level.setBlock(found, state, 2);
        }
        VerdancyDiagnostics.success(definition.id(), "floating_crop", found, "Placed floating crop.");
        return true;
    }

    private static boolean placeSubmerged(LevelAccessor level, BlockPos pos, PlantDefinition definition, boolean doPlace, boolean force) {
        Block block = PlantLookup.getSubmergedBlock(definition.id());
        if (block == null) {
            VerdancyDiagnostics.fail(definition.id(), "submerged", VerdancyDiagnosticStage.ROUTING, VerdancyDiagnosticReason.UNKNOWN_FAILURE, pos, "No submerged block registered.");
            return false;
        }
        BlockPos found = findUnderwaterPlacement(level, pos, definition);
        if (found == null) {
            return false;
        }
        BlockState state = block.defaultBlockState();
        if (!force && !state.canSurvive(level, found)) {
            VerdancyDiagnostics.fail(definition.id(), "submerged", VerdancyDiagnosticStage.SURVIVAL, VerdancyDiagnosticReason.CAN_SURVIVE_FAILED, found, "Submerged plant failed canSurvive.");
            return false;
        }
        if (doPlace) {
            level.setBlock(found, state, 2);
        }
        VerdancyDiagnostics.success(definition.id(), "submerged", found, "Placed submerged plant.");
        return true;
    }

    private static boolean placeSubmergedCrop(LevelAccessor level, BlockPos pos, PlantDefinition definition, boolean doPlace, boolean force) {
        Block block = PlantLookup.getSubmergedCropBlock(definition.id());
        if (block == null) {
            VerdancyDiagnostics.fail(definition.id(), "submerged_crop", VerdancyDiagnosticStage.ROUTING, VerdancyDiagnosticReason.UNKNOWN_FAILURE, pos, "No submerged crop block registered.");
            return false;
        }
        BlockPos found = findUnderwaterPlacement(level, pos, definition);
        if (found == null) {
            return false;
        }
        BlockState state = block.defaultBlockState();
        if (!force && !state.canSurvive(level, found)) {
            VerdancyDiagnostics.fail(definition.id(), "submerged_crop", VerdancyDiagnosticStage.SURVIVAL, VerdancyDiagnosticReason.CAN_SURVIVE_FAILED, found, "Submerged crop failed canSurvive.");
            return false;
        }
        if (doPlace) {
            level.setBlock(found, state, 2);
        }
        VerdancyDiagnostics.success(definition.id(), "submerged_crop", found, "Placed submerged crop.");
        return true;
    }

    private static boolean placeEmergent(LevelAccessor level, BlockPos pos, PlantDefinition definition, boolean doPlace, boolean force) {
        Block block = PlantLookup.getEmergentBlock(definition.id());
        if (block == null) {
            VerdancyDiagnostics.fail(definition.id(), "emergent", VerdancyDiagnosticStage.ROUTING, VerdancyDiagnosticReason.UNKNOWN_FAILURE, pos, "No emergent block registered.");
            return false;
        }
        BlockPos found = findEmergentPlacement(level, pos, definition);
        if (found == null) {
            return false;
        }
        BlockState state = block.defaultBlockState();
        if (!force && !state.canSurvive(level, found)) {
            VerdancyDiagnostics.fail(definition.id(), "emergent", VerdancyDiagnosticStage.SURVIVAL, VerdancyDiagnosticReason.CAN_SURVIVE_FAILED, found, "Emergent plant failed canSurvive.");
            return false;
        }
        if (doPlace) {
            level.setBlock(found, state, 2);
        }
        VerdancyDiagnostics.success(definition.id(), "emergent", found, "Placed emergent plant.");
        return true;
    }

    private static BlockPos findGroundPlacement(LevelAccessor level, BlockPos origin, PlantDefinition definition) {
        int x = origin.getX();
        int z = origin.getZ();
        int topY = Math.min(definition.worldgen().maxY(), level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z));
        int bottomY = Math.max(definition.worldgen().minY(), level.getMinBuildHeight() + 1);

        for (int y = topY; y >= bottomY; y--) {
            BlockPos place = new BlockPos(x, y, z);
            BlockPos support = place.below();
            BlockState placeState = level.getBlockState(place);
            if (!placeState.canBeReplaced()) {
                continue;
            }
            if (!level.getFluidState(place).isEmpty() || !level.getFluidState(support).isEmpty()) {
                continue;
            }
            if (definition.worldgen().requireSkyAccess() && !level.canSeeSky(place)) {
                continue;
            }
            if (!PlantWorldgenSupport.isValidConfiguredSupport(level, support, definition.worldgen().allowedSupportBlocks(), definition.worldgen().forbiddenSupportBlocks())) {
                continue;
            }
            VerdancyDiagnostics.candidate(definition.id(), definition.type().name().toLowerCase(), place, "Found valid ground placement.");
            return place;
        }

        VerdancyDiagnostics.fail(definition.id(), definition.type().name().toLowerCase(), VerdancyDiagnosticStage.TERRAIN_SEARCH, VerdancyDiagnosticReason.NO_NEARBY_CANDIDATE_POSITIONS, origin, "No exposed ground placement found.");
        return null;
    }

    private static GroundPlacement findCropPlacement(LevelAccessor level, BlockPos origin, PlantDefinition definition) {
        int x = origin.getX();
        int z = origin.getZ();
        int topY = Math.min(definition.worldgen().maxY(), level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z));
        int bottomY = Math.max(definition.worldgen().minY(), level.getMinBuildHeight() + 1);

        for (int y = topY; y >= bottomY; y--) {
            BlockPos place = new BlockPos(x, y, z);
            BlockPos support = place.below();
            BlockState supportState = level.getBlockState(support);
            if (!level.getBlockState(place).canBeReplaced()) {
                continue;
            }
            if (!level.getFluidState(place).isEmpty() || !level.getFluidState(support).isEmpty()) {
                continue;
            }
            if (definition.worldgen().requireSkyAccess() && !level.canSeeSky(place)) {
                continue;
            }
            if (PlantWorldgenSupport.isValidConfiguredSupport(level, support, definition.worldgen().allowedSupportBlocks(), definition.worldgen().forbiddenSupportBlocks())) {
                VerdancyDiagnostics.candidate(definition.id(), "crop", place, "Found direct crop support.");
                return new GroundPlacement(place, support, false);
            }
            if (canTillSupportForWildCrop(supportState, definition)) {
                VerdancyDiagnostics.candidate(definition.id(), "crop", place, "Found tillable wild crop support.");
                return new GroundPlacement(place, support, true);
            }
        }

        VerdancyDiagnostics.fail(definition.id(), "crop", VerdancyDiagnosticStage.TERRAIN_SEARCH, VerdancyDiagnosticReason.NO_NEARBY_CANDIDATE_POSITIONS, origin, "No valid crop placement found.");
        return null;
    }

    private static boolean canTillSupportForWildCrop(BlockState supportState, PlantDefinition definition) {
        if (!definition.worldgen().forbiddenSupportBlocks().isEmpty()) {
            String supportId = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(supportState.getBlock()).toString();
            if (definition.worldgen().forbiddenSupportBlocks().contains(supportId)) {
                return false;
            }
        }
        return supportState.is(net.minecraft.tags.BlockTags.DIRT);
    }

    private static BlockPos findWaterSurfacePlacement(LevelAccessor level, BlockPos origin, PlantDefinition definition) {
        int minY = Math.max(definition.worldgen().minY(), level.getMinBuildHeight());
        int maxY = Math.min(definition.worldgen().maxY(), level.getMaxBuildHeight() - 2);
        BlockPos topWater = PlantWorldgenSupport.findTopWater(origin, level, minY, maxY);
        if (topWater == null) {
            VerdancyDiagnostics.fail(definition.id(), definition.type().name().toLowerCase(), VerdancyDiagnosticStage.TERRAIN_SEARCH, VerdancyDiagnosticReason.WATER_COLUMN_SEARCH_FAILED, origin, "No top water cell found.");
            return null;
        }
        BlockPos placePos = topWater.above();
        if (!level.getBlockState(placePos).canBeReplaced()) {
            VerdancyDiagnostics.fail(definition.id(), definition.type().name().toLowerCase(), VerdancyDiagnosticStage.REPLACEABILITY, VerdancyDiagnosticReason.TARGET_BLOCK_NOT_REPLACEABLE, placePos, "Surface placement space is occupied.");
            return null;
        }
        int depth = PlantWorldgenSupport.getWaterDepth(level, topWater);
        if (depth < definition.worldgen().minWaterDepth() || depth > definition.worldgen().maxWaterDepth()) {
            VerdancyDiagnostics.fail(definition.id(), definition.type().name().toLowerCase(), VerdancyDiagnosticStage.FLUID_VALIDATION, VerdancyDiagnosticReason.WATER_DEPTH_INVALID, topWater, "Water depth outside allowed range.");
            return null;
        }
        if (definition.worldgen().requireSkyAccess() && !level.canSeeSky(placePos)) {
            VerdancyDiagnostics.fail(definition.id(), definition.type().name().toLowerCase(), VerdancyDiagnosticStage.BIOME_FILTER, VerdancyDiagnosticReason.FILTERED_OUT_BEFORE_ATTEMPT, placePos, "Sky access missing at water surface placement.");
            return null;
        }
        VerdancyDiagnostics.candidate(definition.id(), definition.type().name().toLowerCase(), placePos, "Found water-surface placement.");
        return placePos;
    }

    private static BlockPos findUnderwaterPlacement(LevelAccessor level, BlockPos origin, PlantDefinition definition) {
        int minY = Math.max(definition.worldgen().minY(), level.getMinBuildHeight() + 1);
        int maxY = Math.min(definition.worldgen().maxY(), level.getMaxBuildHeight() - 1);
        BlockPos topWater = PlantWorldgenSupport.findTopWater(origin, level, minY, maxY);
        if (topWater == null) {
            VerdancyDiagnostics.fail(definition.id(), definition.type().name().toLowerCase(), VerdancyDiagnosticStage.TERRAIN_SEARCH, VerdancyDiagnosticReason.WATER_COLUMN_SEARCH_FAILED, origin, "No underwater column found.");
            return null;
        }

        BlockPos.MutableBlockPos cursor = topWater.mutable();
        int depth = 0;
        while (cursor.getY() >= minY && level.getFluidState(cursor).is(FluidTags.WATER)) {
            if (!level.getFluidState(cursor).isSource()) {
                VerdancyDiagnostics.fail(definition.id(), definition.type().name().toLowerCase(), VerdancyDiagnosticStage.FLUID_VALIDATION, VerdancyDiagnosticReason.SOURCE_WATER_REQUIRED, cursor.immutable(), "Encountered non-source water in submerged column.");
                return null;
            }
            depth++;
            cursor.move(net.minecraft.core.Direction.DOWN);
        }

        BlockPos support = cursor.immutable();
        BlockPos place = support.above();
        if (depth < definition.worldgen().minWaterDepth() || depth > definition.worldgen().maxWaterDepth()) {
            VerdancyDiagnostics.fail(definition.id(), definition.type().name().toLowerCase(), VerdancyDiagnosticStage.FLUID_VALIDATION, VerdancyDiagnosticReason.WATER_DEPTH_INVALID, place, "Underwater depth outside allowed range.");
            return null;
        }
        if (!level.getFluidState(place).is(FluidTags.WATER)) {
            VerdancyDiagnostics.fail(definition.id(), definition.type().name().toLowerCase(), VerdancyDiagnosticStage.FLUID_VALIDATION, VerdancyDiagnosticReason.FLUID_REQUIRED_BUT_MISSING, place, "Placement cell is not water.");
            return null;
        }
        if (!level.getFluidState(place).isSource()) {
            VerdancyDiagnostics.fail(definition.id(), definition.type().name().toLowerCase(), VerdancyDiagnosticStage.FLUID_VALIDATION, VerdancyDiagnosticReason.SOURCE_WATER_REQUIRED, place, "Placement cell is not source water.");
            return null;
        }
        BlockState placeState = level.getBlockState(place);
        if (!placeState.canBeReplaced() && !placeState.getFluidState().is(FluidTags.WATER)) {
            VerdancyDiagnostics.fail(definition.id(), definition.type().name().toLowerCase(), VerdancyDiagnosticStage.REPLACEABILITY, VerdancyDiagnosticReason.TARGET_BLOCK_NOT_REPLACEABLE, place, "Underwater target block is occupied.");
            return null;
        }
        if (!PlantWorldgenSupport.isValidConfiguredSupport(level, support, definition.worldgen().allowedSupportBlocks(), definition.worldgen().forbiddenSupportBlocks())) {
            VerdancyDiagnostics.fail(definition.id(), definition.type().name().toLowerCase(), VerdancyDiagnosticStage.SUPPORT_VALIDATION, VerdancyDiagnosticReason.SUPPORT_BLOCK_INVALID, support, "Underwater support block is not allowed.");
            return null;
        }
        VerdancyDiagnostics.candidate(definition.id(), definition.type().name().toLowerCase(), place, "Found underwater placement.");
        return place;
    }

    private static BlockPos findEmergentPlacement(LevelAccessor level, BlockPos origin, PlantDefinition definition) {
        int minY = Math.max(definition.worldgen().minY(), level.getMinBuildHeight());
        int maxY = Math.min(definition.worldgen().maxY(), level.getMaxBuildHeight() - 2);
        BlockPos topWater = PlantWorldgenSupport.findTopWater(origin, level, minY, maxY);
        if (topWater == null) {
            VerdancyDiagnostics.fail(definition.id(), "emergent", VerdancyDiagnosticStage.TERRAIN_SEARCH, VerdancyDiagnosticReason.WATER_COLUMN_SEARCH_FAILED, origin, "No emergent water column found.");
            return null;
        }
        BlockPos placePos = topWater.above();
        if (!level.getBlockState(placePos).canBeReplaced()) {
            VerdancyDiagnostics.fail(definition.id(), "emergent", VerdancyDiagnosticStage.REPLACEABILITY, VerdancyDiagnosticReason.TARGET_BLOCK_NOT_REPLACEABLE, placePos, "Emergent top space is occupied.");
            return null;
        }

        BlockPos cursor = topWater.below();
        boolean validSupport = false;
        int scanned = 0;
        while (scanned < 8 && cursor.getY() >= minY - 1) {
            if (level.getFluidState(cursor).is(FluidTags.WATER)) {
                cursor = cursor.below();
                scanned++;
                continue;
            }
            validSupport = PlantWorldgenSupport.isValidConfiguredSupport(level, cursor, definition.worldgen().allowedSupportBlocks(), definition.worldgen().forbiddenSupportBlocks());
            break;
        }
        if (!validSupport) {
            VerdancyDiagnostics.fail(definition.id(), "emergent", VerdancyDiagnosticStage.SUPPORT_VALIDATION, VerdancyDiagnosticReason.EMERGENT_COLUMN_INVALID, origin, "Emergent support block not found below water column.");
            return null;
        }

        int depth = PlantWorldgenSupport.getWaterDepth(level, topWater);
        if (depth < definition.worldgen().minWaterDepth() || depth > definition.worldgen().maxWaterDepth()) {
            VerdancyDiagnostics.fail(definition.id(), "emergent", VerdancyDiagnosticStage.FLUID_VALIDATION, VerdancyDiagnosticReason.WATER_DEPTH_INVALID, topWater, "Emergent water depth outside allowed range.");
            return null;
        }
        VerdancyDiagnostics.candidate(definition.id(), "emergent", placePos, "Found emergent placement.");
        return placePos;
    }

    private record GroundPlacement(BlockPos placePos, BlockPos supportPos, boolean tillSupport) {}
}
