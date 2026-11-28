package com.kaifengcrt.exnihilosatellitium.compat.jade;

import com.kaifengcrt.exnihilosatellitium.ExNihiloSatellitium;
import com.kaifengcrt.exnihilosatellitium.common.machine.compressor.CompressorBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Jade: compressor status, burn/light, and the current input/output counts. */
public enum CompressorComponentProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(ExNihiloSatellitium.MOD_ID, "compressor");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(final ITooltip tooltip, final BlockAccessor accessor,
                              final IPluginConfig config) {
        if (!(accessor.getBlockEntity() instanceof CompressorBlockEntity compressor)) {
            return;
        }
        switch (compressor.power()) {
            case FUEL -> tooltip.add(Component.translatable(
                    "jade.exnihilosatellitium.compressor.burn",
                    compressor.get(CompressorBlockEntity.DATA_POWER),
                    compressor.get(CompressorBlockEntity.DATA_POWER_MAX)));
            case SOLAR -> tooltip.add(Component.translatable(
                    "jade.exnihilosatellitium.compressor.light",
                    compressor.get(CompressorBlockEntity.DATA_LIGHT)));
            default -> {
                // The generic energy provider already shows FE for the electric tier.
            }
        }
        final int status = compressor.get(CompressorBlockEntity.DATA_STATUS);
        final String key = switch (status) {
            case CompressorBlockEntity.STATUS_NO_INPUT -> "gui.exnihilosatellitium.status.no_input";
            case CompressorBlockEntity.STATUS_OUTPUT_FULL ->
                    "gui.exnihilosatellitium.status.output_full";
            case CompressorBlockEntity.STATUS_NO_ENERGY ->
                    "gui.exnihilosatellitium.status.no_energy";
            case CompressorBlockEntity.STATUS_NO_FUEL ->
                    "gui.exnihilosatellitium.status.no_fuel";
            case CompressorBlockEntity.STATUS_TOO_DARK ->
                    "gui.exnihilosatellitium.status.too_dark";
            default -> "gui.exnihilosatellitium.status.running";
        };
        tooltip.add(Component.translatable(key));

        int input = 0;
        for (int slot = CompressorBlockEntity.INPUT_START; slot < compressor.inputEnd(); slot++) {
            input += compressor.getInventory().getItem(slot).getCount();
        }
        int output = 0;
        for (int slot = CompressorBlockEntity.OUTPUT_START; slot < compressor.outputEnd(); slot++) {
            output += compressor.getInventory().getItem(slot).getCount();
        }
        tooltip.add(Component.translatable(
                "jade.exnihilosatellitium.compressor.input", input));
        tooltip.add(Component.translatable(
                "jade.exnihilosatellitium.compressor.output", output));
    }
}
