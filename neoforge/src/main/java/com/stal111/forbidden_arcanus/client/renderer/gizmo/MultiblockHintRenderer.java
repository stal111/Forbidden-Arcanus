package com.stal111.forbidden_arcanus.client.renderer.gizmo;

import com.stal111.forbidden_arcanus.common.block.pattern.MultiblockHint;
import com.stal111.forbidden_arcanus.common.block.pattern.MultiblockHints;
import com.stal111.forbidden_arcanus.common.block.pattern.MultiblockPattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.Gizmos;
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
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

public final class MultiblockHintRenderer implements MultiblockHints.Renderer {

    private static final int SCAN_RING_DURATION_MILLIS = 750;
    private static final float RIPPLE_DELAY_SECONDS_PER_BLOCK = 0.08F;
    private static final float MAX_RIPPLE_DELAY_SECONDS = 0.50F;
    private static final float MIN_SCAN_RING_RADIUS = 2.2F;
    private static final float MAX_SCAN_RING_RADIUS = 5.5F;
    private static final double MAX_PIN_DISTANCE_SQR = 32.0 * 32.0;

    private @Nullable PinnedBlueprint pinned;
    private AtomicBoolean scanRingToken = new AtomicBoolean(false);

    @Override
    public void togglePin(Level level, MultiblockPattern pattern, BlockPos originPos, BlockPos anchorPos, @Nullable Direction preferredForwards) {
        if (this.pinned != null && this.pinned.isSameTarget(level.dimension(), pattern, originPos)) {
            this.clear();
            return;
        }

        Optional<MultiblockPattern.Placement> placement = pattern.findBestPlacement(level, anchorPos, preferredForwards);

        if (placement.isEmpty()) {
            this.clear();
            return;
        }

        List<MultiblockPattern.Mismatch> mismatches = pattern.findMismatches(level, anchorPos, placement.get());

        if (mismatches.isEmpty()) {
            this.clear();
            return;
        }

        float maxHorizontalDist = 0.0F;

        for (MultiblockPattern.Mismatch mismatch : mismatches) {
            float horizontalDist = (float) Math.hypot(mismatch.pos().getX() - originPos.getX(), mismatch.pos().getZ() - originPos.getZ());
            maxHorizontalDist = Math.max(maxHorizontalDist, horizontalDist);
        }

        float scanRadius = Math.clamp(maxHorizontalDist + 0.85F, MIN_SCAN_RING_RADIUS, MAX_SCAN_RING_RADIUS);
        Block anchorBlock = level.getBlockState(originPos).getBlock();

        this.pinned = new PinnedBlueprint(
                level.dimension(),
                pattern,
                originPos.immutable(),
                anchorPos.immutable(),
                anchorBlock,
                placement.get(),
                Util.getMillis(),
                scanRadius,
                mismatches
        );

        this.emitScanRing(originPos, scanRadius);
    }

    @Override
    public void clear() {
        this.pinned = null;
        this.scanRingToken.set(false);
    }

    public void onClientTick(ClientTickEvent.Post event) {
        PinnedBlueprint blueprint = this.pinned;
        if (blueprint == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;

        if (level == null || player == null
                || !level.dimension().equals(blueprint.dimension)
                || player.distanceToSqr(Vec3.atCenterOf(blueprint.originPos)) > MAX_PIN_DISTANCE_SQR
                || !level.getBlockState(blueprint.originPos).is(blueprint.anchorBlock)) {
            this.clear();
            return;
        }

        List<MultiblockPattern.Mismatch> mismatches = blueprint.pattern.findMismatches(level, blueprint.anchorPos, blueprint.placement);
        blueprint.currentMismatches = mismatches;

        if (mismatches.isEmpty()) {
            this.emitScanRing(blueprint.originPos, blueprint.scanRadius);
            this.pinned = null;
            return;
        }

        BlockState focusedBlock = resolveFocusedBlock(player, mismatches);

        for (MultiblockPattern.Mismatch mismatch : mismatches) {
            float distance = (float) Math.sqrt(blueprint.originPos.distSqr(mismatch.pos()));
            float delaySeconds = Math.min(distance * RIPPLE_DELAY_SECONDS_PER_BLOCK, MAX_RIPPLE_DELAY_SECONDS);
            MultiblockHintStyle style = MultiblockHintStyle.of(mismatch.hint());
            MultiblockHintGizmo.Focus focus = resolveFocus(mismatch, focusedBlock);

            Gizmos.addGizmo(new MultiblockHintGizmo(mismatch.pos(), style, mismatch.occupied(), blueprint.pinnedAtMillis, delaySeconds, focus, MultiblockHintGizmo.Pass.FOREGROUND));
            Gizmos.addGizmo(new MultiblockHintGizmo(mismatch.pos(), style, mismatch.occupied(), blueprint.pinnedAtMillis, delaySeconds, focus, MultiblockHintGizmo.Pass.XRAY)).setAlwaysOnTop();
        }
    }

    public Optional<MultiblockPattern.Mismatch> findAimedMismatch(LocalPlayer player, @Nullable HitResult hitResult) {
        PinnedBlueprint blueprint = this.pinned;
        if (blueprint == null || blueprint.currentMismatches.isEmpty()) {
            return Optional.empty();
        }

        List<MultiblockPattern.Mismatch> mismatches = blueprint.currentMismatches;
        Vec3 eyePos = player.getEyePosition();

        if (hitResult instanceof BlockHitResult blockHit && blockHit.getType() == HitResult.Type.BLOCK) {
            MultiblockPattern.Mismatch direct = findAtPos(mismatches, blockHit.getBlockPos());
            if (direct != null) {
                return Optional.of(direct);
            }

            MultiblockPattern.Mismatch emptyHit = findClosestAlongRay(mismatches, eyePos, blockHit.getLocation(), true);
            if (emptyHit != null) {
                return Optional.of(emptyHit);
            }

            MultiblockPattern.Mismatch adjacent = findAtPos(mismatches, blockHit.getBlockPos().relative(blockHit.getDirection()));
            return Optional.ofNullable(adjacent);
        }

        Vec3 lookEnd = eyePos.add(player.getLookAngle().scale(player.blockInteractionRange()));
        return Optional.ofNullable(findClosestAlongRay(mismatches, eyePos, lookEnd, false));
    }

    private static MultiblockPattern.@Nullable Mismatch findAtPos(List<MultiblockPattern.Mismatch> mismatches, BlockPos pos) {
        for (MultiblockPattern.Mismatch mismatch : mismatches) {
            if (mismatch.pos().equals(pos)) {
                return mismatch;
            }
        }
        return null;
    }

    private static MultiblockPattern.@Nullable Mismatch findClosestAlongRay(
            List<MultiblockPattern.Mismatch> mismatches,
            Vec3 start,
            Vec3 end,
            boolean emptyOnly
    ) {
        MultiblockPattern.Mismatch closest = null;
        double closestDistSqr = Double.MAX_VALUE;

        for (MultiblockPattern.Mismatch mismatch : mismatches) {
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

    private static @Nullable BlockState resolveFocusedBlock(LocalPlayer player, List<MultiblockPattern.Mismatch> mismatches) {
        BlockState mainHand = blockStateOf(player.getMainHandItem());
        if (mainHand != null && anyMatches(mismatches, mainHand)) {
            return mainHand;
        }

        BlockState offHand = blockStateOf(player.getOffhandItem());
        if (offHand != null && anyMatches(mismatches, offHand)) {
            return offHand;
        }

        return null;
    }

    private static @Nullable BlockState blockStateOf(ItemStack stack) {
        if (stack.getItem() instanceof BlockItem blockItem) {
            return blockItem.getBlock().defaultBlockState();
        }
        return null;
    }

    private static boolean anyMatches(List<MultiblockPattern.Mismatch> mismatches, BlockState state) {
        for (MultiblockPattern.Mismatch mismatch : mismatches) {
            if (mismatch.matchesBlock(state)) {
                return true;
            }
        }
        return false;
    }

    private static MultiblockHintGizmo.Focus resolveFocus(MultiblockPattern.Mismatch mismatch, @Nullable BlockState focusedBlock) {
        if (focusedBlock == null || mismatch.hint() == MultiblockHint.AIR) {
            return MultiblockHintGizmo.Focus.NORMAL;
        }

        return mismatch.matchesBlock(focusedBlock)
                ? MultiblockHintGizmo.Focus.EMPHASIZED
                : MultiblockHintGizmo.Focus.DIMMED;
    }

    private void emitScanRing(BlockPos originPos, float radius) {
        this.scanRingToken.set(false);
        AtomicBoolean token = new AtomicBoolean(true);
        this.scanRingToken = token;

        Vec3 ringCenter = new Vec3(originPos.getX() + 0.5, originPos.getY() + 0.03, originPos.getZ() + 0.5);
        Gizmos.addGizmo(new ArcaneScanRingGizmo(ringCenter, radius, token::get))
                .persistForMillis(SCAN_RING_DURATION_MILLIS)
                .fadeOut();
    }

    private static final class PinnedBlueprint {

        private final ResourceKey<Level> dimension;
        private final MultiblockPattern pattern;
        private final BlockPos originPos;
        private final BlockPos anchorPos;
        private final Block anchorBlock;
        private final MultiblockPattern.Placement placement;
        private final long pinnedAtMillis;
        private final float scanRadius;
        private List<MultiblockPattern.Mismatch> currentMismatches;

        private PinnedBlueprint(
                ResourceKey<Level> dimension,
                MultiblockPattern pattern,
                BlockPos originPos,
                BlockPos anchorPos,
                Block anchorBlock,
                MultiblockPattern.Placement placement,
                long pinnedAtMillis,
                float scanRadius,
                List<MultiblockPattern.Mismatch> currentMismatches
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

        private boolean isSameTarget(ResourceKey<Level> dimension, MultiblockPattern pattern, BlockPos originPos) {
            return this.dimension.equals(dimension) && this.pattern == pattern && this.originPos.equals(originPos);
        }
    }
}
