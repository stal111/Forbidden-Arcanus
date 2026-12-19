package com.stal111.forbidden_arcanus.common.block.pattern;

import com.google.common.cache.LoadingCache;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;
import net.valhelsia.valhelsia_core.api.common.block.pattern.UpwardsBlockPattern;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public final class MultiblockPattern {

    private final UpwardsBlockPattern pattern;
    private final List<Vec3i> anchors;
    private final boolean symmetric;
    private final MultiblockHint[][][] hints;
    private final @Nullable Predicate<BlockState>[][][] statePredicates;
    private final @Nullable Block[][][] expectedBlocks;

    private MultiblockPattern(
            UpwardsBlockPattern pattern,
            List<Vec3i> anchors,
            boolean symmetric,
            MultiblockHint[][][] hints,
            @Nullable Predicate<BlockState>[][][] statePredicates,
            @Nullable Block[][][] expectedBlocks
    ) {
        this.pattern = pattern;
        this.anchors = anchors;
        this.symmetric = symmetric;
        this.hints = hints;
        this.statePredicates = statePredicates;
        this.expectedBlocks = expectedBlocks;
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

    public Optional<Placement> findBestPlacement(LevelReader level, BlockPos anchorPos, @Nullable Direction preferredForwards) {
        List<Direction> directions = this.symmetric
                ? List.of(Direction.NORTH)
                : orderedHorizontalDirections(preferredForwards);

        LoadingCache<BlockPos, BlockInWorld> cache = BlockPattern.createLevelCache(level, false);
        Predicate<BlockInWorld>[][][] grid = this.pattern.getPattern();
        int width = this.pattern.getWidth();
        int height = this.pattern.getHeight();
        int depth = this.pattern.getDepth();

        Placement bestPlacement = null;
        int bestMismatchCount = Integer.MAX_VALUE;

        for (Vec3i anchor : this.anchors) {
            for (Direction forwards : directions) {
                int mismatchCount = this.countMismatches(grid, width, height, depth, anchorPos, anchor, forwards, cache);
                if (mismatchCount == 0) {
                    return Optional.empty();
                }

                if (mismatchCount < bestMismatchCount) {
                    bestMismatchCount = mismatchCount;
                    bestPlacement = new Placement(anchor, forwards);
                }
            }
        }

        return Optional.ofNullable(bestPlacement);
    }

    public List<Mismatch> findMismatches(LevelReader level, BlockPos anchorPos, Placement placement) {
        LoadingCache<BlockPos, BlockInWorld> cache = BlockPattern.createLevelCache(level, false);
        return this.collectMismatches(
                this.pattern.getPattern(),
                this.pattern.getWidth(),
                this.pattern.getHeight(),
                this.pattern.getDepth(),
                anchorPos,
                placement.anchor(),
                placement.forwards(),
                cache
        );
    }

    public List<Mismatch> findMismatches(LevelReader level, BlockPos anchorPos, @Nullable Direction preferredForwards) {
        return this.findBestPlacement(level, anchorPos, preferredForwards)
                .map(placement -> this.findMismatches(level, anchorPos, placement))
                .orElse(List.of());
    }

    private int countMismatches(
            Predicate<BlockInWorld>[][][] grid,
            int width,
            int height,
            int depth,
            BlockPos anchorWorldPos,
            Vec3i anchor,
            Direction forwards,
            LoadingCache<BlockPos, BlockInWorld> cache
    ) {
        int count = 0;
        int fx = forwards.getStepX();
        int fz = forwards.getStepZ();

        for (int z = 0; z < depth; z++) {
            int dz = z - anchor.getZ();

            for (int y = 0; y < height; y++) {
                int dy = -(y - anchor.getY());

                for (int x = 0; x < width; x++) {
                    int dx = x - anchor.getX();
                    BlockPos worldPos = anchorWorldPos.offset(-fz * dx + fx * dz, dy, fx * dx + fz * dz);

                    if (!grid[z][y][x].test(cache.getUnchecked(worldPos))) {
                        count++;
                    }
                }
            }
        }

        return count;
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
                        Predicate<BlockState> statePredicate = this.statePredicates[z][y][x];
                        mismatches.add(new Mismatch(
                                worldPos,
                                hint != null ? hint : MultiblockHint.DARKSTONE,
                                !block.getState().isAir(),
                                statePredicate != null ? statePredicate : _ -> false,
                                this.expectedBlocks[z][y][x]
                        ));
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

    public record Placement(Vec3i anchor, Direction forwards) {
    }

    public record Mismatch(
            BlockPos pos,
            MultiblockHint hint,
            boolean occupied,
            Predicate<BlockState> expectedState,
            @Nullable Block expectedBlock
    ) {

        public boolean matchesBlock(BlockState state) {
            return this.hint != MultiblockHint.AIR && this.expectedState.test(state);
        }
    }

    public static final class Builder {

        private final List<String[]> aisles = new ArrayList<>();
        private final Map<Character, Predicate<BlockState>> predicates = new HashMap<>();
        private final Map<Character, MultiblockHint> symbolHints = new HashMap<>();
        private final Map<Character, Block> symbolBlocks = new HashMap<>();
        private final List<Vec3i> anchors = new ArrayList<>();
        private boolean symmetric;

        private Builder() {
        }

        public Builder aisle(String... aisle) {
            this.aisles.add(aisle);
            return this;
        }

        public Builder where(char symbol, Block block, MultiblockHint hint) {
            this.symbolBlocks.put(symbol, block);
            return this.where(symbol, BlockStatePredicate.forBlock(block), hint);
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
            @SuppressWarnings("unchecked")
            Predicate<BlockState>[][][] statePredicates = new Predicate[depth][height][width];
            Block[][][] expectedBlocks = new Block[depth][height][width];

            for (int z = 0; z < depth; z++) {
                String[] aisle = this.aisles.get(z);
                for (int y = 0; y < height; y++) {
                    String row = aisle[y];
                    for (int x = 0; x < width; x++) {
                        char symbol = row.charAt(x);
                        hints[z][y][x] = this.symbolHints.get(symbol);
                        statePredicates[z][y][x] = this.predicates.get(symbol);
                        expectedBlocks[z][y][x] = this.symbolBlocks.get(symbol);
                    }
                }
            }

            return new MultiblockPattern(pattern, List.copyOf(this.anchors), this.symmetric, hints, statePredicates, expectedBlocks);
        }
    }
}
