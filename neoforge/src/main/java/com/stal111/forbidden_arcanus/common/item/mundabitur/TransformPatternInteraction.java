package com.stal111.forbidden_arcanus.common.item.mundabitur;

import com.stal111.forbidden_arcanus.common.block.pattern.MultiblockHints;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.valhelsia.valhelsia_core.api.common.block.pattern.UpwardsBlockPattern;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * @author stal111
 * @since 05.11.2023
 */
public abstract class TransformPatternInteraction implements MundabiturInteraction<TransformPatternInteraction.TransformPatternContext> {

    private final Predicate<BlockState> predicate;
    private final UpwardsBlockPattern pattern;

    public TransformPatternInteraction(Predicate<BlockState> predicate, UpwardsBlockPattern pattern) {
        this.predicate = predicate;
        this.pattern = pattern;
    }

    @Override
    public Result prepare(TransformPatternContext context) {
        if (!this.predicate.test(context.level().getBlockState(context.pos()))) {
            return Result.PASS;
        }

        BlockPattern.BlockPatternMatch match = this.pattern.find(context.level(), context.pos());

        if (match == null) {
            return Result.fail(() -> this.highlightMismatches(context));
        }

        return Result.success(() -> this.transform(context, match));
    }

    private void highlightMismatches(TransformPatternContext context) {
        if (context.level().isClientSide()) {
            MultiblockHints.togglePin(context.level(), this.pattern, context.pos(), context.pos(), context.clickedFace());
        }
    }

    protected abstract void transform(TransformPatternContext context, BlockPattern.BlockPatternMatch match);

    public void placeBlock(Level level, BlockPos pos, BlockState state) {
        level.levelEvent(2001, pos, Block.getId(level.getBlockState(pos)));

        level.setBlockAndUpdate(pos, state);
    }

    public record TransformPatternContext(Level level, @Nullable Player player, BlockPos pos, InteractionHand hand, Direction clickedFace) implements Context {

        public static TransformPatternContext of(Level level, @Nullable Player player, BlockPos pos, InteractionHand hand, Direction clickedFace) {
            return new TransformPatternContext(level, player, pos, hand, clickedFace);
        }

        @Override
        public Level getLevel() {
            return this.level;
        }

        @Override
        public @Nullable Player getPlayer() {
            return this.player;
        }

        @Override
        public BlockPos getPos() {
            return this.pos;
        }
    }
}
