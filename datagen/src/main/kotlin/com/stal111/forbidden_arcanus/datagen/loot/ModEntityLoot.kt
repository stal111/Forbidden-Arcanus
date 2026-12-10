package com.stal111.forbidden_arcanus.datagen.loot

import com.stal111.forbidden_arcanus.core.init.ModEntities
import com.stal111.forbidden_arcanus.core.init.ModItems
import net.minecraft.data.loot.EntityLootSubProvider
import net.minecraft.data.loot.LootTableSubProvider
import net.minecraft.world.entity.EntityType
import net.minecraft.world.flag.FeatureFlags
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.LootTable
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders
import java.util.stream.Stream

class ModEntityLoot(
    context: LootTableSubProvider.Context,
) : EntityLootSubProvider(FeatureFlags.DEFAULT_FLAGS, context) {

    override fun generate() {
        add(
            ModEntities.LOST_SOUL.get(),
            LootTable.lootTable().withPool(
                LootPool.lootPool().setRolls(ContextIntProviders.exactly(1)).add(LootItem.lootTableItem(ModItems.SOUL))
            )
        )
        add(
            ModEntities.CORRUPT_LOST_SOUL.get(),
            LootTable.lootTable().withPool(
                LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.CORRUPT_SOUL))
            )
        )
        add(
            ModEntities.ENCHANTED_LOST_SOUL.get(),
            LootTable.lootTable().withPool(
                LootPool.lootPool().setRolls(ContextIntProviders.exactly(1))
                    .add(LootItem.lootTableItem(ModItems.ENCHANTED_SOUL))
            )
        )
    }

    override fun getKnownEntityTypes(): Stream<EntityType<*>> {
        return Stream.of(
            ModEntities.LOST_SOUL.get(),
            ModEntities.CORRUPT_LOST_SOUL.get(),
            ModEntities.ENCHANTED_LOST_SOUL.get()
        )
    }
}