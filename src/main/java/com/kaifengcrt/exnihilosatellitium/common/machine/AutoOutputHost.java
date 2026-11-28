package com.kaifengcrt.exnihilosatellitium.common.machine;

import net.minecraft.world.entity.player.Player;

/**
 * A block entity that accepts the auto-output configuration from the machine
 * drawer. Both the sieve/hammer machines and the compressors implement it, so
 * the network handler and the drawer do not care which machine opened them.
 */
public interface AutoOutputHost {

    /** Same 8 block reach check as the open container menu. */
    boolean stillValid(Player player);

    /** Stores the absolute switch + face mask; enabling pushes buffered items at once. */
    void setOutputConfig(int mask, boolean autoOutput);
}
