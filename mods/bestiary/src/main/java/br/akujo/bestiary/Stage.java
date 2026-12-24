package br.akujo.bestiary;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.Random;

/** Constrói o cenário de cada domínio na primeira visita. O chão da luta tem o topo em Y = 64. */
final class Stage {
    private static final int VERSION = 2, F = 63;
    private final ServerLevel l; private final Random r; private final BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
    /** No mar do dragão tudo é repetido de cabeça para baixo sob a água. */
    private boolean mirror;
    private Stage(ServerLevel l, long seed) { this.l = l; r = new Random(seed); }

    static void build(ServerLevel l, Domain d) {
        BlockPos mark = new BlockPos(0, 4, VERSION);
        if (l.getBlockState(mark).is(Blocks.BEDROCK)) { l.setBlock(BlockPos.containing(Domain.CENTER), AIR, 2); return; }
        Stage s = new Stage(l, d.ordinal() * 7919L + 3);
        switch (d) { case CELESTIAL_DRAGON -> s.sea(); case YUKI_ONNA -> s.snow(); case KYUUBI -> s.gates(); case SHUTEN -> s.volcano(); case JOROGUMO -> s.silk(); case TENGU -> s.peak(); }
        l.setBlock(mark, Blocks.BEDROCK.defaultBlockState(), 2);
    }

    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static BlockState b(Block x) { return x.defaultBlockState(); }
    private static BlockState d(String n) { return BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("akujo_decor", n)).defaultBlockState(); }
    private static BlockState axis(String n, Direction.Axis a) { BlockState s = d(n); return s.hasProperty(BlockStateProperties.AXIS) ? s.setValue(BlockStateProperties.AXIS, a) : s; }
    private static BlockState leaf(BlockState s) { return s.hasProperty(LeavesBlock.PERSISTENT) ? s.setValue(LeavesBlock.PERSISTENT, true) : s; }
    private static BlockState slab(String n, SlabType t) { return d(n + "_slab").setValue(SlabBlock.TYPE, t); }
    private void set(int x, int y, int z, BlockState s) {
        l.setBlock(q.set(x, y, z), s, 18);
        if (mirror && y > F) { if (s.hasProperty(SlabBlock.TYPE)) s = s.setValue(SlabBlock.TYPE, s.getValue(SlabBlock.TYPE) == SlabType.TOP ? SlabType.BOTTOM : s.getValue(SlabBlock.TYPE) == SlabType.BOTTOM ? SlabType.TOP : SlabType.DOUBLE); if (s.hasProperty(BlockStateProperties.HANGING)) s = s.setValue(BlockStateProperties.HANGING, !s.getValue(BlockStateProperties.HANGING)); l.setBlock(q.set(x, 2 * F + 1 - y, z), s, 18); }
    }
    private boolean free(int x, int y, int z) { return l.getBlockState(q.set(x, y, z)).isAir(); }
    private static double noise(double x, double z, int s) { return Math.sin(x * .071 + s) * Math.cos(z * .083 - s * 2) + .5 * Math.sin(x * .17 + z * .13 + s * 5) + .25 * Math.cos(x * .31 - z * .27 + s); }
    private int hash(int x, int z, int n) { return Math.floorMod((x * 73428767 ^ z * 912931 ^ (x * z + 17) * 19349663) >> 7, n); }

    /** Disco com chão escolhido por coluna. */
    private interface Floor { BlockState at(int x, int z, double k); }
    private void disc(int R, int depth, Floor f) { for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) { double k = Math.hypot(x, z); if (k > R + .3) continue; BlockState s = f.at(x, z, k); if (s == null) continue; for (int y = 0; y < depth; y++) set(x, F - y, z, y == 0 ? s : f.at(x + y * 7, z, k) == null ? s : s); } }
    /** Relevo em volta da arena, que sobe para longe. */
    private void hills(int from, int to, double rise, double wave, Floor top, BlockState under) {
        for (int x = -to; x <= to; x++) for (int z = -to; z <= to; z++) { double k = Math.hypot(x, z); if (k <= from || k > to) continue; double e = Math.min(1, (k - from) / 9); int h = (int) Math.round(e * ((k - from) * rise + noise(x, z, 3) * wave)), low = Math.min(h, 0) - 4;
            for (int y = low; y <= h; y++) set(x, F + y, z, y == h ? top.at(x, z, k) : under); }
    }
    private int top(int x, int z) { for (int y = F + 50; y > F - 20; y--) if (!free(x, y, z)) return y + 1; return F + 1; }

    /** Torii em qualquer tamanho; along: o vão fica no eixo X. */
    private void torii(int cx, int cz, int y0, int half, int height, boolean along) {
        int t = Math.max(1, half / 4); BlockState red = d("lacquer_red_pillar"), dark = d("lacquer_black_planks"), beam = axis("lacquer_red_pillar", along ? Direction.Axis.X : Direction.Axis.Z);
        for (int s = -1; s <= 1; s += 2) for (int a = 0; a < t; a++) for (int c = 0; c < t; c++) for (int y = 0; y < height; y++) put(cx, cz, along, s * half + a * s, c - t / 2, y0 + y, y < Math.max(1, t) ? dark : red);
        int over = half + t + Math.max(2, half / 3);
        for (int a = -over; a <= over; a++) for (int c = 0; c < t; c++) {
            int lift = Math.abs(a) > over - Math.max(1, half / 4) ? 1 : 0;
            for (int y = 0; y < Math.max(1, t - 1) + 1; y++) put(cx, cz, along, a, c - t / 2, y0 + height + y + lift, y == Math.max(1, t - 1) ? dark : red);
            if (Math.abs(a) <= half + t + 1) put(cx, cz, along, a, c - t / 2, y0 + height - 2 - t, beam);
        }
        for (int c = 0; c < t; c++) for (int y = 0; y < 2 + t - 1; y++) put(cx, cz, along, 0, c - t / 2, y0 + height - 1 - t + y, d("golden_beam"));
    }
    private void put(int cx, int cz, boolean along, int a, int c, int y, BlockState s) { set(cx + (along ? a : c), y, cz + (along ? c : a), s); }

    private void tree(int x, int y, int z, int h, int spread, BlockState log, BlockState leaves) {
        double lean = (r.nextDouble() - .5) * .5, lz = (r.nextDouble() - .5) * .5; leaves = leaf(leaves);
        for (int i = 0; i < h; i++) set((int) Math.round(x + lean * i), y + i, (int) Math.round(z + lz * i), log);
        int tx = (int) Math.round(x + lean * h), tz = (int) Math.round(z + lz * h);
        for (int k = 0; k < 4; k++) { int ox = tx + (k == 0 ? 0 : r.nextInt(spread * 2 + 1) - spread), oz = tz + (k == 0 ? 0 : r.nextInt(spread * 2 + 1) - spread), oy = y + h - (k == 0 ? 0 : r.nextInt(3) + 1), R = spread - (k == 0 ? 0 : 1);
            for (int a = -R; a <= R; a++) for (int e = -1; e <= 1; e++) for (int c = -R; c <= R; c++) if (a * a + c * c + e * e * 4 <= R * R + 1 && r.nextInt(7) > 0 && free(ox + a, oy + e, oz + c)) set(ox + a, oy + e, oz + c, leaves); }
    }
    private void spire(int x, int z, int h, double w, BlockState a, BlockState c) { int y0 = top(x, z) - 3; double lx = (r.nextDouble() - .5) * .35, lz = (r.nextDouble() - .5) * .35; for (int y = 0; y < h; y++) { double k = w * (1 - y / (double) h); int R = (int) Math.ceil(k); for (int i = -R; i <= R; i++) for (int j = -R; j <= R; j++) if (i * i + j * j <= k * k + .4) set((int) Math.round(x + lx * y + i), y0 + y, (int) Math.round(z + lz * y + j), r.nextInt(3) == 0 ? c : a); } }
    /** Lanterna de papel que boia. */
    private void lantern(int x, int z, int w, int h) { for (int a = 0; a < w; a++) for (int c = 0; c < w; c++) { set(x + a, F + 1, z + c, d("lacquer_black_planks")); for (int y = 0; y < h; y++) set(x + a, F + 2 + y, z + c, b(Blocks.OCHRE_FROGLIGHT)); set(x + a, F + 2 + h, z + c, slab("lacquer_black", SlabType.BOTTOM)); } }

    // ---------- Mar do Firmamento
    private void sea() {
        mirror = true; int R = 92;
        for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) if (x * x + z * z <= R * R) l.setBlock(q.set(x, F, z), AkujoBestiary.MIRROR.defaultBlockState(), 18);
        torii(0, -52, F + 1, 13, 26, true); torii(-46, -14, F + 1, 9, 19, false); torii(47, -6, F + 1, 10, 21, false); torii(-34, 40, F + 1, 7, 15, true); torii(38, 41, F + 1, 8, 17, true); torii(-66, 26, F + 1, 11, 22, false); torii(30, -74, F + 1, 7, 15, true); torii(-34, -72, F + 1, 6, 13, true); torii(74, 34, F + 1, 9, 18, false);
        for (int i = 0; i < 9; i++) { double a = i * Math.PI * 2 / 9 + .3; lantern((int) (Math.cos(a) * 43), (int) (Math.sin(a) * 43), i % 3 == 0 ? 3 : 2, i % 3 == 0 ? 4 : 3); }
        for (int i = 0; i < 90; i++) { double a = r.nextDouble() * 6.283, k = 50 + r.nextDouble() * 40; int x = (int) (Math.cos(a) * k), z = (int) (Math.sin(a) * k); if (free(x, F + 1, z)) lantern(x, z, 1, 1 + r.nextInt(2)); }
    }

    // ---------- Vale do Silêncio Branco
    private void snow() {
        disc(29, 3, (x, z, k) -> Math.abs(k - 28) < .8 ? b(Blocks.BLUE_ICE) : Math.abs(k - 13) < .6 || k < 4 && Math.abs(k - 3) < .6 ? b(Blocks.LIGHT_BLUE_CONCRETE) : noise(x * 1.7, z * 1.7, 2) > .8 ? b(Blocks.PACKED_ICE) : noise(x * 1.7, z * 1.7, 2) > .62 ? b(Blocks.WHITE_CONCRETE) : b(Blocks.SNOW_BLOCK));
        for (int i = 0; i < 6; i++) { double a = i * Math.PI / 3; for (int k = 4; k < 13; k++) set((int) Math.round(Math.cos(a) * k), F, (int) Math.round(Math.sin(a) * k), b(Blocks.LIGHT_BLUE_CONCRETE)); }
        hills(29, 74, .22, 4.5, (x, z, k) -> hash(x, z, 9) == 0 ? b(Blocks.PACKED_ICE) : b(Blocks.SNOW_BLOCK), b(Blocks.PACKED_ICE));
        for (int i = 0; i < 26; i++) { double a = i * Math.PI * 2 / 26 + r.nextDouble() * .1, k = 33 + r.nextInt(9); if (Math.abs(Math.sin(a) - 1) < .02) continue; spire((int) (Math.cos(a) * k), (int) (Math.sin(a) * k), 9 + r.nextInt(18), 1.6 + r.nextDouble() * 1.8, b(Blocks.PACKED_ICE), b(Blocks.BLUE_ICE)); }
        for (int i = 0; i < 26; i++) { double a = r.nextDouble() * 6.283, k = 44 + r.nextInt(24); int x = (int) (Math.cos(a) * k), z = (int) (Math.sin(a) * k); tree(x, top(x, z), z, 7 + r.nextInt(6), 3, b(Blocks.STRIPPED_BIRCH_LOG), i % 3 == 0 ? b(Blocks.LIGHT_BLUE_STAINED_GLASS) : d("plum_leaves")); }
        torii(0, -31, F + 1, 7, 14, true); for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 4; i++) { set(5 * s, F + 1, -27 - i * 4 + 4, d("stone_lantern")); set(20 * s, F + 1, -18 + i * 12, b(Blocks.SOUL_LANTERN)); }
    }

    // ---------- Colina dos Mil Portões
    private void gates() {
        disc(28, 3, (x, z, k) -> Math.abs(k - 27) < .8 || Math.abs(k - 10) < .6 ? d("dark_paving") : k < 3.4 ? d("carved_cloud_stone") : k > 10 && (Math.abs(x) <= 1 || Math.abs(z) <= 1 || Math.abs(Math.abs(x) - Math.abs(z)) <= 1) || k < 10 && hash(x, z, 4) > 0 ? d("paving_stone") : noise(x * 1.8, z * 1.8, 7) > .7 ? b(Blocks.MOSS_BLOCK) : hash(x, z, 5) == 0 ? b(Blocks.COARSE_DIRT) : b(Blocks.PODZOL));
        hills(28, 76, .26, 5, (x, z, k) -> hash(x, z, 6) == 0 ? b(Blocks.PODZOL) : b(Blocks.GRASS_BLOCK), b(Blocks.DIRT));
        for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4; boolean x = Math.abs(Math.cos(a)) > .8, z = Math.abs(Math.sin(a)) > .8; for (int k = 0; k < 9; k++) { int R = 30 + k * 5, cx = (int) Math.round(Math.cos(a) * R), cz = (int) Math.round(Math.sin(a) * R); if (x || z) torii(cx, cz, top(cx, cz) - 1, 4, 8, z); else if (k % 2 == 0) torii(cx, cz, top(cx, cz) - 1, 3, 7, i % 4 == 1); } }
        for (int i = 0; i < 48; i++) { double a = r.nextDouble() * 6.283, k = 33 + r.nextInt(40); if (Math.abs(Math.sin(a * 2)) < .32 || Math.abs(Math.sin(a * 4)) < .2) continue; int x = (int) (Math.cos(a) * k), z = (int) (Math.sin(a) * k); boolean g = r.nextInt(3) > 0; tree(x, top(x, z), z, 6 + r.nextInt(5), 3 + r.nextInt(2), b(Blocks.DARK_OAK_LOG), g ? d("maple_leaves") : d("ginkgo_leaves")); }
        for (int i = 0; i < 12; i++) { double a = i * Math.PI / 6 + .26; int x = (int) Math.round(Math.cos(a) * 25.5), z = (int) Math.round(Math.sin(a) * 25.5); set(x, F + 1, z, d("stone_lantern")); }
        for (int s = -1; s <= 1; s += 2) { int x = 6 * s, z = -25; for (int y = 1; y < 4; y++) set(x, F + y, z, b(Blocks.CHISELED_STONE_BRICKS)); set(x, F + 4, z, b(Blocks.SMOOTH_QUARTZ)); set(x, F + 5, z, b(Blocks.SMOOTH_QUARTZ)); set(x, F + 6, z, b(Blocks.QUARTZ_SLAB)); set(x, F + 5, z + 1, b(Blocks.SMOOTH_QUARTZ)); set(x, F + 4, z - 1, b(Blocks.RED_WOOL)); }
    }

    // ---------- Fornalha do Rei Oni
    private void volcano() {
        disc(27, 1, (x, z, k) -> k > 25.6 ? b(Blocks.POLISHED_BLACKSTONE_BRICKS) : Math.abs(k - 12) < .6 ? b(Blocks.GILDED_BLACKSTONE) : Math.abs(noise(x * 1.45, z * 1.45, 9)) < .085 ? b(Blocks.ORANGE_STAINED_GLASS) : hash(x, z, 5) == 0 ? b(Blocks.SMOOTH_BASALT) : hash(x, z, 9) == 0 ? b(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS) : b(Blocks.BLACKSTONE));
        for (int x = -27; x <= 27; x++) for (int z = -27; z <= 27; z++) if (Math.hypot(x, z) < 27.3) { set(x, F - 1, z, l.getBlockState(q.set(x, F, z)).is(Blocks.ORANGE_STAINED_GLASS) ? b(Blocks.SHROOMLIGHT) : b(Blocks.BLACKSTONE)); set(x, F - 2, z, b(Blocks.BLACKSTONE)); }
        for (int x = -80; x <= 80; x++) for (int z = -80; z <= 80; z++) { double k = Math.hypot(x, z); if (k <= 27.3 || k > 80) continue; double h = noise(x, z, 5) * 3.4 + Math.max(0, k - 52) * .75 - 2.6; set(x, F - 3, z, b(Blocks.LAVA)); set(x, F - 4, z, b(Blocks.BLACKSTONE)); for (int y = -2; y <= h; y++) set(x, F + y, z, hash(x, z + y, 8) == 0 ? b(Blocks.SMOOTH_BASALT) : b(Blocks.BLACKSTONE)); }
        for (int i = 0; i < 22; i++) { double a = i * Math.PI * 2 / 22 + .1, k = 32 + r.nextInt(12); int x = (int) (Math.cos(a) * k), z = (int) (Math.sin(a) * k), h = 10 + r.nextInt(20), w = 1 + r.nextInt(3); for (int dx = 0; dx < w + 1; dx++) for (int dz = 0; dz < w + 1; dz++) { int t = h - r.nextInt(5); for (int y = -4; y < t; y++) set(x + dx, F + y, z + dz, y > t - 2 && r.nextInt(3) == 0 ? b(Blocks.MAGMA_BLOCK) : b(Blocks.BASALT)); } }
        torii(0, -31, F - 2, 8, 19, true); for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 3; i++) { int x = s * (10 + i * 7), z = -24 + i * i * 4; for (int y = 1; y < 9; y++) set(x, F + y, z, d("lacquer_black_pillar")); set(x, F + 9, z, b(Blocks.SHROOMLIGHT)); set(x, F + 8, z + 1, d("banner_shu")); }
        for (int i = 0; i < 10; i++) { double a = r.nextDouble() * 6.283; int x = (int) (Math.cos(a) * 25), z = (int) (Math.sin(a) * 25); set(x, F + 1, z, r.nextBoolean() ? b(Blocks.BARREL) : b(Blocks.BONE_BLOCK)); if (r.nextInt(3) == 0) set(x, F + 2, z, b(Blocks.SKELETON_SKULL)); }
    }

    // ---------- Palácio de Seda
    private void silk() {
        disc(26, 2, (x, z, k) -> k > 24.7 ? d("lacquer_black_planks") : Math.abs(k - 9) < .6 || Math.abs(k - 18) < .6 ? d("lacquer_red_planks") : Math.floorMod((int) Math.round(Math.atan2(z, x) * 16 / Math.PI), 4) == 0 && k > 9 ? b(Blocks.WHITE_TERRACOTTA) : hash(x, z, 8) == 0 ? b(Blocks.PURPLE_TERRACOTTA) : b(Blocks.DARK_OAK_PLANKS));
        hills(26, 70, .1, 3, (x, z, k) -> hash(x, z, 5) == 0 ? b(Blocks.PURPLE_TERRACOTTA) : b(Blocks.MYCELIUM), b(Blocks.DIRT));
        BlockState web = b(Blocks.WHITE_STAINED_GLASS); int n = 12; int[] px = new int[n], pz = new int[n], ph = new int[n];
        for (int i = 0; i < n; i++) { double a = i * Math.PI * 2 / n + .13; px[i] = (int) (Math.cos(a) * 32); pz[i] = (int) (Math.sin(a) * 32); ph[i] = 24 + r.nextInt(9); int y0 = top(px[i], pz[i]) - 2;
            for (int y = 0; y < ph[i]; y++) { int w = y < 4 ? 2 : 1; for (int dx = -w; dx <= w; dx++) for (int dz = -w; dz <= w; dz++) if (Math.abs(dx) + Math.abs(dz) <= w) set(px[i] + dx, y0 + y, pz[i] + dz, d("plum_log") == null || d("plum_log").isAir() ? b(Blocks.DARK_OAK_LOG) : b(Blocks.DARK_OAK_LOG)); }
            for (int k = 0; k < 90; k++) { int dx = r.nextInt(11) - 5, dz = r.nextInt(11) - 5, dy = r.nextInt(5) - 2; if (dx * dx + dz * dz < 27) set(px[i] + dx, y0 + ph[i] + dy, pz[i] + dz, leaf(d(i % 2 == 0 ? "plum_leaves" : "wisteria_leaves"))); } }
        for (int i = 0; i < n; i++) { // teia: raios até o alto do centro e anéis entre eles
            int j = (i + 1) % n; line(px[i], F + 23, pz[i], 0, F + 36, 0, web);
            for (int k = 1; k < 5; k++) { double t = k / 5.; line((int) (px[i] * t), (int) (F + 36 - 13 * t), (int) (pz[i] * t), (int) (px[j] * t), (int) (F + 36 - 13 * t), (int) (pz[j] * t), web); } }
        for (int i = 0; i < 16; i++) { double a = r.nextDouble() * 6.283, k = 6 + r.nextInt(18); int x = (int) (Math.cos(a) * k), z = (int) (Math.sin(a) * k), y = F + 17 + r.nextInt(7); for (int u = y + 3; u < F + 36 - k * .4; u++) set(x, u, z, b(Blocks.CHAIN)); if (i % 3 == 0) { for (int e = 0; e < 3; e++) set(x, y + e, z, b(Blocks.OCHRE_FROGLIGHT)); set(x, y - 1, z, b(Blocks.RED_WOOL)); set(x, y + 3, z, b(Blocks.RED_WOOL)); } else for (int e = 0; e < 4; e++) { set(x, y + e, z, b(Blocks.WHITE_WOOL)); if (e > 0 && e < 3) for (Direction g : Direction.Plane.HORIZONTAL) set(x + g.getStepX(), y + e, z + g.getStepZ(), b(Blocks.WHITE_WOOL)); } }
        for (int i = 0; i < 10; i++) { double a = i * Math.PI / 5 + .3; int x = (int) Math.round(Math.cos(a) * 23.5), z = (int) Math.round(Math.sin(a) * 23.5); set(x, F + 1, z, d("floor_lamp")); }
        for (int x = -4; x <= 4; x++) for (int y = 1; y < 7; y++) set(x, F + y, -25, Math.abs(x) == 4 ? d("lacquer_red_pillar") : y == 6 ? d("golden_beam") : b(Blocks.RED_WOOL));
    }
    private void line(int x0, int y0, int z0, int x1, int y1, int z1, BlockState s) { int n = Math.max(1, Math.max(Math.abs(x1 - x0), Math.max(Math.abs(y1 - y0), Math.abs(z1 - z0)))); for (int i = 0; i <= n; i++) { int x = x0 + Math.round((x1 - x0) * i / (float) n), y = y0 + Math.round((y1 - y0) * i / (float) n), z = z0 + Math.round((z1 - z0) * i / (float) n); if (free(x, y, z)) set(x, y, z, s); } }

    // ---------- Pico das Tempestades
    private void peak() {
        disc(27, 1, (x, z, k) -> k > 25.5 ? b(Blocks.STONE_BRICKS) : Math.abs(k - 14) < .6 ? d("carved_cloud_stone") : Math.abs(Math.sin(Math.atan2(z, x) * 1.5 + k * .16)) < .09 && k > 4 ? b(Blocks.PURPUR_BLOCK) : hash(x, z, 6) == 0 ? b(Blocks.MOSSY_STONE_BRICKS) : hash(x, z, 9) == 0 ? b(Blocks.ANDESITE) : d("paving_stone"));
        for (int x = -30; x <= 30; x++) for (int z = -30; z <= 30; z++) { double k = Math.hypot(x, z); int depth = (int) (44 - k * 1.35 + noise(x * 2, z * 2, 4) * 4); if (k < 28.5) for (int y = 1; y < depth; y++) set(x, F - y, z, hash(x + y, z, 7) == 0 ? b(Blocks.ANDESITE) : b(Blocks.STONE)); }
        for (int i = 0; i < 17; i++) { // ilhas que flutuam
            double a = i * 2.399, k = 40 + i * 2.6; int cx = (int) (Math.cos(a) * k), cz = (int) (Math.sin(a) * k), cy = F - 8 + r.nextInt(26), R = 4 + r.nextInt(6);
            for (int x = -R; x <= R; x++) for (int z = -R; z <= R; z++) { double e = Math.hypot(x, z) + noise(x * 5 + i, z * 5, i) * .8; if (e > R) continue; int dep = (int) ((R - e) * 1.7) + 1; for (int y = 0; y < dep; y++) set(cx + x, cy - y, cz + z, y == 0 ? b(Blocks.GRASS_BLOCK) : y < 2 ? b(Blocks.DIRT) : b(Blocks.STONE)); }
            if (i % 4 == 0) torii(cx, cz, cy + 1, 3, 7, r.nextBoolean()); else tree(cx, cy + 1, cz, 6 + r.nextInt(6), 3, b(Blocks.SPRUCE_LOG), i % 3 == 0 ? d("wisteria_leaves") : b(Blocks.SPRUCE_LEAVES)); }
        torii(0, -28, F + 1, 7, 15, true);
        for (int i = 0; i < 10; i++) { double a = i * Math.PI / 5 + .31; int x = (int) Math.round(Math.cos(a) * 26), z = (int) Math.round(Math.sin(a) * 26); for (int y = 1; y < 8; y++) set(x, F + y, z, d("lacquer_black_pillar")); set(x, F + 8, z, d("golden_beam")); if (i % 2 == 0) set(x, F + 7, z + (z < 0 ? 1 : -1), d("banner_ran")); }
    }
}
