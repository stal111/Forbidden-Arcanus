package com.stal111.forbidden_arcanus.client.renderer.gizmo;

import com.stal111.forbidden_arcanus.common.block.pattern.MultiblockHints;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.valhelsia.valhelsia_core.api.common.block.pattern.UpwardsBlockPattern;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public final class MultiblockHintRenderer implements MultiblockHints.Renderer, MultiblockHintQuery {

    private final MultiblockScanEffect scanEffect;
    private final MultiblockHintGizmo.CellDecorator cellDecorator;
    private @Nullable PinnedMultiblock pinned;
    private int scanRingGeneration;

    public MultiblockHintRenderer(MultiblockScanEffect scanEffect, MultiblockHintGizmo.CellDecorator cellDecorator) {
        this.scanEffect = scanEffect;
        this.cellDecorator = cellDecorator;
    }

    public MultiblockHintRenderer(MultiblockScanEffect scanEffect) {
        this(scanEffect, MultiblockHintGizmo.CellDecorator.NONE);
    }

    @Override
    public void togglePin(Level level, UpwardsBlockPattern pattern, BlockPos originPos, BlockPos anchorPos, @Nullable Direction preferredForwards) {
        if (this.pinned != null && this.pinned.isSameTarget(level.dimension(), pattern, originPos)) {
            this.clear();
            return;
        }

        Optional<PinnedMultiblock> next = PinnedMultiblock.create(level, pattern, originPos, anchorPos, preferredForwards);

        if (next.isEmpty()) {
            this.clear();
            return;
        }

        this.pinned = next.get();
        this.emitScanEffect(this.pinned);
    }

    @Override
    public void clear() {
        this.pinned = null;
        this.scanRingGeneration++;
    }

    public void onClientTick(ClientTickEvent.Post event) {
        PinnedMultiblock blueprint = this.pinned;
        if (blueprint == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;

        if (level == null || player == null || !blueprint.isValid(level, player)) {
            this.clear();
            return;
        }

        if (!blueprint.refresh(level)) {
            this.emitScanEffect(blueprint);
            this.pinned = null;
            return;
        }

        this.renderMismatches(blueprint, player);
    }

    @Override
    public Optional<UpwardsBlockPattern.Mismatch> findAimedMismatch(LocalPlayer player, @Nullable HitResult hitResult) {
        return this.pinned != null ? this.pinned.findAimedMismatch(player, hitResult) : Optional.empty();
    }

    private void renderMismatches(PinnedMultiblock blueprint, LocalPlayer player) {
        BlockState focusedBlock = blueprint.resolveFocusedBlock(player);

        for (UpwardsBlockPattern.Mismatch mismatch : blueprint.mismatches()) {
            MultiblockHintGizmo.submit(
                    mismatch.pos(),
                    mismatch.style(),
                    mismatch.occupied(),
                    blueprint.pinnedAtMillis(),
                    blueprint.rippleDelayFor(mismatch.pos()),
                    blueprint.focusFor(mismatch, focusedBlock),
                    this.cellDecorator
            );
        }
    }

    private void emitScanEffect(PinnedMultiblock blueprint) {
        int generation = ++this.scanRingGeneration;
        this.scanEffect.emit(blueprint.originPos(), blueprint.scanRadius(), () -> this.scanRingGeneration == generation);
    }
}
