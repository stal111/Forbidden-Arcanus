package com.stal111.forbidden_arcanus.common.integration.curios;

import com.stal111.forbidden_arcanus.common.item.SpectralEyeAmuletItem;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public final class CuriosCompat {

    private CuriosCompat() {
    }

    public static void register() {
        CuriosApi.registerCurio(ModItems.SPECTRAL_EYE_AMULET.get(), new ICurioItem() {
            @Override
            public void curioTick(SlotContext slotContext, ItemStack stack) {
                SpectralEyeAmuletItem.applyVision(stack, slotContext.entity());
            }
        });
    }

    public static ItemStack wornAmulet(LivingEntity entity) {
        return CuriosApi.getCuriosInventory(entity)
                .flatMap(inventory -> inventory.findFirstCurio(ModItems.SPECTRAL_EYE_AMULET.get()))
                .map(result -> result.stack())
                .orElse(ItemStack.EMPTY);
    }
}
