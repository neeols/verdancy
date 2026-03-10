package com.neeols.verdancy.plant;

public record BushDamageDefinition(
        boolean enabled,
        float damage,
        boolean requireMovement,
        double minMovementDelta,
        BushDamageEffectDefinition effect
) {
    public BushDamageDefinition {
        if (damage < 0.0f) {
            throw new IllegalArgumentException("damage must not be negative");
        }
        if (minMovementDelta < 0.0d) {
            throw new IllegalArgumentException("minMovementDelta must not be negative");
        }
        if (effect == null) {
            effect = BushDamageEffectDefinition.disabled();
        }
    }

    public static BushDamageDefinition disabled() {
        return new BushDamageDefinition(false, 0.0f, true, 0.003d, BushDamageEffectDefinition.disabled());
    }

    public static BushDamageDefinition vanillaDefault() {
        return new BushDamageDefinition(true, 1.0f, true, 0.003d, BushDamageEffectDefinition.disabled());
    }
}
