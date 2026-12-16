package com.stal111.forbidden_arcanus.datagen.tags

import com.stal111.forbidden_arcanus.core.init.ModBlocks
import com.stal111.forbidden_arcanus.util.ModTags
import net.minecraft.tags.BlockItemTagId
import net.minecraft.tags.BlockItemTags
import net.neoforged.neoforge.common.Tags
import net.valhelsia.dataforge.tag.DataForgeBlockItemTagsProvider

class ModBlockItemTagsProvider(
    tagSupplier: (BlockItemTagId) -> CombinedAppender
) : DataForgeBlockItemTagsProvider(tagSupplier) {
    override fun run() {
        val fungyssStems = BlockItemTagId(ModTags.Blocks.FUNGYSS_STEMS, ModTags.Items.FUNGYSS_STEMS)
        val mysterywoodLogs = BlockItemTagId(ModTags.Blocks.MYSTERYWOOD_LOGS, ModTags.Items.MYSTERYWOOD_LOGS)
        val edelwoodLogs = BlockItemTagId(ModTags.Blocks.EDELWOOD_LOGS, ModTags.Items.EDELWOOD_LOGS)

        this.tag(fungyssStems).add(ModBlocks.FUNGYSS_STEM.get(), ModBlocks.FUNGYSS_HYPHAE.get())
        this.tag(mysterywoodLogs).add(
            ModBlocks.AURUM_LOG.get(),
            ModBlocks.AURUM_WOOD.get(),
            ModBlocks.STRIPPED_AURUM_LOG.get(),
            ModBlocks.STRIPPED_AURUM_WOOD.get()
        )
        this.tag(edelwoodLogs).add(ModBlocks.EDELWOOD_LOG.get(), ModBlocks.CARVED_EDELWOOD_LOG.get())
        this.tag(BlockItemTags.LOGS).addTag(fungyssStems, mysterywoodLogs, edelwoodLogs)

        this.tag(BlockItemTags.PLANKS).add(
            ModBlocks.FUNGYSS_PLANKS.get(),
            ModBlocks.AURUM_PLANKS.get(),
            ModBlocks.EDELWOOD_PLANKS.get(),
            ModBlocks.ARCANE_EDELWOOD_PLANKS.get()
        )
        this.tag(BlockItemTags.WOODEN_SLABS)
            .add(ModBlocks.FUNGYSS_SLAB.get(), ModBlocks.AURUM_SLAB.get(), ModBlocks.EDELWOOD_SLAB.get())
        this.tag(BlockItemTags.WOODEN_STAIRS)
            .add(ModBlocks.FUNGYSS_STAIRS.get(), ModBlocks.AURUM_STAIRS.get(), ModBlocks.EDELWOOD_STAIRS.get())
        this.tag(BlockItemTags.WOODEN_PRESSURE_PLATES).add(
            ModBlocks.FUNGYSS_PRESSURE_PLATE.get(),
            ModBlocks.AURUM_PRESSURE_PLATE.get(),
            ModBlocks.EDELWOOD_PRESSURE_PLATE.get()
        )
        this.tag(BlockItemTags.WOODEN_BUTTONS)
            .add(ModBlocks.FUNGYSS_BUTTON.get(), ModBlocks.AURUM_BUTTON.get(), ModBlocks.EDELWOOD_BUTTON.get())
        this.tag(BlockItemTags.WOODEN_FENCES)
            .add(ModBlocks.FUNGYSS_FENCE.get(), ModBlocks.AURUM_FENCE.get(), ModBlocks.EDELWOOD_FENCE.get())
        this.tag(Tags.BlockItems.FENCES_WOODEN)
            .add(ModBlocks.FUNGYSS_FENCE.get(), ModBlocks.AURUM_FENCE.get(), ModBlocks.EDELWOOD_FENCE.get())
        this.tag(Tags.BlockItems.FENCE_GATES_WOODEN).add(
            ModBlocks.FUNGYSS_FENCE_GATE.get(),
            ModBlocks.AURUM_FENCE_GATE.get(),
            ModBlocks.EDELWOOD_FENCE_GATE.get()
        )
        this.tag(BlockItemTags.WOODEN_DOORS).add(
            ModBlocks.FUNGYSS_DOOR.get(),
            ModBlocks.AURUM_DOOR.get(),
            ModBlocks.EDELWOOD_DOOR.get(),
            ModBlocks.ARCANE_EDELWOOD_DOOR.get()
        )
        this.tag(BlockItemTags.WOODEN_TRAPDOORS).add(
            ModBlocks.FUNGYSS_TRAPDOOR.get(),
            ModBlocks.AURUM_TRAPDOOR.get(),
            ModBlocks.EDELWOOD_TRAPDOOR.get(),
            ModBlocks.ARCANE_EDELWOOD_TRAPDOOR.get()
        )

        this.tag(ModTags.Blocks.RUNIC_STONES, ModTags.Items.RUNIC_STONES)
            .add(ModBlocks.RUNIC_STONE.get(), ModBlocks.RUNIC_DEEPSLATE.get(), ModBlocks.RUNIC_DARKSTONE.get())
        this.tag(ModTags.Blocks.RUNE_BLOCKS, ModTags.Items.RUNE_BLOCKS).add(ModBlocks.RUNE_BLOCK.get())
        this.tag(ModTags.Blocks.ARCANE_CRYSTAL_ORES, ModTags.Items.ARCANE_CRYSTAL_ORES)
            .add(ModBlocks.ARCANE_CRYSTAL_ORE.get(), ModBlocks.DEEPSLATE_ARCANE_CRYSTAL_ORE.get())

        this.tag(BlockItemTags.LEAVES).add(ModBlocks.AURUM_LEAVES.get(), ModBlocks.NUGGETY_AURUM_LEAVES.get())

        val storageBlocksDeorum = BlockItemTagId(ModTags.Blocks.STORAGE_BLOCKS_DEORUM, ModTags.Items.STORAGE_BLOCKS_DEORUM)
        val storageBlocksArcaneCrystal = BlockItemTagId(ModTags.Blocks.STORAGE_BLOCKS_ARCANE_CRYSTAL, ModTags.Items.STORAGE_BLOCKS_ARCANE_CRYSTAL)
        val storageBlocksCorruptedArcaneCrystal = BlockItemTagId(ModTags.Blocks.STORAGE_BLOCKS_CORRUPTED_ARCANE_CRYSTAL, ModTags.Items.STORAGE_BLOCKS_CORRUPTED_ARCANE_CRYSTAL)
        val storageBlocksStellarite = BlockItemTagId(ModTags.Blocks.STORAGE_BLOCKS_STELLARITE, ModTags.Items.STORAGE_BLOCKS_STELLARITE)
        val storageBlocksStygianSteel = BlockItemTagId(ModTags.Blocks.STORAGE_BLOCKS_STYGIAN_STEEL, ModTags.Items.STORAGE_BLOCKS_STYGIAN_STEEL)

        this.tag(storageBlocksDeorum).add(ModBlocks.DEORUM_BLOCK.get())
        this.tag(storageBlocksArcaneCrystal).add(ModBlocks.ARCANE_CRYSTAL_BLOCK.get())
        this.tag(storageBlocksCorruptedArcaneCrystal).add(ModBlocks.CORRUPTED_ARCANE_CRYSTAL_BLOCK.get())
        this.tag(storageBlocksStellarite).add(ModBlocks.STELLARITE_BLOCK.get())
        this.tag(storageBlocksStygianSteel).add(ModBlocks.STYGIAN_STEEL_BLOCK.get())

        this.tag(Tags.BlockItems.STORAGE_BLOCKS).addTag(
            storageBlocksDeorum,
            storageBlocksArcaneCrystal,
            storageBlocksCorruptedArcaneCrystal,
            storageBlocksStellarite,
            storageBlocksStygianSteel
        )

        val oresArcaneCrystal = BlockItemTagId(ModTags.Blocks.ORES_ARCANE_CRYSTAL, ModTags.Items.ORES_ARCANE_CRYSTAL)
        val oresRunic = BlockItemTagId(ModTags.Blocks.ORES_RUNIC, ModTags.Items.ORES_RUNIC)
        val oresStellarite = BlockItemTagId(ModTags.Blocks.ORES_STELLARITE, ModTags.Items.ORES_STELLARITE)

        this.tag(oresArcaneCrystal)
            .add(ModBlocks.ARCANE_CRYSTAL_ORE.get(), ModBlocks.DEEPSLATE_ARCANE_CRYSTAL_ORE.get())
        this.tag(oresRunic)
            .add(ModBlocks.RUNIC_STONE.get(), ModBlocks.RUNIC_DEEPSLATE.get(), ModBlocks.RUNIC_DARKSTONE.get())
        this.tag(oresStellarite).add(ModBlocks.STELLA_ARCANUM.get())
        this.tag(Tags.BlockItems.ORES).addTag(oresArcaneCrystal, oresRunic, oresStellarite)

        this.tag(Tags.BlockItems.ORES_IN_GROUND_STONE)
            .add(ModBlocks.ARCANE_CRYSTAL_ORE.get(), ModBlocks.RUNIC_STONE.get(), ModBlocks.STELLA_ARCANUM.get())
        this.tag(Tags.BlockItems.ORES_IN_GROUND_DEEPSLATE).add(
            ModBlocks.DEEPSLATE_ARCANE_CRYSTAL_ORE.get(),
            ModBlocks.RUNIC_DEEPSLATE.get(),
            ModBlocks.STELLA_ARCANUM.get()
        )

        this.tag(Tags.BlockItems.GLASS_BLOCKS).add(ModBlocks.DEORUM_GLASS.get(), ModBlocks.RUNIC_GLASS.get())
        this.tag(Tags.BlockItems.GLASS_BLOCKS_COLORLESS).add(ModBlocks.DEORUM_GLASS.get(), ModBlocks.RUNIC_GLASS.get())
        this.tag(Tags.BlockItems.GLASS_PANES).add(ModBlocks.DEORUM_GLASS_PANE.get(), ModBlocks.RUNIC_GLASS_PANE.get())
        this.tag(Tags.BlockItems.GLASS_PANES_COLORLESS)
            .add(ModBlocks.DEORUM_GLASS_PANE.get(), ModBlocks.RUNIC_GLASS_PANE.get())
    }
}
