package com.stal111.forbidden_arcanus.core.mixin;

import com.stal111.forbidden_arcanus.common.item.modifier.ModifierHelper;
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
}
