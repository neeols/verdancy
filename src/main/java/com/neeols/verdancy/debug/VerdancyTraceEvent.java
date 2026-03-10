package com.neeols.verdancy.debug;

import net.minecraft.core.BlockPos;

public record VerdancyTraceEvent(
        String definitionId,
        String family,
        VerdancyDiagnosticStage stage,
        VerdancyDiagnosticReason reason,
        BlockPos pos,
        String detail,
        boolean success
) {
}
