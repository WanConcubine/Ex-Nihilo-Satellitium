package com.kaifengcrt.exnihilosatellitium.platform.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * The machine entity's only door to Forge item capabilities.
 *
 * <p>{@code MachineBlockEntity} pushes output through this facade instead of
 * touching capabilities / {@code ItemHandlerHelper} itself, so the core state
 * machine stays free of platform imports.</p>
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
        final net.minecraft.world.level.block.entity.BlockEntity neighbour =
                level.getBlockEntity(pos.relative(face));
        final IItemHandler target = neighbour == null ? null
                : neighbour.getCapability(ForgeCapabilities.ITEM_HANDLER, face.getOpposite())
                        .orElse(null);
        if (target == null) {
            return stack;
        }
        return ItemHandlerHelper.insertItemStacked(target, stack, false);
    }

    /** Energy stored in an item stack (DE modular tools, capacitors, ...). */
    public static int getItemEnergy(final ItemStack stack) {
        return stack.getCapability(ForgeCapabilities.ENERGY)
                .map(IEnergyStorage::getEnergyStored).orElse(0);
    }

    /** Extracts up to {@code amount} FE/OP from an item stack; returns the extracted amount. */
    public static int extractItemEnergy(final ItemStack stack, final int amount) {
        return stack.getCapability(ForgeCapabilities.ENERGY)
                .map(storage -> storage.extractEnergy(amount, false)).orElse(0);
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
        final LazyOptional<IFluidHandlerItem> optional =
                stack.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM);
        final IFluidHandlerItem handler = optional.orElse(null);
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
