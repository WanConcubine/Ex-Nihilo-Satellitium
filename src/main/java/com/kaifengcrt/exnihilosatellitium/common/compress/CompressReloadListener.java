package com.kaifengcrt.exnihilosatellitium.common.compress;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/** Server-side reload hook for the compressor table. */
public final class CompressReloadListener extends SimplePreparableReloadListener<Void> {

    private final boolean clientView;

    public CompressReloadListener(final boolean clientView) {
        this.clientView = clientView;
    }

    @Override
    protected Void prepare(final ResourceManager manager, final ProfilerFiller profiler) {
        return null;
    }

    @Override
    protected void apply(final Void unused, final ResourceManager manager, final ProfilerFiller profiler) {
        CompressRecipes.load(manager, this.clientView);
    }
}
