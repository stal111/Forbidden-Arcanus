package com.stal111.forbidden_arcanus.core.mixin.client;

import com.stal111.forbidden_arcanus.common.item.MagicWandItem;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {

    @Shadow
    @Nullable
    protected abstract Player getCameraPlayer();

    @Inject(method = "extractCrosshair", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getAttackStrengthScale(F)F"), cancellable = true)
    private void forbiddenArcanus_extractCrosshair$hideAttackIndicator(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        Player player = this.getCameraPlayer();

        if (player != null && player.getMainHandItem().getItem() instanceof MagicWandItem) {
            ci.cancel();
        }
    }
}
