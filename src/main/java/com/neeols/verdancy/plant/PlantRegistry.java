package com.neeols.verdancy.plant;

import com.neeols.verdancy.Verdancy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PlantRegistry {

    private static final List<RegisteredCropPlant> REGISTERED_CROP_PLANTS = new ArrayList<>();
    private static final List<RegisteredGroundPlant> REGISTERED_GROUND_PLANTS = new ArrayList<>();
    private static final List<RegisteredBushCropPlant> REGISTERED_BUSH_CROP_PLANTS = new ArrayList<>();
    private static final List<RegisteredTallPlant> REGISTERED_TALL_PLANTS = new ArrayList<>();
    private static final List<RegisteredFloatingPlant> REGISTERED_FLOATING_PLANTS = new ArrayList<>();
    private static final List<RegisteredFloatingCropPlant> REGISTERED_FLOATING_CROP_PLANTS = new ArrayList<>();
    private static final List<RegisteredSubmergedPlant> REGISTERED_SUBMERGED_PLANTS = new ArrayList<>();
    private static final List<RegisteredEmergentPlant> REGISTERED_EMERGENT_PLANTS = new ArrayList<>();
    private static final List<RegisteredSubmergedCropPlant> REGISTERED_SUBMERGED_CROP_PLANTS = new ArrayList<>();
    private static final List<PlantDefinition> WORLDGEN_PLANTS = new ArrayList<>();

    private PlantRegistry() {}

    public static RegisteredCropPlant registerCropPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistry.registerCropPlant(" + definition.id() + ")");
        RegisteredCropPlant plant = PlantRegistrar.registerCropPlant(definition);
        REGISTERED_CROP_PLANTS.add(plant);
        registerWorldgen(definition);
        return plant;
    }

    public static RegisteredGroundPlant registerGroundPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistry.registerGroundPlant(" + definition.id() + ")");
        RegisteredGroundPlant plant = PlantRegistrar.registerGroundPlant(definition);
        REGISTERED_GROUND_PLANTS.add(plant);
        registerWorldgen(definition);
        return plant;
    }

    public static RegisteredBushCropPlant registerBushCropPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistry.registerBushCropPlant(" + definition.id() + ")");
        RegisteredBushCropPlant plant = PlantRegistrar.registerBushCropPlant(definition);
        REGISTERED_BUSH_CROP_PLANTS.add(plant);
        registerWorldgen(definition);
        return plant;
    }

    public static RegisteredTallPlant registerTallPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistry.registerTallPlant(" + definition.id() + ")");
        RegisteredTallPlant plant = PlantRegistrar.registerTallPlant(definition);
        REGISTERED_TALL_PLANTS.add(plant);
        registerWorldgen(definition);
        return plant;
    }

    public static RegisteredFloatingPlant registerFloatingPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistry.registerFloatingPlant(" + definition.id() + ")");
        RegisteredFloatingPlant plant = PlantRegistrar.registerFloatingPlant(definition);
        REGISTERED_FLOATING_PLANTS.add(plant);
        registerWorldgen(definition);
        return plant;
    }

    public static RegisteredFloatingCropPlant registerFloatingCropPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistry.registerFloatingCropPlant(" + definition.id() + ")");
        RegisteredFloatingCropPlant plant = PlantRegistrar.registerFloatingCropPlant(definition);
        REGISTERED_FLOATING_CROP_PLANTS.add(plant);
        registerWorldgen(definition);
        return plant;
    }

    public static RegisteredSubmergedPlant registerSubmergedPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistry.registerSubmergedPlant(" + definition.id() + ")");
        RegisteredSubmergedPlant plant = PlantRegistrar.registerSubmergedPlant(definition);
        REGISTERED_SUBMERGED_PLANTS.add(plant);
        registerWorldgen(definition);
        return plant;
    }

    public static RegisteredEmergentPlant registerEmergentPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistry.registerEmergentPlant(" + definition.id() + ")");
        RegisteredEmergentPlant plant = PlantRegistrar.registerEmergentPlant(definition);
        REGISTERED_EMERGENT_PLANTS.add(plant);
        registerWorldgen(definition);
        return plant;
    }

    public static RegisteredSubmergedCropPlant registerSubmergedCropPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistry.registerSubmergedCropPlant(" + definition.id() + ")");
        RegisteredSubmergedCropPlant plant = PlantRegistrar.registerSubmergedCropPlant(definition);
        REGISTERED_SUBMERGED_CROP_PLANTS.add(plant);
        registerWorldgen(definition);
        return plant;
    }

    private static void registerWorldgen(PlantDefinition definition) {
        if (definition.hasWorldgen()) {
            WORLDGEN_PLANTS.add(definition);
            Verdancy.diag("Added plant to WORLDGEN_PLANTS: " + definition.id());
        }
    }

    public static List<RegisteredCropPlant> getRegisteredCropPlants() { return Collections.unmodifiableList(REGISTERED_CROP_PLANTS); }
    public static List<RegisteredGroundPlant> getRegisteredGroundPlants() { return Collections.unmodifiableList(REGISTERED_GROUND_PLANTS); }
    public static List<RegisteredBushCropPlant> getRegisteredBushCropPlants() { return Collections.unmodifiableList(REGISTERED_BUSH_CROP_PLANTS); }
    public static List<RegisteredTallPlant> getRegisteredTallPlants() { return Collections.unmodifiableList(REGISTERED_TALL_PLANTS); }
    public static List<RegisteredFloatingPlant> getRegisteredFloatingPlants() { return Collections.unmodifiableList(REGISTERED_FLOATING_PLANTS); }
    public static List<RegisteredFloatingCropPlant> getRegisteredFloatingCropPlants() { return Collections.unmodifiableList(REGISTERED_FLOATING_CROP_PLANTS); }
    public static List<RegisteredSubmergedPlant> getRegisteredSubmergedPlants() { return Collections.unmodifiableList(REGISTERED_SUBMERGED_PLANTS); }
    public static List<RegisteredEmergentPlant> getRegisteredEmergentPlants() { return Collections.unmodifiableList(REGISTERED_EMERGENT_PLANTS); }
    public static List<RegisteredSubmergedCropPlant> getRegisteredSubmergedCropPlants() { return Collections.unmodifiableList(REGISTERED_SUBMERGED_CROP_PLANTS); }
    public static List<PlantDefinition> getWorldgenPlants() { return Collections.unmodifiableList(WORLDGEN_PLANTS); }
}
