package com.neeols.verdancy.plant;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;

public final class RegisteredSubmergedPlant {

    private final PlantDefinition definition;
    private final RegistryObject<Block> block;
    private final RegistryObject<Item> item;

    public RegisteredSubmergedPlant(PlantDefinition definition, RegistryObject<Block> block, RegistryObject<Item> item) {
        this.definition = definition;
        this.block = block;
        this.item = item;
    }

    public String id() {
        return definition.id();
    }

    public PlantDefinition definition() {
        return definition;
    }

    public RegistryObject<Block> block() {
        return block;
    }

    public RegistryObject<Item> item() {
        return item;
    }
}