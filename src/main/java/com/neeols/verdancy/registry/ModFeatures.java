package com.neeols.verdancy.registry;

import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.worldgen.VerdancyEmergentPlantFeature;
import com.neeols.verdancy.worldgen.VerdancyFloatingPlantFeature;
import com.neeols.verdancy.worldgen.VerdancyGourdCropFeature;
import com.neeols.verdancy.worldgen.VerdancyGroundPlantFeature;
import com.neeols.verdancy.worldgen.VerdancySubmergedPlantFeature;
import com.neeols.verdancy.worldgen.VerdancySurfaceCropFeature;
import com.neeols.verdancy.worldgen.VerdancyTallPlantFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, Verdancy.MOD_ID);

    public static final RegistryObject<Feature<NoneFeatureConfiguration>> GROUND_PLANTS = FEATURES.register("ground_plants", () -> new VerdancyGroundPlantFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> TALL_PLANTS = FEATURES.register("tall_plants", () -> new VerdancyTallPlantFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> FLOATING_PLANTS = FEATURES.register("floating_plants", () -> new VerdancyFloatingPlantFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> SUBMERGED_PLANTS = FEATURES.register("submerged_plants", () -> new VerdancySubmergedPlantFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> EMERGENT_PLANTS = FEATURES.register("emergent_plants", () -> new VerdancyEmergentPlantFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> SURFACE_CROPS = FEATURES.register("surface_crops", () -> new VerdancySurfaceCropFeature(NoneFeatureConfiguration.CODEC));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> GOURD_CROPS = FEATURES.register("gourd_crops", () -> new VerdancyGourdCropFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {}

    public static void register(IEventBus modEventBus) {
        FEATURES.register(modEventBus);
    }
}
