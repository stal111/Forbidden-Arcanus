package com.stal111.forbidden_arcanus.client.renderer.gizmo;

import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.CuboidGizmo;
import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoPrimitives;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.util.EasingType;
import net.minecraft.util.Util;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.valhelsia.valhelsia_core.api.common.block.pattern.MultiblockHintStyle;

import java.util.EnumMap;
import java.util.Map;

public final class MultiblockHintGizmo implements Gizmo {

    private static final double EMPTY_INSET = 0.04;
    private static final double OCCUPIED_OUTSET = 0.004;
    private static final double OCCUPIED_FRAME_OFFSET = 0.002;
    private static final float APPEAR_DURATION_SECONDS = 0.30F;

    private static final float FOREGROUND_LINE_WIDTH = 2.2F;
    private static final float FOREGROUND_MOTIF_WIDTH = 1.8F;
    private static final float XRAY_LINE_WIDTH = 1.4F;
    private static final float XRAY_MOTIF_WIDTH = 1.2F;
    private static final double BRACKET_ARM_RATIO = 0.24;
    private static final int MOTE_COUNT = 2;

    private static final Map<MultiblockHintStyle.Motif, MotifRenderer> MOTIF_RENDERERS = createMotifRenderers();

    public static final CellDecorator RISING_MOTES = MultiblockHintGizmo::emitRisingMotes;

    private final BlockPos pos;
    private final MultiblockHintStyle style;
    private final boolean occupied;
    private final long pinnedAtMillis;
    private final float rippleDelaySeconds;
    private final Focus focus;
    private final CellDecorator cellDecorator;
    private final Pass pass;

    private MultiblockHintGizmo(
            BlockPos pos,
            MultiblockHintStyle style,
            boolean occupied,
            long pinnedAtMillis,
            float rippleDelaySeconds,
            Focus focus,
            CellDecorator cellDecorator,
            Pass pass
    ) {
        this.pos = pos;
        this.style = style;
        this.occupied = occupied;
        this.pinnedAtMillis = pinnedAtMillis;
        this.rippleDelaySeconds = rippleDelaySeconds;
        this.focus = focus;
        this.cellDecorator = cellDecorator;
        this.pass = pass;
    }

    public static void submit(
            BlockPos pos,
            MultiblockHintStyle style,
            boolean occupied,
            long pinnedAtMillis,
            float rippleDelaySeconds,
            Focus focus,
            CellDecorator cellDecorator
    ) {
        Gizmos.addGizmo(new MultiblockHintGizmo(pos, style, occupied, pinnedAtMillis, rippleDelaySeconds, focus, cellDecorator, Pass.FOREGROUND));
        Gizmos.addGizmo(new MultiblockHintGizmo(pos, style, occupied, pinnedAtMillis, rippleDelaySeconds, focus, cellDecorator, Pass.XRAY)).setAlwaysOnTop();
    }

    @Override
    public void emit(GizmoPrimitives primitives, float alphaMultiplier) {
        float elapsedSeconds = (Util.getMillis() - this.pinnedAtMillis) / 1000.0F;
        if (elapsedSeconds <= this.rippleDelaySeconds) {
            return;
        }

        float activeSeconds = elapsedSeconds - this.rippleDelaySeconds;
        float appearEase = EasingType.OUT_CUBIC.apply(Math.clamp(activeSeconds / APPEAR_DURATION_SECONDS, 0.0F, 1.0F));
        float pulse = 0.88F + 0.12F * (float) Math.sin(activeSeconds * Math.PI * 1.2);
        float alpha = appearEase * pulse * alphaMultiplier;

        if (alpha <= 0.01F) {
            return;
        }

        double fillHalf = this.computeFillHalf(appearEase);
        double frameHalf = this.occupied ? fillHalf + OCCUPIED_FRAME_OFFSET : fillHalf;
        Vec3 center = Vec3.atCenterOf(this.pos);

        if (this.pass == Pass.FOREGROUND) {
            this.emitForeground(primitives, center, fillHalf, frameHalf, activeSeconds, alpha);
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

    private void emitForeground(GizmoPrimitives primitives, Vec3 center, double fillHalf, double frameHalf, float activeSeconds, float alpha) {
        int fillColor = scaleAlpha(this.style.fillColor(), alpha * this.focus.fillAlphaScale);
        AABB fillBox = AABB.ofSize(center, fillHalf * 2.0, fillHalf * 2.0, fillHalf * 2.0);
        new CuboidGizmo(fillBox, GizmoStyle.fill(fillColor), false).emit(primitives, 1.0F);

        int strokeColor = scaleAlpha(this.style.strokeColor(), alpha * this.focus.strokeAlphaScale);
        emitCornerBrackets(primitives, center, frameHalf, strokeColor, FOREGROUND_LINE_WIDTH * this.focus.lineWidthScale);
        motifRenderer(this.style.motif()).emit(primitives, center, frameHalf, strokeColor, FOREGROUND_MOTIF_WIDTH * this.focus.lineWidthScale);

        if (!this.occupied && this.focus != Focus.DIMMED) {
            this.cellDecorator.emit(primitives, this.pos, this.style, center, fillHalf, activeSeconds, alpha);
        }
    }

    private void emitXray(GizmoPrimitives primitives, Vec3 center, double frameHalf, float alpha) {
        int xrayColor = scaleAlpha(this.style.strokeColor(), alpha * this.style.xrayAlphaScale() * this.focus.xrayAlphaScale);
        emitCornerBrackets(primitives, center, frameHalf, xrayColor, XRAY_LINE_WIDTH * this.focus.lineWidthScale);
        motifRenderer(this.style.motif()).emit(primitives, center, frameHalf, xrayColor, XRAY_MOTIF_WIDTH * this.focus.lineWidthScale);
    }

    private static void emitRisingMotes(
            GizmoPrimitives primitives,
            BlockPos pos,
            MultiblockHintStyle style,
            Vec3 center,
            double half,
            float activeSeconds,
            float alpha
    ) {
        long hash = pos.asLong() * 0x9E3779B97F4A7C15L;
        int baseColor = style.strokeColor();
        double y0 = center.y - half;
        double height = half * 2.0;

        for (int i = 0; i < MOTE_COUNT; i++) {
            long h = Long.rotateLeft(hash, i * 21) ^ (i * 0x517CC1B727220A95L);
            float phaseOffset = (h & 0xFFL) / 255.0F;
            double ox = ((((h >>> 8) & 0xFFL) / 255.0) * 2.0 - 1.0) * (half * 0.45);
            double oz = ((((h >>> 16) & 0xFFL) / 255.0) * 2.0 - 1.0) * (half * 0.45);

            float t = (activeSeconds * 0.44F + phaseOffset) % 1.0F;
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

    private static Map<MultiblockHintStyle.Motif, MotifRenderer> createMotifRenderers() {
        Map<MultiblockHintStyle.Motif, MotifRenderer> map = new EnumMap<>(MultiblockHintStyle.Motif.class);
        map.put(MultiblockHintStyle.Motif.NONE, MotifRenderer.NONE);
        map.put(MultiblockHintStyle.Motif.SQUARE, MultiblockHintGizmo::emitSquareMotif);
        map.put(MultiblockHintStyle.Motif.DIAMOND, MultiblockHintGizmo::emitDiamondMotif);
        map.put(MultiblockHintStyle.Motif.CROSS, MultiblockHintGizmo::emitCrossMotif);
        return map;
    }

    private static MotifRenderer motifRenderer(MultiblockHintStyle.Motif motif) {
        return MOTIF_RENDERERS.getOrDefault(motif, MotifRenderer.NONE);
    }

    private static void emitSquareMotif(GizmoPrimitives primitives, Vec3 center, double half, int color, float lineWidth) {
        double topY = center.y + half;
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

    private static void emitDiamondMotif(GizmoPrimitives primitives, Vec3 center, double half, int color, float lineWidth) {
        double topY = center.y + half;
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

    private static void emitCrossMotif(GizmoPrimitives primitives, Vec3 center, double half, int color, float lineWidth) {
        double topY = center.y + half;
        double m = half * 0.50;
        primitives.addLine(new Vec3(center.x - m, topY, center.z - m), new Vec3(center.x + m, topY, center.z + m), color, lineWidth);
        primitives.addLine(new Vec3(center.x + m, topY, center.z - m), new Vec3(center.x - m, topY, center.z + m), color, lineWidth);
    }

    private static int scaleAlpha(int color, float factor) {
        float alpha = Math.clamp(ARGB.alphaFloat(color) * factor, 0.0F, 0.99F);
        return ARGB.color(alpha, color);
    }

    @FunctionalInterface
    public interface CellDecorator {

        CellDecorator NONE = (_, _, _, _, _, _, _) -> {};

        void emit(GizmoPrimitives primitives, BlockPos pos, MultiblockHintStyle style, Vec3 center, double half, float activeSeconds, float alpha);
    }

    @FunctionalInterface
    public interface MotifRenderer {

        MotifRenderer NONE = (_, _, _, _, _) -> {};

        void emit(GizmoPrimitives primitives, Vec3 center, double half, int color, float lineWidth);
    }

    public enum Focus {
        NORMAL(1.0F, 1.0F, 1.0F, 1.0F),
        EMPHASIZED(1.12F, 1.45F, 1.25F, 1.18F),
        DIMMED(0.32F, 0.25F, 0.35F, 0.85F);

        private final float strokeAlphaScale;
        private final float fillAlphaScale;
        private final float xrayAlphaScale;
        private final float lineWidthScale;

        Focus(float strokeAlphaScale, float fillAlphaScale, float xrayAlphaScale, float lineWidthScale) {
            this.strokeAlphaScale = strokeAlphaScale;
            this.fillAlphaScale = fillAlphaScale;
            this.xrayAlphaScale = xrayAlphaScale;
            this.lineWidthScale = lineWidthScale;
        }
    }

    private enum Pass {
        FOREGROUND,
        XRAY
    }
}
