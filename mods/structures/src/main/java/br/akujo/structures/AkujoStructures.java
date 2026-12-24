package br.akujo.structures;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

public class AkujoStructures implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_structures", p); }

    public static final StructureType<CourtStructure> TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, id("court"), () -> CourtStructure.CODEC);
    public static final StructurePieceType PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, id("piece"), CourtPiece::new);
    @Override public void onInitialize() { }
}
