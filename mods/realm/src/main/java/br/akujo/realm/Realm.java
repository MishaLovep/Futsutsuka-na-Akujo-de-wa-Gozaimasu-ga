package br.akujo.realm;

import br.akujo.core.Clan;
import net.minecraft.world.level.block.Rotation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Geometria do reino. A forma é sempre a mesma: um disco com a Corte no centro, cinco regiões separadas por rios,
 * estradas em estrela e em anel. O que a semente do mundo decide é qual clã fica em cada região, o giro do conjunto
 * e os detalhes do contorno. É matemática pura: servidor e cliente chegam ao mesmo resultado a partir da chave.
 */
public final class Realm {
    public static final double COAST = 1000, CAPITAL = 190, SEAT = 604, PLAZA = 552, RING = 88;

    /** Lugar fixo do reino. A frente de cada construção olha para a estrada. */
    public record Site(String id, String structure, Clan clan, int x, int z, Rotation rot, int hx, int hz) {
        public int chunkX() { return x >> 4; }
        public int chunkZ() { return z >> 4; }
        public double[] local(double lx, double lz) { return at(x, z, rot, lx, lz); }
        boolean covers(double px, double pz, double margin) {
            double dx = px - x, dz = pz - z;
            boolean turn = rot == Rotation.CLOCKWISE_90 || rot == Rotation.COUNTERCLOCKWISE_90;
            return Math.abs(dx) <= (turn ? hz : hx) + margin && Math.abs(dz) <= (turn ? hx : hz) + margin;
        }
    }

    public record Road(List<double[]> points, boolean main) {}
    /** Poste de luz à beira da estrada. */
    public record Lamp(int x, int z) {}
    /** Poste com placas de direção. */
    public record Post(int x, int z) {}
    public record House(int x, int z, Rotation rot, boolean market) {}
    private record Seg(double ax, double az, double bx, double bz, boolean main) {}

    private static volatile Realm active;
    /** Reino do mundo aberto no servidor, ou null se o mundo não tem um. */
    public static Realm active() { return active; }
    static void activate(Realm r) { active = r; }

    public final long key;
    public final int cx, cz;
    public final Clan[] order;
    public final List<Site> sites = new ArrayList<>();
    public final List<Road> roads = new ArrayList<>();
    public final List<Lamp> lamps = new ArrayList<>();
    public final List<Post> posts = new ArrayList<>();
    public final Map<Clan, List<House>> houses = new HashMap<>();
    private final double turn;
    private final double[] ph = new double[8];
    private final Map<Long, List<Seg>> grid = new HashMap<>();
    private final Map<Long, List<Lamp>> lampsByChunk = new HashMap<>();

    /** A chave não permite recuperar a semente, então pode ir para o cliente. */
    public static Realm fromSeed(long seed) {
        long h = seed ^ 0x416B756A6F526531L;
        for (int i = 0; i < 3; i++) { h ^= h >>> 32; h *= 0xD6E8FEB86659FD93L; }
        return new Realm((h ^ h >>> 32) & 0xFFFFFFFFFFFFL);
    }

    public Realm(long key) {
        this.key = key;
        Random r = new Random(key);
        cx = (r.nextInt(13) - 6) * 16 + 8;
        cz = (r.nextInt(13) - 6) * 16 + 8;
        turn = r.nextDouble() * Math.PI * 2;
        for (int i = 0; i < ph.length; i++) ph[i] = r.nextDouble() * Math.PI * 2;
        List<Clan> l = new ArrayList<>(List.of(Clan.values()));
        Collections.shuffle(l, r);
        order = l.toArray(new Clan[0]);
        plan(r);
    }

    // ---------- Forma

    public double angle(double x, double z) { return Math.atan2(z - cz, x - cx); }
    public double radius(double x, double z) { return Math.hypot(x - cx, z - cz); }
    /** Distância do centro até o mar naquela direção. */
    public double coast(double a) { return COAST + 42 * Math.sin(3 * a + ph[0]) + 26 * Math.sin(7 * a + ph[1]) + 13 * Math.sin(13 * a + ph[2]); }
    /** Blocos até o litoral: positivo em terra. */
    public double inland(double x, double z) { return coast(angle(x, z)) - radius(x, z); }

    private double sector(double x, double z) {
        double d = radius(x, z), a = angle(x, z) - turn + 0.045 * Math.sin(d / 95 + ph[3]) + 0.02 * Math.sin(d / 37 + ph[4]);
        double s = a / (Math.PI * 2) * 5 + 0.5;
        return s - Math.floor(s / 5) * 5;
    }

    /** Clã dono do lugar; null no distrito imperial e fora do reino. */
    public Clan clanAt(double x, double z) {
        if (radius(x, z) < CAPITAL || inland(x, z) < 0) return null;
        return order[Math.min(4, (int) sector(x, z))];
    }

    /** Distância aproximada até o rio que separa as regiões. */
    public double river(double x, double z) {
        double d = radius(x, z), s = sector(x, z), f = s - Math.floor(s);
        double moat = Math.abs(d - CAPITAL - 5 * Math.sin(4 * angle(x, z) + ph[5]));
        return d < CAPITAL ? moat : Math.min(moat, Math.min(f, 1 - f) * Math.PI * 2 / 5 * d);
    }

    private double regionAngle(int i) { return turn + i * Math.PI * 2 / 5; }
    private double[] polar(double a, double d) { return new double[]{cx + Math.cos(a) * d, cz + Math.sin(a) * d}; }

    public static double[] at(double x, double z, Rotation r, double lx, double lz) {
        return switch (r) {
            case CLOCKWISE_90 -> new double[]{x - lz, z + lx};
            case CLOCKWISE_180 -> new double[]{x - lx, z - lz};
            case COUNTERCLOCKWISE_90 -> new double[]{x + lz, z - lx};
            default -> new double[]{x + lx, z + lz};
        };
    }

    static Rotation facing(double dx, double dz) {
        if (Math.abs(dx) > Math.abs(dz)) return dx > 0 ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90;
        return dz > 0 ? Rotation.NONE : Rotation.CLOCKWISE_180;
    }

    // ---------- Planta

    private static int snap(double v) { return Math.floorDiv((int) Math.round(v), 16) * 16 + 8; }

    private Site site(String id, String structure, Clan c, double x, double z, double tx, double tz, int hx, int hz) {
        int sx = snap(x), sz = snap(z);
        Site s = new Site(id, structure, c, sx, sz, facing(tx - sx, tz - sz), hx, hz);
        sites.add(s);
        return s;
    }

    private void plan(Random r) {
        sites.add(new Site("maiden_court", "maiden_court", null, cx, cz, Rotation.values()[r.nextInt(4)], 52, 53));
        Site court = sites.getFirst();
        // Anel em volta da Corte
        List<double[]> circle = new ArrayList<>();
        for (int i = 0; i <= 40; i++) circle.add(polar(i * Math.PI / 20, RING));
        roads.add(new Road(circle, true));
        double[] gate = court.local(0, 56);
        roads.add(new Road(line(gate, polar(angle(gate[0], gate[1]), RING), 0, r), true));

        double[][] plaza = new double[5][];
        for (int i = 0; i < 5; i++) {
            double a = regionAngle(i);
            Clan c = order[i];
            double[] p = polar(a, SEAT);
            Site seat = site("residence_" + c.id, "residence_" + c.id, c, p[0], p[1], cx, cz, 25, 27);
            plaza[i] = seat.local(0, 46);
            roads.add(new Road(line(plaza[i], seat.local(0, 27), 0, r), true));
            double[] start = polar(a, RING);
            Road radial = new Road(line(start, plaza[i], 13, r), true);
            roads.add(radial);
            posts.add(post(start, 5)); posts.add(post(plaza[i], 6));
            // Pousada no meio do caminho
            double[] m = radial.points.get(radial.points.size() * 6 / 10), n = radial.points.get(radial.points.size() * 6 / 10 + 1);
            rest("rest_road_" + c.id, c, m, n, r.nextBoolean() ? 1 : -1);
        }
        // Estrada circular ligando as praças
        for (int i = 0; i < 5; i++) {
            double[] a = plaza[i], b = plaza[(i + 1) % 5];
            double a0 = angle(a[0], a[1]), a1 = angle(b[0], b[1]), d0 = radius(a[0], a[1]), d1 = radius(b[0], b[1]);
            while (a1 < a0) a1 += Math.PI * 2;
            List<double[]> l = new ArrayList<>();
            double w = r.nextDouble() * 6;
            for (int k = 0; k <= 36; k++) {
                double t = k / 36.0, e = Math.sin(t * Math.PI);
                l.add(polar(a0 + (a1 - a0) * t, d0 + (d1 - d0) * t + e * (14 * Math.sin(t * 9 + w) - 6)));
            }
            Road ring = new Road(l, true);
            roads.add(ring);
            rest("rest_ring_" + order[i].id, order[i], l.get(9), l.get(10), 1);
        }
        // Marcos de cada região
        for (int i = 0; i < 5; i++) {
            Clan c = order[i];
            place(i, c, "wayside_shrine", 405, -21, 10, 12);
            switch (c) {
                case KOU -> { place(i, c, "farmstead", 775, -17, 24, 22); place(i, c, "qixi_tower", 790, 16, 15, 15); }
                case SHU -> { place(i, c, "southern_village", 800, -17, 36, 36); place(i, c, "lion_arena", 800, 17, 24, 28); place(i, c, "shu_storehouse", 410, 21, 13, 13); }
                case KIN -> { place(i, c, "peony_stage", 780, -16, 20, 24); place(i, c, "tea_house", 415, 20, 14, 14); }
                case RAN -> { place(i, c, "great_library", 785, 16, 18, 20); place(i, c, "tea_house", 790, -18, 14, 14); }
                case GEN -> { place(i, c, "dragon_temple", 830, -15, 24, 24); place(i, c, "cursed_shrine", 800, 18, 22, 22); }
            }
        }
        roads.forEach(this::index);
        // Atalhos: da porta de cada lugar até a estrada mais próxima
        for (Site s : sites) {
            if (s.structure.equals("maiden_court") || s.structure.startsWith("residence_")) continue;
            double[] from = s.local(0, s.hz + 1), to = nearestPoint(from[0], from[1]);
            Road spur = new Road(line(from, to, Math.min(9, Math.hypot(to[0] - from[0], to[1] - from[1]) / 14), r), false);
            roads.add(spur);
        }
        grid.clear();
        roads.forEach(this::index);
        for (Clan c : Clan.values()) houses.put(c, town(c, r));
        lamps(r);
        landmarks();
        lairs();
    }

    /** Marcos somados na 0.4. Vêm por último, com sorteio à parte, para não mudar a planta dos mundos antigos. */
    private void landmarks() {
        int from = sites.size();
        for (int i = 0; i < 5; i++) place(i, order[i], switch (order[i]) { case KOU -> "watermill"; case SHU -> "ember_springs"; case KIN -> "moon_pavilion"; case RAN -> "wisteria_treehouse"; case GEN -> "ice_lodge"; }, 675, (i % 2 == 0 ? 25 : -25), 17, 17);
        spurs(from, new Random(key ^ 0x4C616E646DL));
    }

    /** Covis dos guardiões, somados na 0.5, perto da costa. */
    private void lairs() {
        int from = sites.size();
        for (int i = 0; i < 5; i++) place(i, order[i], "lair_" + order[i].id, 872, i % 2 == 0 ? 2 : -2, 17, 17);
        spurs(from, new Random(key ^ 0x4C616972L));
    }

    private void spurs(int from, Random r) {
        List<Road> added = new ArrayList<>();
        for (Site s : sites.subList(from, sites.size())) {
            double[] a = s.local(0, s.hz + 1), b = nearestPoint(a[0], a[1]);
            added.add(new Road(line(a, b, Math.min(9, Math.hypot(b[0] - a[0], b[1] - a[1]) / 14), r), false));
        }
        roads.addAll(added);
        added.forEach(this::index);
        lamps(r, added);
    }

    private Post post(double[] p, int off) {
        double a = angle(p[0], p[1]) + Math.PI / 4;
        return new Post((int) Math.round(p[0] + Math.cos(a) * off), (int) Math.round(p[1] + Math.sin(a) * off));
    }

    private void rest(String id, Clan c, double[] m, double[] n, int side) {
        double dx = n[0] - m[0], dz = n[1] - m[1], l = Math.hypot(dx, dz);
        site(id, "rest_stop", c, m[0] - dz / l * 30 * side, m[1] + dx / l * 30 * side, m[0], m[1], 16, 16);
        posts.add(new Post((int) Math.round(m[0] + dz / l * 5 * side), (int) Math.round(m[1] - dx / l * 5 * side)));
    }

    private void place(int i, Clan c, String structure, double d, double deg, int hx, int hz) {
        double[] p = polar(regionAngle(i) + Math.toRadians(deg), d);
        // Olha para a sede do clã, de onde vem a estrada
        double[] t = polar(regionAngle(i), PLAZA);
        site(structure + "_" + c.id, structure, c, p[0], p[1], t[0], t[1], hx, hz);
    }

    /** Linha com curvas suaves, que some nas pontas para encaixar nos portões. */
    private static List<double[]> line(double[] a, double[] b, double wave, Random r) {
        double dx = b[0] - a[0], dz = b[1] - a[1], l = Math.max(0.01, Math.hypot(dx, dz)), p = r.nextDouble() * 6;
        int n = Math.max(1, (int) (l / 14));
        List<double[]> o = new ArrayList<>();
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n, w = wave * Math.sin(t * Math.PI) * Math.sin(t * l / 48 + p);
            o.add(new double[]{a[0] + dx * t - dz / l * w, a[1] + dz * t + dx / l * w});
        }
        return o;
    }

    /** Casas da vila em volta da sede, só onde nenhuma estrada passa. */
    private List<House> town(Clan c, Random r) {
        Site seat = sites.stream().filter(s -> s.structure.equals("residence_" + c.id)).findFirst().orElseThrow();
        List<double[]> slots = new ArrayList<>();
        for (int s = -1; s <= 1; s += 2) for (double z : new double[]{58, 36, 13, -10, -33}) for (double x : new double[]{41, 63}) slots.add(new double[]{x * s, z});
        for (int s = -1; s <= 1; s += 2) slots.add(new double[]{21 * s, 68});
        List<House> out = new ArrayList<>();
        Collections.shuffle(slots, r);
        slots.sort((p, q) -> Double.compare(Math.hypot(p[0], p[1] - 46), Math.hypot(q[0], q[1] - 46)));
        for (double[] s : slots) {
            if (out.size() >= 8) break;
            double[] w = seat.local(s[0], s[1]);
            if (road(w[0], w[1]) < 14) continue;
            double[] t = seat.local(0, 46);
            boolean market = out.size() < 2;
            out.add(new House((int) Math.round(w[0]), (int) Math.round(w[1]), facing(t[0] - w[0], t[1] - w[1]), market));
        }
        return out;
    }

    private void lamps(Random r) { lamps(r, roads); }

    private void lamps(Random r, List<Road> which) {
        for (Road road : which) {
            double left = 12;
            int side = 1;
            for (int i = 0; i + 1 < road.points.size(); i++) {
                double[] a = road.points.get(i), b = road.points.get(i + 1);
                double dx = b[0] - a[0], dz = b[1] - a[1], l = Math.hypot(dx, dz);
                for (; left < l; left += road.main ? 24 : 32) {
                    double t = left / l, off = road.main ? 4.4 : 3.4;
                    int x = (int) Math.round(a[0] + dx * t - dz / l * off * side), z = (int) Math.round(a[1] + dz * t + dx / l * off * side);
                    side = -side;
                    if (keepOut(x, z, 2) || road(x, z) < 3 || river(x, z) < 12) continue;
                    lamps.add(new Lamp(x, z));
                }
                left -= l;
            }
        }
        for (Lamp l : lamps) lampsByChunk.computeIfAbsent(cell(l.x >> 4, l.z >> 4), k -> new ArrayList<>()).add(l);
    }

    // ---------- Consultas

    private static long cell(int x, int z) { return (long) x << 32 | z & 0xFFFFFFFFL; }

    private void index(Road road) {
        for (int i = 0; i + 1 < road.points.size(); i++) {
            double[] a = road.points.get(i), b = road.points.get(i + 1);
            Seg s = new Seg(a[0], a[1], b[0], b[1], road.main);
            for (int gx = (int) Math.floor((Math.min(a[0], b[0]) - 48) / 64); gx <= Math.floor((Math.max(a[0], b[0]) + 48) / 64); gx++)
                for (int gz = (int) Math.floor((Math.min(a[1], b[1]) - 48) / 64); gz <= Math.floor((Math.max(a[1], b[1]) + 48) / 64); gz++)
                    grid.computeIfAbsent(cell(gx, gz), k -> new ArrayList<>()).add(s);
        }
    }

    /** Distância até a estrada mais próxima, até 48 blocos; atalhos contam como um pouco mais estreitos. */
    public double road(double x, double z) {
        double best = 48;
        for (Seg s : grid.getOrDefault(cell((int) Math.floor(x / 64), (int) Math.floor(z / 64)), List.of())) {
            double dx = s.bx - s.ax, dz = s.bz - s.az, t = Math.clamp(((x - s.ax) * dx + (z - s.az) * dz) / Math.max(1e-6, dx * dx + dz * dz), 0, 1);
            best = Math.min(best, Math.hypot(x - s.ax - dx * t, z - s.az - dz * t) + (s.main ? 0 : 0.9));
        }
        return best;
    }

    private double[] nearestPoint(double x, double z) {
        double best = Double.MAX_VALUE;
        double[] o = {cx, cz};
        for (Road road : roads) for (int i = 0; i + 1 < road.points.size(); i++) {
            double[] a = road.points.get(i), b = road.points.get(i + 1);
            double dx = b[0] - a[0], dz = b[1] - a[1], t = Math.clamp(((x - a[0]) * dx + (z - a[1]) * dz) / Math.max(1e-6, dx * dx + dz * dz), 0, 1);
            double px = a[0] + dx * t, pz = a[1] + dz * t, d = Math.hypot(x - px, z - pz);
            if (d < best) { best = d; o = new double[]{px, pz}; }
        }
        return o;
    }

    /** Dentro da área de alguma construção do reino. */
    public boolean keepOut(double x, double z, double margin) {
        for (Site s : sites) if (s.covers(x, z, margin)) return true;
        return false;
    }

    /** Longe de estradas, construções, praças e casas: lugar de mata. */
    public boolean wild(double x, double z) {
        if (road(x, z) < 7 || keepOut(x, z, 6)) return false;
        for (Clan c : order) for (House h : houses.get(c)) if (Math.abs(h.x - x) < 13 && Math.abs(h.z - z) < 13) return false;
        for (Site s : sites) if (s.structure.startsWith("residence_")) { double[] p = s.local(0, 46); if (Math.hypot(p[0] - x, p[1] - z) < 17) return false; }
        return true;
    }

    public List<Lamp> lampsIn(int chunkX, int chunkZ) { return lampsByChunk.getOrDefault(cell(chunkX, chunkZ), List.of()); }

    public Site siteAt(int chunkX, int chunkZ, String structure) {
        for (Site s : sites) if (s.chunkX() == chunkX && s.chunkZ() == chunkZ && s.structure.equals(structure)) return s;
        return null;
    }

    public Site siteNear(double x, double z, double margin) {
        for (Site s : sites) if (s.covers(x, z, margin)) return s;
        return null;
    }

    /** 1 no meio de uma construção ou estrada, 0 longe: usado para aplainar o terreno. */
    double flatten(double x, double z) {
        double f = Math.clamp(1 - (road(x, z) - 6) / 30, 0, 1);
        for (Site s : sites) {
            if (s.structure.equals("dragon_temple")) continue; // fica na montanha
            double pad = s.structure.startsWith("residence_") ? 52 : 14;
            double dx = Math.max(0, Math.abs(x - s.x) - Math.max(s.hx, s.hz) - pad), dz = Math.max(0, Math.abs(z - s.z) - Math.max(s.hx, s.hz) - pad);
            f = Math.max(f, Math.clamp(1 - Math.hypot(dx, dz) / 40, 0, 1));
        }
        return f * f * (3 - 2 * f);
    }

    // ---------- Relevo

    private static double lerp(double a, double b, double t) { return a + (b - a) * t; }
    private static double smooth(double a, double b, double v) { double t = Math.clamp((v - a) / (b - a), 0, 1); return t * t * (3 - 2 * t); }

    /** Molda um parâmetro climático do jogo (continente, erosão ou crista) conforme o desenho do reino. */
    double shape(String channel, double x, double z, double vanilla) {
        double d = radius(x, z);
        if (d > COAST + 480) return vanilla;
        double in = inland(x, z);
        double inside = 1 - smooth(210, 380, -in);
        if (inside <= 0) return vanilla;
        double target;
        switch (channel) {
            case "continents" -> target = in > 0 ? lerp(-0.13, 0.32, smooth(0, 80, in)) + vanilla * 0.04 : lerp(-0.13, -0.36, smooth(0, 70, -in));
            case "erosion" -> {
                Clan c = clanAt(x, z);
                // Entre 0,05 e 0,45 o jogo faz planícies suaves; de 0,45 a 0,55, terreno quebrado
                double base = c == null ? 0.3 : switch (c) { case KOU -> 0.3; case SHU -> 0.06; case KIN -> 0.18; case RAN -> 0.1; case GEN -> lerp(0.12, -0.55, smooth(640, 790, d)); };
                base = Math.min(0.4, base + vanilla * 0.12);
                target = lerp(base, 0.3, Math.max(flatten(x, z), 1 - smooth(20, 70, river(x, z))));
                if (in < 60) target = lerp(0.3, target, smooth(0, 60, in));
            }
            default -> {
                double land = lerp(0.42 + vanilla * 0.16, 0.44, flatten(x, z));
                target = lerp(0.0, land, smooth(4, 24, river(x, z)));
                if (in < 40) target = lerp(0.4, target, smooth(0, 40, in));
            }
        }
        return lerp(vanilla, target, inside);
    }
}
