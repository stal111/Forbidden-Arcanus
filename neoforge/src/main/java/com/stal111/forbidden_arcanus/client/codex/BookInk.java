package com.stal111.forbidden_arcanus.client.codex;

public final class BookInk {

    private static final int INK = 0xFF2B1D14;
    private static boolean active;

    private BookInk() {
    }

    public static void setActive(boolean active) {
        BookInk.active = active;
    }

    public static int apply(int color) {
        if (!active) {
            return color;
        }
        int r = (color >> 16) & 0xFF;
        int g = (color >> 8) & 0xFF;
        int b = color & 0xFF;
        boolean grey = r == g && g == b && r > 0x30 && r < 0xD0;
        return grey ? INK : color;
    }
}
