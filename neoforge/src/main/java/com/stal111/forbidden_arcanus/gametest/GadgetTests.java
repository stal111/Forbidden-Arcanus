package com.stal111.forbidden_arcanus.gametest;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.item.ObsidianSkullShieldItem;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import com.stal111.forbidden_arcanus.common.block.entity.desk.WandDeskBlockEntity;
import com.stal111.forbidden_arcanus.common.inventory.wand.WandDeskMenu;
import com.stal111.forbidden_arcanus.common.item.MagicWandItem;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ForbiddenArcanus.MOD_ID)
@PrefixGameTestTemplate(false)
public class GadgetTests {

    @GameTest(template = "empty")
    public static void shieldAbsorbsFireDamage(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.OBSIDIAN_SKULL_SHIELD.get()));

        helper.assertTrue(ObsidianSkullShieldItem.tryAbsorbFire(player, player.damageSources().inFire()), "fire damage was not absorbed");
        helper.assertTrue(player.getOffhandItem().getDamageValue() == 1, "the shield should lose 1 durability");
        helper.assertFalse(ObsidianSkullShieldItem.tryAbsorbFire(player, player.damageSources().fall()), "only fire damage may be absorbed");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void mundabiturDustClosesBlackHole(GameTestHelper helper) {
        net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(1, 2, 1);
        helper.setBlock(pos, com.stal111.forbidden_arcanus.core.init.ModBlocks.BLACK_HOLE.get());
        helper.spawnItem(ModItems.MUNDABITUR_DUST.get(), 1.5F, 2.5F, 1.5F);
        helper.succeedWhen(() -> helper.assertBlockNotPresent(com.stal111.forbidden_arcanus.core.init.ModBlocks.BLACK_HOLE.get(), pos));
    }

    @GameTest(template = "empty")
    public static void clibanoMeltsAndAlloys(GameTestHelper helper) {
        var level = helper.getLevel();
        var melting = level.getRecipeManager().getRecipeFor(com.stal111.forbidden_arcanus.core.init.ModRecipeTypes.CLIBANO_MELTING.get(), new net.minecraft.world.item.crafting.SingleRecipeInput(new ItemStack(net.minecraft.world.item.Items.IRON_ORE)), level);
        helper.assertTrue(melting.isPresent(), "iron ore should melt in the clibano");
        var materials = level.registryAccess().registryOrThrow(com.stal111.forbidden_arcanus.core.registry.FARegistries.MOLTEN_MATERIAL_TYPE);
        var iron = materials.getHolderOrThrow(com.stal111.forbidden_arcanus.data.clibano.ModMoltenMaterialTypes.IRON);
        var copper = materials.getHolderOrThrow(com.stal111.forbidden_arcanus.data.clibano.ModMoltenMaterialTypes.COPPER);
        var gold = materials.getHolderOrThrow(com.stal111.forbidden_arcanus.data.clibano.ModMoltenMaterialTypes.GOLD);
        var asterite = materials.getHolderOrThrow(com.stal111.forbidden_arcanus.data.clibano.ModMoltenMaterialTypes.ASTERITE);
        var storage = com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MaterialStorage.createEmpty();
        storage.insert(melting.get().value().result());
        storage.insert(new com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial(iron, 9));
        storage.insert(new com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial(copper, 36));
        storage.insert(new com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial(gold, 18));
        storage.insert(new com.stal111.forbidden_arcanus.common.block.entity.clibano.material.MoltenMaterial(asterite, 36));
        var input = new com.stal111.forbidden_arcanus.common.item.crafting.input.ClibanoAlloyingRecipeInput(storage.getAll());
        var alloy = level.getRecipeManager().getAllRecipesFor(com.stal111.forbidden_arcanus.core.init.ModRecipeTypes.CLIBANO_ALLOYING.get()).stream()
                .filter(holder -> holder.value().result().is(ModItems.STYGIAN_STEEL_INGOT.get())).findFirst();
        helper.assertTrue(alloy.isPresent() && alloy.get().value().matches(input, level), "copper, iron, gold and asterite should alloy into stygian steel");
        helper.assertTrue(storage.getAmount(iron) == 18, "melting one iron ore should store 9 iron");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void essenceCauldronTransformsItems(GameTestHelper helper) {
        net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(1, 1, 1);
        helper.setBlock(pos, com.stal111.forbidden_arcanus.core.init.ModBlocks.ESSENCE_CAULDRON.get().defaultBlockState());
        var blockEntity = (com.stal111.forbidden_arcanus.common.block.entity.EssenceCauldronBlockEntity) helper.getBlockEntity(pos);
        blockEntity.setAmount(200);
        ItemStack orchid = new ItemStack(net.minecraft.world.item.Items.BLUE_ORCHID);
        blockEntity.tryTransformItem(helper.getLevel(), orchid);
        helper.assertTrue(orchid.isEmpty(), "the blue orchid should be used up");
        helper.assertTrue(blockEntity.getAmount() == 200 - 65, "the transformation should cost 65 aureal");
        helper.assertItemEntityPresent(com.stal111.forbidden_arcanus.core.init.ModBlocks.YELLOW_ORCHID.get().asItem(), pos.above(), 3.0);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void wandDeskAppliesMaterials(GameTestHelper helper) {
        helper.assertTrue(new ItemStack(Items.DIAMOND).has(ModDataComponents.PROVIDES_WAND_MATERIAL), "diamonds should provide a wand material");
        BlockPos pos = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(pos);
        helper.setBlock(pos, ModBlocks.DESK.get().defaultBlockState());
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack wand = new ItemStack(ModItems.OAK_WAND.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, wand);
        helper.getLevel().getBlockState(absolute).useItemOn(wand, helper.getLevel(), player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false));
        helper.assertBlockPresent(ModBlocks.WAND_DESK.get(), pos);
        WandDeskBlockEntity blockEntity = (WandDeskBlockEntity) helper.getBlockEntity(pos);
        helper.assertTrue(blockEntity.getItem().is(ModItems.OAK_WAND.get()), "the wand should be on the desk");
        WandDeskMenu menu = (WandDeskMenu) blockEntity.createMenu(0, player.getInventory(), player);
        menu.getSlot(1).set(new ItemStack(Items.DIAMOND));
        menu.getSlot(2).set(new ItemStack(Items.GOLD_INGOT));
        menu.getSlot(3).set(new ItemStack(ModItems.EDELWOOD_WAND.get()));
        menu.craftWand();
        ItemStack result = blockEntity.getItem();
        helper.assertTrue(result.is(ModItems.EDELWOOD_WAND.get()), "the base wand should be swapped");
        helper.assertTrue(ForbiddenArcanus.location("diamond").equals(result.get(ModDataComponents.POMMEL_MATERIAL).location()), "the pommel should be diamond");
        helper.assertTrue(ForbiddenArcanus.location("gold").equals(result.get(ModDataComponents.TRANSITION_MATERIAL).location()), "the transition should be gold");
        helper.assertTrue(MagicWandItem.materialStats(result, helper.getLevel().registryAccess()).damage() > 0.0F, "materials should add damage");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void meteoritePlacesAsteriteCore(GameTestHelper helper) {
        var level = helper.getLevel();
        for (int y = 1; y <= 3; y++) {
            helper.setBlock(new BlockPos(1, y, 1), net.minecraft.world.level.block.Blocks.STONE);
        }
        BlockPos origin = helper.absolutePos(new BlockPos(1, 1, 1));
        var config = new com.stal111.forbidden_arcanus.common.world.feature.config.MeteoriteConfiguration(2, net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider.simple(ModBlocks.ASTERITE_DEBRIS.get()), 0, 0.0F, 0.0F, 0, 0.0F);
        boolean placed = com.stal111.forbidden_arcanus.core.init.world.ModFeatures.METEORITE.get().place(config, level, level.getChunkSource().getGenerator(), net.minecraft.util.RandomSource.create(7L), origin);
        helper.assertTrue(placed, "the meteorite should be placed");
        boolean core = BlockPos.betweenClosedStream(origin.offset(-6, -8, -6), origin.offset(6, 4, 6)).anyMatch(pos -> level.getBlockState(pos).is(ModBlocks.ASTERITE_DEBRIS.get()));
        helper.assertTrue(core, "the meteorite core should contain asterite");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void legacyForgeKeepsItsTier(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.HEPHAESTUS_FORGE_TIER_3.get());
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(ModBlocks.HEPHAESTUS_FORGE.get(), pos);
            helper.assertBlockProperty(pos, com.stal111.forbidden_arcanus.common.block.HephaestusForgeBlock.FORGE_TIER, 3);
            new com.stal111.forbidden_arcanus.common.block.entity.forge.ritual.result.UpgradeTierResult(4).executeLevelEffect(helper.getLevel(), helper.absolutePos(pos));
            helper.assertBlockProperty(pos, com.stal111.forbidden_arcanus.common.block.HephaestusForgeBlock.FORGE_TIER, 4);
            helper.assertTrue(com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeLevel.FOUR.createItem().is(ModBlocks.HEPHAESTUS_FORGE.get().asItem()), "tier items should be the single forge item");
        });
    }

    @GameTest(template = "empty")
    public static void nipaGrowsSpecksAndIslandsLoad(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 2, 1);
        helper.setBlock(pos.below(), net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
        helper.setBlock(pos, ModBlocks.NIPA.get().defaultBlockState().setValue(com.stal111.forbidden_arcanus.common.block.NipaBlock.SPECK, true));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockPos absolute = helper.absolutePos(pos);
        helper.getLevel().getBlockState(absolute).useWithoutItem(helper.getLevel(), player, new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false));
        helper.assertBlockProperty(pos, com.stal111.forbidden_arcanus.common.block.NipaBlock.SPECK, false);
        helper.assertItemEntityPresent(ModItems.ARCANE_CRYSTAL_DUST_SPECK.get(), pos, 2.0);
        for (String name : new String[]{"nipa", "nipa_floating"}) {
            var template = helper.getLevel().getStructureManager().get(ForbiddenArcanus.location(name));
            helper.assertTrue(template.isPresent(), name + " template should load");
            var tag = template.get().save(new net.minecraft.nbt.CompoundTag());
            helper.assertTrue(tag.toString().contains("forbidden_arcanus:nipa"), name + " should contain a nipa");
            helper.assertTrue(helper.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).containsKey(ForbiddenArcanus.location(name)), name + " structure should be registered");
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void brokenForgeDropsItemsAndKeepsEssences(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, ModBlocks.HEPHAESTUS_FORGE.get());
        var forge = (com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeBlockEntity) helper.getBlockEntity(pos);
        forge.getItemStackHandler().setStackInSlot(4, new ItemStack(Items.DIAMOND));
        forge.getEssenceManager().setEssence(com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType.AUREAL, 500);
        var components = forge.collectComponents();
        helper.assertTrue(components.has(ModDataComponents.FORGE_ESSENCES.get()), "the forge item should keep its essences");
        helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
        helper.assertItemEntityPresent(Items.DIAMOND, pos, 2.0);
        helper.setBlock(pos, ModBlocks.HEPHAESTUS_FORGE.get());
        var placed = (com.stal111.forbidden_arcanus.common.block.entity.forge.HephaestusForgeBlockEntity) helper.getBlockEntity(pos);
        placed.applyComponents(components, net.minecraft.core.component.DataComponentPatch.EMPTY);
        helper.assertTrue(placed.getEssenceManager().getStorage().getOrDefault(com.stal111.forbidden_arcanus.common.block.entity.forge.essence.EssenceType.AUREAL, 0) == 500, "placing the forge item should restore its essences");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void edelwoodBucketsBehave(GameTestHelper helper) {
        helper.assertTrue(net.neoforged.neoforge.fluids.FluidUtil.getFluidHandler(new ItemStack(ModItems.EDELWOOD_BUCKET.get())).isPresent(), "edelwood buckets should have a fluid handler");
        Player player = helper.makeMockPlayer(GameType.CREATIVE);
        player.getAbilities().instabuild = true;
        ItemStack milk = new ItemStack(ModItems.EDELWOOD_MILK_BUCKET.get());
        ItemStack result = milk.finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(!player.getInventory().contains(new ItemStack(Items.BUCKET)), "drinking milk in creative should not give an iron bucket");
        helper.assertTrue(result.is(ModItems.EDELWOOD_MILK_BUCKET.get()), "drinking milk in creative should keep the bucket full, got " + result);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void wetSoapWashesOffEffects(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.addEffect(new MobEffectInstance(MobEffects.POISON, 200));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.WET_PURIFYING_SOAP.get()));

        ModItems.WET_PURIFYING_SOAP.get().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertFalse(player.hasEffect(MobEffects.POISON), "poison should have been washed off");
        helper.succeed();
    }
}
