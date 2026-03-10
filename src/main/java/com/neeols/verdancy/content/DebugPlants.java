package com.neeols.verdancy.content;

import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.plant.PlantDefinition;
import com.neeols.verdancy.plant.PlantRegistry;
import com.neeols.verdancy.plant.PlantTextureResolver;
import com.neeols.verdancy.plant.config.PlantConfigLoader;

import java.util.List;

public final class DebugPlants {

    private DebugPlants() {}

    public static void bootstrap() {
        Verdancy.diag("DebugPlants.bootstrap() entered.");

        List<PlantDefinition> definitions = PlantConfigLoader.loadAllPlantDefinitions();
        Verdancy.diag("PlantConfigLoader returned " + definitions.size() + " definitions.");

        int index = 0;
        for (PlantDefinition definition : definitions) {
            index++;
            Verdancy.diag("Registering definition #" + index + ": id=" + definition.id()
                    + ", type=" + definition.type()
                    + ", worldgenEnabled=" + definition.worldgen().enabled());
            try {
                switch (definition.type()) {
                    case CROP -> {
                        PlantRegistry.registerCropPlant(definition);
                        PlantTextureResolver.logTextureMapping(definition);
                    }
                    case GROUND -> PlantRegistry.registerGroundPlant(definition);
                    case BUSH_CROP -> PlantRegistry.registerBushCropPlant(definition);
                    case TALL -> PlantRegistry.registerTallPlant(definition);
                    case FLOATING -> PlantRegistry.registerFloatingPlant(definition);
                    case FLOATING_CROP -> {
                        PlantRegistry.registerFloatingCropPlant(definition);
                        PlantTextureResolver.logTextureMapping(definition);
                    }
                    case SUBMERGED -> PlantRegistry.registerSubmergedPlant(definition);
                    case EMERGENT -> PlantRegistry.registerEmergentPlant(definition);
                    case SUBMERGED_CROP -> {
                        PlantRegistry.registerSubmergedCropPlant(definition);
                        PlantTextureResolver.logTextureMapping(definition);
                    }
                }
            } catch (Throwable t) {
                Verdancy.diagErr("Failed while registering plant definition '" + definition.id() + "'.", t);
                throw t;
            }
        }

        Verdancy.diag("Post-bootstrap registry counts: crops=" + PlantRegistry.getRegisteredCropPlants().size()
                + ", ground=" + PlantRegistry.getRegisteredGroundPlants().size()
                + ", bush=" + PlantRegistry.getRegisteredBushCropPlants().size()
                + ", tall=" + PlantRegistry.getRegisteredTallPlants().size()
                + ", floating=" + PlantRegistry.getRegisteredFloatingPlants().size()
                + ", floatingCrop=" + PlantRegistry.getRegisteredFloatingCropPlants().size()
                + ", submerged=" + PlantRegistry.getRegisteredSubmergedPlants().size()
                + ", emergent=" + PlantRegistry.getRegisteredEmergentPlants().size()
                + ", submergedCrop=" + PlantRegistry.getRegisteredSubmergedCropPlants().size()
                + ", worldgen=" + PlantRegistry.getWorldgenPlants().size());

        try {
            com.neeols.verdancy.worldgen.PlantWorldgenCache.rebuild();
            Verdancy.diag("PlantWorldgenCache rebuild complete.");
        } catch (Throwable t) {
            Verdancy.diagErr("PlantWorldgenCache rebuild FAILED.", t);
            throw t;
        }
    }
}
