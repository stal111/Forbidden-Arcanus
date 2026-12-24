package com.stal111.forbidden_arcanus.core.mixin;

import com.stal111.forbidden_arcanus.common.item.modifier.ModifierHelper;
import com.stal111.forbidden_arcanus.common.item.modifier.effect.UnbreakableEffect;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "getItemName", at = @At("RETURN"), cancellable = true)
    private void forbiddenArcanus$applyModifierName(CallbackInfoReturnable<Component> cir) {
        ItemStack self = (ItemStack) (Object) this;

        ModifierHelper.getModifier(self).ifPresent(modifier -> {
            cir.setReturnValue(modifier.getDisplayName(cir.getReturnValue()));
        });
    }

    @Inject(method = "isDamageableItem", at = @At("HEAD"), cancellable = true)
    private void forbiddenArcanus$preventDamageIfUnbreakableModifier(CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;

        if (ModifierHelper.hasEffect(self, UnbreakableEffect.class)) {
            cir.setReturnValue(false);
        }
    }
}
