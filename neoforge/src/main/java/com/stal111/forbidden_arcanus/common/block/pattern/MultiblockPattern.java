package com.stal111.forbidden_arcanus.common.block.pattern;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.valhelsia.valhelsia_core.api.common.block.pattern.UpwardsBlockPattern;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public final class MultiblockPattern {

    private final UpwardsBlockPattern pattern;
    private final Map<Character, MultiblockHint> symbolHints;

    private MultiblockPattern(UpwardsBlockPattern pattern, Map<Character, MultiblockHint> symbolHints) {
        this.pattern = pattern;
        this.symbolHints = symbolHints;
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

    public Optional<Evaluation> evaluate(LevelReader level, BlockPos anchorPos, @Nullable Direction preferredForwards) {
        return this.pattern.evaluate(level, anchorPos, preferredForwards)
                .map(evaluation -> new Evaluation(evaluation.placement(), this.toMismatches(evaluation.mismatches())));
    }

    public List<Mismatch> findMismatches(LevelReader level, BlockPos anchorPos, UpwardsBlockPattern.Placement placement) {
        return this.toMismatches(this.pattern.findMismatches(level, anchorPos, placement));
    }

    public List<Mismatch> findMismatches(LevelReader level, BlockPos anchorPos, @Nullable Direction preferredForwards) {
        return this.evaluate(level, anchorPos, preferredForwards)
                .map(Evaluation::mismatches)
                .orElse(List.of());
    }

    private List<Mismatch> toMismatches(List<UpwardsBlockPattern.Mismatch> mismatches) {
        if (mismatches.isEmpty()) {
            return List.of();
        }

        return mismatches.stream()
                .map(this::toMismatch)
                .toList();
    }

    private Mismatch toMismatch(UpwardsBlockPattern.Mismatch mismatch) {
        return new Mismatch(
                mismatch.pos(),
                this.symbolHints.getOrDefault(mismatch.symbol(), MultiblockHint.DARKSTONE),
                mismatch.occupied(),
                mismatch.expectedState(),
                mismatch.expectedBlock()
        );
    }

    public record Evaluation(UpwardsBlockPattern.Placement placement, List<Mismatch> mismatches) {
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

        private final UpwardsBlockPattern.StateBuilder patternBuilder = UpwardsBlockPattern.builder();
        private final Map<Character, MultiblockHint> symbolHints = new HashMap<>();

        private Builder() {
        }

        public Builder aisle(String... aisle) {
            this.patternBuilder.aisle(aisle);
            return this;
        }

        public Builder where(char symbol, Block block, MultiblockHint hint) {
            this.patternBuilder.where(symbol, block);
            this.symbolHints.put(symbol, hint);
            return this;
        }

        public Builder where(char symbol, Predicate<BlockState> predicate, MultiblockHint hint) {
            this.patternBuilder.where(symbol, predicate);
            this.symbolHints.put(symbol, hint);
            return this;
        }

        public Builder anchor(int x, int y, int z) {
            this.patternBuilder.anchor(x, y, z);
            return this;
        }

        public Builder symmetric() {
            this.patternBuilder.symmetric();
            return this;
        }

        public MultiblockPattern build() {
            return new MultiblockPattern(this.patternBuilder.build(), Map.copyOf(this.symbolHints));
        }
    }
}
