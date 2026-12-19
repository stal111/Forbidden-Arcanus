package com.stal111.forbidden_arcanus.client.renderer;

import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoPrimitives;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;

/**
 * Expanding arcane magic circle that sweeps outward from the interaction anchor
 * in sync with the multiblock hint ripple.
 */
public record ArcaneScanRingGizmo(
        Vec3 center,
        float maxRadius,
        int generation
) implements Gizmo {

    private static final int RING_SEGMENTS = 48;
    private static final float START_RADIUS = 0.45F;
    private static final float INNER_RADIUS_RATIO = 0.86F;
    private static final float OUTER_LINE_WIDTH = 2.4F;
    private static final float INNER_LINE_WIDTH = 1.5F;
    private static final float SIGIL_LINE_WIDTH = 1.3F;

    private static final int OUTER_RING_COLOR = 0xE6F5C242;
    private static final int INNER_RING_COLOR = 0xCCA974FF;
    private static final int RIBBON_FILL_COLOR = 0x2AB882FF;
    private static final int STAR_COLOR = 0x99F5C242;
    private static final int TICK_COLOR = 0xB85CE1E6;

    @Override
    public void emit(GizmoPrimitives primitives, float alphaMultiplier) {
        if (this.generation != BlockHighlights.activeGeneration()) {
            return;
        }

        float progress = 1.0F - alphaMultiplier;
        float inv = 1.0F - progress;
        float radiusEase = 1.0F - inv * inv * inv;

        float fadeIn = Math.clamp(progress / 0.12F, 0.0F, 1.0F);
        float fadeOut = progress < 0.45F
                ? 1.0F
                : Math.clamp(1.0F - (progress - 0.45F) / 0.55F, 0.0F, 1.0F);
        fadeOut *= fadeOut;

        float alpha = fadeIn * fadeOut;
        if (alpha <= 0.01F) {
            return;
        }

        double outerRadius = START_RADIUS + (this.maxRadius - START_RADIUS) * radiusEase;
        double innerRadius = outerRadius * INNER_RADIUS_RATIO;

        int outerColor = ARGB.multiplyAlpha(OUTER_RING_COLOR, alpha);
        int innerColor = ARGB.multiplyAlpha(INNER_RING_COLOR, alpha);
        int ribbonColor = ARGB.multiplyAlpha(RIBBON_FILL_COLOR, alpha);
        int starColor = ARGB.multiplyAlpha(STAR_COLOR, alpha);
        int tickColor = ARGB.multiplyAlpha(TICK_COLOR, alpha);

        emitRingsAndRibbon(primitives, outerRadius, innerRadius, outerColor, innerColor, ribbonColor);
        emitOctagram(primitives, innerRadius, progress * (Math.PI * 0.22), starColor);
        emitRuneTicks(primitives, innerRadius, outerRadius, -progress * (Math.PI * 0.16), tickColor);
    }

    private void emitRingsAndRibbon(
            GizmoPrimitives primitives,
            double outerRadius,
            double innerRadius,
            int outerColor,
            int innerColor,
            int ribbonColor
    ) {
        double step = (Math.PI * 2.0) / RING_SEGMENTS;
        Vec3 prevOuter = pointOnRing(outerRadius, 0.0);
        Vec3 prevInner = pointOnRing(innerRadius, 0.0);

        for (int i = 1; i <= RING_SEGMENTS; i++) {
            double angle = i * step;
            Vec3 nextOuter = pointOnRing(outerRadius, angle);
            Vec3 nextInner = pointOnRing(innerRadius, angle);

            primitives.addQuad(prevInner, nextInner, nextOuter, prevOuter, ribbonColor);
            primitives.addLine(prevOuter, nextOuter, outerColor, OUTER_LINE_WIDTH);
            primitives.addLine(prevInner, nextInner, innerColor, INNER_LINE_WIDTH);

            prevOuter = nextOuter;
            prevInner = nextInner;
        }
    }

    private void emitOctagram(GizmoPrimitives primitives, double radius, double rotation, int color) {
        emitInscribedSquare(primitives, radius, rotation, color);
        emitInscribedSquare(primitives, radius, rotation + Math.PI * 0.25, color);
    }

    private void emitInscribedSquare(GizmoPrimitives primitives, double radius, double rotation, int color) {
        Vec3 prev = pointOnRing(radius, rotation);

        for (int i = 1; i <= 4; i++) {
            Vec3 next = pointOnRing(radius, rotation + i * (Math.PI * 0.5));
            primitives.addLine(prev, next, color, SIGIL_LINE_WIDTH);
            prev = next;
        }
    }

    private void emitRuneTicks(GizmoPrimitives primitives, double innerRadius, double outerRadius, double rotation, int color) {
        int count = 8;
        double step = (Math.PI * 2.0) / count;

        for (int i = 0; i < count; i++) {
            double angle = rotation + i * step;
            primitives.addLine(pointOnRing(innerRadius, angle), pointOnRing(outerRadius, angle), color, SIGIL_LINE_WIDTH);
        }
    }

    private Vec3 pointOnRing(double radius, double angle) {
        return new Vec3(
                this.center.x + Math.cos(angle) * radius,
                this.center.y,
                this.center.z + Math.sin(angle) * radius
        );
    }
}
