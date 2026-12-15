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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.neoforged.neoforge.common.Tags;

import java.util.function.Predicate;

public record MegaFungyssFeature(
        IntProvider height,
        IntProvider smallFungyssHeight,
        Holder<BlockStateProvider> capProvider,
        Holder<BlockStateProvider> stemProvider,
        Holder<BlockStateProvider> hyphaeProvider,
        MegaFungyssFeature.SideDecoration sideDecoration
) implements Feature {

    private static final Predicate<BlockState> CAN_REPLACE = state -> state.isAir() || (!state.is(BlockTags.FEATURES_CANNOT_REPLACE) && state.is(BlockTags.REPLACEABLE_BY_TREES));

    public static final MapCodec<MegaFungyssFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            IntProviders.POSITIVE_CODEC.fieldOf("height").forGetter(MegaFungyssFeature::height),
            IntProviders.POSITIVE_CODEC.fieldOf("small_fungyss_height").forGetter(MegaFungyssFeature::smallFungyssHeight),
            BlockStateProvider.CODEC.fieldOf("cap_provider").forGetter(MegaFungyssFeature::capProvider),
            BlockStateProvider.CODEC.fieldOf("stem_provider").forGetter(MegaFungyssFeature::stemProvider),
            BlockStateProvider.CODEC.fieldOf("hyphae_provider").forGetter(MegaFungyssFeature::hyphaeProvider),
            MegaFungyssFeature.SideDecoration.CODEC.fieldOf("side_decoration").forGetter(MegaFungyssFeature::sideDecoration)
    ).apply(instance, MegaFungyssFeature::new));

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
        if (pos.getY() <= level.getMinY() || pos.getY() + height + 1 > level.getMaxY()) {
            return false;
        }

        for (int xOffset = 0; xOffset <= 1; xOffset++) {
            for (int zOffset = 0; zOffset <= 1; zOffset++) {
                if (!level.getBlockState(mutable.setWithOffset(pos, xOffset, -1, zOffset)).is(Tags.BlockItems.STONES.block())) {
                    return false;
                }
                for (int yOffset = 0; yOffset <= height; yOffset++) {
                    if (!CAN_REPLACE.test(level.getBlockState(mutable.setWithOffset(pos, xOffset, yOffset, zOffset)))) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private void placeStem(WorldGenLevel level, RandomSource random, BlockPos pos, int height, BlockPos.MutableBlockPos mutable) {
        for (int i = 0; i < height; i++) {
            for (int xOffset = 0; xOffset <= 1; xOffset++) {
                for (int zOffset = 0; zOffset <= 1; zOffset++) {
                    mutable.setWithOffset(pos, xOffset, i, zOffset);

                    this.safeSetBlock(level, mutable, this.stemProvider().value().getState(level, random, mutable), CAN_REPLACE);
                }
            }
        }
    }

    private void placeCap(WorldGenLevel level, RandomSource random, BlockPos pos, int height, BlockPos.MutableBlockPos mutable) {
        int distanceToStem = 2;

        for (int i = height - 3; i <= height; i++) {
            for (int xOffset = -distanceToStem; xOffset <= distanceToStem + 1; xOffset++) {
                for (int zOffset = -distanceToStem; zOffset <= distanceToStem + 1; zOffset++) {
                    boolean onOuterX = xOffset == -distanceToStem || xOffset == distanceToStem + 1;
                    boolean onOuterZ = zOffset == -distanceToStem || zOffset == distanceToStem + 1;
                    boolean isTopLayer = i >= height && !onOuterX && !onOuterZ;
                    boolean isSkirtLayer = i < height && (onOuterX != onOuterZ);

                    if (isTopLayer || isSkirtLayer) {
                        boolean moveDown = (xOffset == -1 || xOffset == 2) && (zOffset == -1 || zOffset == 2);
                        mutable.setWithOffset(pos, xOffset, moveDown ? i - 1 : i, zOffset);
                        BlockState state = this.capProvider().value().getState(level, random, mutable);

                        if (i != height || moveDown) {
                            state = state.setValue(HugeMushroomBlock.WEST, xOffset < 0)
                                    .setValue(HugeMushroomBlock.EAST, xOffset > 0)
                                    .setValue(HugeMushroomBlock.NORTH, zOffset < 0)
                                    .setValue(HugeMushroomBlock.SOUTH, zOffset > 0);
                        }
                        this.safeSetBlock(level, mutable, state, CAN_REPLACE);
                    }
                }
            }
        }

        for (int xOffset = 0; xOffset <= 1; xOffset++) {
            for (int zOffset = 0; zOffset <= 1; zOffset++) {
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    mutable.setWithOffset(pos, xOffset + direction.getStepX(), height - 5, zOffset + direction.getStepZ());
                    BlockState state = this.capProvider().value().getState(level, random, mutable).setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction.getOpposite()), false);

                    this.safeSetBlock(level, mutable, state, CAN_REPLACE);
                }
            }
        }

        int xOffset = random.nextInt(2);
        int zOffset = random.nextInt(2);

        if (this.sideDecoration() == MegaFungyssFeature.SideDecoration.SMALL_CAPS) {
            this.placeSmallCap(level, random, pos, height, mutable, xOffset, zOffset);
            this.placeSmallCap(level, random, pos, height - 2, mutable, 1 - xOffset, 1 - zOffset);
        } else {
            this.placeSmallFungyss(level, random, pos, height - 1, mutable, xOffset, zOffset);
            this.placeSmallFungyss(level, random, pos, height - 2, mutable, 1 - xOffset, 1 - zOffset);
        }
    }

    private void placeSmallCap(WorldGenLevel level, RandomSource random, BlockPos pos, int height, BlockPos.MutableBlockPos mutable, int xOffset, int zOffset) {
        Direction direction = this.getDirectionFromOffset(xOffset, zOffset);

        mutable.setWithOffset(pos, xOffset, height - 8, zOffset).move(direction);

        this.safeSetBlock(level, mutable, this.capProvider().value().getState(level, random, mutable).setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction.getOpposite()), false), CAN_REPLACE);

        for (int i = 0; i <= 1; i++) {
            direction = direction.getCounterClockWise();
            mutable.move(direction);

            this.safeSetBlock(level, mutable, this.capProvider().value().getState(level, random, mutable).setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(direction.getOpposite().getClockWise()), false), CAN_REPLACE);
        }
    }

    private void placeSmallFungyss(WorldGenLevel level, RandomSource random, BlockPos pos, int height, BlockPos.MutableBlockPos mutable, int xOffset, int zOffset) {
        Direction direction = this.getDirectionFromOffset(xOffset, zOffset);
        int stemHeight = this.smallFungyssHeight().sample(random);

        mutable.setWithOffset(pos, xOffset, height - 8, zOffset).move(direction);

        if (stemHeight == 3) {
            mutable.move(Direction.DOWN);
        }

        this.safeSetBlock(level, mutable, this.stemProvider().value().getState(level, random, mutable).setValue(BlockStateProperties.AXIS, direction.getAxis()), CAN_REPLACE);

        mutable.move(direction);
        this.safeSetBlock(level, mutable, this.hyphaeProvider().value().getState(level, random, mutable).setValue(BlockStateProperties.AXIS, direction.getAxis()), CAN_REPLACE);

        for (int i = 0; i < stemHeight; i++) {
            mutable.move(Direction.UP);

            this.safeSetBlock(level, mutable, this.stemProvider().value().getState(level, random, mutable).setValue(BlockStateProperties.AXIS, Direction.Axis.Y), CAN_REPLACE);
        }

        BlockPos topStemPos = mutable.immutable();
        int distanceToStem = 1;

        for (int yOffset = 0; yOffset <= 1; yOffset++) {
            for (int xPos = -distanceToStem; xPos <= distanceToStem; xPos++) {
                for (int zPos = -distanceToStem; zPos <= distanceToStem; zPos++) {
                    boolean isCenter = xPos == 0 && zPos == 0;
                    boolean isCorner = Math.abs(xPos) == distanceToStem && Math.abs(zPos) == distanceToStem;

                    if (yOffset == 0 ? !isCenter : !isCorner) {
                        mutable.setWithOffset(topStemPos, xPos, yOffset, zPos);

                        this.safeSetBlock(level, mutable, this.capProvider().value().getState(level, random, mutable), CAN_REPLACE);
                    }
                }
            }
        }
    }

    private Direction getDirectionFromOffset(int xOffset, int zOffset) {
        if (xOffset == 0 && zOffset == 0) {
            return Direction.NORTH;
        } else if (xOffset == 0 && zOffset == 1) {
            return Direction.WEST;
        } else if (xOffset == 1 && zOffset == 0) {
            return Direction.EAST;
        }
        return Direction.SOUTH;
    }

    public enum SideDecoration implements StringRepresentable {
        SMALL_CAPS("small_caps"),
        SMALL_FUNGYSS("small_fungyss");

        public static final Codec<MegaFungyssFeature.SideDecoration> CODEC = StringRepresentable.fromEnum(MegaFungyssFeature.SideDecoration::values);

        private final String serializedName;

        SideDecoration(String serializedName) {
            this.serializedName = serializedName;
        }

        @Override
        public String getSerializedName() {
            return this.serializedName;
        }
    }
}