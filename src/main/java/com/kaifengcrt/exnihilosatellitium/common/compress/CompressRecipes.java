package com.kaifengcrt.exnihilosatellitium.common.compress;

import com.google.gson.JsonObject;
import com.kaifengcrt.exnihilosatellitium.ExNihiloSatellitium;
import com.kaifengcrt.exnihilosatellitium.common.datapack.DataPackJson;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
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
 * <p>Inputs may also be an item tag ({@code "#c:..."}); tags are bound after the
 * reload listeners run, so {@link #rebuild(boolean)} runs again on
 * {@code TagsUpdatedEvent}. Files may declare a root {@code "mod"} gate, which
 * is how the gem entries disappear when their supporting mod is absent.</p>
 *
 * <p>This table is deliberately <b>not</b> part of {@code TableId} yet: it is
 * reloadable JSON but not (yet) exposed through KubeJS / CraftTweaker / the
 * snapshot dump. See {@code docs/customization-roadmap.md}.</p>
 */
public final class CompressRecipes {

    private static final String DIR = "compress";

    /** One rule: the item produced by one operation (4 inputs -> 1 result). */
    public record Rule(Item result) {
    }

    private static volatile Map<Item, Rule> recipes = Map.of();
    private static volatile List<DataPackJson.Source> sources = List.of();

    private CompressRecipes() {
    }

    /** The rule for this item, or {@code null} when it cannot be compressed. */
    public static Rule ruleFor(final ItemStack stack) {
        return stack.isEmpty() ? null : recipes.get(stack.getItem());
    }

    /** JEI / command view, sorted by input item id for a stable order. */
    public static List<Map.Entry<Item, Rule>> all() {
        final List<Map.Entry<Item, Rule>> list = new ArrayList<>(recipes.entrySet());
        list.sort(Comparator.comparing(entry -> BuiltInRegistries.ITEM.getKey(entry.getKey()).toString()));
        return list;
    }

    public static void load(final ResourceManager manager, final boolean clientView) {
        final List<DataPackJson.Source> read = DataPackJson.readAll(manager, DIR, "compress");
        if (!clientView) {
            sources = read;
        }
        rebuild(clientView);
    }

    /** Rebuilds from the last read sources; called again after tags are bound. */
    public static void rebuild(final boolean clientView) {
        if (clientView) {
            // The compressor GUI runs on the client but reads the server's slot
            // contents, so the client keeps the server table it already has.
            return;
        }
        final Map<Item, Rule> out = new LinkedHashMap<>();
        for (final DataPackJson.Source source : sources) {
            if (!DataPackJson.modLoaded(source.root())) {
                continue;
            }
            final String rawInput = DataPackJson.string(source.root(), "input");
            if (rawInput == null) {
                ExNihiloSatellitium.LOGGER.warn("[compress] missing input in {}", source.id());
                continue;
            }
            final String rawResult = DataPackJson.string(source.root(), "result");
            if (rawResult == null) {
                ExNihiloSatellitium.LOGGER.warn("[compress] missing result in {}", source.id());
                continue;
            }
            final ResourceLocation resultId = DataPackJson.id(rawResult, "compress", source.id());
            final Item result = resultId == null
                    ? null
                    : BuiltInRegistries.ITEM.getOptional(resultId).orElse(null);
            if (result == null) {
                ExNihiloSatellitium.LOGGER.warn("[compress] unknown result {} in {}",
                        rawResult, source.id());
                continue;
            }
            for (final Item input : inputs(rawInput, source.id())) {
                if (out.putIfAbsent(input, new Rule(result)) != null) {
                    ExNihiloSatellitium.LOGGER.warn(
                            "[compress] duplicate input {} in {}, later entry skipped",
                            BuiltInRegistries.ITEM.getKey(input), source.id());
                }
            }
        }
        recipes = Map.copyOf(out);
        ExNihiloSatellitium.LOGGER.info("[compress] loaded {} recipes{}",
                recipes.size(), DataPackJson.tagsReady() ? "" : " (waiting for tags)");
    }

    private static List<Item> inputs(final String raw, final ResourceLocation file) {
        return DataPackJson.resolve(BuiltInRegistries.ITEM, raw, "compress", file).values();
    }
}
