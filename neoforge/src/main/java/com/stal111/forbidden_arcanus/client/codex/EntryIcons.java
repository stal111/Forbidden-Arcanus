package com.stal111.forbidden_arcanus.client.codex;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.stal111.forbidden_arcanus.common.block.entity.BlackHoleBlockEntity;
import com.stal111.forbidden_arcanus.core.init.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class EntryIcons {

    private static final Map<String, Supplier<BlockState>> BLOCKS = Map.of(
            "black_hole", () -> ModBlocks.BLACK_HOLE.get().defaultBlockState());
    private static final Map<String, BlockEntity> BLOCK_ENTITIES = new HashMap<>();

    private EntryIcons() {
    }

    public static boolean render(GuiGraphics graphics, CodexEntry entry, int x, int y) {
        Supplier<BlockState> block = BLOCKS.get(entry.id().getPath());
        if (block == null) {
            return false;
        }
        BlockEntity blockEntity = BLOCK_ENTITIES.computeIfAbsent(entry.id().getPath(), path -> {
            BlockState state = block.get();
            return state.getBlock() instanceof EntityBlock entityBlock ? entityBlock.newBlockEntity(BlockPos.ZERO, state) : null;
        });
        if (blockEntity == null) {
            return false;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (blockEntity instanceof BlackHoleBlockEntity blackHole && minecraft.level != null) {
            blackHole.rotation = (int) minecraft.level.getGameTime();
        }
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x + 8.0F, y + 8.0F, 150.0F);
        pose.scale(13.0F, -13.0F, 13.0F);
        pose.mulPose(Axis.XP.rotationDegrees(30.0F));
        pose.mulPose(Axis.YP.rotationDegrees(45.0F));
        pose.translate(-0.5F, -0.5F, -0.5F);
        Lighting.setupFor3DItems();
        minecraft.getBlockEntityRenderDispatcher().renderItem(blockEntity, pose, graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        graphics.flush();
        pose.popPose();
        return true;
    }
}
