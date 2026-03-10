package com.neeols.verdancy.plant.config;

public class RawBushDamageDefinition {
    public boolean enabled = true;
    public float damage = 1.0f;
    public boolean requireMovement = true;
    public double minMovementDelta = 0.003d;
    public RawBushDamageEffectDefinition effect;
}
