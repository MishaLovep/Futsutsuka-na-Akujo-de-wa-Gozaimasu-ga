package br.akujo.realm;

import br.akujo.core.Clan;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;

import java.util.Map;
import java.util.stream.Stream;

/** Biomas do reino na superfície; no subsolo e fora dele, os do jogo. */
public class RealmBiomeSource extends BiomeSource {
    public static final MapCodec<RealmBiomeSource> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            BiomeSource.CODEC.fieldOf("base").forGetter(s -> s.base),
            Codec.unboundedMap(Codec.STRING, Biome.CODEC).fieldOf("biomes").forGetter(s -> s.biomes)).apply(i, RealmBiomeSource::new));

    private final BiomeSource base;
    private final Map<String, Holder<Biome>> biomes;

    public RealmBiomeSource(BiomeSource base, Map<String, Holder<Biome>> biomes) { this.base = base; this.biomes = biomes; }

    @Override protected MapCodec<? extends BiomeSource> codec() { return CODEC; }
    @Override protected Stream<Holder<Biome>> collectPossibleBiomes() { return Stream.concat(base.possibleBiomes().stream(), biomes.values().stream()); }

    @Override public Holder<Biome> getNoiseBiome(int qx, int qy, int qz, Climate.Sampler s) {
        Realm r = Realm.active();
        if (r != null && qy > 9) {
            Holder<Biome> h = pick(r, qx * 4 + 2, qz * 4 + 2);
            if (h != null) return h;
        }
        return base.getNoiseBiome(qx, qy, qz, s);
    }

    private Holder<Biome> pick(Realm r, int x, int z) {
        if (r.radius(x, z) > Realm.COAST + 120) return null;
        double in = r.inland(x, z);
        if (in < -4) return null;
        if (in < 16) return biomes.get("beach");
        Clan c = r.clanAt(x, z);
        if (r.river(x, z) < 9 && in > 24) return biomes.get(c == Clan.GEN ? "frozen_river" : "river");
        return biomes.get(c == null ? "imperial" : c.id);
    }
}
