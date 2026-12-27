package com.kaifengcrt.exnihilosatellitium.common.compress;

import com.google.gson.JsonObject;
import com.kaifengcrt.exnihilosatellitium.ExNihiloSatellitium;
import com.kaifengcrt.exnihilosatellitium.common.datapack.DataPackJson;
import com.kaifengcrt.exnihilosatellitium.common.table.CustomizationOverlay;
import com.kaifengcrt.exnihilosatellitium.common.table.TableBuilder;
import com.kaifengcrt.exnihilosatellitium.common.table.TableId;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Compressor table, loaded from {@code data/<namespace>/compress/*.json}.
 *
 * <p>One file maps one input item to the item one operation produces. The
 * machine always consumes <b>four</b> of the input and yields <b>one</b> result
 * (the 2x2 crafting recipes of the ore chain and the pebbles, made automatic).</p>
 *
 * <pre>
 * iron_broken    -> iron_ore_gravel
 * iron_crushed   -> iron_ore_sand
 * iron_powdered  -> iron_ore_dust
 * granite_pebble -> granite
 * </pre>
 *
 * <p>One rule per input item, so a {@code #tag} input expands to every matching
 * item but never overwrites an item that already has a concrete rule. Files may
 * declare a root {@code "mod"} gate, which is how the gem entries disappear when
 * their supporting mod is absent. {@code "patch": true} replaces a rule and
 * {@code "remove": true} deletes one. Gameplay always reads the server table;
 * the client keeps a copy for JEI (snapshot from the server, or the mirrored
 * assets on a dedicated server).</p>
 *
 * <p>Tags are bound after the reload listeners run, so {@link #load} builds the
 * concrete part and {@link #rebuild(boolean)} runs again on
 * {@code TagsUpdatedEvent} to expand tags and apply patches. Script
 * contributions from {@link CustomizationOverlay} are replayed last.</p>
 */
public final class CompressRecipes {

    private static final String DIR = "compress";

    /** One rule: the item produced by one operation (4 inputs -> 1 result). */
    public record Rule(Item result) {
    }

    private static volatile Map<Item, Rule> recipes = Map.of();
    private static volatile Map<Item, Rule> clientRecipes = Map.of();
    private static volatile List<DataPackJson.Source> sources = List.of();
    private static volatile List<DataPackJson.Source> clientSources = List.of();

    private CompressRecipes() {
    }

    /** The rule for this item, or {@code null} when it cannot be compressed. */
    public static Rule ruleFor(final ItemStack stack) {
        return stack.isEmpty() ? null : recipes.get(stack.getItem());
    }

    /** JEI view, sorted by input item id for a stable order. */
    public static List<Map.Entry<Item, Rule>> all() {
        final Map<Item, Rule> source = recipes.isEmpty() ? clientRecipes : recipes;
        final List<Map.Entry<Item, Rule>> list = new ArrayList<>(source.entrySet());
        list.sort(Comparator.comparing(entry -> BuiltInRegistries.ITEM.getKey(entry.getKey()).toString()));
        return list;
    }

    public static void load(final ResourceManager manager) {
        load(manager, false);
    }

    public static void load(final ResourceManager manager, final boolean clientView) {
        final List<DataPackJson.Source> read = DataPackJson.readAll(manager, DIR, "compress");
        if (clientView) {
            clientSources = read;
        } else {
            sources = read;
        }
        // Concrete entries are available immediately; tags are expanded on TagsUpdatedEvent.
        // The client keeps the old bindings across F3+T, so it can expand right away.
        rebuild(clientView, clientView);
    }

    /** Rebuilds from the last read sources; called again after tags are bound. */
    public static void rebuild(final boolean clientView) {
        rebuild(clientView, true);
    }

    private static void rebuild(final boolean clientView, final boolean expandTags) {
        final List<DataPackJson.Source> sourceList = clientView ? clientSources : sources;
        final boolean tagsReady = expandTags && DataPackJson.tagsReady();
        final TableBuilder<Item, Rule> builder = new TableBuilder<>(TableId.COMPRESS.id(),
                item -> BuiltInRegistries.ITEM.getKey(item).toString());
        final List<DataPackJson.Source> tagFiles = new ArrayList<>();
        final List<DataPackJson.Source> patchFiles = new ArrayList<>();

        try {
            for (final DataPackJson.Source source : sourceList) {
                if (!DataPackJson.modLoaded(source.root())) {
                    continue;
                }
                if (DataPackJson.isPatch(source.root())) {
                    patchFiles.add(source);
                    continue;
                }
                final String rawInput = DataPackJson.string(source.root(), "input");
                if (rawInput == null) {
                    ExNihiloSatellitium.LOGGER.warn("[compress] missing input in {}", source.id());
                    continue;
                }
                if (DataPackJson.isTag(rawInput)) {
                    if (tagsReady) {
                        tagFiles.add(source);
                    }
                    continue;
                }
                applyFile(builder, source);
            }

            if (tagsReady) {
                for (final DataPackJson.Source source : tagFiles) {
                    applyTagFile(builder, source);
                }
                for (final DataPackJson.Source source : patchFiles) {
                    applyPatch(builder, source);
                }
                applyOverlay(builder);
            }
        } catch (final RuntimeException exception) {
            ExNihiloSatellitium.LOGGER.error("[compress] rebuild failed, keeping previous snapshot",
                    exception);
            return;
        }

        final Map<Item, Rule> snapshot = builder.build();
        if (clientView) {
            clientRecipes = snapshot;
        } else {
            recipes = snapshot;
            builder.logConflicts();
        }
        ExNihiloSatellitium.LOGGER.info(
                "[compress] loaded {} recipes ({} tag files, {} patches, {} overlay{}){}",
                snapshot.size(), tagFiles.size(), patchFiles.size(),
                CustomizationOverlay.forTable(TableId.COMPRESS).size(),
                tagsReady ? "" : ", waiting for tags", clientView ? " (client)" : "");
    }

    private static void applyFile(final TableBuilder<Item, Rule> builder,
                                  final DataPackJson.Source source) {
        final List<Item> inputs = items(DataPackJson.string(source.root(), "input"), source.id());
        final Rule rule = parseRule(source.root(), source.id());
        if (inputs.isEmpty() || rule == null) {
            return;
        }
        for (final Item input : inputs) {
            if (!builder.putIfAbsent(input, rule, source.id().toString())) {
                ExNihiloSatellitium.LOGGER.warn(
                        "[compress] duplicate input {} in {}, later entry skipped",
                        BuiltInRegistries.ITEM.getKey(input), source.id());
            }
        }
    }

    private static void applyTagFile(final TableBuilder<Item, Rule> builder,
                                     final DataPackJson.Source source) {
        final List<Item> inputs = items(DataPackJson.string(source.root(), "input"), source.id());
        final Rule rule = parseRule(source.root(), source.id());
        if (inputs.isEmpty() || rule == null) {
            return;
        }
        for (final Item input : inputs) {
            builder.putIfAbsent(input, rule, source.id().toString());
        }
    }

    private static void applyPatch(final TableBuilder<Item, Rule> builder,
                                   final DataPackJson.Source source) {
        final JsonObject root = source.root();
        final List<Item> inputs = items(DataPackJson.string(root, "input"), source.id());
        if (inputs.isEmpty()) {
            return;
        }
        if (DataPackJson.removeAll(root)) {
            for (final Item input : inputs) {
                builder.remove(input);
            }
            return;
        }
        final Rule rule = parseRule(root, source.id());
        if (rule == null) {
            return;
        }
        for (final Item input : inputs) {
            builder.put(input, rule, source.id().toString());
        }
    }

    private static void applyOverlay(final TableBuilder<Item, Rule> builder) {
        for (final CustomizationOverlay.Customization customization
                : CustomizationOverlay.forTable(TableId.COMPRESS)) {
            try {
                final ResourceLocation label = overlayLabel(customization);
                final JsonObject root = customization.payload();
                final List<Item> inputs = items(DataPackJson.string(root, "input"), label);
                if (inputs.isEmpty()) {
                    continue;
                }
                if (customization.action() == CustomizationOverlay.Action.REMOVE) {
                    for (final Item input : inputs) {
                        builder.remove(input, overlaySource(customization));
                    }
                    continue;
                }
                final Rule rule = parseRule(root, label);
                if (rule == null) {
                    continue;
                }
                final String source = overlaySource(customization);
                if (customization.action() == CustomizationOverlay.Action.ADD) {
                    for (final Item input : inputs) {
                        builder.putIfAbsent(input, rule, source);
                    }
                } else {
                    for (final Item input : inputs) {
                        builder.put(input, rule, source);
                    }
                }
            } catch (final RuntimeException exception) {
                ExNihiloSatellitium.LOGGER.warn("[compress] overlay {} failed: {}",
                        customization.describe(), exception.toString());
            }
        }
    }

    private static ResourceLocation overlayLabel(final CustomizationOverlay.Customization customization) {
        final ResourceLocation label = ResourceLocation.tryParse(
                "customize:compress/" + customization.sequence());
        return label == null ? ResourceLocation.tryParse("customize:compress/0") : label;
    }

    private static String overlaySource(final CustomizationOverlay.Customization customization) {
        return "customize:" + customization.source() + "#" + customization.sequence();
    }

    private static List<Item> items(final String raw, final ResourceLocation file) {
        if (raw == null) {
            ExNihiloSatellitium.LOGGER.warn("[compress] missing input in {}", file);
            return List.of();
        }
        final List<Item> resolved = DataPackJson.resolve(BuiltInRegistries.ITEM, raw, "compress", file).values();
        return resolved.stream().filter(item -> item != Items.AIR).toList();
    }

    private static Rule parseRule(final JsonObject root, final ResourceLocation file) {
        final String rawResult = DataPackJson.string(root, "result");
        if (rawResult == null) {
            ExNihiloSatellitium.LOGGER.warn("[compress] {} has no result", file);
            return null;
        }
        final ResourceLocation resultId = DataPackJson.id(rawResult, "compress", file);
        final Item result = resultId == null
                ? null
                : BuiltInRegistries.ITEM.getOptional(resultId).orElse(null);
        if (result == null || result == Items.AIR) {
            ExNihiloSatellitium.LOGGER.warn("[compress] unknown result {} in {}", rawResult, file);
            return null;
        }
        return new Rule(result);
    }

    /** P4 S2: replace the client-side view with a snapshot sent by the server. */
    public static void installSnapshotSources(final List<DataPackJson.Source> files) {
        clientSources = List.copyOf(files);
        rebuild(true, true);
    }

    /** Client-side view (server snapshot or the assets mirror); used by the S1/S2 check. */
    public static List<Map.Entry<Item, Rule>> clientAll() {
        return List.copyOf(clientRecipes.entrySet());
    }
}
