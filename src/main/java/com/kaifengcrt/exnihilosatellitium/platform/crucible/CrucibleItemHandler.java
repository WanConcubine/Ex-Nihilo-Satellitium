package com.kaifengcrt.exnihilosatellitium.platform.crucible;

import com.kaifengcrt.exnihilosatellitium.common.blockentity.CrucibleBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

/**
 * Pipe/hopper view of a crucible (Forge 1.20.1): slot 0 accepts meltable blocks
 * directly into the melt queue. Inserted items are consumed immediately, so the
 * slot itself never stores a stack; extraction is not supported.
 */
public final class CrucibleItemHandler implements IItemHandler {

    public static final int INPUT = 0;
    public static final int SLOTS = 1;

    private final CrucibleBlockEntity crucible;

    public CrucibleItemHandler(final CrucibleBlockEntity crucible) {
        this.crucible = crucible;
    }

    @Override
    public int getSlots() {
        return SLOTS;
    }

    @Override
    public ItemStack getStackInSlot(final int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack insertItem(final int slot, final ItemStack stack, final boolean simulate) {
        if (slot != INPUT || stack.isEmpty()) {
            return stack;
        }
        final int accepted = this.crucible.insertMeltable(stack, stack.getCount(), simulate);
        if (accepted <= 0) {
            return stack;
        }
        final ItemStack remainder = stack.copy();
        remainder.shrink(accepted);
        return remainder;
    }

    @Override
    public ItemStack extractItem(final int slot, final int amount, final boolean simulate) {
        return ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(final int slot) {
        return 64;
    }

    @Override
    public boolean isItemValid(final int slot, final ItemStack stack) {
        return slot == INPUT && this.crucible.canInsertMeltable(stack);
    }
}
