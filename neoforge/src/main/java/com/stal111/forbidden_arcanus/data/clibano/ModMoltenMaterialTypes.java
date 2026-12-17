package com.stal111.forbidden_arcanus.data.clibano;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterialType;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import com.stal111.forbidden_arcanus.core.registry.FARegistries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.valhelsia.valhelsia_core.api.common.registry.helper.datapack.DatapackRegistryClass;
import net.valhelsia.valhelsia_core.api.common.registry.helper.datapack.DatapackRegistryHelper;

public class ModMoltenMaterialTypes extends DatapackRegistryClass<MoltenMaterialType> {

    public static final DatapackRegistryHelper<MoltenMaterialType> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(FARegistries.MOLTEN_MATERIAL_TYPE);

    public static final int MAX_AMOUNT = 2304;

    public static final ResourceKey<MoltenMaterialType> ARCANE_CRYSTAL = HELPER.createKey("arcane_crystal");
    public static final ResourceKey<MoltenMaterialType> RUNE = HELPER.createKey("rune");
    public static final ResourceKey<MoltenMaterialType> COAL = HELPER.createKey("coal");
    public static final ResourceKey<MoltenMaterialType> IRON = HELPER.createKey("iron");
    public static final ResourceKey<MoltenMaterialType> GOLD = HELPER.createKey("gold");
    public static final ResourceKey<MoltenMaterialType> COPPER = HELPER.createKey("copper");
    public static final ResourceKey<MoltenMaterialType> LAPIS_LAZULI = HELPER.createKey("lapis_lazuli");
    public static final ResourceKey<MoltenMaterialType> DIAMOND = HELPER.createKey("diamond");
    public static final ResourceKey<MoltenMaterialType> EMERALD = HELPER.createKey("emerald");
    public static final ResourceKey<MoltenMaterialType> NETHERITE = HELPER.createKey("netherite");
    public static final ResourceKey<MoltenMaterialType> ASTERITE = HELPER.createKey("asterite");
    public static final ResourceKey<MoltenMaterialType> OBSIDIAN = HELPER.createKey("obsidian");

    public ModMoltenMaterialTypes(BootstrapContext<MoltenMaterialType> context) {
        super(context);
    }

    private static MoltenMaterialType of(ItemLike result) {
        return new MoltenMaterialType(new ItemStack(result), MAX_AMOUNT);
    }

    @Override
    public void bootstrap(BootstrapContext<MoltenMaterialType> context) {
        context.register(ARCANE_CRYSTAL, of(ModItems.ARCANE_CRYSTAL_DUST.get()));
        context.register(RUNE, of(ModItems.RUNE.get()));
        context.register(COAL, of(Items.COAL));
        context.register(IRON, of(Items.IRON_INGOT));
        context.register(GOLD, of(Items.GOLD_INGOT));
        context.register(COPPER, of(Items.COPPER_INGOT));
        context.register(LAPIS_LAZULI, of(Items.LAPIS_LAZULI));
        context.register(DIAMOND, of(Items.DIAMOND));
        context.register(EMERALD, of(Items.EMERALD));
        context.register(NETHERITE, of(Items.NETHERITE_SCRAP));
        context.register(ASTERITE, of(ModItems.ASTERITE_INGOT.get()));
        context.register(OBSIDIAN, of(Items.OBSIDIAN));
    }
}
