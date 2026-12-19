package com.stal111.forbidden_arcanus.client.renderer;

import com.stal111.forbidden_arcanus.common.block.ModBlockPatterns;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoProperties;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.AABB;

public final class BlockHighlights {

    private static final float LINE_WIDTH = 2.0F;
    private static final GizmoStyle WRONG_BLOCK_STYLE = GizmoStyle.stroke(0xFFE84343, LINE_WIDTH);
    private static final GizmoStyle AREA_STYLE = GizmoStyle.stroke(0xFF5CE1E6, LINE_WIDTH);
    private static final int HIGHLIGHT_DURATION_MILLIS = 5_000;
    private static final float RIPPLE_DELAY_PER_BLOCK = 0.016F;
    private static final float MAX_RIPPLE_DELAY = 0.10F;

    private static int activeGeneration;

    private BlockHighlights() {
    }

    public static void clearMultiblockHints() {
        activeGeneration++;
    }

    static int activeGeneration() {
        return activeGeneration;
    }

    public static void highlightMismatches(BlockPos origin, Iterable<ModBlockPatterns.PatternMismatch> mismatches) {
        int generation = ++activeGeneration;

        for (ModBlockPatterns.PatternMismatch mismatch : mismatches) {
            float distance = (float) Math.sqrt(origin.distSqr(mismatch.pos()));
            float delay = Math.min(distance * RIPPLE_DELAY_PER_BLOCK, MAX_RIPPLE_DELAY);

            Gizmos.addGizmo(new MultiblockHintGizmo(mismatch.pos(), mismatch.kind(), mismatch.occupied(), delay, MultiblockHintGizmo.Pass.FILL, generation))
                    .persistForMillis(HIGHLIGHT_DURATION_MILLIS)
                    .fadeOut();

            Gizmos.addGizmo(new MultiblockHintGizmo(mismatch.pos(), mismatch.kind(), mismatch.occupied(), delay, MultiblockHintGizmo.Pass.FRAME, generation))
                    .setAlwaysOnTop()
                    .persistForMillis(HIGHLIGHT_DURATION_MILLIS)
                    .fadeOut();
        }
    }

    public static void highlightWrongPositions(Iterable<BlockPos> positions) {
        for (BlockPos pos : positions) {
            addWrongPosition(pos).persistForMillis(HIGHLIGHT_DURATION_MILLIS);
        }
    }

    public static void highlightWrongPosition(BlockPos pos) {
        addWrongPosition(pos);
    }

    public static void highlightArea(AABB area) {
        Gizmos.cuboid(area, AREA_STYLE).setAlwaysOnTop();
    }

    private static GizmoProperties addWrongPosition(BlockPos pos) {
        return Gizmos.cuboid(pos, WRONG_BLOCK_STYLE).setAlwaysOnTop();
    }
}
