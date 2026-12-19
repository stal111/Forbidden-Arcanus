package com.stal111.forbidden_arcanus.client.renderer;

import com.stal111.forbidden_arcanus.common.block.ModBlockPatterns;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.Gizmo;
import net.minecraft.gizmos.GizmoPrimitives;
import net.minecraft.util.ARGB;
import net.minecraft.world.phys.Vec3;

public record MultiblockHintGizmo(
        BlockPos pos,
        ModBlockPatterns.HintKind kind,
        boolean occupied,
        float rippleDelay,
        Pass pass,
        int generation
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
    private static final float XRAY_ALPHA_SCALE = 0.26F;
    private static final float XRAY_AIR_ALPHA_SCALE = 0.50F;

    private static final int MOTE_COUNT = 2;

    @Override
    public void emit(GizmoPrimitives primitives, float alphaMultiplier) {
        if (this.generation != BlockHighlights.activeGeneration()) {
            return;
        }

        float progress = 1.0F - alphaMultiplier;
        if (progress <= this.rippleDelay) {
            return;
        }

        float elapsed = progress - this.rippleDelay;
        float appearT = Math.clamp(elapsed / APPEAR_DURATION, 0.0F, 1.0F);
        float invAppear = 1.0F - appearT;
        float appearEase = 1.0F - invAppear * invAppear * invAppear;

        float fadeOut = progress < FADE_START
                ? 1.0F
                : Math.clamp(1.0F - (progress - FADE_START) / (1.0F - FADE_START), 0.0F, 1.0F);
        fadeOut *= fadeOut;

        float pulse = 0.88F + 0.12F * (float) Math.sin(elapsed * Math.PI * 6.0);
        float alpha = appearEase * fadeOut * pulse;
        if (alpha <= 0.01F) {
            return;
        }

        double fillHalf;
        double frameHalf;
        if (this.occupied) {
            fillHalf = 0.5 + OCCUPIED_OUTSET + (1.0 - appearEase) * 0.04;
            frameHalf = fillHalf + OCCUPIED_FRAME_OFFSET;
        } else {
            double scale = 0.78 + 0.22 * appearEase;
            fillHalf = (0.5 - EMPTY_INSET) * scale;
            frameHalf = fillHalf;
        }

        double cx = this.pos.getX() + 0.5;
        double cy = this.pos.getY() + 0.5;
        double cz = this.pos.getZ() + 0.5;

        if (this.pass == Pass.FOREGROUND) {
            int fillColor = ARGB.multiplyAlpha(fillColor(this.kind), alpha);
            emitFilledBox(primitives, cx - fillHalf, cy - fillHalf, cz - fillHalf, cx + fillHalf, cy + fillHalf, cz + fillHalf, fillColor);

            int strokeColor = ARGB.multiplyAlpha(strokeColor(this.kind), alpha);
            double arm = (frameHalf * 2.0) * 0.24;
            emitCornerBrackets(primitives, cx - frameHalf, cy - frameHalf, cz - frameHalf, cx + frameHalf, cy + frameHalf, cz + frameHalf, arm, strokeColor, FOREGROUND_LINE_WIDTH);
            emitMotif(primitives, this.kind, cx, cz, cy + frameHalf, frameHalf, strokeColor, FOREGROUND_MOTIF_WIDTH);

            if (!this.occupied) {
                emitRisingMotes(primitives, cx, cy, cz, fillHalf, elapsed, alpha);
            }
            return;
        }

        float xrayScale = this.kind == ModBlockPatterns.HintKind.AIR ? XRAY_AIR_ALPHA_SCALE : XRAY_ALPHA_SCALE;
        int xrayColor = ARGB.multiplyAlpha(strokeColor(this.kind), alpha * xrayScale);
        double arm = (frameHalf * 2.0) * 0.24;
        emitCornerBrackets(primitives, cx - frameHalf, cy - frameHalf, cz - frameHalf, cx + frameHalf, cy + frameHalf, cz + frameHalf, arm, xrayColor, XRAY_LINE_WIDTH);
        emitMotif(primitives, this.kind, cx, cz, cy + frameHalf, frameHalf, xrayColor, XRAY_MOTIF_WIDTH);
    }

    private void emitRisingMotes(
            GizmoPrimitives primitives,
            double cx, double cy, double cz,
            double half,
            float elapsed,
            float alpha
    ) {
        long hash = this.pos.asLong() * 0x9E3779B97F4A7C15L;
        int baseColor = strokeColor(this.kind);
        double y0 = cy - half;
        double height = half * 2.0;

        for (int i = 0; i < MOTE_COUNT; i++) {
            long h = Long.rotateLeft(hash, i * 21) ^ (i * 0x517CC1B727220A95L);
            float phaseOffset = ((h & 0xFFL) / 255.0F);
            double ox = ((((h >>> 8) & 0xFFL) / 255.0) * 2.0 - 1.0) * (half * 0.45);
            double oz = ((((h >>> 16) & 0xFFL) / 255.0) * 2.0 - 1.0) * (half * 0.45);

            float t = (elapsed * 2.2F + phaseOffset) % 1.0F;
            float moteFade = (float) Math.sin(t * Math.PI);
            if (moteFade <= 0.02F) {
                continue;
            }

            double swirl = t * Math.PI * 2.0 + i * 2.1;
            double x = cx + ox + Math.cos(swirl) * 0.04;
            double y = y0 + height * (0.12 + 0.78 * t);
            double z = cz + oz + Math.sin(swirl) * 0.04;

            int color = ARGB.multiplyAlpha(baseColor, alpha * moteFade * 0.9F);
            float size = 3.2F + 1.4F * moteFade;
            primitives.addPoint(new Vec3(x, y, z), color, size);
        }
    }

    private static void emitFilledBox(
            GizmoPrimitives primitives,
            double x0, double y0, double z0,
            double x1, double y1, double z1,
            int color
    ) {
        primitives.addQuad(new Vec3(x1, y0, z0), new Vec3(x1, y1, z0), new Vec3(x1, y1, z1), new Vec3(x1, y0, z1), color);
        primitives.addQuad(new Vec3(x0, y0, z0), new Vec3(x0, y0, z1), new Vec3(x0, y1, z1), new Vec3(x0, y1, z0), color);
        primitives.addQuad(new Vec3(x0, y0, z0), new Vec3(x0, y1, z0), new Vec3(x1, y1, z0), new Vec3(x1, y0, z0), color);
        primitives.addQuad(new Vec3(x0, y0, z1), new Vec3(x1, y0, z1), new Vec3(x1, y1, z1), new Vec3(x0, y1, z1), color);
        primitives.addQuad(new Vec3(x0, y1, z0), new Vec3(x0, y1, z1), new Vec3(x1, y1, z1), new Vec3(x1, y1, z0), color);
        primitives.addQuad(new Vec3(x0, y0, z0), new Vec3(x1, y0, z0), new Vec3(x1, y0, z1), new Vec3(x0, y0, z1), color);
    }

    private static void emitCornerBrackets(
            GizmoPrimitives primitives,
            double x0, double y0, double z0,
            double x1, double y1, double z1,
            double arm,
            int color,
            float lineWidth
    ) {
        double[] xs = {x0, x1};
        double[] ys = {y0, y1};
        double[] zs = {z0, z1};

        for (int ix = 0; ix < 2; ix++) {
            double x = xs[ix];
            double dx = ix == 0 ? arm : -arm;

            for (int iy = 0; iy < 2; iy++) {
                double y = ys[iy];
                double dy = iy == 0 ? arm : -arm;

                for (int iz = 0; iz < 2; iz++) {
                    double z = zs[iz];
                    double dz = iz == 0 ? arm : -arm;

                    Vec3 corner = new Vec3(x, y, z);
                    primitives.addLine(corner, new Vec3(x + dx, y, z), color, lineWidth);
                    primitives.addLine(corner, new Vec3(x, y + dy, z), color, lineWidth);
                    primitives.addLine(corner, new Vec3(x, y, z + dz), color, lineWidth);
                }
            }
        }
    }

    private static void emitMotif(
            GizmoPrimitives primitives,
            ModBlockPatterns.HintKind kind,
            double cx, double cz,
            double topY,
            double half,
            int color,
            float lineWidth
    ) {
        switch (kind) {
            case GILDED -> {
                double m = half * 0.52;
                Vec3 a = new Vec3(cx - m, topY, cz - m);
                Vec3 b = new Vec3(cx + m, topY, cz - m);
                Vec3 c = new Vec3(cx + m, topY, cz + m);
                Vec3 d = new Vec3(cx - m, topY, cz + m);

                primitives.addLine(a, b, color, lineWidth);
                primitives.addLine(b, c, color, lineWidth);
                primitives.addLine(c, d, color, lineWidth);
                primitives.addLine(d, a, color, lineWidth);
            }
            case ARCANE -> {
                double r = half * 0.60;
                Vec3 n = new Vec3(cx, topY, cz - r);
                Vec3 e = new Vec3(cx + r, topY, cz);
                Vec3 s = new Vec3(cx, topY, cz + r);
                Vec3 w = new Vec3(cx - r, topY, cz);

                primitives.addLine(n, e, color, lineWidth);
                primitives.addLine(e, s, color, lineWidth);
                primitives.addLine(s, w, color, lineWidth);
                primitives.addLine(w, n, color, lineWidth);
            }
            case AIR -> {
                double m = half * 0.50;
                primitives.addLine(new Vec3(cx - m, topY, cz - m), new Vec3(cx + m, topY, cz + m), color, lineWidth);
                primitives.addLine(new Vec3(cx + m, topY, cz - m), new Vec3(cx - m, topY, cz + m), color, lineWidth);
            }
            case DARKSTONE, DARKSTONE_BRICKS -> {
            }
        }
    }

    private static int strokeColor(ModBlockPatterns.HintKind kind) {
        return switch (kind) {
            case DARKSTONE -> 0xE6A974FF;
            case DARKSTONE_BRICKS -> 0xE6F2A649;
            case GILDED -> 0xE6F5C242;
            case ARCANE -> 0xE65CE1E6;
            case AIR -> 0xE6E84343;
        };
    }

    private static int fillColor(ModBlockPatterns.HintKind kind) {
        return switch (kind) {
            case DARKSTONE -> 0x24A974FF;
            case DARKSTONE_BRICKS -> 0x2AF2A649;
            case GILDED -> 0x2AF5C242;
            case ARCANE -> 0x2A5CE1E6;
            case AIR -> 0x28E84343;
        };
    }

    public enum Pass {
        FOREGROUND,
        XRAY
    }
}
