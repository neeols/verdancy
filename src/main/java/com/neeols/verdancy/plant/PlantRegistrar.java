package com.neeols.verdancy.plant;

import com.neeols.verdancy.Verdancy;
import com.neeols.verdancy.registry.ModBlocks;
import com.neeols.verdancy.registry.ModItems;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.RegistryObject;

public final class PlantRegistrar {

    private PlantRegistrar() {}

    @SuppressWarnings("unchecked")
    public static RegisteredCropPlant registerCropPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistrar.registerCropPlant start: " + definition.id());
        final String cropBlockName = definition.id();
        final String seedItemName = definition.id() + "_seeds";
        final RegistryObject<Item>[] seedHolder = new RegistryObject[1];
        RegistryObject<Block> cropBlock = ModBlocks.BLOCKS.register(cropBlockName,
                () -> new VerdancyCropBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.CROP), () -> seedHolder[0].get(), definition.maxAge()));
        RegistryObject<Item> seedItem = ModItems.ITEMS.register(seedItemName, () -> new VerdancySeedItem(cropBlock.get(), new Item.Properties()));
        seedHolder[0] = seedItem;
        Verdancy.diag("PlantRegistrar.registerCropPlant queued block='" + cropBlockName + "', item='" + seedItemName + "'.");
        return new RegisteredCropPlant(definition, cropBlock, seedItem);
    }

    public static RegisteredGroundPlant registerGroundPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistrar.registerGroundPlant start: " + definition.id());
        RegistryObject<Block> block = ModBlocks.BLOCKS.register(definition.id(), () -> new VerdancyGroundPlantBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XZ)));
        RegistryObject<Item> item = ModItems.ITEMS.register(definition.id(), () -> new BlockItem(block.get(), new Item.Properties()));
        Verdancy.diag("PlantRegistrar.registerGroundPlant queued id='" + definition.id() + "'.");
        return new RegisteredGroundPlant(definition, block, item);
    }

    public static RegisteredBushCropPlant registerBushCropPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistrar.registerBushCropPlant start: " + definition.id());
        RegistryObject<Block> block = ModBlocks.BLOCKS.register(definition.id(), () -> new VerdancyBushCropBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.SWEET_BERRY_BUSH).noOcclusion(), definition.bushDamage()));
        RegistryObject<Item> item = ModItems.ITEMS.register(definition.id(), () -> new BlockItem(block.get(), new Item.Properties()));
        Verdancy.diag("PlantRegistrar.registerBushCropPlant queued id='" + definition.id() + "'.");
        return new RegisteredBushCropPlant(definition, block, item);
    }

    public static RegisteredTallPlant registerTallPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistrar.registerTallPlant start: " + definition.id());
        RegistryObject<Block> block = ModBlocks.BLOCKS.register(definition.id(), () -> new VerdancyTallPlantBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS).offsetType(BlockBehaviour.OffsetType.XYZ)));
        RegistryObject<Item> item = ModItems.ITEMS.register(definition.id(), () -> new BlockItem(block.get(), new Item.Properties()));
        Verdancy.diag("PlantRegistrar.registerTallPlant queued id='" + definition.id() + "'.");
        return new RegisteredTallPlant(definition, block, item);
    }

    public static RegisteredFloatingPlant registerFloatingPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistrar.registerFloatingPlant start: " + definition.id());
        RegistryObject<Block> block = ModBlocks.BLOCKS.register(definition.id(), () -> new VerdancyFloatingPlantBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.LILY_PAD), definition.walkable()));
        RegistryObject<Item> item = ModItems.ITEMS.register(definition.id(), () -> new VerdancyFloatingPlantItem(block.get(), new Item.Properties()));
        Verdancy.diag("PlantRegistrar.registerFloatingPlant queued id='" + definition.id() + "'.");
        return new RegisteredFloatingPlant(definition, block, item);
    }

    @SuppressWarnings("unchecked")
    public static RegisteredFloatingCropPlant registerFloatingCropPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistrar.registerFloatingCropPlant start: " + definition.id());
        final RegistryObject<Item>[] seedHolder = new RegistryObject[1];
        RegistryObject<Block> cropBlock = ModBlocks.BLOCKS.register(definition.id(), () -> new VerdancyFloatingCropBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.CROP), () -> seedHolder[0].get(), definition.maxAge()));
        RegistryObject<Item> seedItem = ModItems.ITEMS.register(definition.id() + "_seeds", () -> new VerdancyFloatingCropSeedItem(cropBlock.get(), new Item.Properties()));
        seedHolder[0] = seedItem;
        Verdancy.diag("PlantRegistrar.registerFloatingCropPlant queued id='" + definition.id() + "'.");
        return new RegisteredFloatingCropPlant(definition, cropBlock, seedItem);
    }

    public static RegisteredSubmergedPlant registerSubmergedPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistrar.registerSubmergedPlant start: " + definition.id());
        RegistryObject<Block> block = ModBlocks.BLOCKS.register(definition.id(), () -> new VerdancySubmergedPlantBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WATER).noCollission().instabreak().sound(SoundType.WET_GRASS)));
        RegistryObject<Item> item = ModItems.ITEMS.register(definition.id(), () -> new VerdancySubmergedPlantItem(block.get(), new Item.Properties()));
        Verdancy.diag("PlantRegistrar.registerSubmergedPlant queued id='" + definition.id() + "'.");
        return new RegisteredSubmergedPlant(definition, block, item);
    }

    public static RegisteredEmergentPlant registerEmergentPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistrar.registerEmergentPlant start: " + definition.id());
        RegistryObject<Block> block = ModBlocks.BLOCKS.register(definition.id(), () -> new VerdancyEmergentPlantBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.WET_GRASS)));
        RegistryObject<Item> item = ModItems.ITEMS.register(definition.id(), () -> new VerdancyEmergentPlantItem(block.get(), new Item.Properties()));
        Verdancy.diag("PlantRegistrar.registerEmergentPlant queued id='" + definition.id() + "'.");
        return new RegisteredEmergentPlant(definition, block, item);
    }

    @SuppressWarnings("unchecked")
    public static RegisteredSubmergedCropPlant registerSubmergedCropPlant(PlantDefinition definition) {
        Verdancy.diag("PlantRegistrar.registerSubmergedCropPlant start: " + definition.id());
        final RegistryObject<Item>[] seedHolder = new RegistryObject[1];
        RegistryObject<Block> cropBlock = ModBlocks.BLOCKS.register(definition.id(), () -> new VerdancySubmergedCropBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WATER).noCollission().randomTicks().instabreak().sound(SoundType.WET_GRASS), () -> seedHolder[0].get(), definition.maxAge()));
        RegistryObject<Item> seedItem = ModItems.ITEMS.register(definition.id() + "_seeds", () -> new VerdancySubmergedCropSeedItem(cropBlock.get(), new Item.Properties()));
        seedHolder[0] = seedItem;
        Verdancy.diag("PlantRegistrar.registerSubmergedCropPlant queued id='" + definition.id() + "'.");
        return new RegisteredSubmergedCropPlant(definition, cropBlock, seedItem);
    }
}
