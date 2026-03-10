package com.neeols.verdancy.crop;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;

public record RegisteredSpecialCrop(
        SpecialCropDefinition definition,
        RegistryObject<Block> block,
        RegistryObject<Item> seedItem
) {
    public String id() { return definition.id(); }
}
