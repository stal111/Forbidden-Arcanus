package com.stal111.forbidden_arcanus.common.block;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.util.ModTags;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.valhelsia.valhelsia_core.api.common.block.pattern.MultiblockHintStyle;
import net.valhelsia.valhelsia_core.api.common.block.pattern.UpwardsBlockPattern;

/**
 * Mod Block Patterns <br>
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.common.block.ModBlockPatterns
 *
 * @author stal111
 * @since 2022-01-15
 */
public class ModBlockPatterns {

    public static final Identifier ARCANE_HINT_EFFECTS = ForbiddenArcanus.identifier("arcane");

    private static final MultiblockHintStyle DARKSTONE_HINT = MultiblockHintStyle.of(0xE6A974FF, 0x24A974FF);
    private static final MultiblockHintStyle DARKSTONE_BRICKS_HINT = MultiblockHintStyle.of(0xE6F2A649, 0x2AF2A649);
    private static final MultiblockHintStyle GILDED_HINT = MultiblockHintStyle.of(0xE6F5C242, 0x2AF5C242, MultiblockHintStyle.Motif.SQUARE);
    private static final MultiblockHintStyle ARCANE_HINT = MultiblockHintStyle.of(0xE65CE1E6, 0x2A5CE1E6, MultiblockHintStyle.Motif.DIAMOND);

    public static final UpwardsBlockPattern HEPHAESTUS_PATTERN = UpwardsBlockPattern.builder()
            .aisle("   ~~~   ", "   PPP   ")
            .aisle(" ~~~#~~~ ", " PPPAPPP ")
            .aisle(" ~#~~~#~ ", " PAPPPAP ")
            .aisle("~~~~~~~~~", "PPPPCPPPP")
            .aisle("~#~~^~~#~", "PAPCACPAP")
            .aisle("~~~~~~~~~", "PPPPCPPPP")
            .aisle(" ~#~~~#~ ", " PAPPPAP ")
            .aisle(" ~~~#~~~ ", " PPPAPPP ")
            .aisle("   ~~~   ", "   PPP   ")
            .where('^', Blocks.SMITHING_TABLE, DARKSTONE_HINT)
            .where('A', ModBlocks.GILDED_CHISELED_POLISHED_DARKSTONE.get(), GILDED_HINT)
            .where('C', ModBlocks.CHISELED_ARCANE_POLISHED_DARKSTONE.get(), ARCANE_HINT)
            .where('P', ModBlocks.POLISHED_DARKSTONE.get(), DARKSTONE_HINT)
            .whereEmpty('~')
            .whereEmpty('#', state -> state.is(ModTags.Blocks.PEDESTALS) || state.isAir())
            .anchor(4, 0, 4).symmetric().hintEffects(ARCANE_HINT_EFFECTS).build();

    public static final UpwardsBlockPattern BASE_HEPHAESTUS_PATTERN = UpwardsBlockPattern.builder()
            .aisle("   PPP   ")
            .aisle(" PPPAPPP ")
            .aisle(" PAPPPAP ")
            .aisle("PPPPCPPPP")
            .aisle("PAPCACPAP")
            .aisle("PPPPCPPPP")
            .aisle(" PAPPPAP ")
            .aisle(" PPPAPPP ")
            .aisle("   PPP   ")
            .where('A', ModBlocks.GILDED_CHISELED_POLISHED_DARKSTONE.get(), GILDED_HINT)
            .where('C', ModBlocks.CHISELED_ARCANE_POLISHED_DARKSTONE.get(), ARCANE_HINT)
            .where('P', ModBlocks.POLISHED_DARKSTONE.get(), DARKSTONE_HINT)
            .anchor(4, 0, 4).symmetric().hintEffects(ARCANE_HINT_EFFECTS).build();

    public static final UpwardsBlockPattern ARCANE_CRYSTAL_OBELISK_PATTERN = UpwardsBlockPattern.builder()
            .aisle("#", "#", "X")
            .where('#', ModBlocks.ARCANE_CRYSTAL_BLOCK.get(), ARCANE_HINT)
            .where('X', ModBlocks.ARCANE_POLISHED_DARKSTONE.get(), DARKSTONE_HINT)
            .anchor(0, 2, 0).anchor(0, 1, 0).anchor(0, 0, 0).symmetric().hintEffects(ARCANE_HINT_EFFECTS).build();

    public static final UpwardsBlockPattern CLIBANO_COMBUSTION_BASE = UpwardsBlockPattern.builder()
            .aisle("PBP", "BBB", "PBP")
            .aisle("BBB", "BAB", "BBB")
            .aisle("PBP", "BCB", "PBP")
            .where('P', ModBlocks.POLISHED_DARKSTONE.get(), DARKSTONE_HINT)
            .where('B', ModBlocks.POLISHED_DARKSTONE_BRICKS.get(), DARKSTONE_BRICKS_HINT)
            .where('C', ModBlocks.CLIBANO_CORE.get(), DARKSTONE_HINT)
            .whereEmpty('A')
            .anchor(1, 1, 2).hintEffects(ARCANE_HINT_EFFECTS).scanOriginOffset(0, -1, 0).build();

    public static final BlockPattern CLIBANO_COMBUSTION = UpwardsBlockPattern.builder()
            .aisle("CVC", "HXH", "CVC")
            .aisle("VXV", "XMX", "VXV")
            .aisle("CVC", "HXH", "CVC")
            .where('C', ModBlocks.CLIBANO_CORNER.get())
            .where('V', ModBlocks.CLIBANO_SIDE_VERTICAL.get())
            .where('H', ModBlocks.CLIBANO_SIDE_HORIZONTAL.get())
            .where('M', ModBlocks.CLIBANO_MAIN_PART.get())
            .where('X', ModBlocks.CLIBANO_CENTER.get())
            .symmetric().build();
}
