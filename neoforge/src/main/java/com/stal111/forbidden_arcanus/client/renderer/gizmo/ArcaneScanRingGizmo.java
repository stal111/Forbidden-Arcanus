package com.stal111.forbidden_arcanus.client.renderer.gizmo;

import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoPrimitives;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.EasingType;
import net.minecraft.world.phys.Vec3;

import java.util.function.BooleanSupplier;

public record ArcaneScanRingGizmo(
        Vec3 center,
        float maxRadius,
        BooleanSupplier active
) implements Gizmo {

    private static final int DURATION_MILLIS = 750;
    private static final int RING_SEGMENTS = 48;
    private static final int RUNE_TICK_COUNT = 8;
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

    public static void emit(BlockPos originPos, float radius, BooleanSupplier active) {
        Vec3 ringCenter = new Vec3(originPos.getX() + 0.5, originPos.getY() + 0.03, originPos.getZ() + 0.5);

        Gizmos.addGizmo(new ArcaneScanRingGizmo(ringCenter, radius, active))
                .persistForMillis(DURATION_MILLIS)
                .fadeOut();
    }

    @Override
    public void emit(GizmoPrimitives primitives, float alphaMultiplier) {
        if (!this.active.getAsBoolean()) {
            return;
        }

        float progress = 1.0F - alphaMultiplier;
        float radiusEase = EasingType.OUT_CUBIC.apply(progress);

        float fadeIn = Math.clamp(progress / 0.12F, 0.0F, 1.0F);
        float fadeOut = progress < 0.45F ? 1.0F : Math.clamp(1.0F - (progress - 0.45F) / 0.55F, 0.0F, 1.0F);
        float alpha = fadeIn * fadeOut * fadeOut;

        if (alpha <= 0.01F) {
            return;
        }

        double outerRadius = START_RADIUS + (this.maxRadius - START_RADIUS) * radiusEase;
        double innerRadius = outerRadius * INNER_RADIUS_RATIO;

        this.emitRingsAndRibbon(
                primitives,
                outerRadius,
                innerRadius,
                ARGB.multiplyAlpha(OUTER_RING_COLOR, alpha),
                ARGB.multiplyAlpha(INNER_RING_COLOR, alpha),
                ARGB.multiplyAlpha(RIBBON_FILL_COLOR, alpha)
        );
        this.emitOctagram(primitives, innerRadius, progress * (Math.PI * 0.22), ARGB.multiplyAlpha(STAR_COLOR, alpha));
        this.emitRuneTicks(primitives, innerRadius, outerRadius, -progress * (Math.PI * 0.16), ARGB.multiplyAlpha(TICK_COLOR, alpha));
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
        Vec3 prevOuter = this.pointOnRing(outerRadius, 0.0);
        Vec3 prevInner = this.pointOnRing(innerRadius, 0.0);

        for (int i = 1; i <= RING_SEGMENTS; i++) {
            double angle = i * step;
            Vec3 nextOuter = this.pointOnRing(outerRadius, angle);
            Vec3 nextInner = this.pointOnRing(innerRadius, angle);

            primitives.addQuad(prevInner, nextInner, nextOuter, prevOuter, ribbonColor);
            primitives.addLine(prevOuter, nextOuter, outerColor, OUTER_LINE_WIDTH);
            primitives.addLine(prevInner, nextInner, innerColor, INNER_LINE_WIDTH);

            prevOuter = nextOuter;
            prevInner = nextInner;
        }
    }

    private void emitOctagram(GizmoPrimitives primitives, double radius, double rotation, int color) {
        this.emitInscribedSquare(primitives, radius, rotation, color);
        this.emitInscribedSquare(primitives, radius, rotation + Math.PI * 0.25, color);
    }

    private void emitInscribedSquare(GizmoPrimitives primitives, double radius, double rotation, int color) {
        Vec3 prev = this.pointOnRing(radius, rotation);

        for (int i = 1; i <= 4; i++) {
            Vec3 next = this.pointOnRing(radius, rotation + i * (Math.PI * 0.5));
            primitives.addLine(prev, next, color, SIGIL_LINE_WIDTH);
            prev = next;
        }
    }

    private void emitRuneTicks(GizmoPrimitives primitives, double innerRadius, double outerRadius, double rotation, int color) {
        double step = (Math.PI * 2.0) / RUNE_TICK_COUNT;

        for (int i = 0; i < RUNE_TICK_COUNT; i++) {
            double angle = rotation + i * step;
            primitives.addLine(this.pointOnRing(innerRadius, angle), this.pointOnRing(outerRadius, angle), color, SIGIL_LINE_WIDTH);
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
