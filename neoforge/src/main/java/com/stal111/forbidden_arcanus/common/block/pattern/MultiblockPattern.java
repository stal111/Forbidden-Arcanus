package com.stal111.forbidden_arcanus.common.block.pattern;

import com.google.common.cache.LoadingCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.valhelsia.valhelsia_core.api.common.block.pattern.UpwardsBlockPattern;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

public final class MultiblockPattern {

    private final UpwardsBlockPattern pattern;
    private final List<Vec3i> anchors;
    private final boolean symmetric;
    private final MultiblockHint[][][] hints;

    private MultiblockPattern(UpwardsBlockPattern pattern, List<Vec3i> anchors, boolean symmetric, MultiblockHint[][][] hints) {
        this.pattern = pattern;
        this.anchors = anchors;
        this.symmetric = symmetric;
        this.hints = hints;
    }

    public static Builder builder() {
        return new Builder();
    }

    public BlockPattern.@Nullable BlockPatternMatch find(LevelReader level, BlockPos pos) {
        return this.pattern.find(level, pos);
    }

    public boolean matches(LevelReader level, BlockPos pos) {
        return this.pattern.matches(level, pos);
    }

    public List<Mismatch> findMismatches(LevelReader level, BlockPos anchorPos, @Nullable Direction preferredForwards) {
        List<Direction> directions = this.symmetric
                ? List.of(Direction.NORTH)
                : orderedHorizontalDirections(preferredForwards);

        LoadingCache<BlockPos, BlockInWorld> cache = BlockPattern.createLevelCache(level, false);
        Predicate<BlockInWorld>[][][] grid = this.pattern.getPattern();
        int width = this.pattern.getWidth();
        int height = this.pattern.getHeight();
        int depth = this.pattern.getDepth();

        List<Mismatch> bestMismatches = null;

        for (Vec3i anchor : this.anchors) {
            for (Direction forwards : directions) {
                List<Mismatch> mismatches = this.collectMismatches(grid, width, height, depth, anchorPos, anchor, forwards, cache);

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

    private List<Mismatch> collectMismatches(
            Predicate<BlockInWorld>[][][] grid,
            int width,
            int height,
            int depth,
            BlockPos anchorWorldPos,
            Vec3i anchor,
            Direction forwards,
            LoadingCache<BlockPos, BlockInWorld> cache
    ) {
        List<Mismatch> mismatches = new ArrayList<>();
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
                        MultiblockHint hint = this.hints[z][y][x];
                        mismatches.add(new Mismatch(worldPos, hint != null ? hint : MultiblockHint.DARKSTONE, !block.getState().isAir()));
                    }
                }
            }
        }

        return mismatches;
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

    public record Mismatch(BlockPos pos, MultiblockHint hint, boolean occupied) {
    }

    public static final class Builder {

        private final List<String[]> aisles = new ArrayList<>();
        private final Map<Character, Predicate<BlockState>> predicates = new HashMap<>();
        private final Map<Character, MultiblockHint> symbolHints = new HashMap<>();
        private final List<Vec3i> anchors = new ArrayList<>();
        private boolean symmetric;

        private Builder() {
        }

        public Builder aisle(String... aisle) {
            this.aisles.add(aisle);
            return this;
        }

        public Builder where(char symbol, Predicate<BlockState> predicate, MultiblockHint hint) {
            this.predicates.put(symbol, predicate);
            this.symbolHints.put(symbol, hint);
            return this;
        }

        public Builder anchor(int x, int y, int z) {
            this.anchors.add(new Vec3i(x, y, z));
            return this;
        }

        public Builder symmetric() {
            this.symmetric = true;
            return this;
        }

        public MultiblockPattern build() {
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

            MultiblockHint[][][] hints = new MultiblockHint[depth][height][width];

            for (int z = 0; z < depth; z++) {
                String[] aisle = this.aisles.get(z);
                for (int y = 0; y < height; y++) {
                    String row = aisle[y];
                    for (int x = 0; x < width; x++) {
                        hints[z][y][x] = this.symbolHints.get(row.charAt(x));
                    }
                }
            }

            return new MultiblockPattern(pattern, List.copyOf(this.anchors), this.symmetric, hints);
        }
    }
}
