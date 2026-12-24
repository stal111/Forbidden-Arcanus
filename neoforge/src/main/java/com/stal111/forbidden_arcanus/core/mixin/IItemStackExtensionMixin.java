package com.stal111.forbidden_arcanus.core.mixin;

import com.stal111.forbidden_arcanus.common.item.modifier.ModifierHelper;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(IItemStackExtension.class)
public interface IItemStackExtensionMixin {

    @Shadow
    ItemStack self();

    @Inject(method = "supportsEnchantment", at = @At("HEAD"), cancellable = true)
    private void forbiddenArcanus$checkModifierSupportsEnchantment(Holder<Enchantment> enchantment, CallbackInfoReturnable<Boolean> cir) {
        ModifierHelper.getModifier(this.self()).ifPresent(modifier -> {
            if (modifier.isEnchantmentIncompatible(enchantment)) {
                cir.setReturnValue(false);
            }
        });
    }

    @Inject(method = "isPrimaryItemFor", at = @At("HEAD"), cancellable = true)
    private void forbiddenArcanus$checkModifierIsPrimaryItemFor(Holder<Enchantment> enchantment, CallbackInfoReturnable<Boolean> cir) {
        ModifierHelper.getModifier(this.self()).ifPresent(modifier -> {
            if (modifier.isEnchantmentIncompatible(enchantment)) {
                cir.setReturnValue(false);
            }
        });
    }
}
