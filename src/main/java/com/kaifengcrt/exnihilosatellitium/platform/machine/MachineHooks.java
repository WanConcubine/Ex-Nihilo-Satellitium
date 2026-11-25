package com.kaifengcrt.exnihilosatellitium.platform.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The machine entity's only door to NeoForge item capabilities.
 *
 * <p>{@code MachineBlockEntity} pushes output through this facade instead of
 * touching {@code Capabilities} / {@code ItemHandlerHelper} itself, so the core
 * state machine stays free of platform imports. 1.20.1 only rewrites this file
 * (Forge capabilities + {@code LazyOptional}).</p>
 */
public final class MachineHooks {

    private MachineHooks() {
    }

    /**
     * Inserts into the inventory behind one face of the machine.
     *
     * @return the leftover that the neighbour refused; equal to {@code stack}
     *         when there is no inventory there
     */
    public static ItemStack insertIntoNeighbour(final Level level, final BlockPos pos,
                                                final Direction face, final ItemStack stack) {
        final IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK,
                pos.relative(face), face.getOpposite());
        if (target == null) {
            return stack;
        }
        return ItemHandlerHelper.insertItemStacked(target, stack, false);
    }

    /** Energy stored in an item stack (DE modular tools, capacitors, ...). */
    public static int getItemEnergy(final ItemStack stack) {
        final IEnergyStorage storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        return storage == null ? 0 : storage.getEnergyStored();
    }

    /** Extracts up to {@code amount} FE/OP from an item stack; returns the extracted amount. */
    public static int extractItemEnergy(final ItemStack stack, final int amount) {
        final IEnergyStorage storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        return storage == null ? 0 : storage.extractEnergy(amount, false);
    }

    /**
     * True when the stack is a container that currently holds nothing: the empty
     * bucket a fuel machine gets back, our porcelain bucket, another mod's empty
     * tank. The fuel slot keeps such leftovers (like a furnace does) and auto
     * output may push them out, so the check has to work for any modded container
     * without naming its items.
     *
     * <p>Vanilla's empty bucket is a plain {@link net.minecraft.world.item.Item}
     * without a fluid handler ({@code water_bucket} / {@code lava_bucket} are the
     * {@code BucketItem} subclasses that get one), hence the explicit check.</p>
     */
    public static boolean isEmptyFluidContainer(final ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        if (stack.is(Items.BUCKET)) {
            return true;
        }
        final IFluidHandlerItem handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null || handler.getTanks() <= 0) {
            return false;
        }
        for (int tank = 0; tank < handler.getTanks(); tank++) {
            if (!handler.getFluidInTank(tank).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
