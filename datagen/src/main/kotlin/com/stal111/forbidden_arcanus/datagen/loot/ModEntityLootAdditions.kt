package com.stal111.forbidden_arcanus.datagen.loot

import com.stal111.forbidden_arcanus.ForbiddenArcanus
import com.stal111.forbidden_arcanus.core.init.ModItems
import net.minecraft.core.HolderGetter
import net.minecraft.core.registries.Registries
import net.minecraft.data.loot.LootTableSubProvider
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders

class ModEntityLootAdditions(
    val context: LootTableSubProvider.Context,
    val enchantments: HolderGetter<Enchantment> = context.lookup(Registries.ENCHANTMENT)
) : LootTableSubProvider {

    override fun run() {


        context.accept(
            BAT_WING_ADDITION,
            LootTable.lootTable().withPool(
                LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(ModItems.BAT_WING))
                    .apply(SetItemCountFunction.setCount(ContextIntProviders.between(0, 1))).apply(
                        EnchantedCountIncreaseFunction.lootingMultiplier(
                            enchantments,
                            ContextFloatProviders.between(0.0F, 1.0F)
                        )
                    )
            )
        )
        context.accept(
            TENTACLE_ADDITION,
            LootTable.lootTable().withPool(
                LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(ModItems.TENTACLE))
                    .apply(SetItemCountFunction.setCount(ContextIntProviders.between(0, 1))).apply(
                        EnchantedCountIncreaseFunction.lootingMultiplier(
                            enchantments,
                            ContextFloatProviders.between(0.0F, 1.0F)
                        )
                    )
            )
        )
        context.accept(
            ENDER_PEARL_FRAGMENT_ADDITION,
            LootTable.lootTable().withPool(
                LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.ENDER_PEARL_FRAGMENT))
                    .apply(SetItemCountFunction.setCount(ContextIntProviders.between(0, 2))).apply(
                        EnchantedCountIncreaseFunction.lootingMultiplier(
                            enchantments,
                            ContextFloatProviders.between(0.0F, 2.0F)
                        )
                    )
            )
        )
        context.accept(
            DRAGON_SCALE_ADDITION,
            LootTable.lootTable().withPool(
                LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.DRAGON_SCALE))
                    .apply(SetItemCountFunction.setCount(ContextIntProviders.between(1, 3))).apply(
                        EnchantedCountIncreaseFunction.lootingMultiplier(
                            enchantments,
                            ContextFloatProviders.between(0.0F, 2.0F)
                        )
                    )
            )
        )
    }

    companion object {
        val BAT_WING_ADDITION = register("entities/additions/bat_wing_addition")
        val TENTACLE_ADDITION = register("entities/additions/tentacle_addition")
        val ENDER_PEARL_FRAGMENT_ADDITION = register("entities/additions/ender_pearl_fragment_addition")
        val DRAGON_SCALE_ADDITION = register("entities/additions/dragon_scale_addition")

        private fun register(name: String): ResourceKey<LootTable> {
            return ResourceKey.create(Registries.LOOT_TABLE, ForbiddenArcanus.identifier(name))
        }
    }
}
