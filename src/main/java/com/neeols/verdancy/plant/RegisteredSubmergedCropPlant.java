package com.neeols.verdancy.plant;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;

public final class RegisteredSubmergedCropPlant {

    private final PlantDefinition definition;
    private final RegistryObject<Block> cropBlock;
    private final RegistryObject<Item> seedItem;

    public RegisteredSubmergedCropPlant(PlantDefinition definition, RegistryObject<Block> cropBlock, RegistryObject<Item> seedItem) {
        this.definition = definition;
        this.cropBlock = cropBlock;
        this.seedItem = seedItem;
    }

    public String id() {
        return definition.id();
    }

    public PlantDefinition definition() {
        return definition;
    }

    public RegistryObject<Block> cropBlock() {
        return cropBlock;
    }

    public RegistryObject<Item> seedItem() {
        return seedItem;
    }
}