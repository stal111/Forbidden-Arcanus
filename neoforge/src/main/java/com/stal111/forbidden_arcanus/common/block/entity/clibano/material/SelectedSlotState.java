package com.stal111.forbidden_arcanus.common.block.entity.clibano.material;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.stal111.forbidden_arcanus.util.compat.ValueInput;
import com.stal111.forbidden_arcanus.util.compat.ValueOutput;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class SelectedSlotState {

    private static final Codec<Either<Holder<MoltenMaterialType>, ResourceLocation>> EITHER_CODEC = Codec.either(MoltenMaterialType.CODEC, ResourceLocation.CODEC);

    public static final StreamCodec<RegistryFriendlyByteBuf, SelectedSlotState> STREAM_CODEC = ByteBufCodecs.<RegistryFriendlyByteBuf, Holder<MoltenMaterialType>, ResourceLocation>either(MoltenMaterialType.STREAM_CODEC, ResourceLocation.STREAM_CODEC.cast())
            .apply(ByteBufCodecs::optional)
            .map(either -> {
                SelectedSlotState state = new SelectedSlotState(() -> {});
                state.activeType = either.orElse(null);
                return state;
            }, SelectedSlotState::getSelected);

    private final Runnable onChanged;
    private @Nullable Either<Holder<MoltenMaterialType>, ResourceLocation> activeType = null;

    public SelectedSlotState(Runnable onChanged) {
        this.onChanged = onChanged;
    }

    public void toggleSlot(@Nullable Either<Holder<MoltenMaterialType>, ResourceLocation> type) {
        this.activeType = type != null && type.equals(this.activeType) ? null : type;
        this.onChanged.run();
    }

    public void set(@Nullable Either<Holder<MoltenMaterialType>, ResourceLocation> type) {
        this.activeType = type;
        this.onChanged.run();
    }

    public Optional<Either<Holder<MoltenMaterialType>, ResourceLocation>> getSelected() {
        return Optional.ofNullable(this.activeType);
    }

    public void serialize(ValueOutput output) {
        output.storeNullable("selected_slot", EITHER_CODEC, this.activeType);
    }

    public void deserialize(ValueInput input) {
        this.activeType = input.read("selected_slot", EITHER_CODEC).orElse(null);
    }
}
