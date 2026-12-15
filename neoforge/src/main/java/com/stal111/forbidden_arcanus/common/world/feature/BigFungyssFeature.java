package com.stal111.forbidden_arcanus.common.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.IntProviders;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.HugeMushroomBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.neoforged.neoforge.common.Tags;

import java.util.function.Predicate;

public record BigFungyssFeature(
        IntProvider height,
        Holder<BlockStateProvider> capProvider,
        Holder<BlockStateProvider> stemProvider,
        BigFungyssFeature.CapStyle capStyle
) implements Feature {

    private static final Predicate<BlockState> CAN_REPLACE = state -> state.isAir() || (!state.is(BlockTags.FEATURES_CANNOT_REPLACE) && state.is(BlockTags.REPLACEABLE_BY_TREES));

    public static final MapCodec<BigFungyssFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            IntProviders.POSITIVE_CODEC.fieldOf("height").forGetter(BigFungyssFeature::height),
            BlockStateProvider.CODEC.fieldOf("cap_provider").forGetter(BigFungyssFeature::capProvider),
            BlockStateProvider.CODEC.fieldOf("stem_provider").forGetter(BigFungyssFeature::stemProvider),
            BigFungyssFeature.CapStyle.CODEC.fieldOf("cap_style").forGetter(BigFungyssFeature::capStyle)
    ).apply(instance, BigFungyssFeature::new));

    @Override
    public MapCodec<? extends Feature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos pos) {
        int height = this.height().sample(random);
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

        if (!this.canGenerate(level, pos, height, mutable)) {
            return false;
        }

        this.placeStem(level, random, pos, height, mutable);
        this.placeCap(level, random, pos, height, mutable);

        return true;
    }

    private boolean canGenerate(LevelAccessor level, BlockPos pos, int height, BlockPos.MutableBlockPos mutable) {
        if (pos.getY() < level.getMinY() + 1 || pos.getY() + height + 1 > level.getMaxY()) {
            return false;
        }

        if (!level.getBlockState(pos.below()).is(Tags.BlockItems.STONES.block())) {
            return false;
        }

        for (int i = 0; i <= height; i++) {
            if (!CAN_REPLACE.test(level.getBlockState(mutable.setWithOffset(pos, 0, i, 0)))) {
                return false;
            }
        }
        return true;
    }

    private void placeStem(WorldGenLevel level, RandomSource random, BlockPos pos, int height, BlockPos.MutableBlockPos mutable) {
        for (int i = 0; i < height; i++) {
            mutable.setWithOffset(pos, 0, i, 0);
            this.safeSetBlock(level, mutable, this.stemProvider().value().getState(level, random, mutable), CAN_REPLACE);
        }
    }

    private void placeCap(WorldGenLevel level, RandomSource random, BlockPos pos, int height, BlockPos.MutableBlockPos mutable) {
        if (this.capStyle() == BigFungyssFeature.CapStyle.SMALL) {
            int distanceToStem = 1;
            for (int i = height - 2; i <= height; i++) {
                for (int xOffset = -distanceToStem; xOffset <= distanceToStem; xOffset++) {
                    for (int zOffset = -distanceToStem; zOffset <= distanceToStem; zOffset++) {
                        boolean isCenter = xOffset == 0 && zOffset == 0;
                        boolean isCorner = Math.abs(xOffset) == distanceToStem && Math.abs(zOffset) == distanceToStem;

                        if (i < height ? !isCenter : !isCorner) {
                            mutable.setWithOffset(pos, xOffset, i, zOffset);

                            this.safeSetBlock(level, mutable, this.capProvider().value().getState(level, random, mutable), CAN_REPLACE);
                        }
                    }
                }
            }
        } else {
            for (int i = height - 2; i <= height; i++) {
                int distanceToStem = i < height ? 2 : 1;

                for (int xOffset = -distanceToStem; xOffset <= distanceToStem; xOffset++) {
                    for (int zOffset = -distanceToStem; zOffset <= distanceToStem; zOffset++) {
                        boolean isOuterEdgeWithoutCorners = (Math.abs(xOffset) == distanceToStem) != (Math.abs(zOffset) == distanceToStem);

                        if (i >= height || isOuterEdgeWithoutCorners) {
                            mutable.setWithOffset(pos, xOffset, i, zOffset);
                            BlockState state = this.capProvider().value().getState(level, random, mutable)
                                    .setValue(HugeMushroomBlock.UP, i >= height - 1)
                                    .setValue(HugeMushroomBlock.WEST, xOffset < 0)
                                    .setValue(HugeMushroomBlock.EAST, xOffset > 0)
                                    .setValue(HugeMushroomBlock.NORTH, zOffset < 0)
                                    .setValue(HugeMushroomBlock.SOUTH, zOffset > 0);

                            this.safeSetBlock(level, mutable, state, CAN_REPLACE);
                        }
                    }
                }
            }

            for (Direction direction : Direction.Plane.HORIZONTAL) {
                mutable.setWithOffset(pos, direction.getStepX(), height - 4, direction.getStepZ());
                BlockState state = this.capProvider().value().getState(level, random, mutable).setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction.getOpposite()), false);

                this.safeSetBlock(level, mutable, state, CAN_REPLACE);
            }
        }
    }

    public enum CapStyle implements StringRepresentable {
        SMALL("small"),
        LARGE("large");

        public static final Codec<BigFungyssFeature.CapStyle> CODEC = StringRepresentable.fromEnum(BigFungyssFeature.CapStyle::values);

        private final String serializedName;

        CapStyle(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return this.serializedName;
        }
    }
}