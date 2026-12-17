package com.stal111.forbidden_arcanus.client.codex;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class JeiCodexLookup {

    @Nullable
    private static IJeiRuntime runtime;

    private JeiCodexLookup() {
    }

    @Nullable
    public static IJeiRuntime runtime() {
        return runtime;
    }

    public static void setRuntime(@Nullable IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
    }

    public static ItemStack hoveredStack() {
        IJeiRuntime jei = runtime;
        if (jei == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = jei.getIngredientListOverlay().getIngredientUnderMouse(VanillaTypes.ITEM_STACK);
        if (stack == null || stack.isEmpty()) {
            stack = jei.getBookmarkOverlay().getIngredientUnderMouse(VanillaTypes.ITEM_STACK);
        }
        if (stack == null || stack.isEmpty()) {
            stack = jei.getRecipesGui().getIngredientUnderMouse(VanillaTypes.ITEM_STACK).orElse(ItemStack.EMPTY);
        }
        return stack == null ? ItemStack.EMPTY : stack;
    }
}
