package com.stal111.forbidden_arcanus.client.codex;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.client.animation.ForbiddenomiconAnimation;
import com.stal111.forbidden_arcanus.client.gui.screen.ForbiddenmiconScreen;
import com.stal111.forbidden_arcanus.client.model.AbstractForbiddenomiconModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;

public final class HeldForbiddenomicon {

    private static final ResourceLocation TEXTURE = ForbiddenArcanus.location("textures/entity/forbiddenomicon.png");
    private static final int OPENING_TICKS = 16;

    private static final float X = 0.42F;
    private static final float Y = -0.42F;
    private static final float Z = -0.8F;
    private static final float TILT = -20.0F;
    private static final float TURN = 20.0F;
    private static final float SCALE = 0.375F;
    private static final float CLOSED_TURN = 90.0F;
    private static final float CLOSED_CENTRE = 5.0F / 16.0F;

    private static HandModel model;
    private static final AnimationState CLOSED = new AnimationState();
    private static final AnimationState OPENING = new AnimationState();
    private static final AnimationState OPEN = new AnimationState();
    private static final AnimationState CLOSING = new AnimationState();
    private static final AnimationState FLIP = new AnimationState();
    private static final AnimationState ITEM_CLOSED = new AnimationState();
    private static final float ITEM_SCALE = 1.0F;
    private static int ticks;
    private static int openedAt;
    private static boolean wasOpen;

    private HeldForbiddenomicon() {
    }

    public static void flipPage() {
        FLIP.start(ticks);
    }

    public static void tick() {
        ticks++;
        boolean open = Minecraft.getInstance().screen instanceof ForbiddenmiconScreen;
        if (open && !wasOpen) {
            CLOSED.stop();
            CLOSING.stop();
            OPENING.start(ticks);
            openedAt = ticks;
        } else if (!open && wasOpen) {
            OPENING.stop();
            OPEN.stop();
            CLOSING.start(ticks);
            openedAt = ticks;
        }
        if (open && OPENING.isStarted() && ticks - openedAt >= OPENING_TICKS) {
            OPENING.stop();
            OPEN.startIfStopped(ticks);
        }
        if (!open && CLOSING.isStarted() && ticks - openedAt >= OPENING_TICKS) {
            CLOSING.stop();
        }
        if (!open && !CLOSING.isStarted()) {
            CLOSED.startIfStopped(ticks);
        }
        wasOpen = open;
    }

    private static float openness(float partialTick) {
        float time = ticks + partialTick;
        if (OPEN.isStarted()) {
            return 1.0F;
        } else if (OPENING.isStarted()) {
            return Math.min(1.0F, (time - openedAt) / OPENING_TICKS);
        } else if (CLOSING.isStarted()) {
            return 1.0F - Math.min(1.0F, (time - openedAt) / OPENING_TICKS);
        }
        return 0.0F;
    }

    public static void renderInHand(PoseStack poseStack, MultiBufferSource buffer, int light, boolean rightHand, float equipProgress, float partialTick) {
        if (model == null) {
            model = new HandModel(Minecraft.getInstance().getEntityModels().bakeLayer(AbstractForbiddenomiconModel.LAYER_LOCATION));
        }
        float side = rightHand ? 1.0F : -1.0F;
        float openness = openness(partialTick);
        poseStack.pushPose();
        poseStack.translate(side * X, Y - equipProgress * 0.6F, Z);
        poseStack.mulPose(Axis.XP.rotationDegrees(TILT));
        poseStack.mulPose(Axis.YP.rotationDegrees(side * -TURN + side * (1.0F - openness) * CLOSED_TURN));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(SCALE, SCALE, SCALE);
        poseStack.translate(0.0F, -1.0F, 0.0F);
        model.pose(ticks + partialTick);
        model.renderToBuffer(poseStack, buffer.getBuffer(model.renderType(TEXTURE)), light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    public static void renderItem(PoseStack poseStack, MultiBufferSource buffer, int light, int overlay, boolean showFeather) {
        if (model == null) {
            model = new HandModel(Minecraft.getInstance().getEntityModels().bakeLayer(AbstractForbiddenomiconModel.LAYER_LOCATION));
        }
        ITEM_CLOSED.startIfStopped(0);
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(CLOSED_TURN));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.scale(ITEM_SCALE, ITEM_SCALE, ITEM_SCALE);
        poseStack.translate(0.0F, -1.0F, CLOSED_CENTRE);
        model.poseClosed();
        model.feather().visible = showFeather;
        model.renderToBuffer(poseStack, buffer.getBuffer(model.renderType(TEXTURE)), light, overlay);
        model.feather().visible = true;
        poseStack.popPose();
    }

    private static class HandModel extends AbstractForbiddenomiconModel<Entity> {

        HandModel(ModelPart root) {
            super(root);
        }

        @Override
        public void setupAnim(@NotNull Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        }

        ModelPart feather() {
            return this.root().getChild("head").getChild("feather");
        }

        void poseClosed() {
            this.root().getAllParts().forEach(ModelPart::resetPose);
            this.animate(ITEM_CLOSED, ForbiddenomiconAnimation.CLOSED, 0.0F);
            this.root().getChild("head").getChild("body").resetPose();
        }

        void pose(float ageInTicks) {
            this.root().getAllParts().forEach(ModelPart::resetPose);
            this.animate(CLOSED, ForbiddenomiconAnimation.CLOSED, ageInTicks);
            this.animate(OPENING, ForbiddenomiconAnimation.OPENING, ageInTicks);
            this.animate(OPEN, ForbiddenomiconAnimation.OPEN_STILL, ageInTicks);
            this.animate(CLOSING, ForbiddenomiconAnimation.CLOSING, ageInTicks);
            this.animate(FLIP, ForbiddenomiconAnimation.FLIP_PAGE, ageInTicks);
            this.root().getChild("head").getChild("body").resetPose();
        }
    }
}
