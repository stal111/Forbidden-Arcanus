package com.stal111.forbidden_arcanus.client.codex;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;
import java.util.Optional;

public final class RecipeViewerLookup {

    private static boolean emiBroken;
    private static boolean reiBroken;

    private RecipeViewerLookup() {
    }

    public static ItemStack hoveredStack(Screen screen, int mouseX, int mouseY) {
        ModList mods = ModList.get();
        if (mods.isLoaded("jei")) {
            ItemStack stack = JeiCodexLookup.hoveredStack();
            if (!stack.isEmpty()) {
                return stack;
            }
        }
        if (mods.isLoaded("emi") && !emiBroken) {
            try {
                ItemStack stack = emiHovered();
                if (!stack.isEmpty()) {
                    return stack;
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                emiBroken = true;
            }
        }
        if (mods.isLoaded("roughlyenoughitems") && !reiBroken) {
            try {
                ItemStack stack = reiHovered(screen, mouseX, mouseY);
                if (!stack.isEmpty()) {
                    return stack;
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                reiBroken = true;
            }
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack emiHovered() throws ReflectiveOperationException {
        Class<?> api = Class.forName("dev.emi.emi.api.EmiApi");
        Object interaction = api.getMethod("getHoveredStack", boolean.class).invoke(null, true);
        if (interaction == null) {
            return ItemStack.EMPTY;
        }
        Object ingredient = interaction.getClass().getMethod("getStack").invoke(interaction);
        if (ingredient == null) {
            return ItemStack.EMPTY;
        }
        List<?> stacks = (List<?>) ingredient.getClass().getMethod("getEmiStacks").invoke(ingredient);
        for (Object emiStack : stacks) {
            Object item = emiStack.getClass().getMethod("getItemStack").invoke(emiStack);
            if (item instanceof ItemStack stack && !stack.isEmpty()) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    private static ItemStack reiHovered(Screen screen, int mouseX, int mouseY) throws ReflectiveOperationException {
        Class<?> registryClass = Class.forName("me.shedaniel.rei.api.client.registry.screen.ScreenRegistry");
        Object registry = registryClass.getMethod("getInstance").invoke(null);
        Class<?> pointClass = Class.forName("me.shedaniel.math.Point");
        Constructor<?> pointConstructor = pointClass.getConstructor(int.class, int.class);
        Object point = pointConstructor.newInstance(mouseX, mouseY);
        Object entry = findMethod(registryClass, "getFocusedStack", 2).invoke(registry, screen, point);
        if (entry == null) {
            Object runtime = Class.forName("me.shedaniel.rei.api.client.REIRuntime").getMethod("getInstance").invoke(null);
            Object overlay = ((Optional<?>) runtime.getClass().getMethod("getOverlay").invoke(runtime)).orElse(null);
            if (overlay == null) {
                return ItemStack.EMPTY;
            }
            Object list = overlay.getClass().getMethod("getEntryList").invoke(overlay);
            entry = list.getClass().getMethod("getFocusedStack").invoke(list);
            if (entry == null) {
                Optional<?> favorites = (Optional<?>) overlay.getClass().getMethod("getFavoritesList").invoke(overlay);
                if (favorites.isPresent()) {
                    entry = favorites.get().getClass().getMethod("getFocusedStack").invoke(favorites.get());
                }
            }
        }
        if (entry == null) {
            return ItemStack.EMPTY;
        }
        Object value = entry.getClass().getMethod("getValue").invoke(entry);
        return value instanceof ItemStack stack ? stack : ItemStack.EMPTY;
    }

    private static Method findMethod(Class<?> type, String name, int parameters) throws NoSuchMethodException {
        for (Method method : type.getMethods()) {
            if (method.getName().equals(name) && method.getParameterCount() == parameters) {
                return method;
            }
        }
        throw new NoSuchMethodException(name);
    }
}
