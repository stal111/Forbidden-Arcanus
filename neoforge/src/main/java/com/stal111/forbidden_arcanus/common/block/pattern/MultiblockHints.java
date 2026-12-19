package com.stal111.forbidden_arcanus.common.block.pattern;

import net.minecraft.core.BlockPos;

import java.util.List;

/**
 * Common entry point for displaying client-side multiblock mismatch projections
 * without coupling common code to client renderer classes.
 */
public final class MultiblockHints {

    private static final Renderer NOOP = new Renderer() {
        @Override
        public void show(BlockPos origin, List<MultiblockPattern.Mismatch> mismatches) {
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

    public static void show(BlockPos origin, List<MultiblockPattern.Mismatch> mismatches) {
        if (!mismatches.isEmpty()) {
            renderer.show(origin, mismatches);
        }
    }

    public static void clear() {
        renderer.clear();
    }

    public interface Renderer {

        void show(BlockPos origin, List<MultiblockPattern.Mismatch> mismatches);

        void clear();
    }
}
