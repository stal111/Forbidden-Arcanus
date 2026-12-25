package com.stal111.forbidden_arcanus.common.item.modifier.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.EquipmentSlotGroup;

public record ItemMagnetEffect(
        EquipmentSlotGroup slots,
        double horizontalRange,
        double verticalRange,
        boolean disableWhenSneaking
) implements ModifierEffect {

    public static final MapCodec<ItemMagnetEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            EquipmentSlotGroup.CODEC.fieldOf("slots").forGetter(ItemMagnetEffect::slots),
            Codec.doubleRange(0.0D, 32.0D).fieldOf("horizontal_range").forGetter(ItemMagnetEffect::horizontalRange),
            Codec.doubleRange(0.0D, 32.0D).fieldOf("vertical_range").forGetter(ItemMagnetEffect::verticalRange),
            Codec.BOOL.optionalFieldOf("disable_when_sneaking", true).forGetter(ItemMagnetEffect::disableWhenSneaking)
    ).apply(instance, ItemMagnetEffect::new));

    public static ItemMagnetEffect of(EquipmentSlotGroup slots, double horizontalRange, double verticalRange) {
        return new ItemMagnetEffect(slots, horizontalRange, verticalRange, true);
    }

    @Override
    public MapCodec<? extends ModifierEffect> codec() {
        return CODEC;
    }
}
