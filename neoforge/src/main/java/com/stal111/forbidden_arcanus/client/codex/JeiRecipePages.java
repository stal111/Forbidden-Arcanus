package com.stal111.forbidden_arcanus.client.codex;

import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.Ritual;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.result.UpgradeTierResult;
import com.stal111.forbidden_arcanus.common.integration.ForbiddenArcanusJEIPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.IRecipeLayoutDrawable;
import mezz.jei.api.gui.drawable.IScalableDrawable;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public final class JeiRecipePages {

    private static final IScalableDrawable BOOK_BACKGROUND = BookPanel::draw;
    private static final int BORDER = 7;

    private JeiRecipePages() {
    }

    private static Optional<IRecipeManager> recipeManager() {
        IJeiRuntime runtime = JeiCodexLookup.runtime();
        return runtime == null ? Optional.empty() : Optional.of(runtime.getRecipeManager());
    }

    public static Optional<Object> forRitual(Ritual ritual) {
        RecipeType<Ritual> type = ritual.result() instanceof UpgradeTierResult ? ForbiddenArcanusJEIPlugin.HEPHAESTUS_FORGE_UPGRADING : ForbiddenArcanusJEIPlugin.HEPHAESTUS_SMITHING;
        return recipeManager().flatMap(manager -> {
            IRecipeCategory<Ritual> category = manager.getRecipeCategory(type);
            return manager.createRecipeLookup(type).get()
                    .filter(candidate -> candidate.equals(ritual))
                    .findFirst()
                    .flatMap(found -> manager.createRecipeLayoutDrawable(category, found, emptyFocus(), BOOK_BACKGROUND, BORDER))
                    .map(layout -> (Object) layout);
        });
    }

    public static Optional<Object> forOutput(ItemStack result, @org.jetbrains.annotations.Nullable net.minecraft.resources.ResourceLocation recipeId) {
        IJeiRuntime runtime = JeiCodexLookup.runtime();
        if (runtime == null) {
            return Optional.empty();
        }
        IRecipeManager manager = runtime.getRecipeManager();
        IFocus<ItemStack> focus = runtime.getJeiHelpers().getFocusFactory().createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, result);
        IFocusGroup focusGroup = runtime.getJeiHelpers().getFocusFactory().createFocusGroup(List.of(focus));
        return manager.createRecipeCategoryLookup().limitFocus(List.of(focus)).get()
                .map(category -> layoutFor(manager, category, List.of(focus), focusGroup, recipeId))
                .flatMap(Optional::stream)
                .findFirst();
    }

    private static <T> Optional<Object> layoutFor(IRecipeManager manager, IRecipeCategory<T> category, List<IFocus<?>> focuses, IFocusGroup focusGroup,
                                                  @org.jetbrains.annotations.Nullable net.minecraft.resources.ResourceLocation recipeId) {
        return manager.createRecipeLookup(category.getRecipeType()).limitFocus(focuses).get()
                .filter(recipe -> recipeId == null || recipeId.equals(category.getRegistryName(recipe)))
                .findFirst()
                .flatMap(recipe -> manager.createRecipeLayoutDrawable(category, recipe, focusGroup, BOOK_BACKGROUND, BORDER))
                .map(layout -> (Object) layout);
    }

    private static IFocusGroup emptyFocus() {
        IJeiRuntime runtime = JeiCodexLookup.runtime();
        return runtime.getJeiHelpers().getFocusFactory().getEmptyFocusGroup();
    }

    private static IRecipeLayoutDrawable<?> layout(Object layout) {
        return (IRecipeLayoutDrawable<?>) layout;
    }

    public static Component title(Object layout) {
        return layout(layout).getRecipeCategory().getTitle();
    }

    public static int width(Object layout) {
        return layout(layout).getRectWithBorder().getWidth();
    }

    public static int height(Object layout) {
        return layout(layout).getRectWithBorder().getHeight();
    }

    public static void tick(Object layout) {
        layout(layout).tick();
    }

    public static void draw(Object layout, GuiGraphics graphics, int mouseX, int mouseY) {
        IRecipeLayoutDrawable<?> drawable = layout(layout);
        drawable.setPosition(BORDER, BORDER);
        BookInk.setActive(true);
        try {
            drawable.drawRecipe(graphics, mouseX, mouseY);
        } finally {
            BookInk.setActive(false);
        }
    }

    public static boolean isOutputUnderMouse(Object layout, int mouseX, int mouseY) {
        return layout(layout).getRecipeSlotUnderMouse(mouseX, mouseY).map(slot -> slot.getRole() == RecipeIngredientRole.OUTPUT).orElse(false);
    }

    public static void showRecipes(ItemStack stack) {
        IJeiRuntime runtime = JeiCodexLookup.runtime();
        if (runtime != null) {
            runtime.getRecipesGui().show(runtime.getJeiHelpers().getFocusFactory().createFocus(RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, stack));
        }
    }

    public static ItemStack stackUnderMouse(Object layout, int mouseX, int mouseY) {
        return layout(layout).getItemStackUnderMouse(mouseX, mouseY).orElse(ItemStack.EMPTY);
    }

    public static List<Component> slotTooltip(Object layout, int mouseX, int mouseY) {
        return layout(layout).getRecipeSlotUnderMouse(mouseX, mouseY).map(slot -> {
            Collector collector = new Collector();
            slot.getTooltip(collector);
            return collector.lines;
        }).orElse(List.of());
    }

    public static List<Component> categoryTooltip(Object layout, int mouseX, int mouseY) {
        return categoryTooltip(layout(layout), mouseX, mouseY);
    }

    private static <T> List<Component> categoryTooltip(IRecipeLayoutDrawable<T> layout, int mouseX, int mouseY) {
        Collector collector = new Collector();
        layout.getRecipeCategory().getTooltip(collector, layout.getRecipe(), layout.getRecipeSlotsView(), mouseX, mouseY);
        return collector.lines;
    }

    private static final class Collector implements ITooltipBuilder {

        private final List<Component> lines = new ArrayList<>();

        @Override
        public void add(@NotNull FormattedText text) {
            this.lines.add(text instanceof Component component ? component : Component.literal(text.getString()));
        }

        @Override
        public void addAll(@NotNull Collection<? extends FormattedText> texts) {
            texts.forEach(this::add);
        }

        @Override
        public void add(@NotNull TooltipComponent component) {
        }

        @Override
        public void setIngredient(@NotNull ITypedIngredient<?> ingredient) {
        }

        @Override
        public void clear() {
            this.lines.clear();
        }

        @Override
        public @NotNull List<Component> toLegacyToComponents() {
            return this.lines;
        }

        @Override
        public void removeAll(@NotNull List<Component> components) {
            this.lines.removeAll(components);
        }
    }
}
