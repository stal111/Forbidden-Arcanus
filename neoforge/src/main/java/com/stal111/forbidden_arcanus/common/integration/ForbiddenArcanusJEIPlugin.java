package com.stal111.forbidden_arcanus.common.integration;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.gui.screen.research.ResearchScreen;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.Ritual;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.result.CreateItemResult;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.result.TransmuteInputResult;
import com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.result.UpgradeTierResult;
import com.stal111.forbidden_arcanus.common.integration.hephaestus_forge.SmithingCategory;
import com.stal111.forbidden_arcanus.common.integration.hephaestus_forge.UpgradeTierCategory;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.ModRecipeTypes;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

@JeiPlugin
public class ForbiddenArcanusJEIPlugin implements IModPlugin {

    public IRecipeCategory<?> hephaestusSmithing;
    public IRecipeCategory<?> hephaestusForgeUpgrading;

    public static final RecipeType<Ritual> HEPHAESTUS_SMITHING = RecipeType.create(ForbiddenArcanus.MOD_ID, "hephaestus_smithing", Ritual.class);
    public static final RecipeType<Ritual> HEPHAESTUS_FORGE_UPGRADING = RecipeType.create(ForbiddenArcanus.MOD_ID, "hephaestus_forge_upgrading", Ritual.class);

    public static final RecipeType<com.stal111.forbidden_arcanus.common.item.crafting.ClibanoMeltingRecipe> CLIBANO_MELTING = RecipeType.create(ForbiddenArcanus.MOD_ID, "clibano_melting", com.stal111.forbidden_arcanus.common.item.crafting.ClibanoMeltingRecipe.class);
    public static final RecipeType<com.stal111.forbidden_arcanus.common.item.crafting.EssenceTransformRecipe> ESSENCE_TRANSFORM = RecipeType.create(ForbiddenArcanus.MOD_ID, "essence_transform", com.stal111.forbidden_arcanus.common.item.crafting.EssenceTransformRecipe.class);
    public static final RecipeType<com.stal111.forbidden_arcanus.common.item.crafting.ClibanoAlloyingRecipe> CLIBANO_ALLOYING = RecipeType.create(ForbiddenArcanus.MOD_ID, "clibano_alloying", com.stal111.forbidden_arcanus.common.item.crafting.ClibanoAlloyingRecipe.class);

    @NotNull
    @Override
    public ResourceLocation getPluginUid() {
        return ForbiddenArcanus.location("main");
    }

    @Override
    public void registerItemSubtypes(@NotNull mezz.jei.api.registration.ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(com.stal111.forbidden_arcanus.core.init.ModItems.ESSENCE_UTREM_JAR.get(), new mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter<>() {
            @Override
            public Object getSubtypeData(@NotNull ItemStack stack, @NotNull mezz.jei.api.ingredients.subtypes.UidContext context) {
                var storage = stack.get(com.stal111.forbidden_arcanus.core.init.ModDataComponents.ESSENCE_STORAGE.get());
                return storage == null || storage.value().type() == null ? null : storage.value().type();
            }

            @Override
            public @NotNull String getLegacyStringSubtypeInfo(@NotNull ItemStack stack, @NotNull mezz.jei.api.ingredients.subtypes.UidContext context) {
                Object data = this.getSubtypeData(stack, context);
                return data == null ? "" : data.toString();
            }
        });
    }

    @Override
    public void registerGuiHandlers(@NotNull IGuiHandlerRegistration registration) {
        registration.addGuiScreenHandler(ResearchScreen.class, guiScreen -> null);
        registration.addGuiContainerHandler(com.stal111.forbidden_arcanus.client.gui.screen.HephaestusForgeScreen.class, new mezz.jei.api.gui.handlers.IGuiContainerHandler<>() {
            @Override
            public @NotNull java.util.List<net.minecraft.client.renderer.Rect2i> getGuiExtraAreas(@NotNull com.stal111.forbidden_arcanus.client.gui.screen.HephaestusForgeScreen screen) {
                return java.util.List.of(new net.minecraft.client.renderer.Rect2i(screen.getGuiLeft() - 26, screen.getGuiTop() + 16, 29, 51), new net.minecraft.client.renderer.Rect2i(screen.getGuiLeft() + 172, screen.getGuiTop() + 16, 29, 51));
            }
        });
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;

        registration.addRecipes(RecipeTypes.SMITHING, ApplyModifierRecipeMaker.getRecipes());

        Registry<Ritual> registry = level.registryAccess().registryOrThrow(FARegistries.RITUAL);

        registration.addRecipes(HEPHAESTUS_SMITHING, registry.stream().filter(ritual -> ritual.result() instanceof CreateItemResult || ritual.result() instanceof TransmuteInputResult).toList());
        registration.addRecipes(HEPHAESTUS_FORGE_UPGRADING, registry.stream().filter(ritual -> ritual.result() instanceof UpgradeTierResult).toList());

        registration.addRecipes(CLIBANO_MELTING, level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.CLIBANO_MELTING.get()).stream().map(RecipeHolder::value).toList());
        registration.addRecipes(ESSENCE_TRANSFORM, level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.ESSENCE_TRANSFORM.get()).stream().map(RecipeHolder::value).toList());
        registration.addRecipes(CLIBANO_ALLOYING, level.getRecipeManager().getAllRecipesFor(ModRecipeTypes.CLIBANO_ALLOYING.get()).stream().map(RecipeHolder::value).toList());
        registration.addIngredientInfo(new ItemStack(ModBlocks.BLACK_HOLE.get()), mezz.jei.api.constants.VanillaTypes.ITEM_STACK, net.minecraft.network.chat.Component.translatable("jei.forbidden_arcanus.info.black_hole"));
    }

    @Override
    public void registerRecipeCatalysts(@NotNull IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.HEPHAESTUS_FORGE.get()), HEPHAESTUS_SMITHING, HEPHAESTUS_FORGE_UPGRADING);
        registration.addRecipeCatalyst(new ItemStack(ModBlocks.CLIBANO_CORE.get()), CLIBANO_MELTING, CLIBANO_ALLOYING);
        registration.addRecipeCatalyst(new ItemStack(net.minecraft.world.item.Items.CAULDRON), ESSENCE_TRANSFORM);
    }

    @Override
    public void registerCategories(@NotNull IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();

        registration.addRecipeCategories(
                this.hephaestusSmithing = new SmithingCategory(guiHelper),
                this.hephaestusForgeUpgrading = new UpgradeTierCategory(guiHelper),
                new ClibanoMeltingCategory(guiHelper),
                new ClibanoAlloyingCategory(guiHelper),
                new EssenceTransformCategory(guiHelper)
        );
    }

    @Override
    public void onRuntimeAvailable(@NotNull mezz.jei.api.runtime.IJeiRuntime jeiRuntime) {
        com.stal111.forbidden_arcanus.client.codex.JeiCodexLookup.setRuntime(jeiRuntime);
        jeiRuntime.getIngredientManager().removeIngredientsAtRuntime(mezz.jei.api.constants.VanillaTypes.ITEM_STACK, java.util.List.of(
                new ItemStack(com.stal111.forbidden_arcanus.core.init.ModBlocks.FORBIDDENOMICON.get()),
                new ItemStack(com.stal111.forbidden_arcanus.core.init.ModBlocks.RESEARCH_DESK.get())));
    }

    @Override
    public void onRuntimeUnavailable() {
        com.stal111.forbidden_arcanus.client.codex.JeiCodexLookup.setRuntime(null);
    }
}
