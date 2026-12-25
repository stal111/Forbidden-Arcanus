package com.stal111.forbidden_arcanus.core.mixin;

import com.stal111.forbidden_arcanus.common.item.modifier.AreaMiningBlockBreaker;
import com.stal111.forbidden_arcanus.common.item.modifier.ModifierHelper;
import com.stal111.forbidden_arcanus.common.item.modifier.effect.AreaMiningEffect;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/**
 * @author stal111
 * @since 2023-04-05
 */
@Mixin(MultiPlayerGameMode.class)
public class MultiPlayerGameModeMixin {

    @Shadow @Final private Minecraft minecraft;

    @Shadow private float destroyProgress;

    @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;destroyBlockProgress(ILnet/minecraft/core/BlockPos;I)V"), method = "continueDestroyBlock")
    public void forbiddenArcanus_continueDestroyBlock$updateBlockBreaker(BlockPos pos, Direction facing, CallbackInfoReturnable<Boolean> cir) {
        if (this.minecraft.player == null || this.minecraft.level == null) {
            return;
        }

        if (this.minecraft.player.isCreative()) {
            AreaMiningBlockBreaker.stop(this.minecraft.level, this.minecraft.player);
            return;
        }

        Optional<AreaMiningEffect> activeEffect = ModifierHelper.getEffects(this.minecraft.player.getMainHandItem(), AreaMiningEffect.class)
                .filter(effect -> !effect.disableWhenSneaking() || !this.minecraft.player.isShiftKeyDown())
                .findFirst();

        if (activeEffect.isPresent()) {
            AreaMiningBlockBreaker breaker = AreaMiningBlockBreaker.getOrCreate(
                    this.minecraft.level, pos, this.minecraft.level.getBlockState(pos), facing, this.minecraft.player, activeEffect.get()
            );
            breaker.update((int) (this.destroyProgress * 10.0F));
        } else {
            AreaMiningBlockBreaker.stop(this.minecraft.level, this.minecraft.player);
        }
    }

    @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;startPrediction(Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/multiplayer/prediction/PredictiveAction;)V"), method = "continueDestroyBlock")
    public void forbiddenArcanus_continueDestroyBlock$finishBlockBreaker(BlockPos pos, Direction facing, CallbackInfoReturnable<Boolean> cir) {
        if (this.minecraft.player != null && this.minecraft.level != null) {
            AreaMiningBlockBreaker.stop(this.minecraft.level, this.minecraft.player);
        }
    }

    @Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;destroyBlockProgress(ILnet/minecraft/core/BlockPos;I)V"), method = "stopDestroyBlock")
    public void forbiddenArcanus_stopDestroyBlock(CallbackInfo ci) {
        if (this.minecraft.player != null && this.minecraft.level != null) {
            AreaMiningBlockBreaker.stop(this.minecraft.level, this.minecraft.player);
        }
    }
}
