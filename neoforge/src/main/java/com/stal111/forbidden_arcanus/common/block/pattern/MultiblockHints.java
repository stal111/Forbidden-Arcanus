package com.stal111.forbidden_arcanus.common.block.pattern;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.valhelsia.valhelsia_core.api.common.block.pattern.UpwardsBlockPattern;
import org.jspecify.annotations.Nullable;

/**
 * Common entry point for pinning and clearing client-side multiblock projections
 * without coupling common code to client renderer classes.
 */
public final class MultiblockHints {

    private static final Renderer NOOP = new Renderer() {
        @Override
        public void togglePin(Level level, UpwardsBlockPattern pattern, BlockPos originPos, BlockPos anchorPos, @Nullable Direction preferredForwards) {
        }

        @Override
        public void clear() {
        }
    };

    private static volatile Renderer renderer = NOOP;

    private MultiblockHints() {
    }

    public static void setRenderer(Renderer renderer) {
        MultiblockHints.renderer = renderer;
    }

    public static void togglePin(Level level, UpwardsBlockPattern pattern, BlockPos pos, @Nullable Direction preferredForwards) {
        togglePin(level, pattern, pos, pos, preferredForwards);
    }

    public static void togglePin(Level level, UpwardsBlockPattern pattern, BlockPos originPos, BlockPos anchorPos, @Nullable Direction preferredForwards) {
        if (!level.isClientSide()) {
            return;
        }

        renderer.togglePin(level, pattern, originPos, anchorPos, preferredForwards);
    }

    public static void clear(Level level) {
        if (!level.isClientSide()) {
            return;
        }

        renderer.clear();
    }

    public interface Renderer {

        void togglePin(Level level, UpwardsBlockPattern pattern, BlockPos originPos, BlockPos anchorPos, @Nullable Direction preferredForwards);

        void clear();
    }
}
