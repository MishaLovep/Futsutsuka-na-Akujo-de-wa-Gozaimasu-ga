package br.akujo.structures;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** Peça única para todos os prédios: guarda o tipo, o clã, a rotação e a semente que decide os detalhes. */
public class CourtPiece extends StructurePiece {
    private final String kind, clan;
    private final BlockPos center;
    private final Rotation rot;
    private final long seed;

    public CourtPiece(String kind, String clan, BlockPos center, Rotation rot, int hx, int hz, int height, long seed) {
        super(AkujoStructures.PIECE, 0, box(center, rot, hx, hz, height));
        this.kind = kind; this.clan = clan; this.center = center; this.rot = rot; this.seed = seed;
    }

    public CourtPiece(StructurePieceSerializationContext c, CompoundTag t) {
        super(AkujoStructures.PIECE, t);
        kind = t.getString("Kind"); clan = t.getString("Clan"); seed = t.getLong("Seed");
        rot = Rotation.values()[t.getInt("Rot") & 3];
        center = NbtUtils.readBlockPos(t, "Center").orElse(BlockPos.ZERO);
    }

    private static BoundingBox box(BlockPos c, Rotation r, int hx, int hz, int h) {
        boolean turn = r == Rotation.CLOCKWISE_90 || r == Rotation.COUNTERCLOCKWISE_90;
        int x = turn ? hz : hx, z = turn ? hx : hz;
        // O piso (y = 0) é a base que o terreno acompanha
        return new BoundingBox(c.getX() - x, c.getY(), c.getZ() - z, c.getX() + x, c.getY() + h, c.getZ() + z);
    }

    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext c, CompoundTag t) {
        t.putString("Kind", kind); t.putString("Clan", clan); t.putLong("Seed", seed); t.putInt("Rot", rot.ordinal());
        t.put("Center", NbtUtils.writeBlockPos(center));
    }

    @Override public void postProcess(WorldGenLevel l, StructureManager m, ChunkGenerator g, RandomSource r, BoundingBox clip, ChunkPos cp, BlockPos pivot) {
        Build.draw(new Canvas(l, clip, center, rot, seed), kind, clan);
    }
}
