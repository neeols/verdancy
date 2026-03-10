package com.neeols.verdancy.debug;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VerdancyDebugCommands {
    private VerdancyDebugCommands() {}

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("verdancytest")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("dump_definitions")
                        .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.dumpDefinitions())))
                .then(Commands.literal("biome_report")
                        .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.biomeReport(level(ctx.getSource()), blockPos(ctx.getSource()))))
                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.biomeReport(level(ctx.getSource()), BlockPosArgument.getLoadedBlockPos(ctx, "pos"))))))
                .then(reportCommand("report_nearby", false, false))
                .then(reportCommand("spawn_all_nearby", true, false))
                .then(reportCommand("spawn_all_nearby_force", true, true))
                .then(testDefinitionCommand())
                .then(testFamilyCommand())
                .then(Commands.literal("scan_chunk")
                        .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.scanChunk(level(ctx.getSource()), blockPos(ctx.getSource()), false, 0L)))
                        .then(Commands.argument("verbose", BoolArgumentType.bool())
                                .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.scanChunk(level(ctx.getSource()), blockPos(ctx.getSource()), BoolArgumentType.getBool(ctx, "verbose"), 0L)))))
                .then(Commands.literal("placement_trace")
                        .then(Commands.argument("definition_id", StringArgumentType.word())
                                .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                        .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.placementTrace(level(ctx.getSource()), BlockPosArgument.getLoadedBlockPos(ctx, "pos"), true, 0L, StringArgumentType.getString(ctx, "definition_id")))))))
                .then(Commands.literal("probe_pos")
                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.probePos(level(ctx.getSource()), BlockPosArgument.getLoadedBlockPos(ctx, "pos"), true, 0L)))))
                .then(Commands.literal("resource_probe")
                        .then(Commands.argument("pos", BlockPosArgument.blockPos())
                                .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.resourceProbe(level(ctx.getSource()), BlockPosArgument.getLoadedBlockPos(ctx, "pos"))))))
                .then(worldgenWatchCommand()));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> reportCommand(String name, boolean place, boolean force) {
        return Commands.literal(name)
                .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.reportNearby(level(ctx.getSource()), blockPos(ctx.getSource()), 7, false, 0L, null, null, place, force)))
                .then(Commands.argument("radius", IntegerArgumentType.integer(0, 16))
                        .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.reportNearby(level(ctx.getSource()), blockPos(ctx.getSource()), IntegerArgumentType.getInteger(ctx, "radius"), false, 0L, null, null, place, force)))
                        .then(Commands.argument("verbose", BoolArgumentType.bool())
                                .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.reportNearby(level(ctx.getSource()), blockPos(ctx.getSource()), IntegerArgumentType.getInteger(ctx, "radius"), BoolArgumentType.getBool(ctx, "verbose"), 0L, null, null, place, force)))
                                .then(Commands.argument("seed", LongArgumentType.longArg())
                                        .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.reportNearby(level(ctx.getSource()), blockPos(ctx.getSource()), IntegerArgumentType.getInteger(ctx, "radius"), BoolArgumentType.getBool(ctx, "verbose"), LongArgumentType.getLong(ctx, "seed"), null, null, place, force))))));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> testDefinitionCommand() {
        return Commands.literal("test_definition")
                .then(Commands.argument("definition_id", StringArgumentType.word())
                        .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.testDefinition(level(ctx.getSource()), blockPos(ctx.getSource()), 7, false, 0L, StringArgumentType.getString(ctx, "definition_id"), true, false)))
                        .then(Commands.argument("radius", IntegerArgumentType.integer(0, 16))
                                .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.testDefinition(level(ctx.getSource()), blockPos(ctx.getSource()), IntegerArgumentType.getInteger(ctx, "radius"), false, 0L, StringArgumentType.getString(ctx, "definition_id"), true, false)))
                                .then(Commands.argument("verbose", BoolArgumentType.bool())
                                        .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.testDefinition(level(ctx.getSource()), blockPos(ctx.getSource()), IntegerArgumentType.getInteger(ctx, "radius"), BoolArgumentType.getBool(ctx, "verbose"), 0L, StringArgumentType.getString(ctx, "definition_id"), true, false)))
                                        .then(Commands.argument("seed", LongArgumentType.longArg())
                                                .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.testDefinition(level(ctx.getSource()), blockPos(ctx.getSource()), IntegerArgumentType.getInteger(ctx, "radius"), BoolArgumentType.getBool(ctx, "verbose"), LongArgumentType.getLong(ctx, "seed"), StringArgumentType.getString(ctx, "definition_id"), true, false)))))));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> testFamilyCommand() {
        return Commands.literal("test_family")
                .then(Commands.argument("family", StringArgumentType.word())
                        .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.testFamily(level(ctx.getSource()), blockPos(ctx.getSource()), 7, false, 0L, StringArgumentType.getString(ctx, "family"), true, false)))
                        .then(Commands.argument("radius", IntegerArgumentType.integer(0, 16))
                                .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.testFamily(level(ctx.getSource()), blockPos(ctx.getSource()), IntegerArgumentType.getInteger(ctx, "radius"), false, 0L, StringArgumentType.getString(ctx, "family"), true, false)))
                                .then(Commands.argument("verbose", BoolArgumentType.bool())
                                        .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.testFamily(level(ctx.getSource()), blockPos(ctx.getSource()), IntegerArgumentType.getInteger(ctx, "radius"), BoolArgumentType.getBool(ctx, "verbose"), 0L, StringArgumentType.getString(ctx, "family"), true, false)))
                                        .then(Commands.argument("seed", LongArgumentType.longArg())
                                                .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.testFamily(level(ctx.getSource()), blockPos(ctx.getSource()), IntegerArgumentType.getInteger(ctx, "radius"), BoolArgumentType.getBool(ctx, "verbose"), LongArgumentType.getLong(ctx, "seed"), StringArgumentType.getString(ctx, "family"), true, false)))))));
    }

    private static ArgumentBuilder<CommandSourceStack, ?> worldgenWatchCommand() {
        return Commands.literal("worldgen_watch")
                .then(Commands.literal("start")
                        .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.startWorldgenWatch(blockPos(ctx.getSource()), 16, false)))
                        .then(Commands.argument("radius", IntegerArgumentType.integer(1, 64))
                                .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.startWorldgenWatch(blockPos(ctx.getSource()), IntegerArgumentType.getInteger(ctx, "radius"), false)))
                                .then(Commands.argument("verbose", BoolArgumentType.bool())
                                        .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.startWorldgenWatch(blockPos(ctx.getSource()), IntegerArgumentType.getInteger(ctx, "radius"), BoolArgumentType.getBool(ctx, "verbose")))))))
                .then(Commands.literal("report")
                        .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.worldgenWatchReport())))
                .then(Commands.literal("clear")
                        .executes(ctx -> send(ctx.getSource(), VerdancyDebugService.clearWorldgenWatch())));
    }

    private static int send(CommandSourceStack source, String text) {
        for (String line : text.split("\n")) {
            source.sendSuccess(() -> Component.literal(line), false);
        }
        return 1;
    }

    private static ServerLevel level(CommandSourceStack source) {
        return source.getLevel();
    }

    private static BlockPos blockPos(CommandSourceStack source) {
        return BlockPos.containing(source.getPosition());
    }
}
