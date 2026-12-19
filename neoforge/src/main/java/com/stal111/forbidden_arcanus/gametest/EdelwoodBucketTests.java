package com.stal111.forbidden_arcanus.gametest;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.item.bucket.EdelwoodBucketInteractions;
import com.stal111.forbidden_arcanus.core.init.ModDataComponents;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(ForbiddenArcanus.MOD_ID)
@PrefixGameTestTemplate(false)
public class EdelwoodBucketTests {

    @GameTest(template = "empty")
    public static void waterBucketCatchesCod(GameTestHelper helper) {
        Cod cod = helper.spawn(EntityType.COD, new BlockPos(0, 1, 0));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack water = new ItemStack(ModItems.EDELWOOD_WATER_BUCKET.get());
        water.set(ModDataComponents.STORED_FLUID_AMOUNT, 3);
        player.setItemInHand(InteractionHand.MAIN_HAND, water);

        helper.assertTrue(EdelwoodBucketInteractions.onEntityInteract(player, InteractionHand.MAIN_HAND, cod), "interaction was not handled");
        ItemStack result = player.getItemInHand(InteractionHand.MAIN_HAND);
        helper.assertTrue(result.is(ModItems.EDELWOOD_COD_BUCKET.get()), "expected an edelwood cod bucket, got " + result);
        helper.assertTrue(result.getOrDefault(ModDataComponents.STORED_FLUID_AMOUNT, 0) == 3, "water amount was not kept");
        helper.assertTrue(cod.isRemoved(), "cod was not removed");

        ItemStack remainder = ModItems.EDELWOOD_COD_BUCKET.get().getRemainder(result);
        helper.assertTrue(remainder.is(ModItems.EDELWOOD_WATER_BUCKET.get()) && remainder.getOrDefault(ModDataComponents.STORED_FLUID_AMOUNT, 0) == 2, "releasing should leave 2 water, got " + remainder);
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void emptyBucketDoesNotCatchFish(GameTestHelper helper) {
        Cod cod = helper.spawn(EntityType.COD, new BlockPos(0, 1, 0));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.EDELWOOD_BUCKET.get()));

        helper.assertFalse(EdelwoodBucketInteractions.onEntityInteract(player, InteractionHand.MAIN_HAND, cod), "an empty bucket must not catch fish");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void mooshroomFillsStewBucket(GameTestHelper helper) {
        MushroomCow mooshroom = helper.spawn(EntityType.MOOSHROOM, new BlockPos(0, 1, 0));
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.EDELWOOD_BUCKET.get()));

        helper.assertTrue(EdelwoodBucketInteractions.onEntityInteract(player, InteractionHand.MAIN_HAND, mooshroom), "milking was not handled");
        ItemStack stew = player.getItemInHand(InteractionHand.MAIN_HAND);
        helper.assertTrue(stew.is(ModItems.EDELWOOD_MUSHROOM_STEW_BUCKET.get()), "expected a stew bucket, got " + stew);

        EdelwoodBucketInteractions.onEntityInteract(player, InteractionHand.MAIN_HAND, mooshroom);
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).getOrDefault(ModDataComponents.STORED_FLUID_AMOUNT, 0) == 2, "second milking should add a serving");
        helper.succeed();
    }
}
