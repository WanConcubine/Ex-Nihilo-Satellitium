package com.kaifengcrt.exnihilosatellitium.platform.machine;

import com.kaifengcrt.exnihilosatellitium.common.machine.compressor.CompressorBlockEntity;
import com.kaifengcrt.exnihilosatellitium.common.machine.compressor.CompressorInventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * Pipe/hopper view of a compressor: all live input and output slots are one flat
 * list; insertion follows the slot rules, extraction is limited to outputs.
 */
public final class CompressorItemHandler implements IItemHandlerModifiable {

    private final CompressorBlockEntity owner;
    private final CompressorInventory inventory;

    public CompressorItemHandler(final CompressorBlockEntity owner) {
        this.owner = owner;
        this.inventory = owner.getInventory();
    }

    @Override
    public int getSlots() {
        return this.owner.outputEnd();
    }

    @Override
    public ItemStack getStackInSlot(final int slot) {
        return slot < 0 || slot >= this.getSlots() ? ItemStack.EMPTY : this.inventory.getItem(slot);
    }

    @Override
    public void setStackInSlot(final int slot, final ItemStack stack) {
        if (slot >= 0 && slot < this.getSlots()) {
            this.inventory.setItem(slot, stack);
        }
    }

    @Override
    public int getSlotLimit(final int slot) {
        if (slot < 0 || slot >= this.getSlots()) {
            return 0;
        }
        return this.owner.slotLimit(slot);
    }

    @Override
    public boolean isItemValid(final int slot, final ItemStack stack) {
        return slot >= 0 && slot < this.getSlots() && this.inventory.canPlaceItem(slot, stack);
    }

    @Override
    public ItemStack insertItem(final int slot, final ItemStack stack, final boolean simulate) {
        if (stack.isEmpty() || !this.isItemValid(slot, stack)) {
            return stack;
        }
        final ItemStack existing = this.inventory.getItem(slot);
        final int limit = Math.min(this.getSlotLimit(slot), stack.getMaxStackSize());
        if (existing.isEmpty()) {
            final int moved = Math.min(limit, stack.getCount());
            if (!simulate) {
                this.inventory.setItem(slot, stack.copyWithCount(moved));
            }
            return moved >= stack.getCount() ? ItemStack.EMPTY
                    : stack.copyWithCount(stack.getCount() - moved);
        }
        if (!ItemStack.isSameItemSameComponents(existing, stack)) {
            return stack;
        }
        final int room = limit - existing.getCount();
        if (room <= 0) {
            return stack;
        }
        final int moved = Math.min(room, stack.getCount());
        if (!simulate) {
            existing.grow(moved);
            this.inventory.setItem(slot, existing);
        }
        return moved >= stack.getCount() ? ItemStack.EMPTY
                : stack.copyWithCount(stack.getCount() - moved);
    }

    @Override
    public ItemStack extractItem(final int slot, final int amount, final boolean simulate) {
        if (amount <= 0 || slot < CompressorBlockEntity.OUTPUT_START
                || slot >= this.owner.outputEnd()) {
            return ItemStack.EMPTY;
        }
        final ItemStack existing = this.inventory.getItem(slot);
        if (existing.isEmpty()) {
            return ItemStack.EMPTY;
        }
        final int moved = Math.min(amount, existing.getCount());
        final ItemStack result = existing.copyWithCount(moved);
        if (!simulate) {
            existing.shrink(moved);
            this.inventory.setItem(slot, existing.isEmpty() ? ItemStack.EMPTY : existing);
        }
        return result;
    }
}
