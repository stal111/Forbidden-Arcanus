package com.stal111.forbidden_arcanus.client.gui.label;

import com.stal111.forbidden_arcanus.client.renderer.gizmo.MultiblockHintRenderer;
import com.stal111.forbidden_arcanus.client.renderer.gizmo.MultiblockHintStyle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public class MultiblockFlyingLabel implements WorldFlyingLabel {

    private static final String MUST_BE_EMPTY_KEY = "tooltip.forbidden_arcanus.multiblock.must_be_empty";

    private final MultiblockHintRenderer renderer;

    public MultiblockFlyingLabel(MultiblockHintRenderer renderer) {
        this.renderer = renderer;
    }

    @Override
    public void getComponents(ClientLevel level, LocalPlayer player, ItemStack stack, @Nullable HitResult result, Consumer<Component> adder) {
        this.renderer.findAimedMismatch(player, result).ifPresent(mismatch -> {
            int color = MultiblockHintStyle.of(mismatch.hint()).strokeColor() & 0x00FFFFFF;
            Block expectedBlock = mismatch.expectedBlock();

            if (expectedBlock != null) {
                adder.accept(expectedBlock.getName().withColor(color));
            } else {
                adder.accept(Component.translatable(MUST_BE_EMPTY_KEY).withColor(color));
            }
        });
    }
}
