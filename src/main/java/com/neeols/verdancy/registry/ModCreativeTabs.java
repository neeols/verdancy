package com.neeols.verdancy.registry;

import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.crop.CropRegistry;
import com.neeols.verdancy.plant.PlantRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Verdancy.MOD_ID);

    public static final RegistryObject<CreativeModeTab> VERDANCY_TAB = CREATIVE_MODE_TABS.register("verdancy", () ->
            CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.verdancy"))
                    .icon(() -> {
                        if (!PlantRegistry.getRegisteredCropPlants().isEmpty()) {
                            return new ItemStack(PlantRegistry.getRegisteredCropPlants().get(0).seedItem().get());
                        }
                        if (!CropRegistry.getRegistered().isEmpty()) {
                            return new ItemStack(CropRegistry.getRegistered().get(0).seedItem().get());
                        }
                        if (!PlantRegistry.getRegisteredGroundPlants().isEmpty()) {
                            return new ItemStack(PlantRegistry.getRegisteredGroundPlants().get(0).item().get());
                        }
                        return ItemStack.EMPTY;
                    })
                    .displayItems((parameters, output) -> {
                        PlantRegistry.getRegisteredCropPlants().forEach(plant -> output.accept(plant.seedItem().get()));
                        PlantRegistry.getRegisteredGroundPlants().forEach(plant -> output.accept(plant.item().get()));
                        PlantRegistry.getRegisteredBushCropPlants().forEach(plant -> output.accept(plant.item().get()));
                        PlantRegistry.getRegisteredTallPlants().forEach(plant -> output.accept(plant.item().get()));
                        PlantRegistry.getRegisteredFloatingPlants().forEach(plant -> output.accept(plant.item().get()));
                        PlantRegistry.getRegisteredFloatingCropPlants().forEach(plant -> output.accept(plant.seedItem().get()));
                        PlantRegistry.getRegisteredSubmergedPlants().forEach(plant -> output.accept(plant.item().get()));
                        PlantRegistry.getRegisteredEmergentPlants().forEach(plant -> output.accept(plant.item().get()));
                        PlantRegistry.getRegisteredSubmergedCropPlants().forEach(plant -> output.accept(plant.seedItem().get()));
                        CropRegistry.getRegistered().forEach(crop -> output.accept(crop.seedItem().get()));
                    })
                    .build());

    private ModCreativeTabs() {}

    public static void register(IEventBus modEventBus) {
        CREATIVE_MODE_TABS.register(modEventBus);
    }
}
