package com.stal111.forbidden_arcanus.core.mixin;

import com.stal111.forbidden_arcanus.common.item.modifier.AreaMiningBlockBreaker;
import com.stal111.forbidden_arcanus.common.item.modifier.ModifierHelper;
import com.stal111.forbidden_arcanus.common.item.modifier.effect.AreaMiningEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Optional;

/**
 * @author stal111
 * @since 2023-04-03
 */
@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeMixin {

    @Shadow @Final protected ServerPlayer player;

    @Shadow protected ServerLevel level;

    @Shadow private int gameTicks;

    @Shadow private int lastSentState;

    @Shadow private GameType gameModeForPlayer;

    @Shadow public abstract boolean destroyBlock(BlockPos pos);

    @Unique private Direction forbiddenArcanus$breakDirection = Direction.DOWN;
    @Unique private boolean forbiddenArcanus$breakingArea = false;
    @Unique @Nullable private BlockState forbiddenArcanus$brokenState = null;

    @Inject(at = @At("HEAD"), method = "handleBlockBreakAction")
    private void forbiddenArcanus$captureBreakDirection(BlockPos pos, ServerboundPlayerActionPacket.Action action, Direction direction, int maxY, int sequence, CallbackInfo ci) {
        if (action == ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK) {
            this.forbiddenArcanus$breakDirection = direction;
        }
    }

    @Inject(at = @At("HEAD"), method = "incrementDestroyProgress")
    private void forbiddenArcanus$incrementDestroyProgress(BlockState state, BlockPos pos, int destroyProgressStart, CallbackInfoReturnable<Float> cir) {
        Optional<AreaMiningEffect> activeEffect = this.forbiddenArcanus$getActiveAreaMiningEffect();
        if (activeEffect.isEmpty()) {
            AreaMiningBlockBreaker.stop(this.level, this.player);
            return;
        }

        int elapsed = this.gameTicks - destroyProgressStart;
        float progressFloat = state.getDestroyProgress(this.player, this.player.level(), pos) * (float) (elapsed + 1);
        int progress = (int) (progressFloat * 10.0F);

        if (progress != this.lastSentState) {
            AreaMiningBlockBreaker breaker = AreaMiningBlockBreaker.getOrCreate(
                    this.level, pos, state, this.forbiddenArcanus$breakDirection, this.player, activeEffect.get()
            );
            breaker.update(progress);
        }
    }

    @Inject(at = @At("HEAD"), method = "abortDestroyBlock")
    private void forbiddenArcanus$abortDestroyBlock(BlockPos pos, int sequence, CallbackInfo ci) {
        AreaMiningBlockBreaker.stop(this.level, this.player);
    }

    @Inject(at = @At("HEAD"), method = "destroyBlock")
    private void forbiddenArcanus$beforeDestroyBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!this.forbiddenArcanus$breakingArea) {
            this.forbiddenArcanus$brokenState = this.level.getBlockState(pos);
        }
    }

    @Inject(at = @At("RETURN"), method = "destroyBlock")
    private void forbiddenArcanus$afterDestroyBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (this.forbiddenArcanus$breakingArea) {
            return;
        }

        BlockState centerState = this.forbiddenArcanus$brokenState;
        this.forbiddenArcanus$brokenState = null;

        AreaMiningBlockBreaker.stop(this.level, this.player);

        if (!cir.getReturnValueZ() || centerState == null) {
            return;
        }

        Optional<AreaMiningEffect> activeEffect = this.forbiddenArcanus$getActiveAreaMiningEffect();
        if (activeEffect.isEmpty()) {
            return;
        }

        AreaMiningEffect effect = activeEffect.get();
        List<BlockPos> targets = AreaMiningBlockBreaker.findTargetPositions(
                this.level, pos, centerState, this.forbiddenArcanus$breakDirection, effect
        );

        this.forbiddenArcanus$breakingArea = true;
        try {
            for (BlockPos targetPos : targets) {
                if (this.forbiddenArcanus$getActiveAreaMiningEffect().isEmpty()) {
                    break;
                }
                if (this.forbiddenArcanus$canBreakNeighbor(targetPos) && effect.matchesBlock(this.level, targetPos, centerState, this.level.getBlockState(targetPos))) {
                    this.destroyBlock(targetPos);
                }
            }
        } finally {
            this.forbiddenArcanus$breakingArea = false;
        }
    }

    @Unique
    private boolean forbiddenArcanus$canBreakNeighbor(BlockPos targetPos) {
        if (!this.level.getWorldBorder().isWithinBounds(targetPos)) {
            return false;
        }
        if (this.level.getServer().isUnderSpawnProtection(this.level, targetPos, this.player)) {
            return false;
        }
        if (!this.level.mayInteract(this.player, targetPos)) {
            return false;
        }
        return !this.player.blockActionRestricted(this.level, targetPos, this.gameModeForPlayer);
    }

    @Unique
    private Optional<AreaMiningEffect> forbiddenArcanus$getActiveAreaMiningEffect() {
        if (this.player.isCreative()) {
            return Optional.empty();
        }

        return ModifierHelper.getEffects(this.player.getMainHandItem(), AreaMiningEffect.class)
                .filter(effect -> !effect.disableWhenSneaking() || !this.player.isShiftKeyDown())
                .findFirst();
    }
}
