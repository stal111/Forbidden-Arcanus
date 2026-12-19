package com.stal111.forbidden_arcanus.client.renderer.gizmo;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Util;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.valhelsia.valhelsia_core.api.common.block.pattern.UpwardsBlockPattern;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;

final class PinnedMultiblock {

    private static final float RIPPLE_DELAY_SECONDS_PER_BLOCK = 0.08F;
    private static final float MAX_RIPPLE_DELAY_SECONDS = 0.50F;
    private static final float MIN_SCAN_RING_RADIUS = 2.2F;
    private static final float MAX_SCAN_RING_RADIUS = 5.5F;
    private static final float SCAN_RING_RADIUS_PADDING = 0.85F;
    private static final double MAX_PIN_DISTANCE_SQR = 32.0 * 32.0;

    private final ResourceKey<Level> dimension;
    private final UpwardsBlockPattern pattern;
    private final BlockPos originPos;
    private final BlockPos anchorPos;
    private final Block anchorBlock;
    private final UpwardsBlockPattern.Placement placement;
    private final long pinnedAtMillis;
    private final float scanRadius;
    private List<UpwardsBlockPattern.Mismatch> currentMismatches;

    private PinnedMultiblock(
            ResourceKey<Level> dimension,
            UpwardsBlockPattern pattern,
            BlockPos originPos,
            BlockPos anchorPos,
            Block anchorBlock,
            UpwardsBlockPattern.Placement placement,
            long pinnedAtMillis,
            float scanRadius,
            List<UpwardsBlockPattern.Mismatch> currentMismatches
    ) {
        this.dimension = dimension;
        this.pattern = pattern;
        this.originPos = originPos;
        this.anchorPos = anchorPos;
        this.anchorBlock = anchorBlock;
        this.placement = placement;
        this.pinnedAtMillis = pinnedAtMillis;
        this.scanRadius = scanRadius;
        this.currentMismatches = currentMismatches;
    }

    static Optional<PinnedMultiblock> create(
            Level level,
            UpwardsBlockPattern pattern,
            BlockPos originPos,
            BlockPos anchorPos,
            @Nullable Direction preferredForwards
    ) {
        return pattern.evaluate(level, anchorPos, preferredForwards).map(evaluation -> {
            List<UpwardsBlockPattern.Mismatch> mismatches = evaluation.mismatches();
            float scanRadius = computeScanRadius(originPos, mismatches);
            Block anchorBlock = level.getBlockState(originPos).getBlock();

            return new PinnedMultiblock(
                    level.dimension(),
                    pattern,
                    originPos.immutable(),
                    anchorPos.immutable(),
                    anchorBlock,
                    evaluation.placement(),
                    Util.getMillis(),
                    scanRadius,
                    mismatches
            );
        });
    }

    BlockPos originPos() {
        return this.originPos;
    }

    long pinnedAtMillis() {
        return this.pinnedAtMillis;
    }

    float scanRadius() {
        return this.scanRadius;
    }

    List<UpwardsBlockPattern.Mismatch> mismatches() {
        return this.currentMismatches;
    }

    boolean isSameTarget(ResourceKey<Level> dimension, UpwardsBlockPattern pattern, BlockPos originPos) {
        return this.dimension.equals(dimension) && this.pattern == pattern && this.originPos.equals(originPos);
    }

    boolean isValid(ClientLevel level, LocalPlayer player) {
        return level.dimension().equals(this.dimension)
                && player.distanceToSqr(Vec3.atCenterOf(this.originPos)) <= MAX_PIN_DISTANCE_SQR
                && level.getBlockState(this.originPos).is(this.anchorBlock);
    }

    boolean refresh(ClientLevel level) {
        this.currentMismatches = this.pattern.findMismatches(level, this.anchorPos, this.placement);
        return !this.currentMismatches.isEmpty();
    }

    float rippleDelayFor(BlockPos pos) {
        float distance = (float) Math.sqrt(this.originPos.distSqr(pos));
        return Math.min(distance * RIPPLE_DELAY_SECONDS_PER_BLOCK, MAX_RIPPLE_DELAY_SECONDS);
    }

    @Nullable BlockState resolveFocusedBlock(LocalPlayer player) {
        BlockState mainHand = blockStateOf(player.getMainHandItem());

        if (mainHand != null && this.anyMatches(mainHand)) {
            return mainHand;
        }

        BlockState offHand = blockStateOf(player.getOffhandItem());

        if (offHand != null && this.anyMatches(offHand)) {
            return offHand;
        }

        return null;
    }

    MultiblockHintGizmo.Focus focusFor(UpwardsBlockPattern.Mismatch mismatch, @Nullable BlockState focusedBlock) {
        if (focusedBlock == null || mismatch.expectsEmpty()) {
            return MultiblockHintGizmo.Focus.NORMAL;
        }

        return mismatch.matchesBlock(focusedBlock)
                ? MultiblockHintGizmo.Focus.EMPHASIZED
                : MultiblockHintGizmo.Focus.DIMMED;
    }

    Optional<UpwardsBlockPattern.Mismatch> findAimedMismatch(LocalPlayer player, @Nullable HitResult hitResult) {
        if (this.currentMismatches.isEmpty()) {
            return Optional.empty();
        }

        Vec3 eyePos = player.getEyePosition();

        if (hitResult instanceof BlockHitResult blockHit && blockHit.getType() == HitResult.Type.BLOCK) {
            UpwardsBlockPattern.Mismatch direct = this.findAtPos(blockHit.getBlockPos());
            if (direct != null) {
                return Optional.of(direct);
            }

            UpwardsBlockPattern.Mismatch emptyHit = this.findClosestAlongRay(eyePos, blockHit.getLocation(), true);
            if (emptyHit != null) {
                return Optional.of(emptyHit);
            }

            return Optional.ofNullable(this.findAtPos(blockHit.getBlockPos().relative(blockHit.getDirection())));
        }

        Vec3 lookEnd = eyePos.add(player.getLookAngle().scale(player.blockInteractionRange()));
        return Optional.ofNullable(this.findClosestAlongRay(eyePos, lookEnd, false));
    }

    private boolean anyMatches(BlockState state) {
        for (UpwardsBlockPattern.Mismatch mismatch : this.currentMismatches) {
            if (mismatch.matchesBlock(state)) {
                return true;
            }
        }
        return false;
    }

    private UpwardsBlockPattern.@Nullable Mismatch findAtPos(BlockPos pos) {
        for (UpwardsBlockPattern.Mismatch mismatch : this.currentMismatches) {
            if (mismatch.pos().equals(pos)) {
                return mismatch;
            }
        }
        return null;
    }

    private UpwardsBlockPattern.@Nullable Mismatch findClosestAlongRay(Vec3 start, Vec3 end, boolean emptyOnly) {
        UpwardsBlockPattern.Mismatch closest = null;
        double closestDistSqr = Double.MAX_VALUE;

        for (UpwardsBlockPattern.Mismatch mismatch : this.currentMismatches) {
            if (emptyOnly && mismatch.occupied()) {
                continue;
            }

            Optional<Vec3> hit = new AABB(mismatch.pos()).clip(start, end);
            if (hit.isPresent()) {
                double distSqr = start.distanceToSqr(hit.get());
                if (distSqr < closestDistSqr) {
                    closestDistSqr = distSqr;
                    closest = mismatch;
                }
            }
        }

        return closest;
    }

    private static float computeScanRadius(BlockPos originPos, List<UpwardsBlockPattern.Mismatch> mismatches) {
        float maxHorizontalDist = 0.0F;

        for (UpwardsBlockPattern.Mismatch mismatch : mismatches) {
            float horizontalDist = (float) Math.hypot(mismatch.pos().getX() - originPos.getX(), mismatch.pos().getZ() - originPos.getZ());
            maxHorizontalDist = Math.max(maxHorizontalDist, horizontalDist);
        }

        return Math.clamp(maxHorizontalDist + SCAN_RING_RADIUS_PADDING, MIN_SCAN_RING_RADIUS, MAX_SCAN_RING_RADIUS);
    }

    private static @Nullable BlockState blockStateOf(ItemStack stack) {
        if (stack.getItem() instanceof BlockItem blockItem) {
            return blockItem.getBlock().defaultBlockState();
        }
        return null;
    }
}
