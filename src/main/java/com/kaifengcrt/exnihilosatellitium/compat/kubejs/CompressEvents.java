package com.kaifengcrt.exnihilosatellitium.compat.kubejs;

import com.google.gson.JsonObject;
import com.kaifengcrt.exnihilosatellitium.common.table.CustomizationOverlay;
import com.kaifengcrt.exnihilosatellitium.common.table.TableId;

/** KubeJS binding: {@code CompressEvents.add('exnihilosatellitium:iron_broken', 'exnihilosatellitium:iron_ore_gravel')}. */
public final class CompressEvents {

    public void add(final String input, final String result) {
        KubeJSBridge.submit(TableId.COMPRESS, CustomizationOverlay.Action.ADD, rule(input, result));
    }

    public void remove(final String input) {
        final JsonObject root = KubeJSBridge.input(input);
        root.addProperty("remove", true);
        KubeJSBridge.submit(TableId.COMPRESS, CustomizationOverlay.Action.REMOVE, root);
    }

    public void replace(final String input, final String result) {
        KubeJSBridge.submit(TableId.COMPRESS, CustomizationOverlay.Action.REPLACE,
                rule(input, result));
    }

    public void addJson(final String json) {
        KubeJSBridge.submit(TableId.COMPRESS, CustomizationOverlay.Action.ADD, KubeJSBridge.parse(json));
    }

    public void removeJson(final String json) {
        KubeJSBridge.submit(TableId.COMPRESS, CustomizationOverlay.Action.REMOVE, KubeJSBridge.parse(json));
    }

    public void replaceJson(final String json) {
        KubeJSBridge.submit(TableId.COMPRESS, CustomizationOverlay.Action.REPLACE, KubeJSBridge.parse(json));
    }

    private static JsonObject rule(final String input, final String result) {
        final JsonObject root = KubeJSBridge.input(input);
        root.addProperty("result", result);
        return root;
    }
}
