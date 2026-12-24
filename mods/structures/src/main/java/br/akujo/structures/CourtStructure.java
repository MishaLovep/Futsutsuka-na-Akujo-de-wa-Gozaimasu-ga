package br.akujo.structures;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import br.akujo.realm.Realm;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** Estrutura procedural. O local vem da semente do mundo; a disposição, de um sorteio próprio de cada local. */
public class CourtStructure extends Structure {
    public static final MapCodec<CourtStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            settingsCodec(i), Codec.STRING.fieldOf("layout").forGetter(s -> s.layout), Codec.STRING.optionalFieldOf("clan", "").forGetter(s -> s.clan),
            Codec.INT.optionalFieldOf("max_slope", 12).forGetter(s -> s.maxSlope), Codec.STRING.optionalFieldOf("site", "").forGetter(s -> s.site)).apply(i, CourtStructure::new));

    private final String layout, clan;
    /** Nome do lugar na planta do reino; vazio para as construções soltas pelo mundo. */
    private final String site;
    private final int maxSlope;

    public CourtStructure(StructureSettings s, String layout, String clan, int slope, String site) { super(s); this.layout = layout; this.clan = clan; maxSlope = slope; this.site = site; }

    @Override public StructureType<?> type() { return AkujoStructures.TYPE; }

    private static int height(GenerationContext c, int x, int z) {
        return c.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.OCEAN_FLOOR_WG, c.heightAccessor(), c.randomState());
    }

    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        int x = c.chunkPos().getMiddleBlockX(), z = c.chunkPos().getMiddleBlockZ();
        Realm realm = Realm.active();
        if (realm != null) {
            if (site.isEmpty()) { if (realm.radius(x, z) < Realm.COAST + 320) return Optional.empty(); }
            else {
                Realm.Site s = realm.siteAt(c.chunkPos().x, c.chunkPos().z, site);
                if (s == null) return Optional.empty();
                // Lugar reservado na planta: nunca é descartado
                List<Integer> h = new ArrayList<>();
                int rx = Math.min(s.hx(), 26), rz = Math.min(s.hz(), 26);
                for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) h.add(height(c, x + dx * rx / 2, z + dz * rz / 2));
                Collections.sort(h);
                BlockPos o = new BlockPos(x, Math.max(h.get(h.size() / 2), c.chunkGenerator().getSeaLevel()) + 1, z);
                return Optional.of(new GenerationStub(o, b -> assemble(b, c, o, s.rot(), s.clan() == null ? clan : s.clan().id, realm)));
            }
        }
        int reach = switch (layout) { case "maiden_court" -> 50; case "southern_village" -> 26; case "residence", "arena", "cursed", "dragon" -> 21; case "tower", "teahouse" -> 11; default -> 8; };
        List<Integer> hs = new ArrayList<>();
        int sea = c.chunkGenerator().getSeaLevel(), step = reach / 2;
        for (int dx = -reach; dx <= reach; dx += step) for (int dz = -reach; dz <= reach; dz += step) hs.add(height(c, x + dx, z + dz));
        Collections.sort(hs);
        // Terreno íngreme demais ou alagado: este local é descartado
        if (hs.getLast() - hs.getFirst() > maxSlope || hs.get(hs.size() / 5) < sea) return Optional.empty();
        int y = (layout.equals("dragon") ? hs.get(hs.size() * 3 / 4) : hs.get(hs.size() / 2)) + 1;
        BlockPos o = new BlockPos(x, y, z);
        return Optional.of(new GenerationStub(o, b -> assemble(b, c, o, Rotation.getRandom(c.random()), clan, null)));
    }

    private void assemble(StructurePiecesBuilder b, GenerationContext c, BlockPos o, Rotation rot, String clan, Realm realm) {
        WorldgenRandom r = c.random();
        switch (layout) {
            case "maiden_court" -> {
                add(b, "court_grounds", "", o, rot, Rotation.NONE, 0, 0, 52, 53, 26, r);
                add(b, "court_hall", "", o, rot, Rotation.NONE, 0, 0, 16, 14, 30, r);
                List<String> clans = new ArrayList<>(List.of("kou", "shu", "kin", "ran", "gen"));
                Collections.shuffle(clans, new java.util.Random(r.nextLong()));
                int[][] slots = {{-33, -22}, {-33, 12}, {33, -22}, {33, 12}, {0, -33}};
                for (int i = 0; i < 5; i++) {
                    Rotation face = i < 2 ? Rotation.COUNTERCLOCKWISE_90 : i < 4 ? Rotation.CLOCKWISE_90 : Rotation.NONE;
                    add(b, "court_palace", clans.get(i), o, rot, face, slots[i][0], slots[i][1], 12, 14, 24, r);
                }
            }
            case "southern_village" -> {
                add(b, "village_center", "", o, rot, Rotation.NONE, 0, 0, 10, 10, 12, r);
                // Casas e roças em volta do poço, em quantidade e posição sorteadas
                int n = 6 + r.nextInt(3);
                double a0 = r.nextDouble() * Math.PI * 2;
                for (int i = 0; i < n; i++) {
                    double a = a0 + i * Math.PI * 2 / n, d = 25 + r.nextInt(7);
                    int dx = (int) Math.round(Math.cos(a) * d), dz = (int) Math.round(Math.sin(a) * d);
                    Rotation f = Math.abs(dx) > Math.abs(dz) ? dx > 0 ? Rotation.CLOCKWISE_90 : Rotation.COUNTERCLOCKWISE_90 : dz > 0 ? Rotation.CLOCKWISE_180 : Rotation.NONE;
                    BlockPos w = o.offset(dx, 0, dz);
                    int y = Math.clamp(height(c, w.getX(), w.getZ()) + 1, o.getY() - 5, o.getY() + 5);
                    boolean farm = i % 3 == 2;
                    b.addPiece(new CourtPiece(farm ? "village_farm" : "village_hut", "", w.atY(y), farm ? Rotation.NONE : f, farm ? 7 : 8, farm ? 7 : 8, 12, r.nextLong()));
                }
            }
            case "rest" -> add(b, "rest", clan, o, rot, Rotation.NONE, 0, 0, 17, 17, 16, r);
            case "stage" -> add(b, "stage", clan, o, rot, Rotation.NONE, 0, 0, 21, 25, 24, r);
            case "library" -> add(b, "library", clan, o, rot, Rotation.NONE, 0, 0, 19, 21, 28, r);
            case "farmstead" -> add(b, "farmstead", clan, o, rot, Rotation.NONE, 0, 0, 25, 23, 18, r);
            case "residence" -> {
                add(b, "residence", clan, o, rot, Rotation.NONE, 0, 0, 25, 27, 20, r);
                if (realm != null) {
                    // A vila cresce em volta da sede, nas vagas que a planta deixou livres
                    BlockPos w = o.offset(new BlockPos(0, 0, 46).rotate(rot));
                    int y = Math.clamp(height(c, w.getX(), w.getZ()) + 1, o.getY() - 6, o.getY() + 6);
                    b.addPiece(new CourtPiece("plaza", clan, w.atY(y), rot, 12, 12, 13, r.nextLong()));
                    for (Realm.House h : realm.houses.get(br.akujo.core.Clan.byId(clan))) {
                        int hy = Math.clamp(height(c, h.x(), h.z()) + 1, o.getY() - 8, o.getY() + 8);
                        b.addPiece(new CourtPiece(h.market() ? "clan_market" : "clan_house", clan, new BlockPos(h.x(), hy, h.z()), h.rot(), 9, 9, 14, r.nextLong()));
                    }
                }
            }
            case "arena" -> add(b, "arena", "", o, rot, Rotation.NONE, 0, 0, 24, 28, 20, r);
            case "cursed" -> add(b, "cursed", "", o, rot, Rotation.NONE, 0, 0, 22, 22, 22, r);
            case "dragon" -> add(b, "dragon", "", o, rot, Rotation.NONE, 0, 0, 24, 24, 34, r);
            case "tower" -> add(b, "tower", "", o, rot, Rotation.NONE, 0, 0, 15, 15, 48, r);
            case "storehouse" -> add(b, "storehouse", "", o, rot, Rotation.NONE, 0, 0, 13, 13, 14, r);
            case "lair", "watermill", "ember_springs", "moon_pavilion", "wisteria_treehouse", "ice_lodge" -> add(b, layout, clan, o, rot, Rotation.NONE, 0, 0, 18, 18, 34, r);
            case "teahouse" -> add(b, "teahouse", "", o, rot, Rotation.NONE, 0, 0, 14, 14, 14, r);
            default -> add(b, "wayside", "", o, rot, Rotation.NONE, 0, 0, 10, 12, 14, r);
        }
    }

    private static void add(StructurePiecesBuilder b, String kind, String clan, BlockPos o, Rotation base, Rotation own, int x, int z, int hx, int hz, int h, RandomSource r) {
        b.addPiece(new CourtPiece(kind, clan, o.offset(new BlockPos(x, 0, z).rotate(base)), base.getRotated(own), hx, hz, h, r.nextLong()));
    }
}
