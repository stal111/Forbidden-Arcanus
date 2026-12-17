package com.stal111.forbidden_arcanus.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.stal111.forbidden_arcanus.client.renderer.EssenceFluidBox;
import com.stal111.forbidden_arcanus.common.block.entity.EssenceCauldronBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

public class EssenceCauldronRenderer implements BlockEntityRenderer<EssenceCauldronBlockEntity> {

    private static final AABB BOUNDS = new AABB(2.0 / 16.0, 4.0 / 16.0, 2.0 / 16.0, 14.0 / 16.0, 15.0 / 16.0, 14.0 / 16.0);

    private EssenceFluidBox fluidBox;

    public EssenceCauldronRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(@NotNull EssenceCauldronBlockEntity blockEntity, float partialTick, @NotNull PoseStack poseStack, @NotNull MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (blockEntity.getAmount() <= 0) {
            return;
        }
        EssenceFluidBox.Type type = EssenceFluidBox.Type.byEssenceType(blockEntity.getEssenceType());
        if (type == null) {
            return;
        }
        if (this.fluidBox == null || this.fluidBox.getType() != type) {
            this.fluidBox = EssenceFluidBox.create(type, BOUNDS);
        }
        this.fluidBox.setFillPercentage(blockEntity.getFillPercentage());
        this.fluidBox.render(poseStack, bufferSource, packedLight, packedOverlay);
    }
}
