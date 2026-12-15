package com.stal111.forbidden_arcanus.common.world.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

import java.util.function.Predicate;

public record MeteoriteFeature(
        int radius,
        Holder<BlockStateProvider> blockStateProvider,
        int craterRadius,
        float magmaChance,
        float fireChance,
        int magmaRadiusOffset,
        float coreRoughness
) implements Feature {

    private static final double CRATER_DEPTH_RATIO = 0.6;

    public static final MapCodec<MeteoriteFeature> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.intRange(1, 15).fieldOf("radius").forGetter(MeteoriteFeature::radius),
            BlockStateProvider.CODEC.fieldOf("block_state_provider").forGetter(MeteoriteFeature::blockStateProvider),
            Codec.intRange(0, 16).fieldOf("crater_radius").forGetter(MeteoriteFeature::craterRadius),
            Codec.floatRange(0F, 1F).fieldOf("magma_chance").forGetter(MeteoriteFeature::magmaChance),
            Codec.floatRange(0F, 1F).fieldOf("fire_chance").forGetter(MeteoriteFeature::fireChance),
            Codec.intRange(0, 16).fieldOf("magma_radius_offset").forGetter(MeteoriteFeature::magmaRadiusOffset),
            Codec.floatRange(0F, 1F).fieldOf("core_roughness").forGetter(MeteoriteFeature::coreRoughness)
    ).apply(instance, MeteoriteFeature::new));

    @Override
    public MapCodec<? extends Feature> codec() {
        return CODEC;
    }

    @Override
    public boolean place(WorldGenLevel level, ChunkGenerator chunkGenerator, RandomSource random, BlockPos pos) {
        int craterRadius = this.craterRadius();
        int groundY = level.getHeight(Heightmap.Types.OCEAN_FLOOR, pos.getX(), pos.getZ());

        if (groundY <= level.getMinY() + craterRadius + 4) {
            return false;
        }

        BlockPos origin = new BlockPos(pos.getX(), groundY, pos.getZ());
        Predicate<BlockState> replaceable = state -> !state.is(BlockTags.FEATURES_CANNOT_REPLACE);

        int centerCraterDepth = 0;
        if (craterRadius > 0) {
            centerCraterDepth = Math.max(0, (int) (craterRadius * CRATER_DEPTH_RATIO) + random.nextInt(3) - 1);
            this.carveCrater(level, origin, random, replaceable);
        }

        int meteorYOffset = Mth.ceil(centerCraterDepth * 0.5);
        this.placeMeteoriteCore(level, origin.getX(), origin.getY() - meteorYOffset, origin.getZ(), random, replaceable);

        return true;
    }

    private void carveCrater(
            WorldGenLevel level,
            BlockPos origin,
            RandomSource random,
            Predicate<BlockState> replaceable
    ) {
        int craterRadius = this.craterRadius();
        int craterRadiusSq = craterRadius * craterRadius;
        int magmaRadius = this.radius() + this.magmaRadiusOffset();
        int craterCenter = origin.getY();
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

        for (int dx = -craterRadius; dx <= craterRadius; dx++) {
            for (int dz = -craterRadius; dz <= craterRadius; dz++) {
                int distSq = dx * dx + dz * dz;
                if (distSq > craterRadiusSq) {
                    continue;
                }

                double distFromCenter = Math.sqrt(distSq);
                double normalizedDist = distFromCenter / craterRadius;
                int craterDepth = (int) (craterRadius * CRATER_DEPTH_RATIO * (1.0 - normalizedDist * normalizedDist));
                craterDepth += random.nextInt(2) - 1;

                if (craterDepth <= 0) {
                    continue;
                }

                int x = origin.getX() + dx;
                int z = origin.getZ() + dz;
                int columnGroundY = level.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z);
                int clampedColumnY = Math.clamp(columnGroundY, craterCenter - craterRadius, craterCenter + craterRadius);
                int topY = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);

                // Blend from center Y to clamped local surface Y toward the rim to avoid cliff-like cuts on slopes
                double heightBlend = normalizedDist * normalizedDist;
                int referenceY = (int) Math.round(Mth.lerp(heightBlend, craterCenter, clampedColumnY));
                int bottomY = Math.max(level.getMinY() + 1, referenceY - craterDepth);

                if (topY < bottomY) {
                    continue;
                }

                boolean isUnderwater = false;
                for (int y = topY; y >= bottomY; y--) {
                    mutable.set(x, y, z);
                    BlockState currentState = level.getBlockState(mutable);

                    if (currentState.getFluidState().is(FluidTags.WATER)) {
                        isUnderwater = true;

                        if (!currentState.is(Blocks.WATER)) {
                            this.safeSetBlock(level, mutable, Blocks.WATER.defaultBlockState(), replaceable);
                        }
                    } else if (!currentState.isAir()) {
                        BlockState stateToSet = isUnderwater ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();

                        this.safeSetBlock(level, mutable, stateToSet, replaceable);
                    }
                }

                this.decorateCraterFloor(level, mutable, x, bottomY, z, distFromCenter, magmaRadius, isUnderwater, random, replaceable);
            }
        }
    }

    private void decorateCraterFloor(
            WorldGenLevel level,
            BlockPos.MutableBlockPos mutable,
            int x,
            int bottomY,
            int z,
            double distFromCenter,
            int magmaRadius,
            boolean isUnderwater,
            RandomSource random,
            Predicate<BlockState> replaceable
    ) {
        mutable.set(x, bottomY - 1, z);
        BlockState floorState = level.getBlockState(mutable);

        if (floorState.isAir() || !floorState.getFluidState().isEmpty() || !floorState.isSolidRender() || !replaceable.test(floorState)) {
            return;
        }

        if (magmaRadius > 0) {
            double normalizedMagmaDist = distFromCenter / magmaRadius;

            if (normalizedMagmaDist <= 1.0) {
                double probability = 1.0 - (normalizedMagmaDist * normalizedMagmaDist);

                if (random.nextFloat() < probability * this.magmaChance()) {
                    this.safeSetBlock(level, mutable, Blocks.MAGMA_BLOCK.defaultBlockState(), replaceable);

                    mutable.set(x, bottomY, z);
                    if (!isUnderwater && level.getBlockState(mutable).isAir() && random.nextFloat() < this.fireChance()) {
                        this.safeSetBlock(level, mutable, Blocks.FIRE.defaultBlockState(), replaceable);
                    }
                }
            }
        }
    }

    private void placeMeteoriteCore(
            WorldGenLevel level,
            int centerX,
            int centerY,
            int centerZ,
            RandomSource random,
            Predicate<BlockState> replaceable
    ) {
        int radius = this.radius();
        int radiusSq = radius * radius;
        int innerRadius = Math.max(0, radius - 1);
        int innerRadiusSq = innerRadius * innerRadius;

        double scaleX = 0.85 + random.nextDouble() * 0.3;
        double scaleY = 0.85 + random.nextDouble() * 0.3;
        double scaleZ = 0.85 + random.nextDouble() * 0.3;

        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dy = -radius; dy <= radius; dy++) {
                int y = centerY + dy;

                if (y < level.getMinY() || y >= level.getMaxY()) {
                    continue;
                }

                for (int dz = -radius; dz <= radius; dz++) {
                    double weightedDistSq = (dx * dx) * scaleX + (dy * dy) * scaleY + (dz * dz) * scaleZ;

                    if (weightedDistSq > radiusSq) {
                        continue;
                    }

                    if (random.nextFloat() < this.coreRoughness() && weightedDistSq > innerRadiusSq) {
                        continue;
                    }

                    mutable.set(centerX + dx, y, centerZ + dz);
                    this.safeSetBlock(level, mutable, this.blockStateProvider().value().getState(level, random, mutable), replaceable);
                }
            }
        }
    }
}
