package com.stal111.forbidden_arcanus.common.world.structure;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.core.init.world.ModStructureTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

public class NipaStructure extends Structure {

    public static final ResourceLocation NIPA = ForbiddenArcanus.location("nipa");
    public static final ResourceLocation NIPA_FLOATING = ForbiddenArcanus.location("nipa_floating");

    public static final MapCodec<NipaStructure> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            settingsCodec(instance),
            Codec.BOOL.optionalFieldOf("floating", false).forGetter(structure -> structure.floating)
    ).apply(instance, NipaStructure::new));

    private final boolean floating;

    public NipaStructure(StructureSettings settings, boolean floating) {
        super(settings);
        this.floating = floating;
    }

    @Override
    protected @NotNull Optional<GenerationStub> findGenerationPoint(@NotNull GenerationContext context) {
        return onTopOfChunkCenter(context, Heightmap.Types.WORLD_SURFACE_WG, builder -> {
            BlockPos pos = new BlockPos(context.chunkPos().getMinBlockX(), 90, context.chunkPos().getMinBlockZ());
            builder.addPiece(new NipaPiece(context.structureTemplateManager(), this.floating ? NIPA_FLOATING : NIPA, pos, Rotation.getRandom(context.random()), this.floating));
        });
    }

    @Override
    public @NotNull GenerationStep.Decoration step() {
        return GenerationStep.Decoration.SURFACE_STRUCTURES;
    }

    @Override
    public @NotNull StructureType<?> type() {
        return ModStructureTypes.NIPA.get();
    }
}
