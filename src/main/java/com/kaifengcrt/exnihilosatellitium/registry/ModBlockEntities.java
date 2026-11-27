package com.kaifengcrt.exnihilosatellitium.registry;

import com.kaifengcrt.exnihilosatellitium.ExNihiloSatellitium;
import com.kaifengcrt.exnihilosatellitium.common.blockentity.BarrelBlockEntity;
import com.kaifengcrt.exnihilosatellitium.common.blockentity.CrucibleBlockEntity;
import com.kaifengcrt.exnihilosatellitium.common.blockentity.InfestedLeavesBlockEntity;
import com.kaifengcrt.exnihilosatellitium.common.blockentity.SieveBlockEntity;
import com.kaifengcrt.exnihilosatellitium.common.machine.blockentity.ElectricMachineBlockEntity;
import com.kaifengcrt.exnihilosatellitium.common.machine.blockentity.FuelMachineBlockEntity;
import com.kaifengcrt.exnihilosatellitium.common.machine.compressor.CompressorBlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Block entity registry.
 *
 * <p>Every barrel material shares this one block entity type; the block class is
 * the same for all of them, so registration is just the list of valid blocks.</p>
 */
public final class ModBlockEntities {

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ExNihiloSatellitium.MOD_ID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BarrelBlockEntity>> BARREL =
            BLOCK_ENTITIES.register("barrel", () -> BlockEntityType.Builder
                    .of(BarrelBlockEntity::new, ModBlocks.BARRELS.stream()
                            .map(DeferredHolder::get)
                            .toArray(Block[]::new))
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SieveBlockEntity>> SIEVE =
            BLOCK_ENTITIES.register("sieve", () -> BlockEntityType.Builder
                    .of(SieveBlockEntity::new, ModBlocks.SIEVE.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<InfestedLeavesBlockEntity>> INFESTED_LEAVES =
            BLOCK_ENTITIES.register("infested_leaves", () -> BlockEntityType.Builder
                    .of(InfestedLeavesBlockEntity::new, ModBlocks.INFESTED_LEAVES.get())
                    .build(null));

    /** M10: both electric machines share one block entity type. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ElectricMachineBlockEntity>> ELECTRIC_MACHINE =
            BLOCK_ENTITIES.register("electric_machine", () -> BlockEntityType.Builder
                    .of(ElectricMachineBlockEntity::new,
                            ModBlocks.ELECTRIC_SIEVE.get(),
                            ModBlocks.ELECTRIC_HAMMER.get())
                    .build(null));

    /** M10: both fuel machines share one block entity type. */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuelMachineBlockEntity>> FUEL_MACHINE =
            BLOCK_ENTITIES.register("fuel_machine", () -> BlockEntityType.Builder
                    .of(FuelMachineBlockEntity::new,
                            ModBlocks.FUEL_SIEVE.get(),
                            ModBlocks.FUEL_HAMMER.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CompressorBlockEntity>> COMPRESSOR =
            BLOCK_ENTITIES.register("compressor", () -> BlockEntityType.Builder
                    .of(CompressorBlockEntity::new,
                            ModBlocks.ELECTRIC_COMPRESSOR.get(),
                            ModBlocks.FUEL_COMPRESSOR.get(),
                            ModBlocks.SOLAR_COMPRESSOR.get())
                    .build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrucibleBlockEntity>> CRUCIBLE =
            BLOCK_ENTITIES.register("crucible", () -> BlockEntityType.Builder
                    .of(CrucibleBlockEntity::new,
                            ModBlocks.CRUCIBLE.get(),
                            ModBlocks.WOODEN_CRUCIBLE.get(),
                            ModBlocks.SPRUCE_WOODEN_CRUCIBLE.get(),
                            ModBlocks.BIRCH_WOODEN_CRUCIBLE.get(),
                            ModBlocks.JUNGLE_WOODEN_CRUCIBLE.get(),
                            ModBlocks.ACACIA_WOODEN_CRUCIBLE.get(),
                            ModBlocks.DARK_OAK_WOODEN_CRUCIBLE.get(),
                            ModBlocks.MANGROVE_WOODEN_CRUCIBLE.get(),
                            ModBlocks.CHERRY_WOODEN_CRUCIBLE.get(),
                            ModBlocks.BAMBOO_WOODEN_CRUCIBLE.get(),
                            ModBlocks.CRIMSON_WOODEN_CRUCIBLE.get(),
                            ModBlocks.WARPED_WOODEN_CRUCIBLE.get())
                    .build(null));

    private ModBlockEntities() {
    }

    public static void register(final IEventBus modBus) {
        BLOCK_ENTITIES.register(modBus);
    }
}
