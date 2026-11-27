package com.kaifengcrt.exnihilosatellitium.common.machine.compressor;

/**
 * How a compressor pays for its work.
 *
 * <ul>
 *   <li>{@link #FUEL} burns furnace fuel (1/8 of the fuel machine's per-tick
 *       rate) and accepts four capacity upgrades;</li>
 *   <li>{@link #ELECTRIC} drains FE (1/8 of the electric machine's per-tick
 *       rate), accepts two speed upgrades and eight capacity upgrades;</li>
 *   <li>{@link #SOLAR} is free but needs light level above 7 and takes four
 *       seconds; no upgrades at all.</li>
 * </ul>
 */
public enum CompressorPower {
    FUEL(4, 0, 20),
    ELECTRIC(8, 2, 20),
    SOLAR(0, 0, 80);

    private final int maxCapacity;
    private final int maxSpeed;
    private final int ticksPerOperation;

    CompressorPower(final int maxCapacity, final int maxSpeed, final int ticksPerOperation) {
        this.maxCapacity = maxCapacity;
        this.maxSpeed = maxSpeed;
        this.ticksPerOperation = ticksPerOperation;
    }

    /** Capacity upgrades this tier accepts (each adds one input + output page). */
    public int maxCapacity() {
        return this.maxCapacity;
    }

    /** Speed upgrades this tier accepts (stacked in one slot). */
    public int maxSpeed() {
        return this.maxSpeed;
    }

    public int ticksPerOperation() {
        return this.ticksPerOperation;
    }

    public boolean hasFuelSlot() {
        return this == FUEL;
    }

    public boolean hasUpgradeSlots() {
        return this != SOLAR;
    }

    public boolean usesEnergy() {
        return this == ELECTRIC;
    }

    public boolean isSolar() {
        return this == SOLAR;
    }
}
