package com.neeols.verdancy.debug;

import net.minecraft.core.BlockPos;

public final class VerdancyDiagnostics {
    private static final ThreadLocal<VerdancyDiagnosticSession> CURRENT = new ThreadLocal<>();
    private static volatile WorldgenWatch WATCH;

    private VerdancyDiagnostics() {}

    public static void push(VerdancyDiagnosticSession session) {
        CURRENT.set(session);
    }

    public static VerdancyDiagnosticSession current() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }

    public static synchronized void armWorldgenWatch(BlockPos center, int radius, boolean verbose) {
        WATCH = new WorldgenWatch(center.immutable(), Math.max(0, radius), new VerdancyDiagnosticSession("worldgen_watch", center.immutable(), radius, verbose, 0L));
    }

    public static synchronized String worldgenWatchSummary() {
        return WATCH == null ? "No active worldgen watch." : WATCH.session.buildSummary();
    }

    public static synchronized void clearWorldgenWatch() {
        WATCH = null;
    }

    public static synchronized boolean hasWorldgenWatch() {
        return WATCH != null;
    }

    public static void record(String definitionId, String family, VerdancyDiagnosticStage stage, VerdancyDiagnosticReason reason, BlockPos pos, String detail, boolean success, boolean countedAttempt, boolean countedCandidate) {
        VerdancyDiagnosticSession session = CURRENT.get();
        if (session != null) {
            session.record(definitionId, family, stage, reason, pos, detail, success, countedAttempt, countedCandidate);
        }

        WorldgenWatch watch = WATCH;
        if (watch != null && pos != null && watch.contains(pos)) {
            synchronized (VerdancyDiagnostics.class) {
                if (WATCH != null && WATCH == watch && watch.contains(pos)) {
                    watch.session.record(definitionId, family, stage, reason, pos, detail, success, countedAttempt, countedCandidate);
                }
            }
        }
    }

    public static void note(String definitionId, String family, VerdancyDiagnosticStage stage, VerdancyDiagnosticReason reason, BlockPos pos, String detail) {
        record(definitionId, family, stage, reason, pos, detail, false, false, false);
    }

    public static void candidate(String definitionId, String family, BlockPos pos, String detail) {
        record(definitionId, family, VerdancyDiagnosticStage.TERRAIN_SEARCH, VerdancyDiagnosticReason.CONSIDERED, pos, detail, false, false, true);
    }

    public static void fail(String definitionId, String family, VerdancyDiagnosticStage stage, VerdancyDiagnosticReason reason, BlockPos pos, String detail) {
        record(definitionId, family, stage, reason, pos, detail, false, true, false);
    }

    public static void success(String definitionId, String family, BlockPos pos, String detail) {
        record(definitionId, family, VerdancyDiagnosticStage.PLACEMENT, VerdancyDiagnosticReason.SUCCESS, pos, detail, true, true, false);
    }

    private record WorldgenWatch(BlockPos center, int radius, VerdancyDiagnosticSession session) {
        private boolean contains(BlockPos pos) {
            int dx = pos.getX() - center.getX();
            int dz = pos.getZ() - center.getZ();
            return dx * dx + dz * dz <= radius * radius;
        }
    }
}
