package com.kaifengcrt.exnihilosatellitium.common.machine.compressor;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

/**
 * Compressor slots. Validation lives in
 * {@link CompressorBlockEntity#canPlaceInSlot} so the menu, the item handler and
 * the machine tick use exactly one rule set.
 */
public final class CompressorInventory extends SimpleContainer {

    private final CompressorBlockEntity owner;

    public CompressorInventory(final CompressorBlockEntity owner, final int size) {
        super(size);
        this.owner = owner;
    }

    @Override
    public boolean canPlaceItem(final int slot, final ItemStack stack) {
        return this.owner.canPlaceInSlot(slot, stack);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        this.owner.setChanged();
    }
}
