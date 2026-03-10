package com.neeols.verdancy.debug;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class VerdancyDiagnosticSession {
    private final String name;
    private final BlockPos center;
    private final int radius;
    private final boolean verbose;
    private final long seed;
    private final java.util.Map<String, VerdancyDefinitionReport> reports = new java.util.LinkedHashMap<>();
    private final List<VerdancyTraceEvent> events = new ArrayList<>();

    public VerdancyDiagnosticSession(String name, BlockPos center, int radius, boolean verbose, long seed) {
        this.name = name;
        this.center = center;
        this.radius = radius;
        this.verbose = verbose;
        this.seed = seed;
    }

    public void record(String definitionId, String family, VerdancyDiagnosticStage stage, VerdancyDiagnosticReason reason, BlockPos pos, String detail, boolean success, boolean countedAttempt, boolean countedCandidate) {
        reports.computeIfAbsent(definitionId, id -> new VerdancyDefinitionReport(id, family))
                .record(reason, success, countedAttempt, countedCandidate, pos);
        if (verbose || success || reason != VerdancyDiagnosticReason.CONSIDERED) {
            events.add(new VerdancyTraceEvent(definitionId, family, stage, reason, pos, detail, success));
        }
    }

    public String buildSummary() {
        int definitions = reports.size();
        int candidates = reports.values().stream().mapToInt(VerdancyDefinitionReport::candidatePositions).sum();
        int attempts = reports.values().stream().mapToInt(VerdancyDefinitionReport::attempts).sum();
        int successes = reports.values().stream().mapToInt(VerdancyDefinitionReport::successes).sum();

        StringBuilder sb = new StringBuilder();
        sb.append("Session '").append(name).append("' @ ")
                .append(center.getX()).append(',').append(center.getY()).append(',').append(center.getZ())
                .append(" r=").append(radius)
                .append(" seed=").append(seed)
                .append(" | definitions=").append(definitions)
                .append(" candidates=").append(candidates)
                .append(" attempts=").append(attempts)
                .append(" successes=").append(successes);

        List<VerdancyDefinitionReport> ordered = new ArrayList<>(reports.values());
        ordered.sort(Comparator.comparing(VerdancyDefinitionReport::family).thenComparing(VerdancyDefinitionReport::definitionId));
        for (VerdancyDefinitionReport report : ordered) {
            sb.append("\n- ").append(report.family()).append(": ").append(report.definitionId())
                    .append(" | candidatePos=").append(report.candidatePositions())
                    .append(" attempts=").append(report.attempts())
                    .append(" successes=").append(report.successes());
            if (!report.reasons().isEmpty()) {
                sb.append(" | reasons=");
                boolean first = true;
                for (Map.Entry<VerdancyDiagnosticReason, Integer> entry : report.reasons().entrySet()) {
                    if (!first) {
                        sb.append(',');
                    }
                    first = false;
                    sb.append(entry.getKey().name()).append(':').append(entry.getValue());
                }
            }
            if (report.lastSuccessPos() != null) {
                sb.append(" | lastSuccess=")
                        .append(report.lastSuccessPos().getX()).append(',')
                        .append(report.lastSuccessPos().getY()).append(',')
                        .append(report.lastSuccessPos().getZ());
            }
        }

        if (verbose && !events.isEmpty()) {
            sb.append("\nVerbose events:");
            for (VerdancyTraceEvent event : events) {
                sb.append("\n  * ").append(event.family()).append('/').append(event.definitionId())
                        .append(" @ ")
                        .append(event.pos() == null ? "<none>" : event.pos().getX() + "," + event.pos().getY() + "," + event.pos().getZ())
                        .append(" | ").append(event.stage())
                        .append(" | ").append(event.reason())
                        .append(" | ").append(event.detail() == null ? "" : event.detail());
            }
        }
        return sb.toString();
    }
}
