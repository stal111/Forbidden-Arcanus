package com.stal111.forbidden_arcanus.common.block.entity.clibano.material;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.ValueIOSerializable;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class SelectedSlotState implements ValueIOSerializable {

    public static final StreamCodec<RegistryFriendlyByteBuf, SelectedSlotState> STREAM_CODEC = SelectedOutput.STREAM_CODEC
            .apply(ByteBufCodecs::optional)
            .map(selected -> {
                SelectedSlotState state = new SelectedSlotState(() -> {});
                state.setSelected(selected.orElse(null));
                return state;
            }, SelectedSlotState::getSelected);

    private final Runnable onChanged;
    private @Nullable SelectedOutput selected;

    public SelectedSlotState(Runnable onChanged) {
        this.onChanged = onChanged;
    }

    public void toggleSlot(@Nullable SelectedOutput output) {
        this.setSelected(output != null && output.equals(this.selected) ? null : output);
    }

    public void setSelected(@Nullable SelectedOutput output) {
        this.selected = output;

        this.onChanged.run();
    }

    public boolean isSelected(SelectedOutput output) {
        return output.equals(this.selected);
    }

    public Optional<SelectedOutput> getSelected() {
        return Optional.ofNullable(this.selected);
    }

    @Override
    public void serialize(ValueOutput output) {
        output.storeNullable("selected_slot", SelectedOutput.CODEC, this.selected);
    }

    @Override
    public void deserialize(ValueInput input) {
        this.selected = input.read("selected_slot", SelectedOutput.CODEC).orElse(null);
    }
}
