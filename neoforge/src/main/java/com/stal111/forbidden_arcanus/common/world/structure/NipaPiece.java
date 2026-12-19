package com.stal111.forbidden_arcanus.common.world.structure;

import com.stal111.forbidden_arcanus.core.init.world.ModStructureTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockIgnoreProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.jetbrains.annotations.NotNull;

public class NipaPiece extends TemplateStructurePiece {

    private final boolean floating;

    public NipaPiece(StructureTemplateManager templateManager, ResourceLocation template, BlockPos pos, Rotation rotation, boolean floating) {
        super(ModStructureTypes.NIPA_PIECE.get(), 0, templateManager, template, template.toString(), makeSettings(rotation), pos);
        this.floating = floating;
    }

    public NipaPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ModStructureTypes.NIPA_PIECE.get(), tag, context.structureTemplateManager(), location -> makeSettings(Rotation.valueOf(tag.getString("Rot"))));
        this.floating = tag.getBoolean("Floating");
    }

    private static StructurePlaceSettings makeSettings(Rotation rotation) {
        return new StructurePlaceSettings().setRotation(rotation).setMirror(Mirror.NONE).addProcessor(BlockIgnoreProcessor.STRUCTURE_BLOCK);
    }

    @Override
    protected void addAdditionalSaveData(@NotNull StructurePieceSerializationContext context, @NotNull CompoundTag tag) {
        super.addAdditionalSaveData(context, tag);
        tag.putString("Rot", this.placeSettings.getRotation().name());
        tag.putBoolean("Floating", this.floating);
    }

    @Override
    protected void handleDataMarker(@NotNull String marker, @NotNull BlockPos pos, @NotNull ServerLevelAccessor level, @NotNull RandomSource random, @NotNull BoundingBox box) {
    }

    @Override
    public void postProcess(@NotNull WorldGenLevel level, @NotNull StructureManager structureManager, @NotNull ChunkGenerator generator, @NotNull RandomSource random, @NotNull BoundingBox box, @NotNull ChunkPos chunkPos, @NotNull BlockPos pos) {
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, this.templatePosition.getX(), this.templatePosition.getZ());
        this.templatePosition = new BlockPos(this.templatePosition.getX(), this.floating ? surface + 60 : surface - 3, this.templatePosition.getZ());
        super.postProcess(level, structureManager, generator, random, box, chunkPos, pos);
    }
}
