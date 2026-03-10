package com.neeols.verdancy.worldgen;

import com.mojang.serialization.Codec;
import com.neeols.verdancy.plant.PlantPlacementMode;
import com.neeols.verdancy.plant.PlantType;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.EnumSet;
import java.util.Set;

public class VerdancyTallPlantFeature extends AbstractVerdancyPlacementFeature {

    private static final Set<PlantType> TYPES = EnumSet.of(PlantType.TALL);

    public VerdancyTallPlantFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    protected PlantPlacementMode placementMode() {
        return PlantPlacementMode.ON_GROUND;
    }

    @Override
    protected Set<PlantType> supportedTypes() {
        return TYPES;
    }
}
