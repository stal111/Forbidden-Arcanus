package com.stal111.forbidden_arcanus.common.block.entity.clibano;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.core.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/**
 * Clibano Block Entity <br>
 * Forbidden Arcanus - com.stal111.forbidden_arcanus.common.block.entity.clibano.ClibanoBlockEntity
 *
 * @author stal111
 * @since 2022-05-22
 */
public class ClibanoFrameBlockEntity extends BlockEntity {

    private @Nullable FrameData frameData;

    public ClibanoFrameBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CLIBANO.get(), pos, state);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (this.level != null && this.frameData != null) {
            this.level.removeBlock(this.frameData.mainPos, false);
        }
    }

    public Optional<ClibanoMainBlockEntity> getMainBlockEntity() {
        if (this.level != null && this.frameData != null && this.level.getBlockEntity(this.frameData.mainPos()) instanceof ClibanoMainBlockEntity mainBlockEntity) {
            return Optional.of(mainBlockEntity);
        }

        return Optional.empty();
    }

    public void setFrameData(@Nullable FrameData frameData) {
        this.frameData = frameData;
    }

    public FrameData getFrameData() {
        return this.frameData == null ? FrameData.EMPTY : this.frameData;
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        output.storeNullable("frame_data", FrameData.CODEC, this.frameData);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        input.read("frame_data", FrameData.CODEC).ifPresent(frameData -> this.frameData = frameData);
    }

    public record FrameData(BlockState replaceState, BlockPos mainPos) {

        public static final FrameData EMPTY = new FrameData(Blocks.AIR.defaultBlockState(), BlockPos.ZERO);

        private static final Codec<FrameData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                BlockState.CODEC.fieldOf("replace_state").forGetter(FrameData::replaceState),
                BlockPos.CODEC.fieldOf("main_pos").forGetter(FrameData::mainPos)
        ).apply(instance, FrameData::new));

    }
}
