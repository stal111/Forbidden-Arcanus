package com.stal111.forbidden_arcanus.datagen.tags

import com.stal111.forbidden_arcanus.core.init.ModBlocks
import com.stal111.forbidden_arcanus.util.ModTags
import net.minecraft.core.HolderLookup
import net.minecraft.tags.BlockTags
import net.valhelsia.dataforge.DataProviderContext
import net.valhelsia.dataforge.tag.DataForgeBlockTagsProvider

class ModBlockTagsProvider(context: DataProviderContext.Server) : DataForgeBlockTagsProvider(context) {
    override fun addTags(provider: HolderLookup.Provider) {
//        this.tag(BlockTags.LOGS_THAT_BURN).addTag(ModTags.Blocks.MYSTERYWOOD_LOGS)
        this.tag(BlockTags.BUTTONS).add(ModBlocks.POLISHED_DARKSTONE_BUTTON.key())
        this.tag(BlockTags.FENCE_GATES).add(
            ModBlocks.FUNGYSS_FENCE_GATE.key(),
            ModBlocks.AURUM_FENCE_GATE.key(),
            ModBlocks.EDELWOOD_FENCE_GATE.key()
        )
        this.tag(BlockTags.WALLS).add(
            ModBlocks.DARKSTONE_WALL.key(),
            ModBlocks.POLISHED_DARKSTONE_WALL.key(),
            ModBlocks.POLISHED_DARKSTONE_BRICK_WALL.key(),
            ModBlocks.SOULLESS_SANDSTONE_WALL.key(),
            ModBlocks.ARCANE_POLISHED_DARKSTONE_WALL.key(),
        )
        this.tag(BlockTags.DOORS).add(ModBlocks.DEORUM_DOOR.key())
        this.tag(BlockTags.TRAPDOORS).add(ModBlocks.DEORUM_TRAPDOOR.key())
        this.tag(BlockTags.FLOWER_POTS).add(
            ModBlocks.POTTED_FUNGYSS.key(),
            ModBlocks.POTTED_AURUM_SAPLING.key(),
            ModBlocks.POTTED_GROWING_EDELWOOD.key(),
            ModBlocks.POTTED_YELLOW_ORCHID.key()
        )
        this.tag(ModTags.Blocks.BLACKSMITH_GAVEL_UNAFFECTED)
        this.tag(ModTags.Blocks.MAGICAL_FARMLAND_BLACKLISTED)
        this.tag(ModTags.Blocks.ARCANE_BONE_MEAL_BLACKLISTED)
        this.tag(ModTags.Blocks.ARCANE_BONE_MEAL_SINGLE_USE)
        this.tag(BlockTags.IMPERMEABLE).add(ModBlocks.DEORUM_GLASS.key(), ModBlocks.RUNIC_GLASS.key())
        //TODO
        //this.tag(BlockTags.STANDING_SIGNS).add(ModBlocks.FUNGYSS_SIGN.getFirst().key(), ModBlocks.CHERRY_SIGN.getFirst().key(), ModBlocks.AURUM_SIGN.getFirst().key(), ModBlocks.EDELWOOD_SIGN.getFirst().key());
        //this.tag(BlockTags.WALL_SIGNS).add(ModBlocks.FUNGYSS_SIGN.getSecond().key(), ModBlocks.CHERRY_SIGN.getSecond().key(), ModBlocks.AURUM_SIGN.getSecond().key(), ModBlocks.EDELWOOD_SIGN.getSecond().key());
//        this.tag(BlockTags.SAPLINGS).add(ModBlocks.AURUM_SAPLING.key(), ModBlocks.GROWING_EDELWOOD.key())
        this.tag(BlockTags.SMALL_FLOWERS).add(ModBlocks.YELLOW_ORCHID.key())
        this.tag(ModTags.Blocks.DARKSTONE_ORE_REPLACEABLES).add(ModBlocks.DARKSTONE.key())
        this.tag(ModTags.Blocks.PEDESTALS)
            .add(ModBlocks.DARKSTONE_PEDESTAL.key(), ModBlocks.MAGNETIZED_DARKSTONE_PEDESTAL.key())

        this.tag(BlockTags.BASE_STONE_OVERWORLD).add(ModBlocks.DARKSTONE.key())

        this.tag(BlockTags.CLIMBABLE).add(ModBlocks.EDELWOOD_LADDER.key())
        this.tag(BlockTags.FALL_DAMAGE_RESETTING).add(ModBlocks.EDELWOOD_LADDER.key())

        this.tag(BlockTags.MINEABLE_WITH_PICKAXE)
            .add(
                ModBlocks.HEPHAESTUS_FORGE.key(),
                ModBlocks.DEORUM_CHAIN.key(),
                ModBlocks.ASTERITE_DEBRIS.key(),
                ModBlocks.STELLA_ARCANUM.key(),
                ModBlocks.STYGIAN_STEEL_BLOCK.key(),
                ModBlocks.ARCANE_CRYSTAL_BLOCK.key(),
                ModBlocks.CORRUPTED_ARCANE_CRYSTAL_BLOCK.key(),
                ModBlocks.DEORUM_BLOCK.key(),
                ModBlocks.ASTERITE_BLOCK.key(),
                ModBlocks.STELLARITE_BLOCK.key(),
                ModBlocks.SOULLESS_SANDSTONE.key(),
                ModBlocks.CUT_SOULLESS_SANDSTONE.key(),
                ModBlocks.POLISHED_SOULLESS_SANDSTONE.key(),
                ModBlocks.SOULLESS_SANDSTONE_SLAB.key(),
                ModBlocks.CUT_SOULLESS_SANDSTONE_SLAB.key(),
                ModBlocks.POLISHED_SOULLESS_SANDSTONE_SLAB.key(),
                ModBlocks.SOULLESS_SANDSTONE_STAIRS.key(),
                ModBlocks.POLISHED_SOULLESS_SANDSTONE_STAIRS.key(),
                ModBlocks.DEORUM_DOOR.key(),
                ModBlocks.DEORUM_TRAPDOOR.key(),
                ModBlocks.DARKSTONE.key(),
                ModBlocks.DARKSTONE_SLAB.key(),
                ModBlocks.DARKSTONE_STAIRS.key(),
                ModBlocks.POLISHED_DARKSTONE.key(),
                ModBlocks.POLISHED_DARKSTONE_SLAB.key(),
                ModBlocks.POLISHED_DARKSTONE_STAIRS.key(),
                ModBlocks.POLISHED_DARKSTONE_PRESSURE_PLATE.key(),
                ModBlocks.POLISHED_DARKSTONE_BUTTON.key(),
                ModBlocks.CHISELED_POLISHED_DARKSTONE.key(),
                ModBlocks.GILDED_CHISELED_POLISHED_DARKSTONE.key(),
                ModBlocks.POLISHED_DARKSTONE_BRICKS.key(),
                ModBlocks.POLISHED_DARKSTONE_BRICK_SLAB.key(),
                ModBlocks.POLISHED_DARKSTONE_BRICK_STAIRS.key(),
                ModBlocks.CRACKED_POLISHED_DARKSTONE_BRICKS.key(),
                ModBlocks.ARCANE_POLISHED_DARKSTONE.key(),
                ModBlocks.ARCANE_POLISHED_DARKSTONE_SLAB.key(),
                ModBlocks.ARCANE_POLISHED_DARKSTONE_STAIRS.key(),
                ModBlocks.CHISELED_ARCANE_POLISHED_DARKSTONE.key(),
                ModBlocks.ARCANE_POLISHED_DARKSTONE_PILLAR.key(),
                ModBlocks.TILED_POLISHED_DARKSTONE_BRICKS.key(),
                ModBlocks.CLIBANO_CORE.key(),
                ModBlocks.CLIBANO_SIDE_HORIZONTAL.key(),
                ModBlocks.CLIBANO_SIDE_VERTICAL.key(),
                ModBlocks.CLIBANO_CORNER.key(),
                ModBlocks.CLIBANO_CENTER.key(),
                ModBlocks.CLIBANO_MAIN_PART.key(),
                ModBlocks.DEORUM_LANTERN.key(),
                ModBlocks.DEORUM_SOUL_LANTERN.key()
            )
            .addTag(ModTags.Blocks.RUNIC_STONES).addTag(ModTags.Blocks.RUNE_BLOCKS)
            .addTag(ModTags.Blocks.ARCANE_CRYSTAL_ORES)
            .addTag(ModTags.Blocks.PEDESTALS)
        this.tag(BlockTags.MINEABLE_WITH_SHOVEL).add(ModBlocks.SOULLESS_SAND.key(), ModBlocks.MAGICAL_FARMLAND.key())
        this.tag(BlockTags.SUPPORTS_CROPS).add(ModBlocks.MAGICAL_FARMLAND.key())
        this.tag(BlockTags.GROWS_CROPS).add(ModBlocks.MAGICAL_FARMLAND.key())
        this.tag(BlockTags.SUPPORTS_STEM_CROPS).add(ModBlocks.MAGICAL_FARMLAND.key())
        this.tag(BlockTags.MINEABLE_WITH_HOE).add(ModBlocks.AURUM_LEAVES.key(), ModBlocks.NUGGETY_AURUM_LEAVES.key())
        this.tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.EDELWOOD_LADDER.key(), ModBlocks.EDELWOOD_BRANCH.key())

        this.tag(BlockTags.NEEDS_DIAMOND_TOOL)
            .add(ModBlocks.STYGIAN_STEEL_BLOCK.key(), ModBlocks.STELLA_ARCANUM.key(), ModBlocks.STELLARITE_BLOCK.key(), ModBlocks.HEPHAESTUS_FORGE.key())
            .addTag(ModTags.Blocks.RUNIC_STONES).addTag(ModTags.Blocks.RUNE_BLOCKS)
        this.tag(BlockTags.NEEDS_IRON_TOOL).add(ModBlocks.DEORUM_BLOCK.key(), ModBlocks.ASTERITE_BLOCK.key()).addTag(ModTags.Blocks.ARCANE_CRYSTAL_ORES)
        this.tag(BlockTags.NEEDS_STONE_TOOL).addTag(ModTags.Blocks.PEDESTALS).add(
            ModBlocks.DARKSTONE.key(),
            ModBlocks.DARKSTONE_SLAB.key(),
            ModBlocks.DARKSTONE_STAIRS.key(),
            ModBlocks.DARKSTONE_WALL.key(),
            ModBlocks.POLISHED_DARKSTONE.key(),
            ModBlocks.POLISHED_DARKSTONE_SLAB.key(),
            ModBlocks.POLISHED_DARKSTONE_STAIRS.key(),
            ModBlocks.POLISHED_DARKSTONE_WALL.key(),
            ModBlocks.POLISHED_DARKSTONE_PRESSURE_PLATE.key(),
            ModBlocks.POLISHED_DARKSTONE_BUTTON.key(),
            ModBlocks.CHISELED_POLISHED_DARKSTONE.key(),
            ModBlocks.GILDED_CHISELED_POLISHED_DARKSTONE.key(),
            ModBlocks.POLISHED_DARKSTONE_BRICKS.key(),
            ModBlocks.POLISHED_DARKSTONE_BRICK_SLAB.key(),
            ModBlocks.POLISHED_DARKSTONE_BRICK_STAIRS.key(),
            ModBlocks.POLISHED_DARKSTONE_BRICK_WALL.key(),
            ModBlocks.CRACKED_POLISHED_DARKSTONE_BRICKS.key(),
            ModBlocks.ARCANE_POLISHED_DARKSTONE.key(),
            ModBlocks.ARCANE_POLISHED_DARKSTONE_SLAB.key(),
            ModBlocks.ARCANE_POLISHED_DARKSTONE_STAIRS.key(),
            ModBlocks.ARCANE_POLISHED_DARKSTONE_WALL.key(),
            ModBlocks.CHISELED_ARCANE_POLISHED_DARKSTONE.key(),
            ModBlocks.ARCANE_POLISHED_DARKSTONE_PILLAR.key(),
            ModBlocks.ASTERITE_DEBRIS.key(),
            ModBlocks.CLIBANO_CORE.key(),
            ModBlocks.CLIBANO_SIDE_HORIZONTAL.key(),
            ModBlocks.CLIBANO_SIDE_VERTICAL.key(),
            ModBlocks.CLIBANO_CORNER.key(),
            ModBlocks.CLIBANO_CENTER.key(),
            ModBlocks.CLIBANO_MAIN_PART.key()
        )
    }
}
