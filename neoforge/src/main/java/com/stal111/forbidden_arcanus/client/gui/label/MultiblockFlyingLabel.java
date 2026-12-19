package com.stal111.forbidden_arcanus.client.gui.label;

import net.valhelsia.valhelsia_core.api.client.block.pattern.MultiblockHintQuery;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

public class MultiblockFlyingLabel implements WorldFlyingLabel {

    private static final String MUST_BE_EMPTY_KEY = "tooltip.forbidden_arcanus.multiblock.must_be_empty";

    private final MultiblockHintQuery hintQuery;

    public MultiblockFlyingLabel(MultiblockHintQuery hintQuery) {
        this.hintQuery = hintQuery;
    }

    @Override
    public void getComponents(ClientLevel level, LocalPlayer player, ItemStack stack, @Nullable HitResult result, Consumer<Component> adder) {
        this.hintQuery.findAimedMismatch(player, result).ifPresent(mismatch -> {
            int color = mismatch.style().strokeColor() & 0x00FFFFFF;
            Component expectedLabel = mismatch.expectedLabel();

            if (expectedLabel != null) {
                adder.accept(expectedLabel.copy().withColor(color));
            } else if (mismatch.expectsEmpty()) {
                adder.accept(Component.translatable(MUST_BE_EMPTY_KEY).withColor(color));
            }
        });
    }
}
