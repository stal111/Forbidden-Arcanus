package com.stal111.forbidden_arcanus.common.block.candelabra;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public enum CandleColor implements StringRepresentable {
    NONE(null),
    WHITE(DyeColor.WHITE), ORANGE(DyeColor.ORANGE), MAGENTA(DyeColor.MAGENTA), LIGHT_BLUE(DyeColor.LIGHT_BLUE),
    YELLOW(DyeColor.YELLOW), LIME(DyeColor.LIME), PINK(DyeColor.PINK), GRAY(DyeColor.GRAY),
    LIGHT_GRAY(DyeColor.LIGHT_GRAY), CYAN(DyeColor.CYAN), PURPLE(DyeColor.PURPLE), BLUE(DyeColor.BLUE),
    BROWN(DyeColor.BROWN), GREEN(DyeColor.GREEN), RED(DyeColor.RED), BLACK(DyeColor.BLACK);

    private static final int PLAIN_WAX = 0xF2E7AE;

    @Nullable
    private final DyeColor dye;

    CandleColor(@Nullable DyeColor dye) {
        this.dye = dye;
    }

    public Item item() {
        return this.dye == null ? Items.CANDLE : BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(this.dye.getName() + "_candle"));
    }

    public int tint() {
        return this.dye == null ? PLAIN_WAX : this.dye.getTextureDiffuseColor() & 0xFFFFFF;
    }

    @Nullable
    public static CandleColor of(ItemStack stack) {
        for (CandleColor color : values()) {
            if (stack.is(color.item())) {
                return color;
            }
        }
        return null;
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.dye == null ? "none" : this.dye.getName();
    }
}
