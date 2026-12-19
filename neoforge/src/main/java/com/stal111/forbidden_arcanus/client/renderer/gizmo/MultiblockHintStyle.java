package com.stal111.forbidden_arcanus.client.renderer.gizmo;

import com.stal111.forbidden_arcanus.common.block.pattern.MultiblockHint;

public record MultiblockHintStyle(int strokeColor, int fillColor, float xrayAlphaScale, Motif motif) {

    private static final float DEFAULT_XRAY_ALPHA = 0.26F;
    private static final float OBSTRUCTION_XRAY_ALPHA = 0.50F;

    public static final MultiblockHintStyle DARKSTONE = new MultiblockHintStyle(0xE6A974FF, 0x24A974FF, DEFAULT_XRAY_ALPHA, Motif.NONE);
    public static final MultiblockHintStyle DARKSTONE_BRICKS = new MultiblockHintStyle(0xE6F2A649, 0x2AF2A649, DEFAULT_XRAY_ALPHA, Motif.NONE);
    public static final MultiblockHintStyle GILDED = new MultiblockHintStyle(0xE6F5C242, 0x2AF5C242, DEFAULT_XRAY_ALPHA, Motif.SQUARE);
    public static final MultiblockHintStyle ARCANE = new MultiblockHintStyle(0xE65CE1E6, 0x2A5CE1E6, DEFAULT_XRAY_ALPHA, Motif.DIAMOND);
    public static final MultiblockHintStyle AIR = new MultiblockHintStyle(0xE6E84343, 0x28E84343, OBSTRUCTION_XRAY_ALPHA, Motif.CROSS);

    public static MultiblockHintStyle of(MultiblockHint hint) {
        return switch (hint) {
            case DARKSTONE -> DARKSTONE;
            case DARKSTONE_BRICKS -> DARKSTONE_BRICKS;
            case GILDED -> GILDED;
            case ARCANE -> ARCANE;
            case AIR -> AIR;
        };
    }

    public enum Motif {
        NONE,
        SQUARE,
        DIAMOND,
        CROSS
    }
}
