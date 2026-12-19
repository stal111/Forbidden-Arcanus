package com.stal111.forbidden_arcanus.client.renderer.gizmo;

import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.CuboidGizmo;
import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoPrimitives;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.function.BooleanSupplier;

public record MultiblockHintGizmo(
        BlockPos pos,
        MultiblockHintStyle style,
        boolean occupied,
        float rippleDelay,
        Pass pass,
        BooleanSupplier active
) implements Gizmo {

    private static final double EMPTY_INSET = 0.04;
    private static final double OCCUPIED_OUTSET = 0.004;
    private static final double OCCUPIED_FRAME_OFFSET = 0.002;
    private static final float APPEAR_DURATION = 0.06F;
    private static final float FADE_START = 0.76F;

    private static final float FOREGROUND_LINE_WIDTH = 2.2F;
    private static final float FOREGROUND_MOTIF_WIDTH = 1.8F;
    private static final float XRAY_LINE_WIDTH = 1.4F;
    private static final float XRAY_MOTIF_WIDTH = 1.2F;
    private static final double BRACKET_ARM_RATIO = 0.24;
    private static final int MOTE_COUNT = 2;

    @Override
    public void emit(GizmoPrimitives primitives, float alphaMultiplier) {
        if (!this.active.getAsBoolean()) {
            return;
        }

        float progress = 1.0F - alphaMultiplier;
        if (progress <= this.rippleDelay) {
            return;
        }

        float elapsed = progress - this.rippleDelay;
        float appearEase = easeOutCubic(Math.clamp(elapsed / APPEAR_DURATION, 0.0F, 1.0F));
        float fadeOut = progress < FADE_START
                ? 1.0F
                : Math.clamp(1.0F - (progress - FADE_START) / (1.0F - FADE_START), 0.0F, 1.0F);
        float pulse = 0.88F + 0.12F * (float) Math.sin(elapsed * Math.PI * 6.0);
        float alpha = appearEase * fadeOut * fadeOut * pulse;

        if (alpha <= 0.01F) {
            return;
        }

        double fillHalf = this.computeFillHalf(appearEase);
        double frameHalf = this.occupied ? fillHalf + OCCUPIED_FRAME_OFFSET : fillHalf;
        Vec3 center = Vec3.atCenterOf(this.pos);

        if (this.pass == Pass.FOREGROUND) {
            this.emitForeground(primitives, center, fillHalf, frameHalf, elapsed, alpha);
        } else {
            this.emitXray(primitives, center, frameHalf, alpha);
        }
    }

    private double computeFillHalf(float appearEase) {
        if (this.occupied) {
            return 0.5 + OCCUPIED_OUTSET + (1.0 - appearEase) * 0.04;
        }

        double scale = 0.78 + 0.22 * appearEase;
        return (0.5 - EMPTY_INSET) * scale;
    }

    private void emitForeground(GizmoPrimitives primitives, Vec3 center, double fillHalf, double frameHalf, float elapsed, float alpha) {
        int fillColor = ARGB.multiplyAlpha(this.style.fillColor(), alpha);
        AABB fillBox = AABB.ofSize(center, fillHalf * 2.0, fillHalf * 2.0, fillHalf * 2.0);
        new CuboidGizmo(fillBox, GizmoStyle.fill(fillColor), false).emit(primitives, 1.0F);

        int strokeColor = ARGB.multiplyAlpha(this.style.strokeColor(), alpha);
        emitCornerBrackets(primitives, center, frameHalf, strokeColor, FOREGROUND_LINE_WIDTH);
        emitMotif(primitives, this.style.motif(), center, frameHalf, strokeColor, FOREGROUND_MOTIF_WIDTH);

        if (!this.occupied) {
            this.emitRisingMotes(primitives, center, fillHalf, elapsed, alpha);
        }
    }

    private void emitXray(GizmoPrimitives primitives, Vec3 center, double frameHalf, float alpha) {
        int xrayColor = ARGB.multiplyAlpha(this.style.strokeColor(), alpha * this.style.xrayAlphaScale());
        emitCornerBrackets(primitives, center, frameHalf, xrayColor, XRAY_LINE_WIDTH);
        emitMotif(primitives, this.style.motif(), center, frameHalf, xrayColor, XRAY_MOTIF_WIDTH);
    }

    private void emitRisingMotes(GizmoPrimitives primitives, Vec3 center, double half, float elapsed, float alpha) {
        long hash = this.pos.asLong() * 0x9E3779B97F4A7C15L;
        int baseColor = this.style.strokeColor();
        double y0 = center.y - half;
        double height = half * 2.0;

        for (int i = 0; i < MOTE_COUNT; i++) {
            long h = Long.rotateLeft(hash, i * 21) ^ (i * 0x517CC1B727220A95L);
            float phaseOffset = (h & 0xFFL) / 255.0F;
            double ox = ((((h >>> 8) & 0xFFL) / 255.0) * 2.0 - 1.0) * (half * 0.45);
            double oz = ((((h >>> 16) & 0xFFL) / 255.0) * 2.0 - 1.0) * (half * 0.45);

            float t = (elapsed * 2.2F + phaseOffset) % 1.0F;
            float moteFade = (float) Math.sin(t * Math.PI);
            if (moteFade <= 0.02F) {
                continue;
            }

            double swirl = t * Math.PI * 2.0 + i * 2.1;
            double x = center.x + ox + Math.cos(swirl) * 0.04;
            double y = y0 + height * (0.12 + 0.78 * t);
            double z = center.z + oz + Math.sin(swirl) * 0.04;

            int color = ARGB.multiplyAlpha(baseColor, alpha * moteFade * 0.9F);
            primitives.addPoint(new Vec3(x, y, z), color, 3.2F + 1.4F * moteFade);
        }
    }

    private static void emitCornerBrackets(GizmoPrimitives primitives, Vec3 center, double half, int color, float lineWidth) {
        double arm = half * 2.0 * BRACKET_ARM_RATIO;

        for (int sx = -1; sx <= 1; sx += 2) {
            double x = center.x + sx * half;
            double dx = -sx * arm;

            for (int sy = -1; sy <= 1; sy += 2) {
                double y = center.y + sy * half;
                double dy = -sy * arm;

                for (int sz = -1; sz <= 1; sz += 2) {
                    double z = center.z + sz * half;
                    double dz = -sz * arm;

                    Vec3 corner = new Vec3(x, y, z);
                    primitives.addLine(corner, new Vec3(x + dx, y, z), color, lineWidth);
                    primitives.addLine(corner, new Vec3(x, y + dy, z), color, lineWidth);
                    primitives.addLine(corner, new Vec3(x, y, z + dz), color, lineWidth);
                }
            }
        }
    }

    private static void emitMotif(GizmoPrimitives primitives, MultiblockHintStyle.Motif motif, Vec3 center, double half, int color, float lineWidth) {
        double topY = center.y + half;

        switch (motif) {
            case SQUARE -> {
                double m = half * 0.52;
                Vec3 a = new Vec3(center.x - m, topY, center.z - m);
                Vec3 b = new Vec3(center.x + m, topY, center.z - m);
                Vec3 c = new Vec3(center.x + m, topY, center.z + m);
                Vec3 d = new Vec3(center.x - m, topY, center.z + m);

                primitives.addLine(a, b, color, lineWidth);
                primitives.addLine(b, c, color, lineWidth);
                primitives.addLine(c, d, color, lineWidth);
                primitives.addLine(d, a, color, lineWidth);
            }
            case DIAMOND -> {
                double r = half * 0.60;
                Vec3 n = new Vec3(center.x, topY, center.z - r);
                Vec3 e = new Vec3(center.x + r, topY, center.z);
                Vec3 s = new Vec3(center.x, topY, center.z + r);
                Vec3 w = new Vec3(center.x - r, topY, center.z);

                primitives.addLine(n, e, color, lineWidth);
                primitives.addLine(e, s, color, lineWidth);
                primitives.addLine(s, w, color, lineWidth);
                primitives.addLine(w, n, color, lineWidth);
            }
            case CROSS -> {
                double m = half * 0.50;
                primitives.addLine(new Vec3(center.x - m, topY, center.z - m), new Vec3(center.x + m, topY, center.z + m), color, lineWidth);
                primitives.addLine(new Vec3(center.x + m, topY, center.z - m), new Vec3(center.x - m, topY, center.z + m), color, lineWidth);
            }
            case NONE -> {
            }
        }
    }

    private static float easeOutCubic(float t) {
        float inv = 1.0F - t;
        return 1.0F - inv * inv * inv;
    }

    public enum Pass {
        FOREGROUND,
        XRAY
    }
}
