package com.kaifengcrt.exnihilosatellitium.client.screen;

import com.kaifengcrt.exnihilosatellitium.ExNihiloSatellitium;
import com.kaifengcrt.exnihilosatellitium.common.machine.compressor.CompressorBlockEntity;
import com.kaifengcrt.exnihilosatellitium.common.machine.menu.CompressorMenu;
import com.kaifengcrt.exnihilosatellitium.registry.ModItems;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Compressor screen: 5x5 input and output grids, a page selector, a power gauge
 * (FE / fuel / light) and the inline auto-output panel.
 *
 * <p>Uses the vanilla slot sprite and the shared M10 arrow/gauge textures;
 * the arrow sits between the two 5x5 buffers. 1.20.1 has no GUI layer, so the auto-output configuration is the shared inline
 * {@link MachineOutputPanel} hosted by this screen.</p>
 */
public class CompressorScreen extends AbstractContainerScreen<CompressorMenu>
        implements OutputPanelHost {

    private static final ResourceLocation INVENTORY =
            new ResourceLocation("minecraft", "textures/gui/container/inventory.png");
    private static final ResourceLocation ARROW_TRACK = gui("arrow_track");
    private static final ResourceLocation ARROW_FILL = gui("arrow_fill");
    private static final ResourceLocation ENERGY_FILL = gui("energy_fill");
    private static final ResourceLocation ENERGY_ICON = gui("energy_icon");
    private static final ResourceLocation FUEL_FILL = gui("fuel_fill");
    private static final ResourceLocation FUEL_ICON = gui("fuel_icon");
    private static final ResourceLocation SOLAR_FILL = gui("solar_fill");
    private static final ResourceLocation SOLAR_ICON = gui("solar_icon");

    private static final int GAUGE_X = 111;
    private static final int GAUGE_Y = 48;
    private static final int GAUGE_W = 10;
    private static final int GAUGE_H = 44;
    private static final int GAUGE_ICON_X = 112;
    private static final int GAUGE_ICON_Y = 66;
    private static final int PROGRESS_X = 104;
    private static final int PROGRESS_Y = 26;
    private static final int PROGRESS_W = 24;
    private static final int PROGRESS_H = 16;
    private static final int PAGE_PREV_X = 134;
    private static final int PAGE_NEXT_X = 190;
    private static final int PAGE_Y = 108;
    private static final int PAGE_BUTTON_W = 12;
    private static final int PAGE_BUTTON_H = 14;

    private static ResourceLocation gui(final String name) {
        return new ResourceLocation(ExNihiloSatellitium.MOD_ID, "textures/gui/" + name + ".png");
    }

    private final MachineOutputPanel outputPanel;
    private Button prevPageButton;
    private Button nextPageButton;

    public CompressorScreen(final CompressorMenu menu, final Inventory playerInventory,
                            final Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = CompressorMenu.IMAGE_WIDTH;
        this.imageHeight = CompressorMenu.IMAGE_HEIGHT;
        this.titleLabelX = 8;
        this.titleLabelY = 4;
        this.inventoryLabelX = 35;
        this.inventoryLabelY = 138;
        this.outputPanel = new MachineOutputPanel(this);
    }

    @Override
    protected void init() {
        super.init();
        this.outputPanel.init();
        this.prevPageButton = this.addRenderableWidget(Button
                .builder(Component.literal("<"), button -> this.turnPage(-1))
                .bounds(this.leftPos + PAGE_PREV_X, this.topPos + PAGE_Y,
                        PAGE_BUTTON_W, PAGE_BUTTON_H)
                .build());
        this.prevPageButton.setTooltip(Tooltip.create(
                Component.translatable("gui.exnihilosatellitium.page.prev")));
        this.nextPageButton = this.addRenderableWidget(Button
                .builder(Component.literal(">"), button -> this.turnPage(1))
                .bounds(this.leftPos + PAGE_NEXT_X, this.topPos + PAGE_Y,
                        PAGE_BUTTON_W, PAGE_BUTTON_H)
                .build());
        this.nextPageButton.setTooltip(Tooltip.create(
                Component.translatable("gui.exnihilosatellitium.page.next")));
    }

    private void turnPage(final int delta) {
        final int target = this.menu.page() + delta;
        if (target < 0 || target >= this.menu.pages()) {
            return;
        }
        this.menu.setPage(target);
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, target);
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.outputPanel.tick();
    }

    @Override
    protected void renderBg(final GuiGraphics graphics, final float partialTick,
                            final int mouseX, final int mouseY) {
        this.renderBackground(graphics);
        this.drawPanel(graphics);
        for (final Slot slot : this.menu.slots) {
            graphics.blit(INVENTORY, this.leftPos + slot.x - 1, this.topPos + slot.y - 1,
                    7, 83, 18, 18);
        }
        this.drawSlotGhosts(graphics);
        this.drawGauge(graphics);
        this.drawProgress(graphics);
        if (this.menu.pages() > 1) {
            graphics.drawCenteredString(this.font,
                    Component.translatable("gui.exnihilosatellitium.page.label",
                            this.menu.page() + 1, this.menu.pages()),
                    this.leftPos + (PAGE_PREV_X + PAGE_BUTTON_W + PAGE_NEXT_X) / 2,
                    this.topPos + PAGE_Y + 3, 0x404040);
        }
        this.drawLabels(graphics);
        this.outputPanel.renderBackground(graphics);
    }

    private void drawLabels(final GuiGraphics graphics) {
        final int status = this.menu.data().get(CompressorBlockEntity.DATA_STATUS);
        final Component text = switch (status) {
            case CompressorBlockEntity.STATUS_NO_INPUT ->
                    Component.translatable("gui.exnihilosatellitium.status.no_input");
            case CompressorBlockEntity.STATUS_OUTPUT_FULL ->
                    Component.translatable("gui.exnihilosatellitium.status.output_full");
            case CompressorBlockEntity.STATUS_NO_ENERGY ->
                    Component.translatable("gui.exnihilosatellitium.status.no_energy");
            case CompressorBlockEntity.STATUS_NO_FUEL ->
                    Component.translatable("gui.exnihilosatellitium.status.no_fuel");
            case CompressorBlockEntity.STATUS_TOO_DARK ->
                    Component.translatable("gui.exnihilosatellitium.status.too_dark");
            default -> Component.translatable("gui.exnihilosatellitium.status.running");
        };
        graphics.drawString(this.font, text, this.leftPos + 8, this.topPos + 128,
                status == CompressorBlockEntity.STATUS_RUNNING ? 0xFF2E7D32 : 0xFFB3261E,
                false);
    }

    private void drawPanel(final GuiGraphics graphics) {
        final int x0 = this.leftPos;
        final int y0 = this.topPos;
        final int x1 = x0 + this.imageWidth;
        final int y1 = y0 + this.imageHeight;
        graphics.fill(x0 - 1, y0 - 1, x1 + 1, y1 + 1, 0xFF000000);
        graphics.fill(x0, y0, x1, y1, 0xFFC6C6C6);
        graphics.fill(x0, y0, x1 - 1, y0 + 1, 0xFFFFFFFF);
        graphics.fill(x0, y0, x0 + 1, y1 - 1, 0xFFFFFFFF);
        graphics.fill(x0 + 1, y1 - 1, x1, y1, 0xFF555555);
        graphics.fill(x1 - 1, y0 + 1, x1, y1, 0xFF555555);
    }

    /** Ghost upgrade/fuel stacks in the three control slots. */
    private void drawSlotGhosts(final GuiGraphics graphics) {
        final int controlsY = CompressorMenu.INVENTORY_Y - 40;
        final Slot fuel = this.controlSlot(CompressorBlockEntity.FUEL_SLOT);
        if (fuel != null && fuel.getItem().isEmpty()) {
            MachineGui.drawGhostSlot(graphics, new ItemStack(Items.COAL),
                    this.leftPos + 8, this.topPos + controlsY);
        }
        final Slot speed = this.controlSlot(CompressorBlockEntity.SPEED_SLOT);
        if (speed != null && speed.getItem().isEmpty()) {
            MachineGui.drawGhostSlot(graphics,
                    new ItemStack(ModItems.SPEED_UPGRADE_1.get()),
                    this.leftPos + 8, this.topPos + controlsY);
        }
        final Slot capacity = this.controlSlot(CompressorBlockEntity.CAPACITY_SLOT);
        if (capacity != null && capacity.getItem().isEmpty()) {
            MachineGui.drawGhostSlot(graphics,
                    new ItemStack(ModItems.CAPACITY_UPGRADE.get()),
                    this.leftPos + 30, this.topPos + controlsY);
        }
    }

    /** Finds a menu slot by its physical container index. */
    private Slot controlSlot(final int containerIndex) {
        for (final Slot slot : this.menu.slots) {
            if (slot.index == containerIndex
                    && slot.container instanceof com.kaifengcrt.exnihilosatellitium.common.machine.compressor.CompressorInventory) {
                return slot;
            }
        }
        return null;
    }

    private void drawGauge(final GuiGraphics graphics) {
        final int max = Math.max(1, this.menu.data().get(CompressorBlockEntity.DATA_POWER_MAX));
        final int value = Math.max(0, Math.min(max,
                this.menu.data().get(CompressorBlockEntity.DATA_POWER)));
        final int filled = value * GAUGE_H / max;
        final ResourceLocation fill = switch (this.menu.power()) {
            case ELECTRIC -> ENERGY_FILL;
            case FUEL -> FUEL_FILL;
            case SOLAR -> SOLAR_FILL;
        };
        final ResourceLocation icon = switch (this.menu.power()) {
            case ELECTRIC -> ENERGY_ICON;
            case FUEL -> FUEL_ICON;
            case SOLAR -> SOLAR_ICON;
        };
        graphics.fill(this.leftPos + GAUGE_X - 1, this.topPos + GAUGE_Y - 1,
                this.leftPos + GAUGE_X + GAUGE_W + 1, this.topPos + GAUGE_Y + GAUGE_H + 1,
                0xFF373737);
        graphics.fill(this.leftPos + GAUGE_X, this.topPos + GAUGE_Y,
                this.leftPos + GAUGE_X + GAUGE_W, this.topPos + GAUGE_Y + GAUGE_H,
                0xFF5A5A5A);
        if (filled > 0) {
            graphics.blit(fill, this.leftPos + GAUGE_X, this.topPos + GAUGE_Y + GAUGE_H - filled,
                    0, GAUGE_H - filled, GAUGE_W, filled);
        }
        graphics.blit(icon, this.leftPos + GAUGE_ICON_X, this.topPos + GAUGE_ICON_Y,
                0, 0, 8, 8);
    }

    private void drawProgress(final GuiGraphics graphics) {
        final int ticks = Math.max(1, this.menu.data().get(CompressorBlockEntity.DATA_TICKS));
        final int work = this.menu.data().get(CompressorBlockEntity.DATA_WORK);
        graphics.blit(ARROW_TRACK, this.leftPos + PROGRESS_X, this.topPos + PROGRESS_Y,
                0, 0, PROGRESS_W, PROGRESS_H);
        final int filled = Math.min(PROGRESS_W, work * PROGRESS_W / ticks);
        if (filled > 0) {
            graphics.blit(ARROW_FILL, this.leftPos + PROGRESS_X, this.topPos + PROGRESS_Y,
                    0, 0, filled, PROGRESS_H);
        }
    }

    @Override
    public void render(final GuiGraphics graphics, final int mouseX, final int mouseY,
                       final float partialTick) {
        final boolean paged = this.menu.pages() > 1;
        this.prevPageButton.visible = paged;
        this.nextPageButton.visible = paged;
        this.prevPageButton.active = paged && this.menu.page() > 0;
        this.nextPageButton.active = paged && this.menu.page() < this.menu.pages() - 1;
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
        if (this.isHovering(GAUGE_X, GAUGE_Y, GAUGE_W, GAUGE_H, mouseX, mouseY)) {
            final Component hint = switch (this.menu.power()) {
                case ELECTRIC -> Component.translatable("gui.exnihilosatellitium.energy",
                        this.menu.data().get(CompressorBlockEntity.DATA_POWER),
                        this.menu.data().get(CompressorBlockEntity.DATA_POWER_MAX));
                case FUEL -> Component.translatable("gui.exnihilosatellitium.burn",
                        this.menu.data().get(CompressorBlockEntity.DATA_POWER),
                        this.menu.data().get(CompressorBlockEntity.DATA_POWER_MAX));
                case SOLAR -> Component.translatable("gui.exnihilosatellitium.compressor.light",
                        this.menu.data().get(CompressorBlockEntity.DATA_LIGHT));
            };
            graphics.renderTooltip(this.font, hint, mouseX, mouseY);
        }
        if (this.hoveredSlot != null && !this.hoveredSlot.hasItem()) {
            final Component hint = this.slotHint(this.hoveredSlot);
            if (hint != null) {
                graphics.renderTooltip(this.font, hint, mouseX, mouseY);
            }
        }
        this.outputPanel.renderOverlay(graphics, mouseX, mouseY);
    }


    /** Empty-slot hints: the grids/upgrade slots are unlabelled to save height. */
    private Component slotHint(final Slot slot) {
        final String key = this.menu.hintFor(slot);
        return key == null ? null : Component.translatable(key);
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        if (button == 0
                && this.isHovering(PROGRESS_X, PROGRESS_Y, PROGRESS_W, PROGRESS_H,
                        mouseX, mouseY)) {
            final ItemStack input = this.menu.getSlot(this.menu.firstInputSlot()).getItem();
            if (MachineGui.openCompressJei(input)) {
                return true;
            }
        }
        if (super.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        return this.outputPanel.isInside(mouseX, mouseY);
    }

    // ------------------------------------------------------------ OutputPanelHost

    @Override
    public int guiLeft() {
        return this.leftPos;
    }

    @Override
    public int guiTop() {
        return this.topPos;
    }

    @Override
    public int height() {
        return this.height;
    }

    @Override
    public Direction playerFacing() {
        return this.minecraft != null && this.minecraft.player != null
                ? this.minecraft.player.getDirection() : Direction.NORTH;
    }

    @Override
    public <W extends AbstractWidget> W addMachineWidget(final W widget) {
        return this.addRenderableWidget(widget);
    }

    @Override
    public Font getFont() {
        return this.font;
    }

    @Override
    public ContainerData data() {
        return this.menu.data();
    }

    @Override
    public BlockPos outputPos() {
        return this.menu.owner() != null ? this.menu.owner().getBlockPos() : BlockPos.ZERO;
    }
}
