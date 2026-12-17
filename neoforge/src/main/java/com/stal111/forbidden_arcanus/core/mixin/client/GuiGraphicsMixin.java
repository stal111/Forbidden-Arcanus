package com.stal111.forbidden_arcanus.core.mixin.client;

import com.stal111.forbidden_arcanus.client.codex.BookInk;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(GuiGraphics.class)
public class GuiGraphicsMixin {

    @ModifyVariable(method = {"drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;IIIZ)I",
            "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;IIIZ)I"}, at = @At("HEAD"), argsOnly = true, ordinal = 2)
    private int forbiddenArcanus$bookInk(int color) {
        return BookInk.apply(color);
    }

    @ModifyVariable(method = {"drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;FFIZ)I",
            "drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;FFIZ)I"}, at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int forbiddenArcanus$bookInkFloat(int color) {
        return BookInk.apply(color);
    }
}
