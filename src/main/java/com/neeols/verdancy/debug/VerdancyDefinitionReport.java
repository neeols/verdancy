package com.neeols.verdancy.debug;

import net.minecraft.core.BlockPos;

import java.util.EnumMap;
import java.util.Map;

public final class VerdancyDefinitionReport {
    private final String definitionId;
    private final String family;
    private int considered;
    private int candidatePositions;
    private int attempts;
    private int successes;
    private BlockPos lastSuccessPos;
    private final Map<VerdancyDiagnosticReason, Integer> reasons = new EnumMap<>(VerdancyDiagnosticReason.class);

    public VerdancyDefinitionReport(String definitionId, String family) {
        this.definitionId = definitionId;
        this.family = family;
    }

    public void record(VerdancyDiagnosticReason reason, boolean success, boolean countedAttempt, boolean countedCandidate, BlockPos pos) {
        considered++;
        reasons.merge(reason, 1, Integer::sum);
        if (countedCandidate) {
            candidatePositions++;
        }
        if (countedAttempt) {
            attempts++;
        }
        if (success) {
            successes++;
            lastSuccessPos = pos;
        }
    }

    public String definitionId() {
        return definitionId;
    }

    public String family() {
        return family;
    }

    public int considered() {
        return considered;
    }

    public int candidatePositions() {
        return candidatePositions;
    }

    public int attempts() {
        return attempts;
    }

    public int successes() {
        return successes;
    }

    public BlockPos lastSuccessPos() {
        return lastSuccessPos;
    }

    public Map<VerdancyDiagnosticReason, Integer> reasons() {
        return reasons;
    }
}
