package com.neeols.verdancy.plant;

import net.minecraft.resources.ResourceLocation;

public record BushDamageEffectDefinition(
        boolean enabled,
        ResourceLocation effectId,
        int duration,
        int amplifier,
        float chance
) {
    public BushDamageEffectDefinition {
        if (duration < 0) {
            throw new IllegalArgumentException("duration must not be negative");
        }
        if (amplifier < 0) {
            throw new IllegalArgumentException("amplifier must not be negative");
        }
        if (chance < 0.0f || chance > 1.0f) {
            throw new IllegalArgumentException("chance must be between 0 and 1");
        }
    }

    public static BushDamageEffectDefinition disabled() {
        return new BushDamageEffectDefinition(false, null, 0, 0, 1.0f);
    }
}
