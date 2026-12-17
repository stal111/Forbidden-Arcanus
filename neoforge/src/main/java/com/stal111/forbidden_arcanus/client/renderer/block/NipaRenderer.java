package com.stal111.forbidden_arcanus.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.stal111.forbidden_arcanus.common.block.NipaBlock;
import com.stal111.forbidden_arcanus.common.block.entity.NipaBlockEntity;
import com.stal111.forbidden_arcanus.core.init.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class NipaRenderer implements BlockEntityRenderer<NipaBlockEntity> {

    private ItemStack speck;

    public NipaRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(@NotNull NipaBlockEntity blockEntity, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (!blockEntity.getBlockState().getValue(NipaBlock.SPECK)) {
            return;
        }
        if (this.speck == null) {
            this.speck = new ItemStack(ModItems.ARCANE_CRYSTAL_DUST_SPECK.get());
        }
        poseStack.pushPose();
        poseStack.translate(0.5D, blockEntity.getSpeckHeight(), 0.5D);
        poseStack.scale(0.75F, 0.75F, 0.75F);
        poseStack.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
        Minecraft.getInstance().getItemRenderer().renderStatic(this.speck, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack, buffer, blockEntity.getLevel(), 0);
        poseStack.popPose();
    }
}
