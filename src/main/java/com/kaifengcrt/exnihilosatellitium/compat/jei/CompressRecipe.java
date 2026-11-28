package com.kaifengcrt.exnihilosatellitium.compat.jei;

import com.kaifengcrt.exnihilosatellitium.common.compress.CompressRecipes;
import net.minecraft.world.item.Item;

import java.util.List;

/** JEI-facing snapshot: one 4->1 compressor rule. */
public record CompressRecipe(Item input, Item result) {

    public static List<CompressRecipe> all() {
        return CompressRecipes.all().stream()
                .map(entry -> new CompressRecipe(entry.getKey(), entry.getValue().result()))
                .toList();
    }
}
