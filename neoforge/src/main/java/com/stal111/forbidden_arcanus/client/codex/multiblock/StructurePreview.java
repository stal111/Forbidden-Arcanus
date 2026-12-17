package com.stal111.forbidden_arcanus.client.codex.multiblock;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

@EventBusSubscriber(modid = ForbiddenArcanus.MOD_ID, value = Dist.CLIENT)
public final class StructurePreview {

    private static final float GHOST_ALPHA = 0.45F;

    @Nullable
    private static CodexMultiblock structure;
    @Nullable
    private static BlockPos anchor;
    private static Rotation rotation = Rotation.NONE;

    private StructurePreview() {
    }

    @Nullable
    public static CodexMultiblock current() {
        return structure;
    }

    public static void toggle(CodexMultiblock multiblock) {
        if (structure == multiblock) {
            clear();
            return;
        }
        structure = multiblock;
        anchor = null;
    }

    public static void clear() {
        structure = null;
        anchor = null;
    }

    @Nullable
    private static BlockPos lookedAtOrigin() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            return hit.getBlockPos().above();
        }
        return null;
    }

    private static Rotation facingPlayer(CodexMultiblock multiblock) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return Rotation.NONE;
        }
        var towardsPlayer = mc.player.getDirection().getOpposite();
        Rotation result = Rotation.NONE;
        for (Rotation candidate : Rotation.values()) {
            if (candidate.rotate(multiblock.front()) == towardsPlayer) {
                result = candidate;
            }
        }
        return result;
    }

    @SubscribeEvent
    public static void onUse(InputEvent.InteractionKeyMappingTriggered event) {
        if (structure == null || !event.isUseItem()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        if (anchor == null) {
            BlockPos origin = lookedAtOrigin();
            if (origin != null) {
                anchor = origin;
                rotation = facingPlayer(structure);
                mc.player.displayClientMessage(Component.translatable("forbiddenmicon.forbidden_arcanus.preview.pinned", structure.name()).withStyle(ChatFormatting.GRAY), true);
                event.setCanceled(true);
                event.setSwingHand(false);
            }
        } else if (mc.player.isShiftKeyDown()) {
            clear();
            mc.player.displayClientMessage(Component.translatable("forbiddenmicon.forbidden_arcanus.preview.cleared").withStyle(ChatFormatting.GRAY), true);
            event.setCanceled(true);
            event.setSwingHand(false);
        }
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (structure == null || anchor == null || mc.level == null || mc.player == null) {
            return;
        }
        if (missing(mc.level, structure, anchor, rotation) == 0) {
            mc.player.displayClientMessage(Component.translatable("forbiddenmicon.forbidden_arcanus.preview.complete", structure.name()).withStyle(ChatFormatting.GREEN), true);
            clear();
        }
    }

    private static int missing(Level level, CodexMultiblock multiblock, BlockPos origin, Rotation rotation) {
        int missing = 0;
        for (CodexMultiblock.Placed placed : multiblock.blocks(-1)) {
            if (!placed.part().accepts().test(level.getBlockState(multiblock.worldPos(origin, placed.pos(), rotation)))) {
                missing++;
            }
        }
        return missing;
    }

    public static void renderHud(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (structure == null || mc.level == null || mc.options.hideGui) {
            return;
        }
        Component text;
        if (anchor == null) {
            text = Component.translatable("forbiddenmicon.forbidden_arcanus.preview.place", structure.name());
        } else {
            int total = structure.blocks(-1).size();
            int done = total - missing(mc.level, structure, anchor, rotation);
            text = Component.translatable("forbiddenmicon.forbidden_arcanus.preview.progress", structure.name(), done, total);
        }
        int x = graphics.guiWidth() / 2 - mc.font.width(text) / 2;
        int y = graphics.guiHeight() / 2 + 18;
        graphics.drawString(mc.font, text, x, y, 0xFFE0C080, true);
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (structure == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        BlockPos origin = anchor != null ? anchor : lookedAtOrigin();
        if (level == null || origin == null) {
            return;
        }
        Rotation turn = anchor != null ? rotation : facingPlayer(structure);
        Vec3 camera = event.getCamera().getPosition();
        PoseStack poseStack = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        BlockRenderDispatcher blockRenderer = mc.getBlockRenderer();
        List<CodexMultiblock.Placed> blocks = structure.blocks(-1);

        for (CodexMultiblock.Placed placed : blocks) {
            BlockPos pos = structure.worldPos(origin, placed.pos(), turn);
            BlockState inWorld = level.getBlockState(pos);
            if (placed.part().accepts().test(inWorld)) {
                continue;
            }
            boolean wrong = !inWorld.isAir() && !inWorld.canBeReplaced();
            BlockState ghost = placed.part().display().get().rotate(turn);

            poseStack.pushPose();
            poseStack.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.scale(0.96F, 0.96F, 0.96F);
            poseStack.translate(-0.5, -0.5, -0.5);
            VertexConsumer consumer = new GhostVertexConsumer(buffers.getBuffer(Sheets.translucentCullBlockSheet()), GHOST_ALPHA);
            float green = wrong ? 0.35F : 1.0F;
            blockRenderer.getModelRenderer().renderModel(poseStack.last(), consumer, ghost, blockRenderer.getBlockModel(ghost),
                    1.0F, green, green, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
            poseStack.popPose();
        }
        com.mojang.blaze3d.systems.RenderSystem.depthMask(false);
        buffers.endBatch(Sheets.translucentCullBlockSheet());
        com.mojang.blaze3d.systems.RenderSystem.depthMask(true);
    }

    private record GhostVertexConsumer(VertexConsumer parent, float alpha) implements VertexConsumer {

        @Override
        public @NotNull VertexConsumer addVertex(float x, float y, float z) {
            this.parent.addVertex(x, y, z);
            return this;
        }

        @Override
        public @NotNull VertexConsumer setColor(int red, int green, int blue, int alpha) {
            this.parent.setColor(red, green, blue, (int) (alpha * this.alpha));
            return this;
        }

        @Override
        public @NotNull VertexConsumer setUv(float u, float v) {
            this.parent.setUv(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer setUv1(int u, int v) {
            this.parent.setUv1(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer setUv2(int u, int v) {
            this.parent.setUv2(u, v);
            return this;
        }

        @Override
        public @NotNull VertexConsumer setNormal(float x, float y, float z) {
            this.parent.setNormal(x, y, z);
            return this;
        }
    }
}
