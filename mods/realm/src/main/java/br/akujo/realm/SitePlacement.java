package br.akujo.realm;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

import java.util.Optional;

/** Coloca uma construção exatamente nos lugares que a planta do reino reservou para ela. */
public class SitePlacement extends StructurePlacement {
    public static final MapCodec<SitePlacement> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Codec.STRING.fieldOf("site").forGetter(p -> p.site)).apply(i, SitePlacement::new));
    private final String site;

    public SitePlacement(String site) { super(Vec3i.ZERO, FrequencyReductionMethod.DEFAULT, 1, 0, Optional.empty()); this.site = site; }

    @Override protected boolean isPlacementChunk(ChunkGeneratorStructureState s, int x, int z) {
        Realm r = Realm.active();
        return r != null && r.siteAt(x, z, site) != null;
    }
    @Override public StructurePlacementType<?> type() { return AkujoRealm.SITE_PLACEMENT; }
}
