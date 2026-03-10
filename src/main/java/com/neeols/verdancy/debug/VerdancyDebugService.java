package com.neeols.verdancy.debug;

import com.neeols.verdancy.crop.CropKind;
import com.neeols.verdancy.crop.CropRegistry;
import com.neeols.verdancy.crop.RegisteredSpecialCrop;
import com.neeols.verdancy.crop.SpecialCropDefinition;
import com.neeols.verdancy.crop.VerdancyGourdCropBlock;
import com.neeols.verdancy.crop.VerdancySurfaceCropBlock;
import com.neeols.verdancy.plant.PlantDefinition;
import com.neeols.verdancy.plant.PlantRegistry;
import com.neeols.verdancy.plant.PlantType;
import com.neeols.verdancy.worldgen.PlantBiomeWorldgenCache;
import com.neeols.verdancy.worldgen.PlantPatchPlacer;
import com.neeols.verdancy.worldgen.SpecialCropBiomeCache;
import com.neeols.verdancy.worldgen.SpecialCropPlacementHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class VerdancyDebugService {
    private VerdancyDebugService() {}

    public static String dumpDefinitions() {
        StringBuilder sb = new StringBuilder("Registered Verdancy definitions:");
        for (PlantDefinition definition : allPlants()) {
            sb.append("\n- ")
                    .append(displayFamily(definition.type()))
                    .append(':')
                    .append(definition.id())
                    .append(" worldgen=")
                    .append(definition.worldgen().enabled())
                    .append(" placement=")
                    .append(definition.worldgen().placement().name().toLowerCase(Locale.ROOT));
        }
        for (SpecialCropDefinition definition : allSpecialCrops()) {
            sb.append("\n- ")
                    .append(familyOf(definition))
                    .append(':')
                    .append(definition.id())
                    .append(" worldgen=")
                    .append(definition.worldgen().enabled());
        }
        return sb.toString();
    }

    public static String biomeReport(ServerLevel level, BlockPos center) {
        String biome = level.getBiome(center).unwrapKey().map(k -> k.location().toString()).orElse("unknown");
        StringBuilder sb = new StringBuilder("Biome report @ ")
                .append(center.getX()).append(',').append(center.getY()).append(',').append(center.getZ())
                .append(" => ").append(biome);

        for (PlantDefinition definition : allPlants()) {
            boolean eligible = isBiomeEligible(level, center, definition);
            sb.append("\n- ")
                    .append(definition.id())
                    .append(" => family=")
                    .append(displayFamily(definition.type()))
                    .append(", worldgen=")
                    .append(definition.worldgen().enabled())
                    .append(", biomeEligible=")
                    .append(eligible);
        }
        for (SpecialCropDefinition definition : allSpecialCrops()) {
            boolean eligible = isBiomeEligible(level, center, definition);
            sb.append("\n- ")
                    .append(definition.id())
                    .append(" => family=")
                    .append(familyOf(definition))
                    .append(", worldgen=")
                    .append(definition.worldgen().enabled())
                    .append(", biomeEligible=")
                    .append(eligible);
        }
        return sb.toString();
    }

    public static String reportNearby(ServerLevel level, BlockPos center, int radius, boolean verbose, long seed, String familyFilter, String definitionFilter, boolean place, boolean force) {
        VerdancyDiagnosticSession session = new VerdancyDiagnosticSession(place ? (force ? "spawn_all_nearby_force" : "spawn_all_nearby") : "report_nearby", center, radius, verbose, seed);
        VerdancyDiagnostics.push(session);
        try {
            List<Entry> entries = collectEntries(familyFilter, definitionFilter);
            RandomSource random = RandomSource.create(seed);
            List<BlockPos> origins = scanOrigins(center, radius);
            for (Entry entry : entries) {
                if (!entry.worldgenEnabled()) {
                    VerdancyDiagnostics.note(entry.id(), entry.family(), VerdancyDiagnosticStage.DISCOVERY, VerdancyDiagnosticReason.FILTERED_OUT_BEFORE_ATTEMPT, center, "Definition is not worldgen-enabled.");
                    continue;
                }

                boolean anyBiomeEligible = false;
                boolean placedAny = false;
                for (BlockPos origin : origins) {
                    if (!entry.isBiomeEligible(level, origin)) {
                        VerdancyDiagnostics.note(entry.id(), entry.family(), VerdancyDiagnosticStage.BIOME_FILTER, VerdancyDiagnosticReason.BIOME_NOT_ELIGIBLE, origin, "Static biome filter rejected definition at this origin.");
                        continue;
                    }
                    anyBiomeEligible = true;
                    boolean success = evaluate(level, origin, entry, random, place, force);
                    if (success) {
                        placedAny = true;
                    }
                }

                if (!anyBiomeEligible) {
                    VerdancyDiagnostics.note(entry.id(), entry.family(), VerdancyDiagnosticStage.BIOME_FILTER, VerdancyDiagnosticReason.BIOME_NOT_ELIGIBLE, center, "Definition never passed biome filters in scanned terrain.");
                } else if (place && !placedAny) {
                    VerdancyDiagnostics.note(entry.id(), entry.family(), VerdancyDiagnosticStage.SUMMARY, VerdancyDiagnosticReason.NO_NEARBY_CANDIDATE_POSITIONS, center, "No successful nearby placement found for definition.");
                }
            }
            return session.buildSummary();
        } finally {
            VerdancyDiagnostics.clear();
        }
    }

    public static String testDefinition(ServerLevel level, BlockPos center, int radius, boolean verbose, long seed, String definitionId, boolean place, boolean force) {
        return reportNearby(level, center, radius, verbose, seed, null, definitionId, place, force);
    }

    public static String testFamily(ServerLevel level, BlockPos center, int radius, boolean verbose, long seed, String family, boolean place, boolean force) {
        return reportNearby(level, center, radius, verbose, seed, family, null, place, force);
    }

    public static String scanChunk(ServerLevel level, BlockPos center, boolean verbose, long seed) {
        BlockPos chunkCenter = new BlockPos((center.getX() >> 4 << 4) + 8, center.getY(), (center.getZ() >> 4 << 4) + 8);
        return reportNearby(level, chunkCenter, 8, verbose, seed, null, null, false, false);
    }

    public static String placementTrace(ServerLevel level, BlockPos target, boolean verbose, long seed, String definitionId) {
        VerdancyDiagnosticSession session = new VerdancyDiagnosticSession("placement_trace", target, 0, true || verbose, seed);
        VerdancyDiagnostics.push(session);
        try {
            List<Entry> entries = collectEntries(null, definitionId);
            if (entries.isEmpty()) {
                return "Unknown definition: " + definitionId;
            }
            Entry entry = entries.get(0);
            RandomSource random = RandomSource.create(seed);
            VerdancyDiagnostics.note(entry.id(), entry.family(), VerdancyDiagnosticStage.DISCOVERY, VerdancyDiagnosticReason.CONSIDERED, target, "Normal placement trace.");
            evaluate(level, target, entry, random, false, false);
            evaluate(level, target, entry, random, true, false);
            VerdancyDiagnostics.note(entry.id(), entry.family(), VerdancyDiagnosticStage.DISCOVERY, VerdancyDiagnosticReason.CONSIDERED, target, "Force placement trace.");
            evaluate(level, target, entry, random, true, true);
            return session.buildSummary();
        } finally {
            VerdancyDiagnostics.clear();
        }
    }

    public static String probePos(ServerLevel level, BlockPos target, boolean verbose, long seed) {
        return reportNearby(level, target, 0, verbose, seed, null, null, false, false);
    }

    public static String resourceProbe(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        String blockId = String.valueOf(net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(state.getBlock()));
        StringBuilder sb = new StringBuilder("Resource probe @ ")
                .append(pos.getX()).append(',').append(pos.getY()).append(',').append(pos.getZ())
                .append(" => block=").append(blockId)
                .append(" state=").append(state);

        if (state.getBlock() instanceof VerdancySurfaceCropBlock) {
            SpecialCropDefinition definition = findSpecialCropDefinition(state.getBlock());
            if (definition != null) {
                int age = state.getValue(VerdancySurfaceCropBlock.AGE);
                String facing = state.getValue(VerdancySurfaceCropBlock.FACING).getName();
                sb.append("\n- expectedVariant=age=").append(age).append(",facing=").append(facing)
                        .append("\n- expectedModel=").append("verdancy:block/").append(definition.id()).append("_stage").append(age)
                        .append("\n- generatedBlockstatePath=run/verdancy_generated/assets/verdancy/blockstates/").append(definition.id()).append(".json")
                        .append("\n- generatedModelPath=run/verdancy_generated/assets/verdancy/models/block/").append(definition.id()).append("_stage").append(age).append(".json");
            }
        } else if (state.getBlock() instanceof VerdancyGourdCropBlock gourdBlock) {
            SpecialCropDefinition definition = findSpecialCropDefinition(state.getBlock());
            if (definition != null) {
                int age = state.getValue(VerdancyGourdCropBlock.AGE);
                String facing = state.getValue(VerdancyGourdCropBlock.FACING).getName();
                boolean hasFruit = state.getValue(VerdancyGourdCropBlock.HAS_FRUIT);
                String suffix = age >= gourdBlock.getMaxAge() && hasFruit ? "_attached" : "";
                sb.append("\n- expectedVariant=age=").append(age).append(",facing=").append(facing).append(",has_fruit=").append(hasFruit)
                        .append("\n- expectedModel=").append("verdancy:block/").append(definition.id()).append("_stage").append(age).append(suffix)
                        .append("\n- generatedBlockstatePath=run/verdancy_generated/assets/verdancy/blockstates/").append(definition.id()).append(".json")
                        .append("\n- generatedModelPath=run/verdancy_generated/assets/verdancy/models/block/").append(definition.id()).append("_stage").append(age).append(suffix).append(".json");
            }
        }

        return sb.toString();
    }

    public static String startWorldgenWatch(BlockPos center, int radius, boolean verbose) {
        VerdancyDiagnostics.armWorldgenWatch(center, radius, verbose);
        return "Armed Verdancy worldgen watch @ " + center.getX() + "," + center.getY() + "," + center.getZ() + " radius=" + radius + " verbose=" + verbose;
    }

    public static String worldgenWatchReport() {
        return VerdancyDiagnostics.worldgenWatchSummary();
    }

    public static String clearWorldgenWatch() {
        VerdancyDiagnostics.clearWorldgenWatch();
        return "Cleared Verdancy worldgen watch.";
    }

    private static boolean evaluate(ServerLevel level, BlockPos origin, Entry entry, RandomSource random, boolean place, boolean force) {
        if (entry.plant != null) {
            return PlantPatchPlacer.debugEvaluate(level, origin, entry.plant, random, place, force);
        }
        if (entry.special != null) {
            return switch (entry.special.kind()) {
                case SURFACE_CROP -> SpecialCropPlacementHelper.tryPlaceSurfaceCropPatch(level, origin, random, entry.special, place, force) > 0;
                case GOURD_CROP -> SpecialCropPlacementHelper.tryPlaceGourdCropPatch(level, origin, random, entry.special, place, force) > 0;
                default -> false;
            };
        }
        return false;
    }

    private static List<Entry> collectEntries(String familyFilter, String definitionFilter) {
        String normalizedFamily = normalizeFamily(familyFilter);
        String normalizedId = definitionFilter == null ? null : definitionFilter.trim().toLowerCase(Locale.ROOT);
        List<Entry> entries = new ArrayList<>();
        for (PlantDefinition definition : allPlants()) {
            Entry entry = new Entry(definition.id(), displayFamily(definition.type()), definition.worldgen().enabled(), definition, null);
            if (matches(entry, normalizedFamily, normalizedId)) {
                entries.add(entry);
            }
        }
        for (SpecialCropDefinition definition : allSpecialCrops()) {
            Entry entry = new Entry(definition.id(), familyOf(definition), definition.worldgen().enabled(), null, definition);
            if (matches(entry, normalizedFamily, normalizedId)) {
                entries.add(entry);
            }
        }
        entries.sort((a, b) -> {
            int familyCmp = a.family.compareTo(b.family);
            return familyCmp != 0 ? familyCmp : a.id.compareToIgnoreCase(b.id);
        });
        return entries;
    }

    private static boolean matches(Entry entry, String familyFilter, String definitionFilter) {
        if (familyFilter != null && !entry.family().equals(familyFilter)) {
            return false;
        }
        return definitionFilter == null || entry.id().equalsIgnoreCase(definitionFilter);
    }

    private static boolean isBiomeEligible(ServerLevel level, BlockPos origin, PlantDefinition definition) {
        Set<PlantType> allowed = EnumSet.of(definition.type());
        return PlantBiomeWorldgenCache.getForBiomeModeAndTypes(definition.worldgen().placement(), level.dimension(), level.getBiome(origin), allowed)
                .stream()
                .anyMatch(def -> def.id().equals(definition.id()));
    }

    private static boolean isBiomeEligible(ServerLevel level, BlockPos origin, SpecialCropDefinition definition) {
        return SpecialCropBiomeCache.get(definition.kind(), level.dimension(), level.getBiome(origin))
                .stream()
                .anyMatch(def -> def.id().equals(definition.id()));
    }

    private static List<PlantDefinition> allPlants() {
        List<PlantDefinition> all = new ArrayList<>();
        for (var registered : PlantRegistry.getRegisteredCropPlants()) all.add(registered.definition());
        for (var registered : PlantRegistry.getRegisteredGroundPlants()) all.add(registered.definition());
        for (var registered : PlantRegistry.getRegisteredBushCropPlants()) all.add(registered.definition());
        for (var registered : PlantRegistry.getRegisteredTallPlants()) all.add(registered.definition());
        for (var registered : PlantRegistry.getRegisteredFloatingPlants()) all.add(registered.definition());
        for (var registered : PlantRegistry.getRegisteredFloatingCropPlants()) all.add(registered.definition());
        for (var registered : PlantRegistry.getRegisteredSubmergedPlants()) all.add(registered.definition());
        for (var registered : PlantRegistry.getRegisteredEmergentPlants()) all.add(registered.definition());
        for (var registered : PlantRegistry.getRegisteredSubmergedCropPlants()) all.add(registered.definition());
        return all;
    }

    private static List<SpecialCropDefinition> allSpecialCrops() {
        List<SpecialCropDefinition> all = new ArrayList<>();
        for (RegisteredSpecialCrop registered : CropRegistry.getRegistered()) {
            all.add(registered.definition());
        }
        return all;
    }

    private static SpecialCropDefinition findSpecialCropDefinition(net.minecraft.world.level.block.Block block) {
        for (RegisteredSpecialCrop registered : CropRegistry.getRegistered()) {
            if (registered.block().get() == block) {
                return registered.definition();
            }
        }
        return null;
    }

    private static List<BlockPos> scanOrigins(BlockPos center, int radius) {
        List<BlockPos> positions = new ArrayList<>();
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radius * radius) {
                    continue;
                }
                positions.add(center.offset(dx, 0, dz));
            }
        }
        return positions;
    }

    private static String normalizeFamily(String family) {
        if (family == null) {
            return null;
        }
        return switch (family.trim().toLowerCase(Locale.ROOT)) {
            case "land" -> "ground";
            case "bush" -> "bush";
            case "crop" -> "crop";
            case "tall" -> "tall";
            case "surface" -> "surface";
            case "gourd" -> "gourd";
            case "emergent" -> "emergent";
            case "underwater_plant", "submerged", "water_plant" -> "underwater_plant";
            case "underwater_crop", "submerged_crop", "water_crop" -> "underwater_crop";
            case "floating", "floating_crop" -> family.trim().toLowerCase(Locale.ROOT);
            default -> family.trim().toLowerCase(Locale.ROOT);
        };
    }

    private static String displayFamily(PlantType type) {
        return switch (type) {
            case GROUND -> "ground";
            case CROP -> "crop";
            case BUSH_CROP -> "bush";
            case TALL -> "tall";
            case FLOATING -> "floating";
            case FLOATING_CROP -> "floating_crop";
            case SUBMERGED -> "underwater_plant";
            case SUBMERGED_CROP -> "underwater_crop";
            case EMERGENT -> "emergent";
        };
    }

    private static String familyOf(SpecialCropDefinition definition) {
        return switch (definition.kind()) {
            case SURFACE_CROP -> "surface";
            case GOURD_CROP -> "gourd";
            default -> definition.kind().name().toLowerCase(Locale.ROOT);
        };
    }

    private record Entry(String id, String family, boolean worldgenEnabled, PlantDefinition plant, SpecialCropDefinition special) {
        private boolean isBiomeEligible(ServerLevel level, BlockPos origin) {
            if (plant != null) {
                return VerdancyDebugService.isBiomeEligible(level, origin, plant);
            }
            return special != null && VerdancyDebugService.isBiomeEligible(level, origin, special);
        }
    }
}
