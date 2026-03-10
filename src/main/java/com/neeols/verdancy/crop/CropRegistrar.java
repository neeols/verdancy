package com.neeols.verdancy.crop;

import com.neeols.verdancy.registry.ModBlocks;
import com.neeols.verdancy.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.RegistryObject;

public final class CropRegistrar {
    private CropRegistrar() {}

    public static RegisteredSpecialCrop register(SpecialCropDefinition definition) {
        if (definition.kind() == CropKind.TREE_CROP || definition.kind() == CropKind.TALL_CROP) {
            throw new IllegalArgumentException("Tree crops and tall crops are disabled in this functional revert patch: " + definition.id());
        }

        RegistryObject<Block> block = ModBlocks.BLOCKS.register(definition.id(), () -> switch (definition.kind()) {
            case SURFACE_CROP -> new VerdancySurfaceCropBlock(definition,
                    BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.CROP).noOcclusion());
            case GOURD_CROP -> new VerdancyGourdCropBlock(definition,
                    BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.CROP).noOcclusion());
            default -> throw new IllegalArgumentException("Unsupported crop kind: " + definition.kind());
        });

        RegistryObject<Item> seedItem = ModItems.ITEMS.register(definition.id() + "_seeds",
                () -> new SpecialCropSeedItem(block.get(), new Item.Properties()));

        return new RegisteredSpecialCrop(definition, block, seedItem);
    }
}
