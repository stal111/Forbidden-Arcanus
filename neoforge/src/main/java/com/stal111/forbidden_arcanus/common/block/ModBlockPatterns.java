package com.stal111.forbidden_arcanus.common.block;

import com.google.common.cache.LoadingCache;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import com.stal111.forbidden_arcanus.util.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.predicate.BlockPredicate;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.valhelsia.valhelsia_core.api.common.block.pattern.UpwardsBlockPattern;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Mod Block Patterns <br>
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.common.block.ModBlockPatterns
 *
 * @author stal111
 * @since 2022-01-15
 */
public class ModBlockPatterns {

    private static final Map<BlockPattern, PatternLayout> LAYOUTS = new IdentityHashMap<>();

    public static final BlockPattern HEPHAESTUS_PATTERN = spec()
            .aisle("   ~~~   ", "   PPP   ")
            .aisle(" ~~~#~~~ ", " PPPAPPP ")
            .aisle(" ~#~~~#~ ", " PAPPPAP ")
            .aisle("~~~~~~~~~", "PPPPCPPPP")
            .aisle("~#~~^~~#~", "PAPCACPAP")
            .aisle("~~~~~~~~~", "PPPPCPPPP")
            .aisle(" ~#~~~#~ ", " PAPPPAP ")
            .aisle(" ~~~#~~~ ", " PPPAPPP ")
            .aisle("   ~~~   ", "   PPP   ")
            .where('^', BlockStatePredicate.forBlock(Blocks.SMITHING_TABLE), HintKind.DARKSTONE)
            .where('A', BlockStatePredicate.forBlock(ModBlocks.GILDED_CHISELED_POLISHED_DARKSTONE.get()), HintKind.GILDED)
            .where('C', BlockStatePredicate.forBlock(ModBlocks.CHISELED_ARCANE_POLISHED_DARKSTONE.get()), HintKind.ARCANE)
            .where('P', BlockStatePredicate.forBlock(ModBlocks.POLISHED_DARKSTONE.get()), HintKind.DARKSTONE)
            .where('~', BlockBehaviour.BlockStateBase::isAir, HintKind.AIR)
            .where('#', state -> state.is(ModTags.Blocks.PEDESTALS) || state.isAir(), HintKind.AIR)
            .anchor(4, 0, 4).symmetric().build();

    public static final UpwardsBlockPattern BASE_HEPHAESTUS_PATTERN = spec()
            .aisle("   PPP   ")
            .aisle(" PPPAPPP ")
            .aisle(" PAPPPAP ")
            .aisle("PPPPCPPPP")
            .aisle("PAPCACPAP")
            .aisle("PPPPCPPPP")
            .aisle(" PAPPPAP ")
            .aisle(" PPPAPPP ")
            .aisle("   PPP   ")
            .where('A', BlockStatePredicate.forBlock(ModBlocks.GILDED_CHISELED_POLISHED_DARKSTONE.get()), HintKind.GILDED)
            .where('C', BlockStatePredicate.forBlock(ModBlocks.CHISELED_ARCANE_POLISHED_DARKSTONE.get()), HintKind.ARCANE)
            .where('P', BlockStatePredicate.forBlock(ModBlocks.POLISHED_DARKSTONE.get()), HintKind.DARKSTONE)
            .anchor(4, 0, 4).symmetric().build();

    public static final BlockPattern ARCANE_CRYSTAL_OBELISK_PATTERN = spec()
            .aisle("#", "#", "X")
            .where('#', BlockStatePredicate.forBlock(ModBlocks.ARCANE_CRYSTAL_BLOCK.get()), HintKind.ARCANE)
            .where('X', BlockStatePredicate.forBlock(ModBlocks.ARCANE_POLISHED_DARKSTONE.get()), HintKind.DARKSTONE)
            .anchor(0, 2, 0).anchor(0, 1, 0).anchor(0, 0, 0).symmetric().build();

    public static final BlockPattern CLIBANO_COMBUSTION_BASE = spec()
            .aisle("PBP", "BBB", "PBP")
            .aisle("BBB", "BAB", "BBB")
            .aisle("PBP", "BCB", "PBP")
            .where('P', BlockStatePredicate.forBlock(ModBlocks.POLISHED_DARKSTONE.get()), HintKind.DARKSTONE)
            .where('B', BlockStatePredicate.forBlock(ModBlocks.POLISHED_DARKSTONE_BRICKS.get()), HintKind.DARKSTONE_BRICKS)
            .where('C', BlockStatePredicate.forBlock(ModBlocks.CLIBANO_CORE.get()), HintKind.DARKSTONE)
            .where('A', BlockBehaviour.BlockStateBase::isAir, HintKind.AIR)
            .anchor(1, 1, 2).build();

    public static final BlockPattern CLIBANO_COMBUSTION = UpwardsBlockPattern.builder()
            .aisle("CVC", "HXH", "CVC")
            .aisle("VXV", "XMX", "VXV")
            .aisle("CVC", "HXH", "CVC")
            .where('C', BlockPredicate.forBlock(ModBlocks.CLIBANO_CORNER.get()))
            .where('V', BlockPredicate.forBlock(ModBlocks.CLIBANO_SIDE_VERTICAL.get()))
            .where('H', BlockPredicate.forBlock(ModBlocks.CLIBANO_SIDE_HORIZONTAL.get()))
            .where('M', BlockPredicate.forBlock(ModBlocks.CLIBANO_MAIN_PART.get()))
            .where('X', BlockPredicate.forBlock(ModBlocks.CLIBANO_CENTER.get()))
            .symmetric().build();

    public static List<PatternMismatch> findMismatches(BlockPattern pattern, LevelReader level, BlockPos anchorPos, @Nullable Direction preferredForwards) {
        PatternLayout layout = LAYOUTS.get(pattern);
        if (layout == null) {
            return List.of();
        }

        List<Direction> directions = layout.symmetric()
                ? List.of(Direction.NORTH)
                : orderedHorizontalDirections(preferredForwards);

        LoadingCache<BlockPos, BlockInWorld> cache = BlockPattern.createLevelCache(level, false);
        Predicate<BlockInWorld>[][][] grid = pattern.getPattern();
        int width = pattern.getWidth();
        int height = pattern.getHeight();
        int depth = pattern.getDepth();

        List<PatternMismatch> bestMismatches = null;

        for (Vec3i anchor : layout.anchors()) {
            for (Direction forwards : directions) {
                List<PatternMismatch> mismatches = collectMismatches(grid, layout.hints(), width, height, depth, anchorPos, anchor, forwards, cache);

                if (mismatches.isEmpty()) {
                    return List.of();
                }

                if (bestMismatches == null || mismatches.size() < bestMismatches.size()) {
                    bestMismatches = mismatches;
                }
            }
        }

        return bestMismatches != null ? bestMismatches : List.of();
    }

    private static List<Direction> orderedHorizontalDirections(@Nullable Direction preferred) {
        List<Direction> directions = new ArrayList<>(4);

        if (preferred != null && preferred.getAxis().isHorizontal()) {
            directions.add(preferred);
        }

        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!directions.contains(direction)) {
                directions.add(direction);
            }
        }

        return directions;
    }

    private static List<PatternMismatch> collectMismatches(
            Predicate<BlockInWorld>[][][] grid,
            HintKind[][][] hints,
            int width,
            int height,
            int depth,
            BlockPos anchorWorldPos,
            Vec3i anchor,
            Direction forwards,
            LoadingCache<BlockPos, BlockInWorld> cache
    ) {
        List<PatternMismatch> mismatches = new ArrayList<>();
        int fx = forwards.getStepX();
        int fz = forwards.getStepZ();

        for (int z = 0; z < depth; z++) {
            int dz = z - anchor.getZ();

            for (int y = 0; y < height; y++) {
                int dy = -(y - anchor.getY());

                for (int x = 0; x < width; x++) {
                    int dx = x - anchor.getX();
                    BlockPos worldPos = anchorWorldPos.offset(-fz * dx + fx * dz, dy, fx * dx + fz * dz);

                    BlockInWorld block = cache.getUnchecked(worldPos);
                    if (!grid[z][y][x].test(block)) {
                        HintKind kind = hints[z][y][x];
                        mismatches.add(new PatternMismatch(worldPos, kind != null ? kind : HintKind.DARKSTONE, !block.getState().isAir()));
                    }
                }
            }
        }

        return mismatches;
    }

    private static PatternSpecBuilder spec() {
        return new PatternSpecBuilder();
    }

    public record PatternMismatch(BlockPos pos, HintKind kind, boolean occupied) {
    }

    public enum HintKind {
        DARKSTONE,
        DARKSTONE_BRICKS,
        GILDED,
        ARCANE,
        AIR
    }

    private record PatternLayout(List<Vec3i> anchors, boolean symmetric, HintKind[][][] hints) {
    }

    private static final class PatternSpecBuilder {

        private final List<String[]> aisles = new ArrayList<>();
        private final Map<Character, Predicate<BlockState>> predicates = new HashMap<>();
        private final Map<Character, HintKind> symbolHints = new HashMap<>();
        private final List<Vec3i> anchors = new ArrayList<>();
        private boolean symmetric;

        PatternSpecBuilder aisle(String... aisle) {
            this.aisles.add(aisle);
            return this;
        }

        PatternSpecBuilder where(char symbol, Predicate<BlockState> predicate, HintKind hintKind) {
            this.predicates.put(symbol, predicate);
            this.symbolHints.put(symbol, hintKind);
            return this;
        }

        PatternSpecBuilder anchor(int x, int y, int z) {
            this.anchors.add(new Vec3i(x, y, z));
            return this;
        }

        PatternSpecBuilder symmetric() {
            this.symmetric = true;
            return this;
        }

        UpwardsBlockPattern build() {
            var builder = UpwardsBlockPattern.builder();
            for (String[] aisle : this.aisles) {
                builder.aisle(aisle);
            }
            this.predicates.forEach(builder::where);
            for (Vec3i anchor : this.anchors) {
                builder.anchor(anchor.getX(), anchor.getY(), anchor.getZ());
            }
            if (this.symmetric) {
                builder.symmetric();
            }

            UpwardsBlockPattern pattern = builder.build();
            int depth = this.aisles.size();
            int height = depth > 0 ? this.aisles.getFirst().length : 0;
            int width = height > 0 ? this.aisles.getFirst()[0].length() : 0;

            HintKind[][][] hints = new HintKind[depth][height][width];
            for (int z = 0; z < depth; z++) {
                String[] aisle = this.aisles.get(z);
                for (int y = 0; y < height; y++) {
                    String row = aisle[y];
                    for (int x = 0; x < width; x++) {
                        hints[z][y][x] = this.symbolHints.get(row.charAt(x));
                    }
                }
            }

            LAYOUTS.put(pattern, new PatternLayout(List.copyOf(this.anchors), this.symmetric, hints));
            return pattern;
        }
    }
}
