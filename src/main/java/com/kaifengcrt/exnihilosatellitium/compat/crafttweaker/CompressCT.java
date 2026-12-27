package com.kaifengcrt.exnihilosatellitium.compat.crafttweaker;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.google.gson.JsonObject;
import com.kaifengcrt.exnihilosatellitium.common.table.CustomizationOverlay;
import com.kaifengcrt.exnihilosatellitium.common.table.TableId;
import org.openzen.zencode.java.ZenCodeType;

/** ZenScript: {@code mods.exnihilosatellitium.Compress.add("exnihilosatellitium:iron_broken", "exnihilosatellitium:iron_ore_gravel");}. */
@ZenRegister
@ZenCodeType.Name("mods.exnihilosatellitium.Compress")
public final class CompressCT {

    @ZenCodeType.Method
    public static void add(final String input, final String result) {
        CraftTweakerBridge.submit(TableId.COMPRESS, CustomizationOverlay.Action.ADD, rule(input, result));
    }

    @ZenCodeType.Method
    public static void remove(final String input) {
        final JsonObject root = CraftTweakerBridge.input(input);
        root.addProperty("remove", true);
        CraftTweakerBridge.submit(TableId.COMPRESS, CustomizationOverlay.Action.REMOVE, root);
    }

    @ZenCodeType.Method
    public static void replace(final String input, final String result) {
        CraftTweakerBridge.submit(TableId.COMPRESS, CustomizationOverlay.Action.REPLACE,
                rule(input, result));
    }

    @ZenCodeType.Method
    public static void addJson(final String json) {
        CraftTweakerBridge.submit(TableId.COMPRESS, CustomizationOverlay.Action.ADD,
                CraftTweakerBridge.parse(json));
    }

    @ZenCodeType.Method
    public static void removeJson(final String json) {
        CraftTweakerBridge.submit(TableId.COMPRESS, CustomizationOverlay.Action.REMOVE,
                CraftTweakerBridge.parse(json));
    }

    @ZenCodeType.Method
    public static void replaceJson(final String json) {
        CraftTweakerBridge.submit(TableId.COMPRESS, CustomizationOverlay.Action.REPLACE,
                CraftTweakerBridge.parse(json));
    }

    private static JsonObject rule(final String input, final String result) {
        final JsonObject root = CraftTweakerBridge.input(input);
        root.addProperty("result", result);
        return root;
    }
}
