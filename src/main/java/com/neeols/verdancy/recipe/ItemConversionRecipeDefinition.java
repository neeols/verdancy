package com.neeols.verdancy.recipe;

import java.util.List;

public record ItemConversionRecipeDefinition(
        boolean enabled,
        String inputItemId,
        List<String> outputItemIds
) {
    public ItemConversionRecipeDefinition {
        if (outputItemIds == null) {
            outputItemIds = List.of();
        } else {
            outputItemIds = List.copyOf(outputItemIds);
        }
    }

    public static ItemConversionRecipeDefinition disabled() {
        return new ItemConversionRecipeDefinition(false, null, List.of());
    }

    public boolean hasOutputs() {
        return !outputItemIds.isEmpty();
    }

    public boolean hasInputOverride() {
        return inputItemId != null && !inputItemId.isBlank();
    }
}
