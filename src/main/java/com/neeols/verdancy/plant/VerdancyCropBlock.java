package com.neeols.verdancy.plant;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.CropBlock;

import java.util.function.Supplier;

public class VerdancyCropBlock extends CropBlock {

    private final Supplier<Item> seedItemSupplier;
    private final int maxAge;

    public VerdancyCropBlock(Properties properties, Supplier<Item> seedItemSupplier, int maxAge) {
        super(properties);
        this.seedItemSupplier = seedItemSupplier;
        this.maxAge = maxAge;
    }

    @Override
    protected Item getBaseSeedId() {
        return this.seedItemSupplier.get();
    }

    @Override
    public int getMaxAge() {
        return this.maxAge;
    }
}