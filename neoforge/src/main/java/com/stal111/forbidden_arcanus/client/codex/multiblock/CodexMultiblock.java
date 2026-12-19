package com.stal111.forbidden_arcanus.client.codex.multiblock;

import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;

public record CodexMultiblock(String id, Component name, List<String[]> layers, Map<Character, Part> parts, Direction front) {

    public record Part(Supplier<BlockState> display, Predicate<BlockState> accepts) {

        static Part of(Supplier<Block> block) {
            return new Part(() -> block.get().defaultBlockState(), state -> state.is(block.get()));
        }

        public Item item() {
            return this.display.get().getBlock().asItem();
        }
    }

    public static final CodexMultiblock HEPHAESTUS_FORGE = new CodexMultiblock("hephaestus_forge",
            Component.translatable("block.forbidden_arcanus.hephaestus_forge"),
            List.<String[]>of(
                    new String[]{
                            "   PPP   ",
                            " PPPAPPP ",
                            " PAPPPAP ",
                            "PPPPCPPPP",
                            "PAPCACPAP",
                            "PPPPCPPPP",
                            " PAPPPAP ",
                            " PPPAPPP ",
                            "   PPP   "},
                    new String[]{
                            "         ",
                            "         ",
                            "         ",
                            "         ",
                            "    ^    ",
                            "         ",
                            "         ",
                            "         ",
                            "         "}),
            Map.of(
                    'P', Part.of(ModBlocks.POLISHED_DARKSTONE::get),
                    'A', Part.of(ModBlocks.GILDED_CHISELED_POLISHED_DARKSTONE::get),
                    'C', Part.of(ModBlocks.CHISELED_ARCANE_POLISHED_DARKSTONE::get),
                    '^', new Part(Blocks.SMITHING_TABLE::defaultBlockState,
                            state -> state.is(Blocks.SMITHING_TABLE) || state.getBlock().builtInRegistryHolder().key().location().getPath().startsWith("hephaestus_forge"))),
            Direction.SOUTH);

    public static final CodexMultiblock CLIBANO = new CodexMultiblock("clibano",
            Component.translatable("forbiddenmicon.forbidden_arcanus.structure.clibano"),
            List.<String[]>of(
                    new String[]{"PBP", "BBB", "PBP"},
                    new String[]{"BBB", "B B", "BCB"},
                    new String[]{"PBP", "BBB", "PBP"}),
            Map.of(
                    'P', new Part(() -> ModBlocks.POLISHED_DARKSTONE.get().defaultBlockState(), state -> state.is(ModBlocks.POLISHED_DARKSTONE.get()) || isClibanoPart(state)),
                    'B', new Part(() -> ModBlocks.POLISHED_DARKSTONE_BRICKS.get().defaultBlockState(), state -> state.is(ModBlocks.POLISHED_DARKSTONE_BRICKS.get()) || isClibanoPart(state)),
                    'C', new Part(() -> ModBlocks.CLIBANO_CORE.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH),
                            state -> state.is(ModBlocks.CLIBANO_CORE.get()) || isClibanoPart(state))),
            Direction.SOUTH);

    public static final CodexMultiblock ARCANE_CRYSTAL_OBELISK = new CodexMultiblock("arcane_crystal_obelisk",
            Component.translatable("block.forbidden_arcanus.arcane_crystal_obelisk"),
            List.<String[]>of(new String[]{"X"}, new String[]{"#"}, new String[]{"#"}),
            Map.of(
                    'X', new Part(() -> ModBlocks.ARCANE_POLISHED_DARKSTONE.get().defaultBlockState(), state -> state.is(ModBlocks.ARCANE_POLISHED_DARKSTONE.get()) || isObelisk(state)),
                    '#', new Part(() -> ModBlocks.ARCANE_CRYSTAL_BLOCK.get().defaultBlockState(), state -> state.is(ModBlocks.ARCANE_CRYSTAL_BLOCK.get()) || isObelisk(state))),
            Direction.SOUTH);

    private static boolean isObelisk(BlockState state) {
        return state.is(ModBlocks.ARCANE_CRYSTAL_OBELISK.get()) || state.is(ModBlocks.CORRUPTED_ARCANE_CRYSTAL_OBELISK.get());
    }

    private static boolean isClibanoPart(BlockState state) {
        return state.is(ModBlocks.CLIBANO_MAIN_PART.get()) || state.is(ModBlocks.CLIBANO_CENTER.get()) || state.is(ModBlocks.CLIBANO_CORNER.get())
                || state.is(ModBlocks.CLIBANO_SIDE_HORIZONTAL.get()) || state.is(ModBlocks.CLIBANO_SIDE_VERTICAL.get());
    }

    public static final List<CodexMultiblock> ALL = List.of(HEPHAESTUS_FORGE, CLIBANO, ARCANE_CRYSTAL_OBELISK);

    public static Optional<CodexMultiblock> byId(String id) {
        return ALL.stream().filter(multiblock -> multiblock.id().equals(id)).findFirst();
    }

    public int height() {
        return this.layers.size();
    }

    public int depth() {
        return this.layers.getFirst().length;
    }

    public int width() {
        return this.layers.getFirst()[0].length();
    }

    public List<Placed> blocks(int layer) {
        List<Placed> blocks = new ArrayList<>();
        for (int y = 0; y < this.layers.size(); y++) {
            if (layer >= 0 && y != layer) {
                continue;
            }
            String[] rows = this.layers.get(y);
            for (int z = 0; z < rows.length; z++) {
                for (int x = 0; x < rows[z].length(); x++) {
                    Part part = this.parts.get(rows[z].charAt(x));
                    if (part != null) {
                        blocks.add(new Placed(new BlockPos(x, y, z), part));
                    }
                }
            }
        }
        return blocks;
    }

    public Map<Item, Integer> materials() {
        Map<Item, Integer> materials = new LinkedHashMap<>();
        for (Placed placed : this.blocks(-1)) {
            materials.merge(placed.part().item(), 1, Integer::sum);
        }
        return materials;
    }

    public BlockPos worldPos(BlockPos origin, BlockPos local, Rotation rotation) {
        BlockPos centred = new BlockPos(local.getX() - this.width() / 2, local.getY(), local.getZ() - this.depth() / 2);
        return origin.offset(centred.rotate(rotation));
    }

    public record Placed(BlockPos pos, Part part) {
    }
}
