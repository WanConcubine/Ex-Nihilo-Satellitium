package com.kaifengcrt.exnihilosatellitium.common.machine.menu;

import com.kaifengcrt.exnihilosatellitium.common.machine.compressor.CompressorBlockEntity;
import com.kaifengcrt.exnihilosatellitium.common.machine.compressor.CompressorPower;
import com.kaifengcrt.exnihilosatellitium.registry.ModMenuTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Menu of the three compressors.
 *
 * <p>One page shows 5x5 input slots on the left and 5x5 output slots on the
 * right. The page selector is local to the menu; pipes and hoppers see all
 * active pages through the block entity. Fuel / speed / capacity slots sit in a
 * single row under the grids (solar has none).</p>
 */
public final class CompressorMenu extends AbstractContainerMenu {

    public static final int INPUT_X = 8;
    public static final int OUTPUT_X = 134;
    public static final int GRID_Y = 14;
        public static final int INVENTORY_Y = 148;
    public static final int HOTBAR_Y = 202;
    public static final int IMAGE_WIDTH = 232;
    public static final int IMAGE_HEIGHT = 228;

    private final CompressorBlockEntity owner;
    private final Container machine;
    private final ContainerData data;
    private final CompressorPower power;
    private final PagedOutputContainer inputView;
    private final PagedOutputContainer outputView;
    private final int machineSlotCount;
    /** Current page; the server owns the value and clients mirror it. */
    private int page;

    public CompressorMenu(final int id, final Inventory playerInventory,
                          final CompressorBlockEntity owner) {
        this(id, playerInventory, owner,
                owner != null ? owner.power() : CompressorPower.SOLAR);
    }

    private CompressorMenu(final int id, final Inventory playerInventory,
                           final CompressorBlockEntity owner, final CompressorPower power) {
        super(ModMenuTypes.COMPRESSOR.get(), id);
        this.owner = owner;
        this.power = power;
        this.machine = owner != null ? owner.getInventory()
                : new SimpleContainer(CompressorBlockEntity.INVENTORY_SIZE);
        this.data = playerInventory.player.level().isClientSide
                ? new SimpleContainerData(CompressorBlockEntity.DATA_COUNT)
                : (owner != null ? owner : new SimpleContainerData(CompressorBlockEntity.DATA_COUNT));
        this.inputView = new PagedOutputContainer(this.machine,
                CompressorBlockEntity.INPUT_START, CompressorBlockEntity.PAGE_SLOTS, this::page);
        this.outputView = new PagedOutputContainer(this.machine,
                CompressorBlockEntity.OUTPUT_START, CompressorBlockEntity.PAGE_SLOTS, this::page);

        int count = 0;
        if (power == CompressorPower.FUEL) {
            this.addSlot(new CompressorSlot(this.machine, CompressorBlockEntity.FUEL_SLOT,
                    8, 108, this));
            count++;
            this.addSlot(new CompressorSlot(this.machine, CompressorBlockEntity.CAPACITY_SLOT,
                    30, 108, this));
            count++;
        } else if (power == CompressorPower.ELECTRIC) {
            this.addSlot(new CompressorSlot(this.machine, CompressorBlockEntity.SPEED_SLOT,
                    8, 108, this));
            count++;
            this.addSlot(new CompressorSlot(this.machine, CompressorBlockEntity.CAPACITY_SLOT,
                    30, 108, this));
            count++;
        }

        for (int row = 0; row < CompressorBlockEntity.PAGE_ROWS; row++) {
            for (int column = 0; column < CompressorBlockEntity.PAGE_COLS; column++) {
                this.addSlot(new CompressorSlot(this.inputView, row * CompressorBlockEntity.PAGE_COLS + column,
                        INPUT_X + column * 18, GRID_Y + row * 18, this));
                count++;
            }
        }
        for (int row = 0; row < CompressorBlockEntity.PAGE_ROWS; row++) {
            for (int column = 0; column < CompressorBlockEntity.PAGE_COLS; column++) {
                this.addSlot(new CompressorSlot(this.outputView, row * CompressorBlockEntity.PAGE_COLS + column,
                        OUTPUT_X + column * 18, GRID_Y + row * 18, this));
                count++;
            }
        }
        this.machineSlotCount = count;

        this.addDataSlots(this.data);

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                this.addSlot(new Slot(playerInventory, column + row * 9 + 9,
                        35 + column * 18, INVENTORY_Y + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            this.addSlot(new Slot(playerInventory, column, 35 + column * 18, HOTBAR_Y));
        }
    }

    private record ClientContext(CompressorBlockEntity owner, CompressorPower power) {
    }

    /** Network factory: the block position is the only data needed. */
    public CompressorMenu(final int id, final Inventory playerInventory,
                          final RegistryFriendlyByteBuf buffer) {
        this(id, playerInventory, clientContext(playerInventory, buffer));
    }

    private CompressorMenu(final int id, final Inventory playerInventory,
                           final ClientContext context) {
        this(id, playerInventory, context.owner(), context.power());
    }

    private static ClientContext clientContext(final Inventory inventory,
                                               final RegistryFriendlyByteBuf buffer) {
        if (buffer == null) {
            return new ClientContext(null, CompressorPower.SOLAR);
        }
        final BlockPos pos = buffer.readBlockPos();
        final var be = inventory.player.level().getBlockEntity(pos);
        if (be instanceof CompressorBlockEntity compressor) {
            return new ClientContext(compressor, compressor.power());
        }
        return new ClientContext(null, com.kaifengcrt.exnihilosatellitium.common.machine.compressor
                .CompressorBlock.powerOf(inventory.player.level().getBlockState(pos)));
    }

    public CompressorBlockEntity owner() {
        return this.owner;
    }

    public ContainerData data() {
        return this.data;
    }

    public CompressorPower power() {
        return this.power;
    }

    /** Menu index of the first input slot (controls are added before it). */
    public int firstInputSlot() {
        return this.power.hasUpgradeSlots() ? 2 : 0;
    }

    /**
     * Hint for an empty slot. Input/output slot indices are page-relative, so
     * they collide with the physical 0/1/2 control indices; identify the slot
     * by its container instead of its index.
     */
    public String hintFor(final Slot slot) {
        if (slot.container == this.machine) {
            if (slot.index == CompressorBlockEntity.FUEL_SLOT && this.power.hasFuelSlot()) {
                return "gui.exnihilosatellitium.slot.fuel";
            }
            if (slot.index == CompressorBlockEntity.SPEED_SLOT && this.power == CompressorPower.ELECTRIC) {
                return "gui.exnihilosatellitium.slot.speed";
            }
            if (slot.index == CompressorBlockEntity.CAPACITY_SLOT && this.power.hasUpgradeSlots()) {
                return "gui.exnihilosatellitium.slot.capacity";
            }
            return null;
        }
        if (slot.container == this.inputView) {
            return "gui.exnihilosatellitium.compressor.input";
        }
        if (slot.container == this.outputView) {
            return "gui.exnihilosatellitium.compressor.output";
        }
        return null;
    }

    public int machineSlotCount() {
        return this.machineSlotCount;
    }

    public int pages() {
        if (this.owner != null) {
            return this.owner.pages();
        }
        return Math.max(1, this.data.get(CompressorBlockEntity.DATA_PAGES));
    }

    public int page() {
        final int max = Math.max(0, this.pages() - 1);
        if (this.page < 0) {
            this.page = 0;
        } else if (this.page > max) {
            this.page = max;
        }
        return this.page;
    }

    public void setPage(final int page) {
        this.page = Math.max(0, Math.min(page, Math.max(0, this.pages() - 1)));
    }

    @Override
    public boolean clickMenuButton(final Player player, final int id) {
        if (this.owner == null || !this.owner.stillValid(player)) {
            return false;
        }
        if (id < 0 || id >= this.pages()) {
            return false;
        }
        this.page = id;
        this.sendAllDataToRemote();
        return true;
    }

    @Override
    public boolean stillValid(final Player player) {
        return this.owner == null || this.owner.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(final Player player, final int index) {
        final Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        final ItemStack stack = slot.getItem();
        final ItemStack copy = stack.copy();
        if (index < this.machineSlotCount) {
            if (!this.moveItemStackTo(stack, this.machineSlotCount, this.slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (!this.moveItemStackTo(stack, 0, this.machineSlotCount, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return copy;
    }

    /**
     * Slot that enforces the block entity's placement rules and the per-tier
     * stack limits (speed 2, capacity 4 / 8).
     */
    private static final class CompressorSlot extends Slot {

        private final CompressorMenu menu;

        private CompressorSlot(final Container container, final int slot, final int x, final int y,
                               final CompressorMenu menu) {
            super(container, slot, x, y);
            this.menu = menu;
        }

        @Override
        public boolean mayPlace(final ItemStack stack) {
            return this.container.canPlaceItem(this.getContainerSlot(), stack);
        }

        @Override
        public int getMaxStackSize(final ItemStack stack) {
            if (this.container instanceof com.kaifengcrt.exnihilosatellitium.common.machine.compressor.CompressorInventory
                    && this.menu.owner != null) {
                return this.menu.owner.slotLimit(this.getContainerSlot());
            }
            return super.getMaxStackSize(stack);
        }
    }
}
