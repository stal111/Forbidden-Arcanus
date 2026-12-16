package com.stal111.forbidden_arcanus.core.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TooltipRenderUtil.class)
public abstract class TooltipRenderUtilMixin {

    @Inject(method = "extractTooltipBackground", at = @At("TAIL"))
    private static void forbiddenArcanus$extractTooltipDecoration(GuiGraphicsExtractor graphics, int x, int y, int w, int h, @Nullable Identifier style, CallbackInfo ci) {
        if (style == null) {
            return;
        }

        Identifier decoration = style.withPath(path -> "tooltip/" + path + "_decoration");
        TextureAtlasSprite sprite = Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.GUI).getSprite(decoration);

        if (sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
            return;
        }

        graphics.blitSprite(GuiPipeline.TEXTURED, decoration, 128, 32, 9, 9, x - 8, y - 8, 7, 7);
        graphics.blitSprite(GuiPipeline.TEXTURED, decoration, 128, 32, 98, 9, x + w + 1, y - 8, 7, 7);

        graphics.blitSprite(GuiPipeline.TEXTURED, decoration, 128, 32, 9, 17, x - 8, y + h + 1, 7, 7);
        graphics.blitSprite(GuiPipeline.TEXTURED, decoration, 128, 32, 98, 17, x + w + 1, y + h + 1, 7, 7);

        if (w >= 94) {
            graphics.blitSprite(GuiPipeline.TEXTURED, decoration, 128, 32, 26, 0, x + (w / 2) - 31, y - 16, 62, 15);
            graphics.blitSprite(GuiPipeline.TEXTURED, decoration, 128, 32, 26, 17, x + (w / 2) - 31, y + h + 1, 62, 15);
        }
    }
}
