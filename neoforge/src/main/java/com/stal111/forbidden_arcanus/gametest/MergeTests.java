package com.stal111.forbidden_arcanus.gametest;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import com.stal111.forbidden_arcanus.core.init.PortAliases;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

@GameTestHolder(ForbiddenArcanus.MOD_ID)
@PrefixGameTestTemplate(false)
public class MergeTests {

    @GameTest(template = "empty")
    public static void oldIdsResolveToMergedItems(GameTestHelper helper) {
        List<String> broken = new ArrayList<>();
        PortAliases.MERGED.forEach((from, to) -> {
            Item old = BuiltInRegistries.ITEM.get(ForbiddenArcanus.location(from));
            Item merged = BuiltInRegistries.ITEM.get(ForbiddenArcanus.location(to));
            if (merged == null || old != merged) {
                broken.add(from + " -> " + to);
            }
        });
        helper.assertTrue(broken.isEmpty(), "aliases not working: " + broken);
        helper.assertTrue(BuiltInRegistries.ITEM.get(ForbiddenArcanus.location("arcane_gold_ingot")) == ModItems.DEORUM_INGOT.get(), "arcane_gold_ingot from older saves should load as deorum_ingot");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void dragonToolsDealDamage(GameTestHelper helper) {
        double[] damage = {0};
        new ItemStack(ModItems.DRACO_ARCANUS_SWORD.get()).forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (attribute.is(Attributes.ATTACK_DAMAGE)) {
                damage[0] += modifier.amount();
            }
        });
        helper.assertTrue(damage[0] >= 10.0D, "Draco Arcanus sword attack damage bonus is only " + damage[0]);
        helper.succeed();
    }
}
