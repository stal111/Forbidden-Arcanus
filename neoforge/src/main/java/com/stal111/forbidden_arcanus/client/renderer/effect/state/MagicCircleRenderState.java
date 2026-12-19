package com.stal111.forbidden_arcanus.client.renderer.effect.state;

import com.stal111.forbidden_arcanus.common.block.entity.magiccircle.MagicCircleType;
import net.minecraft.util.EasingType;

public class MagicCircleRenderState {

    public MagicCircleType magicCircleType;
    public int lightCoords;
    public float ageInTicks;
    public int duration;
    public float startScale = 0.15F;
    public float endScale = 0.65F;
    public float scaleEaseFraction = 0.32F;
    public EasingType scaleEasing = EasingType.OUT_SINE;
    public float rotationSpeed = 1.0F;
    public int color = -1;
}
