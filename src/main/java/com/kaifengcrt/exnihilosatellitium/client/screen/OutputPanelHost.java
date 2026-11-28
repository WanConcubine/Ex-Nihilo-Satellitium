package com.kaifengcrt.exnihilosatellitium.client.screen;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.inventory.ContainerData;

/**
 * What the inline auto-output panel needs from its screen: the GUI origin, the
 * screen height, a way to add widgets, and the machine's synced data/position.
 *
 * <p>1.20.1 has no GUI-layer stack, so the panel is drawn by the machine screen
 * itself. The interface lets both the M10 screens (through
 * {@link AbstractMachineScreen}) and the compressor screen host the same panel
 * without duplicating it.</p>
 */
public interface OutputPanelHost {

    int guiLeft();

    int guiTop();

    int height();

    Direction playerFacing();

    <W extends AbstractWidget> W addMachineWidget(W widget);

    Font getFont();

    ContainerData data();

    BlockPos outputPos();
}
