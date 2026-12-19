package com.stal111.forbidden_arcanus.client.codex;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class BookPanel {

    private static final ResourceLocation TEXTURE = ForbiddenArcanus.location("textures/gui/jei/hephaestus_forge/smithing.png");
    private static final int TEXTURE_WIDTH = 148;
    private static final int TEXTURE_HEIGHT = 108;
    private static final int CORNER = 9;
    private static final int FILL_U = 100;
    private static final int FILL_V = 90;

    private BookPanel() {
    }

    public static void tint(GuiGraphics graphics) {
        graphics.setColor(1.0F, 0.94F, 0.84F, 1.0F);
    }

    public static void untint(GuiGraphics graphics) {
        graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void draw(GuiGraphics graphics, int x, int y, int width, int height) {
        int c = CORNER;
        int innerW = width - 2 * c;
        int innerH = height - 2 * c;
        int edgeW = TEXTURE_WIDTH - 2 * c;
        int edgeH = TEXTURE_HEIGHT - 2 * c;
        int right = TEXTURE_WIDTH - c;
        int bottom = TEXTURE_HEIGHT - c;
        tint(graphics);
        part(graphics, x, y, c, c, 0, 0, c, c);
        part(graphics, x + width - c, y, c, c, right, 0, c, c);
        part(graphics, x, y + height - c, c, c, 0, bottom, c, c);
        part(graphics, x + width - c, y + height - c, c, c, right, bottom, c, c);
        part(graphics, x + c, y, innerW, c, c + edgeW / 2, 0, 1, c);
        part(graphics, x + c, y + height - c, innerW, c, c + edgeW / 2, bottom, 1, c);
        part(graphics, x, y + c, c, innerH, 0, c + edgeH / 2, c, 1);
        part(graphics, x + width - c, y + c, c, innerH, right, c + edgeH / 2, c, 1);
        part(graphics, x + c, y + c, innerW, innerH, FILL_U, FILL_V, 1, 1);
        untint(graphics);
    }

    private static void part(GuiGraphics graphics, int x, int y, int width, int height, int u, int v, int uWidth, int vHeight) {
        if (width > 0 && height > 0) {
            graphics.blit(TEXTURE, x, y, width, height, u, v, uWidth, vHeight, 256, 256);
        }
    }
}
