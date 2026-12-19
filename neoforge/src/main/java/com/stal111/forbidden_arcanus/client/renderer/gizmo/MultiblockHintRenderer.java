package com.stal111.forbidden_arcanus.client.renderer.gizmo;

import com.stal111.forbidden_arcanus.common.block.pattern.MultiblockHints;
import com.stal111.forbidden_arcanus.common.block.pattern.MultiblockPattern;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public final class MultiblockHintRenderer implements MultiblockHints.Renderer {

    private static final int HIGHLIGHT_DURATION_MILLIS = 5_000;
    private static final int SCAN_RING_DURATION_MILLIS = 750;
    private static final float RIPPLE_DELAY_PER_BLOCK = 0.016F;
    private static final float MAX_RIPPLE_DELAY = 0.10F;
    private static final float MIN_SCAN_RING_RADIUS = 2.2F;
    private static final float MAX_SCAN_RING_RADIUS = 5.5F;

    private AtomicBoolean activeToken = new AtomicBoolean(false);

    @Override
    public void show(BlockPos origin, List<MultiblockPattern.Mismatch> mismatches) {
        this.activeToken.set(false);
        AtomicBoolean token = new AtomicBoolean(true);
        this.activeToken = token;

        float maxHorizontalDist = 0.0F;

        for (MultiblockPattern.Mismatch mismatch : mismatches) {
            float distance = (float) Math.sqrt(origin.distSqr(mismatch.pos()));
            float delay = Math.min(distance * RIPPLE_DELAY_PER_BLOCK, MAX_RIPPLE_DELAY);
            float horizontalDist = (float) Math.hypot(mismatch.pos().getX() - origin.getX(), mismatch.pos().getZ() - origin.getZ());
            maxHorizontalDist = Math.max(maxHorizontalDist, horizontalDist);

            MultiblockHintStyle style = MultiblockHintStyle.of(mismatch.hint());

            Gizmos.addGizmo(new MultiblockHintGizmo(mismatch.pos(), style, mismatch.occupied(), delay, MultiblockHintGizmo.Pass.FOREGROUND, token::get))
                    .persistForMillis(HIGHLIGHT_DURATION_MILLIS)
                    .fadeOut();

            Gizmos.addGizmo(new MultiblockHintGizmo(mismatch.pos(), style, mismatch.occupied(), delay, MultiblockHintGizmo.Pass.XRAY, token::get))
                    .setAlwaysOnTop()
                    .persistForMillis(HIGHLIGHT_DURATION_MILLIS)
                    .fadeOut();
        }

        float scanRadius = Math.clamp(maxHorizontalDist + 0.85F, MIN_SCAN_RING_RADIUS, MAX_SCAN_RING_RADIUS);
        Vec3 ringCenter = new Vec3(origin.getX() + 0.5, origin.getY() + 0.03, origin.getZ() + 0.5);

        Gizmos.addGizmo(new ArcaneScanRingGizmo(ringCenter, scanRadius, token::get))
                .persistForMillis(SCAN_RING_DURATION_MILLIS)
                .fadeOut();
    }

    @Override
    public void clear() {
        this.activeToken.set(false);
    }
}
