package com.kaifengcrt.exnihilosatellitium.common.machine.compressor;

import com.kaifengcrt.exnihilosatellitium.ExNihiloSatellitium;
import com.kaifengcrt.exnihilosatellitium.common.compress.CompressRecipes;
import com.kaifengcrt.exnihilosatellitium.common.config.ConfigValues;
import com.kaifengcrt.exnihilosatellitium.common.machine.AutoOutputHost;
import com.kaifengcrt.exnihilosatellitium.common.machine.MachineEnergyBuffer;
import com.kaifengcrt.exnihilosatellitium.common.machine.UpgradeItem;
import com.kaifengcrt.exnihilosatellitium.common.machine.UpgradeType;
import com.kaifengcrt.exnihilosatellitium.common.machine.menu.CompressorMenu;
import com.kaifengcrt.exnihilosatellitium.platform.machine.MachineHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import com.kaifengcrt.exnihilosatellitium.platform.machine.CompressorItemHandler;
import com.kaifengcrt.exnihilosatellitium.platform.machine.MachineEnergy;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Shared block entity for the three compressors.
 *
 * <p>Input and output are two independent 5x5 buffers (24 slots per page). A
 * capacity upgrade adds one page to <em>both</em> buffers; the GUI page selector
 * switches the visible page. Every active page stays addressable by pipes and
 * hoppers, the same "pages are a view, IO is flat" rule the M10 machines use.</p>
 *
 * <p>One operation consumes <b>four</b> matching items from the input buffer and
 * inserts <b>one</b> result from the {@code compress} table into the output
 * buffer. Inputs may be split across slots; the machine aggregates by item.</p>
 */
public class CompressorBlockEntity extends BlockEntity implements MenuProvider, ContainerData,
        AutoOutputHost {

    // ------------------------------------------------------------- inventory
    /** Fuel slot (fuel compressor only). */
    public static final int FUEL_SLOT = 0;
    /** Speed upgrade slot (electric compressor only, max two items). */
    public static final int SPEED_SLOT = 1;
    /** Capacity upgrade slot (fuel max four, electric max eight). */
    public static final int CAPACITY_SLOT = 2;
    public static final int INPUT_START = 3;
    public static final int PAGE_COLS = 5;
    public static final int PAGE_ROWS = 5;
    public static final int PAGE_SLOTS = PAGE_COLS * PAGE_ROWS;
    /** Largest page count (base + eight capacity upgrades). */
    public static final int MAX_PAGES = 9;
    public static final int OUTPUT_START = INPUT_START + PAGE_SLOTS * MAX_PAGES;
    public static final int INVENTORY_SIZE = OUTPUT_START + PAGE_SLOTS * MAX_PAGES;

    // ------------------------------------------------------------ gui data
    public static final int DATA_WORK = 0;
    public static final int DATA_TICKS = 1;
    public static final int DATA_POWER = 2;
    public static final int DATA_POWER_MAX = 3;
    public static final int DATA_STATUS = 4;
    public static final int DATA_ACTIVE = 5;
    public static final int DATA_PAGES = 6;
    public static final int DATA_LIGHT = 7;
    /** Kept at the same indices as {@code MachineBlockEntity} so the output drawer is shared. */
    public static final int DATA_AUTO_OUTPUT = 8;
    public static final int DATA_OUTPUT_MASK = 9;
    public static final int DATA_COUNT = 10;

    public static final int STATUS_RUNNING = 0;
    public static final int STATUS_NO_INPUT = 1;
    public static final int STATUS_OUTPUT_FULL = 2;
    public static final int STATUS_NO_ENERGY = 3;
    public static final int STATUS_NO_FUEL = 4;
    public static final int STATUS_TOO_DARK = 5;

    public static final int FACE_DOWN = 1 << Direction.DOWN.get3DDataValue();
    public static final int ALL_FACES = 0x3F;
    private static final int EJECT_INTERVAL = 20;
    private static final int SOLAR_MIN_LIGHT = 8;

    private final CompressorPower power;
    private final CompressorInventory inventory;
    private final MachineEnergyBuffer energy;

    private int work;
    private boolean active;
    private int activeInputEnd = -1;
    private int activeOutputEnd = -1;

    /** Fuel in milli-burn-ticks (1000 = one vanilla burn tick). */
    private long burnMilli;
    private long burnTotalMilli;
    /** Fractional FE cost carried between ticks (electric). */
    private double energyDebt;

    private boolean autoOutput;
    private int outputMask = FACE_DOWN;
    private int ejectCounter;

    public CompressorBlockEntity(final BlockPos pos, final BlockState state) {
        this(com.kaifengcrt.exnihilosatellitium.registry.ModBlockEntities.COMPRESSOR.get(),
                pos, state, CompressorBlock.powerOf(state));
    }

    protected CompressorBlockEntity(final BlockEntityType<?> type, final BlockPos pos,
                                    final BlockState state, final CompressorPower power) {
        super(type, pos, state);
        this.power = power;
        this.inventory = new CompressorInventory(this, INVENTORY_SIZE);
        this.energy = power.usesEnergy()
                ? new MachineEnergyBuffer(ConfigValues.machineEnergyCapacity()) : null;
    }

    // ------------------------------------------------------------------ state

    public CompressorPower power() {
        return this.power;
    }

    public CompressorInventory getInventory() {
        return this.inventory;
    }

    public MachineEnergyBuffer getEnergyBuffer() {
        return this.energy;
    }

    public boolean isActive() {
        return this.active;
    }

    public int inputEnd() {
        return INPUT_START + PAGE_SLOTS * this.pages();
    }

    public int outputEnd() {
        return OUTPUT_START + PAGE_SLOTS * this.pages();
    }

    public int maxInputEnd() {
        return INPUT_START + PAGE_SLOTS * MAX_PAGES;
    }

    public int maxOutputEnd() {
        return OUTPUT_START + PAGE_SLOTS * MAX_PAGES;
    }

    public int pages() {
        return 1 + this.capacityCount();
    }

    public int capacityCount() {
        if (!this.power.hasUpgradeSlots()) {
            return 0;
        }
        final ItemStack stack = this.inventory.getItem(CAPACITY_SLOT);
        if (stack.isEmpty() || !(stack.getItem() instanceof UpgradeItem upgrade)
                || upgrade.type() != UpgradeType.CAPACITY) {
            return 0;
        }
        return Math.min(this.power.maxCapacity(), stack.getCount());
    }

    public int speedCount() {
        if (this.power.maxSpeed() <= 0) {
            return 0;
        }
        final ItemStack stack = this.inventory.getItem(SPEED_SLOT);
        if (stack.isEmpty() || !(stack.getItem() instanceof UpgradeItem upgrade)
                || upgrade.type() != UpgradeType.SPEED) {
            return 0;
        }
        return Math.min(this.power.maxSpeed(), stack.getCount());
    }

    /** Same diminishing stacking as the M10 machines. */
    public double speedMultiplier() {
        double multiplier = 1.0D;
        double weight = 1.0D;
        final ItemStack stack = this.inventory.getItem(SPEED_SLOT);
        if (stack.getItem() instanceof UpgradeItem upgrade && upgrade.type() == UpgradeType.SPEED) {
            for (int i = 0; i < this.speedCount(); i++) {
                multiplier += (UpgradeItem.speedMultiplier(upgrade.tier()) - 1.0D) * weight;
                weight *= 0.8D;
            }
        }
        return multiplier;
    }

    public int ticksPerOperation() {
        if (!this.power.usesEnergy()) {
            return this.power.ticksPerOperation();
        }
        return Math.max(1, (int) Math.round(this.power.ticksPerOperation() / this.speedMultiplier()));
    }

    /** FE per working tick: 1/8 of the M10 electric machine, plus the upgrade surcharge. */
    public double energyPerTick() {
        final double base = ConfigValues.machineEnergyPerTick() / 8.0D;
        return base * (1.0D + 0.25D * Math.max(0, this.speedCount() - 1));
    }

    /** Fuel per working tick in milli-burn-ticks: 1/8 of the M10 fuel machine. */
    public long burnMilliPerTick() {
        final double basePerTick = ConfigValues.machineBurnPerOperation()
                / (double) Math.max(1, ConfigValues.machineTicksPerOperation());
        return Math.max(1L, Math.round(1000.0D * basePerTick / 8.0D));
    }

    public int lightLevel() {
        return this.level == null ? 0 : this.level.getMaxLocalRawBrightness(this.worldPosition.above());
    }

    // ---------------------------------------------------------------- ticking

    public void serverTick() {
        if (this.level == null || this.level.isClientSide) {
            return;
        }
        this.trimInactivePages();
        if (this.autoOutput && ++this.ejectCounter >= EJECT_INTERVAL) {
            this.ejectCounter = 0;
            this.pushOutputs();
        }
        if (!this.canWork()) {
            this.stop();
            return;
        }
        if (!this.consumePowerPerTick()) {
            this.stop();
            return;
        }
        if (!this.active) {
            this.active = true;
            this.sync();
        }
        this.work++;
        if (this.work >= this.ticksPerOperation()) {
            this.work = 0;
            this.completeOperation();
        }
        this.setChanged();
    }

    private void stop() {
        if (this.work != 0) {
            this.work = 0;
            this.setChanged();
        }
        if (this.active) {
            this.active = false;
            this.sync();
        }
    }

    private boolean canWork() {
        if (this.findInput() == null || !this.hasOutputSpace()) {
            return false;
        }
        if (this.power.isSolar()) {
            return this.lightLevel() > SOLAR_MIN_LIGHT - 1;
        }
        if (this.power.usesEnergy()) {
            return this.energy != null && this.energy.stored() > 0;
        }
        return this.burnMilli > 0 || this.isFuelItem(this.fuelStack());
    }

    private boolean consumePowerPerTick() {
        if (this.power.isSolar()) {
            return true;
        }
        if (this.power.usesEnergy()) {
            this.energyDebt += this.energyPerTick();
            final int whole = (int) this.energyDebt;
            if (whole > 0) {
                if (this.energy == null || !this.energy.drain(whole)) {
                    // Do not let a buffer that can never pay one whole tick grow
                    // the debt forever; restart the fraction on the next attempt.
                    this.energyDebt = 0.0D;
                    return false;
                }
                this.energyDebt -= whole;
            }
            return true;
        }
        if (this.burnMilli <= 0 && !this.loadFuel()) {
            return false;
        }
        final long cost = this.burnMilliPerTick();
        if (this.burnMilli < cost && !this.loadFuel()) {
            return false;
        }
        this.burnMilli = Math.max(0L, this.burnMilli - cost);
        return true;
    }

    // ------------------------------------------------------------- operation

    /** Representative stack of an input type that currently has at least four items. */
    private ItemStack findInput() {
        for (int slot = INPUT_START; slot < this.inputEnd(); slot++) {
            final ItemStack stack = this.inventory.getItem(slot);
            if (stack.isEmpty() || CompressRecipes.ruleFor(stack) == null) {
                continue;
            }
            if (this.countMatching(stack) >= 4) {
                return stack;
            }
        }
        return null;
    }

    private int countMatching(final ItemStack prototype) {
        int total = 0;
        for (int slot = INPUT_START; slot < this.inputEnd(); slot++) {
            final ItemStack stack = this.inventory.getItem(slot);
            if (!stack.isEmpty() && ItemStack.isSameItemSameTags(stack, prototype)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private void consumeMatching(final ItemStack prototype) {
        int left = 4;
        for (int slot = INPUT_START; slot < this.inputEnd() && left > 0; slot++) {
            final ItemStack stack = this.inventory.getItem(slot);
            if (stack.isEmpty() || !ItemStack.isSameItemSameTags(stack, prototype)) {
                continue;
            }
            final int take = Math.min(left, stack.getCount());
            this.inventory.removeItem(slot, take);
            left -= take;
        }
    }

    private void completeOperation() {
        final ItemStack input = this.findInput();
        if (input == null) {
            return;
        }
        final CompressRecipes.Rule rule = CompressRecipes.ruleFor(input);
        if (rule == null) {
            return;
        }
        this.consumeMatching(input);
        final ItemStack remainder = this.insertOutput(new ItemStack(rule.result(), 1));
        if (!remainder.isEmpty() && this.level != null) {
            Block.popResource(this.level, this.worldPosition.above(), remainder);
        }
        if (this.autoOutput) {
            this.pushOutputs();
        }
        if (this.level != null) {
            this.level.playSound(null, this.worldPosition, SoundEvents.STONE_PLACE,
                    SoundSource.BLOCKS, 0.4F, 0.8F);
        }
        this.setChanged();
    }

    private boolean hasOutputSpace() {
        for (int slot = OUTPUT_START; slot < this.outputEnd(); slot++) {
            final ItemStack stack = this.inventory.getItem(slot);
            if (stack.isEmpty() || stack.getCount() < stack.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    /** Merges into the active output pages and returns what did not fit. */
    private ItemStack insertOutput(final ItemStack stack) {
        final ItemStack remaining = stack.copy();
        for (int slot = OUTPUT_START; slot < this.outputEnd(); slot++) {
            final ItemStack existing = this.inventory.getItem(slot);
            if (existing.isEmpty() || !ItemStack.isSameItemSameTags(existing, remaining)) {
                continue;
            }
            final int room = existing.getMaxStackSize() - existing.getCount();
            if (room <= 0) {
                continue;
            }
            final int moved = Math.min(room, remaining.getCount());
            existing.grow(moved);
            remaining.shrink(moved);
            this.inventory.setItem(slot, existing);
            if (remaining.isEmpty()) {
                return ItemStack.EMPTY;
            }
        }
        for (int slot = OUTPUT_START; slot < this.outputEnd(); slot++) {
            if (this.inventory.getItem(slot).isEmpty()) {
                this.inventory.setItem(slot, remaining);
                return ItemStack.EMPTY;
            }
        }
        return remaining;
    }

    // ------------------------------------------------------------------ fuel

    private ItemStack fuelStack() {
        return this.power.hasFuelSlot() ? this.inventory.getItem(FUEL_SLOT) : ItemStack.EMPTY;
    }

    private boolean isFuelItem(final ItemStack stack) {
        return !stack.isEmpty() && (net.minecraftforge.common.ForgeHooks.getBurnTime(stack, RecipeType.SMELTING) > 0
                || MachineHooks.holdsFuelFluid(stack));
    }

    private boolean loadFuel() {
        final ItemStack fuel = this.fuelStack();
        final int itemBurn = net.minecraftforge.common.ForgeHooks.getBurnTime(fuel, RecipeType.SMELTING);
        final int burnTicks;
        if (itemBurn > 0) {
            burnTicks = itemBurn;
            this.consumeItemFuel(fuel);
        } else {
            final MachineHooks.FluidFuel drained = MachineHooks.drainFuelFluid(fuel);
            if (drained == null) {
                return false;
            }
            burnTicks = drained.ticks();
            this.inventory.setItem(FUEL_SLOT, drained.container());
        }
        this.burnMilli = burnTicks * 1000L;
        this.burnTotalMilli = this.burnMilli;
        this.setChanged();
        this.pushSpentContainer();
        return true;
    }

    /** Same container handling as the M10 fuel machines (empty bucket stays in the slot). */
    private void consumeItemFuel(final ItemStack fuel) {
        final ItemStack remainder = fuel.getCraftingRemainingItem();
        fuel.shrink(1);
        final boolean slotFreed = fuel.isEmpty();
        this.inventory.setItem(FUEL_SLOT, slotFreed ? ItemStack.EMPTY : fuel);
        if (remainder.isEmpty()) {
            return;
        }
        if (slotFreed) {
            this.inventory.setItem(FUEL_SLOT, remainder);
        } else {
            final ItemStack leftover = this.insertOutput(remainder);
            if (!leftover.isEmpty() && this.level != null) {
                Block.popResource(this.level, this.worldPosition.above(), leftover);
            }
        }
    }

    // ----------------------------------------------------------- auto output

    public boolean isAutoOutput() {
        return this.autoOutput;
    }

    public int getOutputMask() {
        return this.outputMask;
    }

    public boolean outputsTo(final Direction direction) {
        return (this.outputMask & (1 << direction.get3DDataValue())) != 0;
    }

    @Override
    public void setOutputConfig(final int mask, final boolean autoOutput) {
        final int clampedMask = mask & ALL_FACES;
        final int effectiveMask = autoOutput && clampedMask == 0 ? FACE_DOWN : clampedMask;
        if (this.outputMask == effectiveMask && this.autoOutput == autoOutput) {
            return;
        }
        this.outputMask = effectiveMask;
        this.autoOutput = autoOutput;
        this.setChanged();
        if (autoOutput) {
            this.pushOutputs();
        }
    }

    private void pushOutputs() {
        if (!this.autoOutput || this.outputMask == 0 || this.level == null
                || this.level.isClientSide) {
            return;
        }
        boolean changed = false;
        for (final Direction direction : Direction.values()) {
            if (!this.outputsTo(direction)) {
                continue;
            }
            for (int slot = OUTPUT_START; slot < this.outputEnd(); slot++) {
                final ItemStack stack = this.inventory.getItem(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                final ItemStack remainder = MachineHooks.insertIntoNeighbour(this.level,
                        this.worldPosition, direction, stack.copy());
                if (remainder.getCount() == stack.getCount()) {
                    continue;
                }
                this.inventory.setItem(slot, remainder.isEmpty() ? ItemStack.EMPTY : remainder);
                changed = true;
            }
        }
        if (changed) {
            this.setChanged();
        }
        this.pushSpentContainer();
    }

    private void pushSpentContainer() {
        if (!this.power.hasFuelSlot() || !this.autoOutput || this.outputMask == 0
                || this.level == null || this.level.isClientSide) {
            return;
        }
        final ItemStack container = this.fuelStack();
        if (this.isFuelItem(container) || !MachineHooks.isEmptyFluidContainer(container)) {
            return;
        }
        for (final Direction direction : Direction.values()) {
            if (!this.outputsTo(direction)) {
                continue;
            }
            final ItemStack remainder = MachineHooks.insertIntoNeighbour(this.level,
                    this.worldPosition, direction, container.copy());
            if (remainder.getCount() == container.getCount()) {
                continue;
            }
            this.inventory.setItem(FUEL_SLOT, remainder.isEmpty() ? ItemStack.EMPTY : remainder);
            this.setChanged();
            return;
        }
    }

    // ----------------------------------------------------------- page resize

    /**
     * After a capacity upgrade is removed the pages above the new end become
     * unreachable. Merge their contents back into the live pages first; only the
     * overflow is dropped above the machine.
     */
    private void trimInactivePages() {
        final int inputEnd = this.inputEnd();
        final int outputEnd = this.outputEnd();
        final int previousInput = this.activeInputEnd;
        final int previousOutput = this.activeOutputEnd;
        this.activeInputEnd = inputEnd;
        this.activeOutputEnd = outputEnd;
        boolean changed = false;
        if (previousInput < 0 || inputEnd < previousInput) {
            // Scan to the physical end, not just the previous active end: items can
            // have been injected into a high page by NBT / a clamp while the page was
            // never live, and they must not become unreachable.
            for (int slot = inputEnd; slot < this.maxInputEnd(); slot++) {
                final ItemStack stack = this.inventory.getItem(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                this.inventory.setItem(slot, ItemStack.EMPTY);
                final ItemStack remainder = this.insertInput(stack.copy());
                if (!remainder.isEmpty() && this.level != null) {
                    Block.popResource(this.level, this.worldPosition.above(), remainder);
                }
                changed = true;
            }
        }
        if (previousOutput < 0 || outputEnd < previousOutput) {
            for (int slot = outputEnd; slot < this.maxOutputEnd(); slot++) {
                final ItemStack stack = this.inventory.getItem(slot);
                if (stack.isEmpty()) {
                    continue;
                }
                this.inventory.setItem(slot, ItemStack.EMPTY);
                final ItemStack remainder = this.insertOutput(stack.copy());
                if (!remainder.isEmpty() && this.level != null) {
                    Block.popResource(this.level, this.worldPosition.above(), remainder);
                }
                changed = true;
            }
        }
        if (changed) {
            this.setChanged();
        }
    }

    /** Merges into the active input pages (used when pages shrink). */
    private ItemStack insertInput(final ItemStack stack) {
        final ItemStack remaining = stack.copy();
        for (int slot = INPUT_START; slot < this.inputEnd(); slot++) {
            final ItemStack existing = this.inventory.getItem(slot);
            if (existing.isEmpty() || !ItemStack.isSameItemSameTags(existing, remaining)) {
                continue;
            }
            final int room = existing.getMaxStackSize() - existing.getCount();
            if (room <= 0) {
                continue;
            }
            final int moved = Math.min(room, remaining.getCount());
            existing.grow(moved);
            remaining.shrink(moved);
            this.inventory.setItem(slot, existing);
            if (remaining.isEmpty()) {
                return ItemStack.EMPTY;
            }
        }
        for (int slot = INPUT_START; slot < this.inputEnd(); slot++) {
            if (this.inventory.getItem(slot).isEmpty()) {
                this.inventory.setItem(slot, remaining);
                return ItemStack.EMPTY;
            }
        }
        return remaining;
    }

    // ------------------------------------------------------------ slot rules

    public boolean canPlaceInSlot(final int slot, final ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        if (slot >= OUTPUT_START) {
            return false;
        }
        if (slot >= INPUT_START) {
            // Slots past the active input pages are the reserved gap before the
            // output buffer; reject them so a hopper cannot park items in a page
            // that is not live yet.
            return slot < this.inputEnd() && CompressRecipes.ruleFor(stack) != null;
        }
        return switch (this.power) {
            case FUEL -> slot == FUEL_SLOT
                    ? this.isFuelItem(stack) || MachineHooks.isEmptyFluidContainer(stack)
                    : slot == CAPACITY_SLOT && isUpgrade(stack, UpgradeType.CAPACITY);
            case ELECTRIC -> slot == SPEED_SLOT
                    ? isUpgrade(stack, UpgradeType.SPEED)
                    : slot == CAPACITY_SLOT && isUpgrade(stack, UpgradeType.CAPACITY);
            case SOLAR -> false;
        };
    }

    private static boolean isUpgrade(final ItemStack stack, final UpgradeType type) {
        return stack.getItem() instanceof UpgradeItem upgrade && upgrade.type() == type;
    }

    /** Slot stack limit that depends on the tier (speed 2, capacity 4 / 8). */
    public int slotLimit(final int slot) {
        if (slot == CAPACITY_SLOT) {
            return Math.max(1, this.power.maxCapacity());
        }
        if (slot == SPEED_SLOT) {
            return Math.max(1, this.power.maxSpeed());
        }
        return 64;
    }

    // ------------------------------------------------------------- container

    @Override
    public Component getDisplayName() {
        return this.getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(final int id, final Inventory playerInventory,
                                            final Player player) {
        return new CompressorMenu(id, playerInventory, this);
    }

    @Override
    public boolean stillValid(final Player player) {
        if (this.level == null || this.level.getBlockEntity(this.worldPosition) != this) {
            return false;
        }
        return player.distanceToSqr(this.worldPosition.getX() + 0.5D,
                this.worldPosition.getY() + 0.5D, this.worldPosition.getZ() + 0.5D) <= 64.0D;
    }

    public int currentStatus() {
        if (this.findInput() == null) {
            return STATUS_NO_INPUT;
        }
        if (!this.hasOutputSpace()) {
            return STATUS_OUTPUT_FULL;
        }
        if (this.power.isSolar()) {
            return this.lightLevel() >= SOLAR_MIN_LIGHT ? STATUS_RUNNING : STATUS_TOO_DARK;
        }
        if (this.power.usesEnergy()) {
            return this.energy == null || this.energy.stored() <= 0
                    ? STATUS_NO_ENERGY : STATUS_RUNNING;
        }
        return this.burnMilli > 0 || this.isFuelItem(this.fuelStack())
                ? STATUS_RUNNING : STATUS_NO_FUEL;
    }

    @Override
    public int get(final int index) {
        return switch (index) {
            case DATA_WORK -> this.work;
            case DATA_TICKS -> this.ticksPerOperation();
            case DATA_POWER -> this.power.usesEnergy()
                    ? (this.energy == null ? 0 : this.energy.stored())
                    : this.power.isSolar() ? this.lightLevel() : (int) (this.burnMilli / 1000L);
            case DATA_POWER_MAX -> this.power.usesEnergy()
                    ? (this.energy == null ? 0 : this.energy.capacity())
                    : this.power.isSolar() ? 15 : (int) (this.burnTotalMilli / 1000L);
            case DATA_STATUS -> this.currentStatus();
            case DATA_ACTIVE -> this.active ? 1 : 0;
            case DATA_PAGES -> this.pages();
            case DATA_LIGHT -> this.lightLevel();
            case DATA_AUTO_OUTPUT -> this.autoOutput ? 1 : 0;
            case DATA_OUTPUT_MASK -> this.outputMask;
            default -> 0;
        };
    }

    @Override
    public void set(final int index, final int value) {
        // Read-only container data: the server owns every value.
    }

    @Override
    public int getCount() {
        return DATA_COUNT;
    }

    // ------------------------------------------------------------ capabilities

    private LazyOptional<IItemHandler> itemHandler = LazyOptional.empty();
    private LazyOptional<IEnergyStorage> energyHandler = LazyOptional.empty();

    @Override
    public <T> LazyOptional<T> getCapability(final Capability<T> capability,
                                             @Nullable final net.minecraft.core.Direction side) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            if (!this.itemHandler.isPresent()) {
                this.itemHandler = LazyOptional.of(() -> new CompressorItemHandler(this));
            }
            return this.itemHandler.cast();
        }
        if (capability == ForgeCapabilities.ENERGY && this.energy != null) {
            if (!this.energyHandler.isPresent()) {
                this.energyHandler = LazyOptional.of(() -> new MachineEnergy(this.energy));
            }
            return this.energyHandler.cast();
        }
        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        this.itemHandler.invalidate();
        this.energyHandler.invalidate();
    }

    // ------------------------------------------------------------- save/load

    @Override
    protected void saveAdditional(final CompoundTag tag) {
        super.saveAdditional(tag);
        final ListTag items = new ListTag();
        for (int slot = 0; slot < this.inventory.getContainerSize(); slot++) {
            final ItemStack stack = this.inventory.getItem(slot);
            if (!stack.isEmpty()) {
                final CompoundTag entry = stack.save(new CompoundTag());
                // 435 physical slots do not fit a byte; use a short so every page
                // survives a save/load round-trip.
                entry.putShort("Slot", (short) slot);
                items.add(entry);
            }
        }
        tag.put("Items", items);
        tag.putInt("Layout", 2);
        tag.putInt("Work", this.work);
        tag.putBoolean("Active", this.active);
        tag.putLong("BurnMilli", this.burnMilli);
        tag.putLong("BurnTotalMilli", this.burnTotalMilli);
        tag.putDouble("EnergyDebt", this.energyDebt);
        tag.putBoolean("AutoOutput", this.autoOutput);
        tag.putInt("OutputMask", this.outputMask);
        if (this.energy != null) {
            tag.putInt("Energy", this.energy.stored());
        }
    }

    @Override
    public void load(final CompoundTag tag) {
        super.load(tag);
        for (int slot = 0; slot < this.inventory.getContainerSize(); slot++) {
            this.inventory.setItem(slot, ItemStack.EMPTY);
        }
        final ListTag items = tag.getList("Items", Tag.TAG_COMPOUND);
        final boolean legacy = tag.getInt("Layout") < 2;
        for (int i = 0; i < items.size(); i++) {
            final CompoundTag entry = items.getCompound(i);
            // Tolerate byte slots written by /data merge; our own saves use shorts.
            int slot = entry.contains("Slot", Tag.TAG_SHORT)
                    ? entry.getShort("Slot") & 0xFFFF
                    : entry.getByte("Slot") & 255;
            if (legacy) {
                slot = migrateLegacySlot(slot);
            }
            if (slot >= 0 && slot < this.inventory.getContainerSize()) {
                this.inventory.setItem(slot, ItemStack.of(entry));
            }
        }
        this.work = tag.getInt("Work");
        this.active = tag.getBoolean("Active");
        this.burnMilli = tag.getLong("BurnMilli");
        this.burnTotalMilli = tag.getLong("BurnTotalMilli");
        this.energyDebt = tag.getDouble("EnergyDebt");
        this.autoOutput = tag.getBoolean("AutoOutput");
        this.outputMask = tag.contains("OutputMask") ? tag.getInt("OutputMask") & ALL_FACES : FACE_DOWN;
        if (this.energy != null) {
            this.energy.setStored(tag.getInt("Energy"));
        }
    }

    /**
     * Maps the old 5x5 / 24-slot page layout (output at 219) to the 5x5 /
     * 25-slot layout (output at 228). Save files without a Layout tag are from
     * the first compressor build; the slots are remapped once on load.
     */
    private static int migrateLegacySlot(final int oldSlot) {
        final int legacyInputStart = 3;
        final int legacyOutputStart = 219;
        final int legacyPageSlots = 24;
        if (oldSlot < legacyInputStart) {
            return oldSlot;
        }
        final int base = oldSlot >= legacyOutputStart ? legacyOutputStart : legacyInputStart;
        final int relative = oldSlot - base;
        final int page = relative / legacyPageSlots;
        final int position = relative % legacyPageSlots;
        final int newBase = base == legacyOutputStart ? OUTPUT_START : INPUT_START;
        // Pages are flat buffers, not coordinate grids: keep the page and the
        // slot order, drop the old 5x5 row/column shape.
        return newBase + page * PAGE_SLOTS + position;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void sync() {
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(),
                    this.getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** Static access for the menu: the block's power tier. */
    public static CompressorPower powerOf(final BlockState state) {
        return state.getBlock() instanceof CompressorBlock compressor
                ? compressor.power() : CompressorPower.SOLAR;
    }
}
