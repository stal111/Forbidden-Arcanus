package com.stal111.forbidden_arcanus.core.init.world;

import com.stal111.forbidden_arcanus.ForbiddenArcanus;
import com.stal111.forbidden_arcanus.common.world.structure.NipaPiece;
import com.stal111.forbidden_arcanus.common.world.structure.NipaStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryClass;
import net.valhelsia.valhelsia_core.api.common.registry.RegistryEntry;
import net.valhelsia.valhelsia_core.api.common.registry.helper.MappedRegistryHelper;

public class ModStructureTypes implements RegistryClass {

    public static final MappedRegistryHelper<StructureType<?>> HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(Registries.STRUCTURE_TYPE);
    public static final MappedRegistryHelper<StructurePieceType> PIECE_HELPER = ForbiddenArcanus.REGISTRY_MANAGER.getHelper(Registries.STRUCTURE_PIECE);

    public static final RegistryEntry<StructureType<?>, StructureType<NipaStructure>> NIPA = HELPER.register("nipa", () -> () -> NipaStructure.CODEC);
    public static final RegistryEntry<StructurePieceType, StructurePieceType> NIPA_PIECE = PIECE_HELPER.register("nipa", () -> (StructurePieceType) NipaPiece::new);
}
