package com.neeols.verdancy.plant.config;

import com.neeols.verdancy.Verdancy;

import java.util.HashSet;
import java.util.Set;

public final class PlantConfigValidator {

    private static final Set<String> REGISTERED_IDS = new HashSet<>();

    private PlantConfigValidator() {}

    public static void reset() {
        REGISTERED_IDS.clear();
    }

    public static void validate(RawPlantDefinition raw) {
        Verdancy.diag("Validating raw plant config: " + (raw == null ? "<null>" : raw.id));
        if (raw == null) {
            throw new IllegalArgumentException("Raw plant config was null");
        }
        if (raw.id == null || raw.id.isBlank()) {
            throw new IllegalArgumentException("Plant config missing 'id'");
        }
        if (REGISTERED_IDS.contains(raw.id)) {
            throw new IllegalArgumentException("Duplicate plant id '" + raw.id + "'");
        }
        REGISTERED_IDS.add(raw.id);
        if (raw.type == null || raw.type.isBlank()) {
            throw new IllegalArgumentException("Plant '" + raw.id + "' missing type");
        }
        if (raw.textures == null) {
            throw new IllegalArgumentException("Plant '" + raw.id + "' missing textures section");
        }
        if (raw.drops == null) {
            throw new IllegalArgumentException("Plant '" + raw.id + "' must define drops");
        }

        String type = raw.type.toUpperCase();
        Verdancy.diag("Validation details for '" + raw.id + "': type=" + type + ", dropCount=" + raw.drops.size());

        switch (type) {
            case "CROP", "FLOATING_CROP", "SUBMERGED_CROP" -> {
                if (raw.maxAge < 1) throw new IllegalArgumentException("Crop '" + raw.id + "' has invalid maxAge: " + raw.maxAge);
                if (raw.textures.cropStageTextures == null || raw.textures.cropStageTextures.isEmpty()) {
                    throw new IllegalArgumentException("Crop '" + raw.id + "' must define cropStageTextures");
                }
            }
            case "GROUND", "FLOATING", "SUBMERGED", "EMERGENT", "BUSH_CROP" -> {
                if (raw.textures.lowerTexture == null) {
                    throw new IllegalArgumentException("Plant '" + raw.id + "' must define lowerTexture");
                }
            }
            case "TALL" -> {
                if (raw.textures.lowerTexture == null || raw.textures.upperTexture == null) {
                    throw new IllegalArgumentException("Tall plant '" + raw.id + "' must define lowerTexture and upperTexture");
                }
            }
            default -> throw new IllegalArgumentException("Unsupported plant type '" + raw.type + "' for plant '" + raw.id + "'");
        }

        raw.drops.forEach(drop -> {
            if (drop.itemId == null || drop.itemId.isBlank()) throw new IllegalArgumentException("Plant '" + raw.id + "' has drop with empty itemId");
            if (drop.minCount < 0 || drop.maxCount < 0) throw new IllegalArgumentException("Plant '" + raw.id + "' has negative drop counts");
            if (drop.minCount > drop.maxCount) throw new IllegalArgumentException("Plant '" + raw.id + "' has minCount > maxCount");
            if (drop.chance < 0 || drop.chance > 1) throw new IllegalArgumentException("Plant '" + raw.id + "' has invalid drop chance");
        });

        Verdancy.diag("Validation succeeded for plant config '" + raw.id + "'.");
    }
}