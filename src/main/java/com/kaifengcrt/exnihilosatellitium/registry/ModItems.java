package com.kaifengcrt.exnihilosatellitium.registry;

import com.kaifengcrt.exnihilosatellitium.ExNihiloSatellitium;
import com.kaifengcrt.exnihilosatellitium.common.platform.Platform;
import com.kaifengcrt.exnihilosatellitium.common.item.CrookItem;
import com.kaifengcrt.exnihilosatellitium.common.item.HammerItem;
import com.kaifengcrt.exnihilosatellitium.common.item.GrassSeedsItem;
import com.kaifengcrt.exnihilosatellitium.common.item.MeshItem;
import com.kaifengcrt.exnihilosatellitium.common.item.PorcelainBucketItem;
import com.kaifengcrt.exnihilosatellitium.common.item.InfestedLeavesBlockItem;
import com.kaifengcrt.exnihilosatellitium.common.item.SilkwormItem;
import com.kaifengcrt.exnihilosatellitium.common.item.AncientSporesItem;
import com.kaifengcrt.exnihilosatellitium.common.item.BrainPlatinumItem;
import com.kaifengcrt.exnihilosatellitium.common.item.NyliumSporesItem;
import com.kaifengcrt.exnihilosatellitium.common.machine.UpgradeItem;
import com.kaifengcrt.exnihilosatellitium.common.machine.UpgradeType;
import com.kaifengcrt.exnihilosatellitium.common.material.OreMaterial;
import com.kaifengcrt.exnihilosatellitium.common.material.OreMaterials;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Item registry: meshes, barrels, sieve and the plain porcelain item. */
public final class ModItems {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, ExNihiloSatellitium.MOD_ID);

    public static final DeferredHolder<Item, Item> PORCELAIN =
            ITEMS.register("porcelain", () -> new Item(new Item.Properties()));

    public static final DeferredHolder<Item, Item> WOODEN_CRUCIBLE =
            registerCrucibleItem("wooden_crucible", ModBlocks.WOODEN_CRUCIBLE);
    public static final DeferredHolder<Item, Item> SPRUCE_WOODEN_CRUCIBLE =
            registerCrucibleItem("spruce_wooden_crucible", ModBlocks.SPRUCE_WOODEN_CRUCIBLE);
    public static final DeferredHolder<Item, Item> BIRCH_WOODEN_CRUCIBLE =
            registerCrucibleItem("birch_wooden_crucible", ModBlocks.BIRCH_WOODEN_CRUCIBLE);
    public static final DeferredHolder<Item, Item> JUNGLE_WOODEN_CRUCIBLE =
            registerCrucibleItem("jungle_wooden_crucible", ModBlocks.JUNGLE_WOODEN_CRUCIBLE);
    public static final DeferredHolder<Item, Item> ACACIA_WOODEN_CRUCIBLE =
            registerCrucibleItem("acacia_wooden_crucible", ModBlocks.ACACIA_WOODEN_CRUCIBLE);
    public static final DeferredHolder<Item, Item> DARK_OAK_WOODEN_CRUCIBLE =
            registerCrucibleItem("dark_oak_wooden_crucible", ModBlocks.DARK_OAK_WOODEN_CRUCIBLE);
    public static final DeferredHolder<Item, Item> MANGROVE_WOODEN_CRUCIBLE =
            registerCrucibleItem("mangrove_wooden_crucible", ModBlocks.MANGROVE_WOODEN_CRUCIBLE);
    public static final DeferredHolder<Item, Item> CHERRY_WOODEN_CRUCIBLE =
            registerCrucibleItem("cherry_wooden_crucible", ModBlocks.CHERRY_WOODEN_CRUCIBLE);
    public static final DeferredHolder<Item, Item> BAMBOO_WOODEN_CRUCIBLE =
            registerCrucibleItem("bamboo_wooden_crucible", ModBlocks.BAMBOO_WOODEN_CRUCIBLE);
    public static final DeferredHolder<Item, Item> CRIMSON_WOODEN_CRUCIBLE =
            registerCrucibleItem("crimson_wooden_crucible", ModBlocks.CRIMSON_WOODEN_CRUCIBLE);
    public static final DeferredHolder<Item, Item> WARPED_WOODEN_CRUCIBLE =
            registerCrucibleItem("warped_wooden_crucible", ModBlocks.WARPED_WOODEN_CRUCIBLE);

    public static final List<DeferredHolder<Item, Item>> WOODEN_CRUCIBLES = List.of(
            WOODEN_CRUCIBLE,
            SPRUCE_WOODEN_CRUCIBLE,
            BIRCH_WOODEN_CRUCIBLE,
            JUNGLE_WOODEN_CRUCIBLE,
            ACACIA_WOODEN_CRUCIBLE,
            DARK_OAK_WOODEN_CRUCIBLE,
            MANGROVE_WOODEN_CRUCIBLE,
            CHERRY_WOODEN_CRUCIBLE,
            BAMBOO_WOODEN_CRUCIBLE,
            CRIMSON_WOODEN_CRUCIBLE,
            WARPED_WOODEN_CRUCIBLE);

    /** M6: unfired porcelain bucket, smelted into the working bucket. */
    public static final DeferredHolder<Item, Item> UNFIRED_PORCELAIN_BUCKET =
            ITEMS.register("unfired_porcelain_bucket", () -> new Item(new Item.Properties().stacksTo(1)));

    /** M6: universal 1000 mB bucket, accepts lava and witch water. */
    public static final DeferredHolder<Item, Item> PORCELAIN_BUCKET =
            ITEMS.register("porcelain_bucket", () -> new PorcelainBucketItem(
                    new Item.Properties().stacksTo(1)));

    /** Dirt sifting pebbles: four of a kind craft the matching stone block. */
    public static final DeferredHolder<Item, Item> COBBLESTONE_PEBBLE =
            ITEMS.register("cobblestone_pebble", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> ANDESITE_PEBBLE =
            ITEMS.register("andesite_pebble", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> DIORITE_PEBBLE =
            ITEMS.register("diorite_pebble", () -> new Item(new Item.Properties()));
    public static final DeferredHolder<Item, Item> GRANITE_PEBBLE =
            ITEMS.register("granite_pebble", () -> new Item(new Item.Properties()));
    /** 2026-11-05: deepslate source for the Ender IO 1.20.1 primitive smelter. */
    public static final DeferredHolder<Item, Item> DEEPSLATE_PEBBLE =
            ITEMS.register("deepslate_pebble", () -> new Item(new Item.Properties()));

    public static final List<DeferredHolder<Item, Item>> PEBBLES = List.of(
            COBBLESTONE_PEBBLE, ANDESITE_PEBBLE, DIORITE_PEBBLE, GRANITE_PEBBLE,
            DEEPSLATE_PEBBLE);

    /** M6: grass seeds turn dirt into grass; hammered netherrack / end stone. */
    public static final DeferredHolder<Item, Item> GRASS_SEEDS =
            ITEMS.register("grass_seeds", () -> new GrassSeedsItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> CRUSHED_NETHERRACK =
            ITEMS.register("crushed_netherrack", () -> new BlockItem(ModBlocks.CRUSHED_NETHERRACK.get(),
                    new Item.Properties()));
    public static final DeferredHolder<Item, Item> CRUSHED_END_STONE =
            ITEMS.register("crushed_end_stone", () -> new BlockItem(ModBlocks.CRUSHED_END_STONE.get(),
                    new Item.Properties()));

    /** The End route: a cake that teleports the eater; ender eyes add slices. */
    public static final DeferredHolder<Item, Item> END_CAKE =
            ITEMS.register("end_cake", () -> new BlockItem(ModBlocks.END_CAKE.get(),
                    new Item.Properties().stacksTo(64)));

    /** M6: dolls, the nether/end mob recipe (angry -> blaze, creepy -> enderman). */
    public static final DeferredHolder<Item, Item> DOLL =
            ITEMS.register("doll", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> ANGRY_DOLL =
            ITEMS.register("angry_doll", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> CREEPY_DOLL =
            ITEMS.register("creepy_doll", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> SHULKER_DOLL =
            ITEMS.register("shulker_doll", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> GUARDIAN_DOLL =
            ITEMS.register("guardian_doll", () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredHolder<Item, Item> VILLAGER_DOLL =
            ITEMS.register("villager_doll", () -> new Item(new Item.Properties().stacksTo(16)));

    /** "Brain Platinum": turns a nitwit villager into an ordinary unemployed villager. */
    public static final DeferredHolder<Item, Item> BRAIN_PLATINUM =
            ITEMS.register("brain_platinum", () -> new BrainPlatinumItem(
                    new Item.Properties().stacksTo(16)));

    /**
     * Thermal dolls: the crafting catalyst (niter dust) and the summoned mobs
     * both come from Thermal, so the items only exist while Thermal Foundation
     * is loaded. Both fields stay {@code null} otherwise, and the hand-written
     * recipe / barrel JSON is gated on the same mod id.
     */
    @Nullable
    public static final DeferredHolder<Item, Item> BLITZ_DOLL = thermalDoll("blitz_doll");
    @Nullable
    public static final DeferredHolder<Item, Item> BLIZZ_DOLL = thermalDoll("blizz_doll");

    /** M6: infested leaves item; the infestation component picks 0 % or mature. */
    public static final DeferredHolder<Item, Item> INFESTED_LEAVES =
            ITEMS.register("infested_leaves", () -> new InfestedLeavesBlockItem(
                    ModBlocks.INFESTED_LEAVES.get(), new Item.Properties()));

    /** M6: ancient spores turn dirt into mycelium (the witch water chain start). */
    public static final DeferredHolder<Item, Item> ANCIENT_SPORES =
            ITEMS.register("ancient_spores", () -> new AncientSporesItem(new Item.Properties()));

    /**
     * Nether-tree start: crushing netherrack drops these spores, and right-clicking
     * netherrack with them grows the matching nylium. Vanilla bone meal does the rest.
     */
    public static final DeferredHolder<Item, Item> CRIMSON_NYLIUM_SPORES =
            ITEMS.register("crimson_nylium_spores", () -> new NyliumSporesItem(
                    new Item.Properties(), Blocks.NETHERRACK, Blocks.CRIMSON_NYLIUM,
                    ParticleTypes.CRIMSON_SPORE));
    public static final DeferredHolder<Item, Item> WARPED_NYLIUM_SPORES =
            ITEMS.register("warped_nylium_spores", () -> new NyliumSporesItem(
                    new Item.Properties(), Blocks.NETHERRACK, Blocks.WARPED_NYLIUM,
                    ParticleTypes.WARPED_SPORE));

    /** M6: witch water bucket (fluid id lives in {@link ModFluids}). */
    public static final DeferredHolder<Item, Item> WITCH_WATER_BUCKET =
            ITEMS.register("witch_water_bucket", () -> new BucketItem(ModFluids.WITCH_WATER.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    /** Sugar water / concentrated honey buckets (barrel-chain fluids). */
    public static final DeferredHolder<Item, Item> SUGAR_WATER_BUCKET =
            ITEMS.register("sugar_water_bucket", () -> new BucketItem(ModFluids.SUGAR_WATER.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredHolder<Item, Item> CONCENTRATED_HONEY_BUCKET =
            ITEMS.register("concentrated_honey_bucket", () -> new BucketItem(
                    ModFluids.CONCENTRATED_HONEY.get(),
                    new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    public static final DeferredHolder<Item, Item> BARREL =
            registerBarrelItem("barrel", ModBlocks.BARREL);
    public static final DeferredHolder<Item, Item> SPRUCE_BARREL =
            registerBarrelItem("spruce_barrel", ModBlocks.SPRUCE_BARREL);
    public static final DeferredHolder<Item, Item> BIRCH_BARREL =
            registerBarrelItem("birch_barrel", ModBlocks.BIRCH_BARREL);
    public static final DeferredHolder<Item, Item> JUNGLE_BARREL =
            registerBarrelItem("jungle_barrel", ModBlocks.JUNGLE_BARREL);
    public static final DeferredHolder<Item, Item> ACACIA_BARREL =
            registerBarrelItem("acacia_barrel", ModBlocks.ACACIA_BARREL);
    public static final DeferredHolder<Item, Item> DARK_OAK_BARREL =
            registerBarrelItem("dark_oak_barrel", ModBlocks.DARK_OAK_BARREL);
    public static final DeferredHolder<Item, Item> MANGROVE_BARREL =
            registerBarrelItem("mangrove_barrel", ModBlocks.MANGROVE_BARREL);
    public static final DeferredHolder<Item, Item> CHERRY_BARREL =
            registerBarrelItem("cherry_barrel", ModBlocks.CHERRY_BARREL);
    public static final DeferredHolder<Item, Item> BAMBOO_BARREL =
            registerBarrelItem("bamboo_barrel", ModBlocks.BAMBOO_BARREL);
    public static final DeferredHolder<Item, Item> CRIMSON_BARREL =
            registerBarrelItem("crimson_barrel", ModBlocks.CRIMSON_BARREL);
    public static final DeferredHolder<Item, Item> WARPED_BARREL =
            registerBarrelItem("warped_barrel", ModBlocks.WARPED_BARREL);

    public static final DeferredHolder<Item, Item> STONE_BARREL =
            registerBarrelItem("stone_barrel", ModBlocks.STONE_BARREL);

    public static final DeferredHolder<Item, Item> SIEVE =
            ITEMS.register("sieve", () -> new BlockItem(ModBlocks.SIEVE.get(), new Item.Properties()));

    public static final DeferredHolder<Item, Item> DUST =
            ITEMS.register("dust", () -> new BlockItem(ModBlocks.DUST.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> UNFIRED_CRUCIBLE =
            ITEMS.register("unfired_crucible", () -> new BlockItem(ModBlocks.UNFIRED_CRUCIBLE.get(),
                    new Item.Properties()));
    public static final DeferredHolder<Item, Item> CRUCIBLE =
            ITEMS.register("crucible", () -> new BlockItem(ModBlocks.CRUCIBLE.get(),
                    new Item.Properties()));

    // ------------------------------------------------------------- M10 automation
    public static final DeferredHolder<Item, Item> ELECTRIC_SIEVE =
            ITEMS.register("electric_sieve", () -> new BlockItem(ModBlocks.ELECTRIC_SIEVE.get(),
                    new Item.Properties()));
    public static final DeferredHolder<Item, Item> ELECTRIC_HAMMER =
            ITEMS.register("electric_hammer", () -> new BlockItem(ModBlocks.ELECTRIC_HAMMER.get(),
                    new Item.Properties()));
    public static final DeferredHolder<Item, Item> FUEL_SIEVE =
            ITEMS.register("fuel_sieve", () -> new BlockItem(ModBlocks.FUEL_SIEVE.get(),
                    new Item.Properties()));
    public static final DeferredHolder<Item, Item> FUEL_HAMMER =
            ITEMS.register("fuel_hammer", () -> new BlockItem(ModBlocks.FUEL_HAMMER.get(),
                    new Item.Properties()));

    public static final DeferredHolder<Item, Item> ELECTRIC_COMPRESSOR =
            ITEMS.register("electric_compressor", () -> new BlockItem(
                    ModBlocks.ELECTRIC_COMPRESSOR.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> FUEL_COMPRESSOR =
            ITEMS.register("fuel_compressor", () -> new BlockItem(
                    ModBlocks.FUEL_COMPRESSOR.get(), new Item.Properties()));
    public static final DeferredHolder<Item, Item> SOLAR_COMPRESSOR =
            ITEMS.register("solar_compressor", () -> new BlockItem(
                    ModBlocks.SOLAR_COMPRESSOR.get(), new Item.Properties()));

    public static final List<DeferredHolder<Item, Item>> MACHINES = List.of(
            ELECTRIC_SIEVE, ELECTRIC_HAMMER, FUEL_SIEVE, FUEL_HAMMER,
            ELECTRIC_COMPRESSOR, FUEL_COMPRESSOR, SOLAR_COMPRESSOR);

    public static final DeferredHolder<Item, Item> SPEED_UPGRADE_1 =
            registerUpgrade("speed_upgrade_1", UpgradeType.SPEED, 1);
    public static final DeferredHolder<Item, Item> SPEED_UPGRADE_2 =
            registerUpgrade("speed_upgrade_2", UpgradeType.SPEED, 2);
    public static final DeferredHolder<Item, Item> SPEED_UPGRADE_3 =
            registerUpgrade("speed_upgrade_3", UpgradeType.SPEED, 3);
    public static final DeferredHolder<Item, Item> FORTUNE_UPGRADE_1 =
            registerUpgrade("fortune_upgrade_1", UpgradeType.FORTUNE, 1);
    public static final DeferredHolder<Item, Item> FORTUNE_UPGRADE_2 =
            registerUpgrade("fortune_upgrade_2", UpgradeType.FORTUNE, 2);
    public static final DeferredHolder<Item, Item> FORTUNE_UPGRADE_3 =
            registerUpgrade("fortune_upgrade_3", UpgradeType.FORTUNE, 3);
    /** One item = one extra output page; the stack itself is the page count. */
    public static final DeferredHolder<Item, Item> CAPACITY_UPGRADE =
            registerUpgrade("capacity_upgrade", UpgradeType.CAPACITY, 1);

    public static final List<DeferredHolder<Item, Item>> UPGRADES = List.of(
            SPEED_UPGRADE_1, SPEED_UPGRADE_2, SPEED_UPGRADE_3,
            FORTUNE_UPGRADE_1, FORTUNE_UPGRADE_2, FORTUNE_UPGRADE_3,
            CAPACITY_UPGRADE);

    public static final DeferredHolder<Item, Item> WOOD_MESH =
            ITEMS.register("wood_mesh", () -> new MeshItem(new Item.Properties().stacksTo(1).durability(10), 1));
    public static final DeferredHolder<Item, Item> SILK_MESH =
            ITEMS.register("silk_mesh", () -> new MeshItem(new Item.Properties().stacksTo(1).durability(64), 2));
    public static final DeferredHolder<Item, Item> IRON_MESH =
            ITEMS.register("iron_mesh", () -> new MeshItem(new Item.Properties().stacksTo(1).durability(256), 3));

    public static final List<DeferredHolder<Item, Item>> MESHES = List.of(WOOD_MESH, SILK_MESH, IRON_MESH);

    public static final DeferredHolder<Item, Item> WOODEN_HAMMER =
            ITEMS.register("wooden_hammer", () -> new HammerItem(
                    new Item.Properties().stacksTo(1).durability(64), 1));
    public static final DeferredHolder<Item, Item> STONE_HAMMER =
            ITEMS.register("stone_hammer", () -> new HammerItem(
                    new Item.Properties().stacksTo(1).durability(128), 2));
    public static final DeferredHolder<Item, Item> IRON_HAMMER =
            ITEMS.register("iron_hammer", () -> new HammerItem(
                    new Item.Properties().stacksTo(1).durability(256), 3));
    public static final DeferredHolder<Item, Item> GOLDEN_HAMMER =
            ITEMS.register("golden_hammer", () -> new HammerItem(
                    new Item.Properties().stacksTo(1).durability(32), 4));
    public static final DeferredHolder<Item, Item> DIAMOND_HAMMER =
            ITEMS.register("diamond_hammer", () -> new HammerItem(
                    new Item.Properties().stacksTo(1).durability(1561), 5));
    public static final DeferredHolder<Item, Item> NETHERITE_HAMMER =
            ITEMS.register("netherite_hammer", () -> new HammerItem(
                    new Item.Properties().stacksTo(1).durability(2031), 6));

    /**
     * Extra hammers for the metals in {@code materials.json}.
     *
     * <p>Durability is built on the same 64-point base as the vanilla hammers.
     * Tin / aluminium / zinc / copper all sit at 256 so none of them is a
     * downgrade from the iron hammer; silver 320, lead 384, nickel 448 and
     * osmium 512 fill the gap before diamond; platinum 1920 sits just below
     * netherite. Cobalt and ardite go the Tinkers route, and uranium is left
     * out on purpose, so those three get no hammer here.</p>
     *
     * <p>The registry is generated from the material table: disabling a metal
     * removes its hammer and its recipe instead of leaving an item whose ingot
     * tag is empty.</p>
     */
    private static final Map<String, HammerSpec> METAL_HAMMER_SPECS = metalHammerSpecs();

    public static final Map<String, DeferredHolder<Item, Item>> METAL_HAMMERS =
            registerMetalHammers();

    private static Map<String, HammerSpec> metalHammerSpecs() {
        final Map<String, HammerSpec> specs = new LinkedHashMap<>();
        specs.put("tin", new HammerSpec(3, 256));
        specs.put("aluminum", new HammerSpec(3, 256));
        specs.put("zinc", new HammerSpec(3, 256));
        specs.put("copper", new HammerSpec(3, 256));
        specs.put("silver", new HammerSpec(4, 320));
        specs.put("lead", new HammerSpec(4, 384));
        specs.put("nickel", new HammerSpec(4, 448));
        specs.put("osmium", new HammerSpec(4, 512));
        specs.put("platinum", new HammerSpec(5, 1920));
        return Collections.unmodifiableMap(specs);
    }

    private static Map<String, DeferredHolder<Item, Item>> registerMetalHammers() {
        final Set<String> materials = OreMaterials.all().stream()
                .map(OreMaterial::id)
                .collect(Collectors.toSet());
        final Map<String, DeferredHolder<Item, Item>> hammers = new LinkedHashMap<>();
        METAL_HAMMER_SPECS.forEach((id, spec) -> {
            if (!materials.contains(id)) {
                return;
            }
            hammers.put(id, ITEMS.register(id + "_hammer", () -> new HammerItem(
                    new Item.Properties().stacksTo(1).durability(spec.durability()), spec.tier())));
        });
        return Collections.unmodifiableMap(hammers);
    }

    /**
     * Optional Draconic Evolution hammers (wyvern / draconic / chaotic).
     *
     * <p>The DE classes live in the optional {@code de} source set, so they are
     * loaded reflectively only when Draconic Evolution is on the mod list; a
     * build without the DE jars simply has no DE hammers.</p>
     */
    private static final List<DeferredHolder<Item, Item>> DE_HAMMERS = draconicHammers();

    public static final List<DeferredHolder<Item, Item>> HAMMERS = allHammers();

    private static List<DeferredHolder<Item, Item>> allHammers() {
        final List<DeferredHolder<Item, Item>> hammers = new ArrayList<>(List.of(
                WOODEN_HAMMER, STONE_HAMMER, IRON_HAMMER, GOLDEN_HAMMER,
                DIAMOND_HAMMER, NETHERITE_HAMMER));
        hammers.addAll(METAL_HAMMERS.values());
        hammers.addAll(DE_HAMMERS);
        return List.copyOf(hammers);
    }

    @SuppressWarnings("unchecked")
    private static List<DeferredHolder<Item, Item>> draconicHammers() {
        if (!Platform.isModLoaded("draconicevolution")) {
            return List.of();
        }
        try {
            final Class<?> type = Class.forName(
                    "com.kaifengcrt.exnihilosatellitium.compat.draconicevolution.DEHammers");
            final Object value = type.getMethod("register", DeferredRegister.class)
                    .invoke(null, ITEMS);
            return (List<DeferredHolder<Item, Item>>) value;
        } catch (final ReflectiveOperationException | ClassCastException exception) {
            ExNihiloSatellitium.LOGGER.error(
                    "[de] failed to register Draconic Evolution hammers", exception);
            return List.of();
        }
    }

    /** Registry metadata for one generated metal hammer. */
    private record HammerSpec(int tier, int durability) {
    }

    public static final DeferredHolder<Item, Item> WOODEN_CROOK =
            ITEMS.register("wooden_crook", () -> new CrookItem(
                    new Item.Properties().stacksTo(1).durability(64), 1));
    public static final DeferredHolder<Item, Item> BONE_CROOK =
            ITEMS.register("bone_crook", () -> new CrookItem(
                    new Item.Properties().stacksTo(1).durability(128), 2));

    public static final List<DeferredHolder<Item, Item>> CROOKS = List.of(WOODEN_CROOK, BONE_CROOK);

    public static final DeferredHolder<Item, Item> SILKWORM =
            ITEMS.register("silkworm", () -> new SilkwormItem(new Item.Properties()));
    public static final DeferredHolder<Item, Item> COOKED_SILKWORM =
            ITEMS.register("cooked_silkworm", () -> new Item(new Item.Properties()
                    .food(new FoodProperties.Builder().nutrition(2).saturationModifier(0.6F).build())));

    public static final List<DeferredHolder<Item, Item>> BARREL_ITEMS = List.of(
            BARREL,
            SPRUCE_BARREL,
            BIRCH_BARREL,
            JUNGLE_BARREL,
            ACACIA_BARREL,
            DARK_OAK_BARREL,
            MANGROVE_BARREL,
            CHERRY_BARREL,
            BAMBOO_BARREL,
            CRIMSON_BARREL,
            WARPED_BARREL,
            STONE_BARREL);

    private ModItems() {
    }

    private static DeferredHolder<Item, Item> registerCrucibleItem(final String name,
                                                            final DeferredHolder<Block, ? extends Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private static DeferredHolder<Item, Item> registerBarrelItem(final String name,
                                                           final DeferredHolder<Block, ? extends Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    private static DeferredHolder<Item, Item> registerUpgrade(final String name,
                                                              final UpgradeType type, final int tier) {
        return ITEMS.register(name, () -> new UpgradeItem(
                new Item.Properties().stacksTo(8), type, tier));
    }

    /**
     * Conditional doll: absent unless Thermal Foundation is on the mod list.
     *
     * <p>The recipe uses {@code thermal:niter_dust} and the barrel spawns
     * {@code thermal:blitz} / {@code thermal:blizz}; registering the doll in a
     * profile without Thermal would leave an item with no source and no use.</p>
     */
    @Nullable
    private static DeferredHolder<Item, Item> thermalDoll(final String name) {
        if (!Platform.isModLoaded("thermal_foundation")) {
            return null;
        }
        return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(16)));
    }

    public static void register(final IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
