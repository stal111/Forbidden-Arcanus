package com.stal111.forbidden_arcanus.client.renderer.gizmo;

import net.minecraft.core.BlockPos;

import java.util.function.BooleanSupplier;

@FunctionalInterface
public interface MultiblockScanEffect {

    MultiblockScanEffect NONE = (_, _, _) -> {};

    void emit(BlockPos originPos, float radius, BooleanSupplier active);
}
