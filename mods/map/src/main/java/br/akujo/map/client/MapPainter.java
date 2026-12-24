package br.akujo.map.client;

import br.akujo.core.Clan;
import br.akujo.map.AkujoMap;
import br.akujo.map.Explored;
import br.akujo.realm.Realm;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.Random;

/** Pinta o reino em pergaminho, com tinta e aguada, e a névoa do que ainda não foi visto. */
final class MapPainter {
    static final int N = 440;
    /** Blocos por ponto do desenho. */
    static final double STEP = Explored.CELL * Explored.SIZE / (double) N;
    static final ResourceLocation MAP = AkujoMap.id("dynamic/realm"), FOG = AkujoMap.id("dynamic/fog");
    static boolean fogDirty = true;
    private static long painted = -1;
    private static DynamicTexture fog;
    private static final int INK = 0x4A2E1C;

    static void ensure(Realm r) {
        if (painted != r.key) { paint(r); painted = r.key; fogDirty = true; }
        if (fogDirty) { fog(); fogDirty = false; }
    }

    private static double hash(int x, int y) { long h = x * 374761393L + y * 668265263L; h = (h ^ h >> 13) * 1274126177L; return ((h ^ h >> 16) & 0xFFFF) / 65535.0; }
    /** Ruído suave de valor. */
    private static double noise(double x, double y) {
        int i = (int) Math.floor(x), j = (int) Math.floor(y);
        double u = x - i, v = y - j;
        u = u * u * (3 - 2 * u); v = v * v * (3 - 2 * v);
        return (hash(i, j) * (1 - u) + hash(i + 1, j) * u) * (1 - v) + (hash(i, j + 1) * (1 - u) + hash(i + 1, j + 1) * u) * v;
    }

    private static int mix(int a, int b, double t) {
        int o = 0;
        for (int s = 0; s <= 16; s += 8) o |= (int) Math.clamp((a >> s & 255) + ((b >> s & 255) - (a >> s & 255)) * t, 0, 255) << s;
        return o;
    }
    private static int abgr(int rgb, int a) { return a << 24 | (rgb & 255) << 16 | rgb & 0xFF00 | rgb >> 16 & 255; }

    private static final int[] TINT = {0xE8BE4A, 0xD0583A, 0xF0C8CC, 0x7E92C8, 0xB8C8D8};

    private static int[] px;
    private static void dot(int x, int y, int c, double a) { if (x >= 0 && y >= 0 && x < N && y < N) px[y * N + x] = mix(px[y * N + x], c, a); }
    private static void line(double x0, double y0, double x1, double y1, int c, double a) { int n = (int) Math.max(1, Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0))); for (int i = 0; i <= n; i++) dot((int) Math.round(x0 + (x1 - x0) * i / n), (int) Math.round(y0 + (y1 - y0) * i / n), c, a); }

    private static void paint(Realm r) {
        px = new int[N * N];
        for (int j = 0; j < N; j++) for (int i = 0; i < N; i++) {
            double x = r.cx + (i - N / 2.0) * STEP, z = r.cz + (j - N / 2.0) * STEP, in = r.inland(x, z);
            int c = mix(0xF0DEB4, 0xD8BC84, noise(i / 38.0, j / 38.0) * .6 + noise(i / 7.0, j / 7.0) * .22 + hash(i, j) * .12);
            if (in > 0) {
                Clan k = r.clanAt(x, z);
                double grain = noise(i / 9.0 + 50, j / 9.0) * .35 + ((i + j) % 2 == 0 ? .05 : 0);
                c = mix(c, k == null ? 0xE0A0C0 : TINT[k.ordinal()], .38 + grain * .5);
                c = mix(c, 0x6A4A2A, Math.clamp(.35 - in / 90, 0, .35)); // sombra junto ao litoral
                double w = r.river(x, z);
                if (w < 11 && in > 6) c = mix(c, 0x4A7A9A, .85); else if (w < 16 && in > 6) c = mix(c, INK, .45);
            } else {
                double wave = Math.sin(-in / 9.5 + noise(i / 14.0, j / 14.0) * 1.6);
                c = mix(c, 0x6A9AA8, .34 + (in > -90 ? .16 : 0));
                if (in > -150 && wave > .86) c = mix(c, 0x3A6A80, .55 * (1 + in / 150));
            }
            if (Math.abs(in) < 4) c = mix(c, INK, .9);
            px[j * N + i] = c;
        }
        Random q = new Random(r.key);
        // Relevo e mata em pequenos sinais de nanquim
        for (int n = 0; n < 2600; n++) {
            int i = q.nextInt(N), j = q.nextInt(N);
            double x = r.cx + (i - N / 2.0) * STEP, z = r.cz + (j - N / 2.0) * STEP, in = r.inland(x, z);
            if (in < 40) { if (in < -120 && q.nextInt(14) == 0) for (int k = 0; k < 7; k++) dot(i + k, j - (k == 1 || k == 2 || k == 4 || k == 5 ? 1 : 0), 0x3A6A80, .6); continue; }
            if (r.river(x, z) < 34 || r.road(x, z) < 26 || r.keepOut(x, z, 26)) continue;
            Clan k = r.clanAt(x, z);
            if (k == null) { if (q.nextInt(3) == 0) tree(i, j, 0xD87AA0, 2); continue; }
            switch (k) {
                case KOU -> { if (q.nextBoolean()) for (int s = 0; s < 3; s++) line(i + s * 2, j, i + s * 2 + 1, j - 3, 0x9A6A1A, .7); else if (q.nextInt(5) == 0) tree(i, j, 0xD8982A, 2); }
                case SHU -> tree(i, j, q.nextBoolean() ? 0xB83A22 : 0xD8642A, 3);
                case KIN -> { if (q.nextInt(3) == 0) tree(i, j, 0xE88AA8, 2); else if (q.nextInt(4) == 0) { line(i - 3, j, i, j - 2, 0x9A8A5A, .6); line(i, j - 2, i + 4, j, 0x9A8A5A, .6); } }
                case RAN -> tree(i, j, q.nextInt(3) == 0 ? 0x4A7A5A : 0x7A5AB0, 3);
                case GEN -> {
                    if (r.radius(x, z) > 650 && q.nextInt(3) > 0) {
                        int h = 5 + q.nextInt(6);
                        for (int s = 0; s <= h; s++) { line(i - s, j - h + s, i + s * .2, j - h + s, 0xF4F6FA, .7); line(i + s * .2, j - h + s, i + s, j - h + s, 0x6A7488, .75); }
                        line(i - h, j, i, j - h, INK, .9); line(i, j - h, i + h, j, INK, .9);
                    } else if (q.nextInt(3) == 0) { for (int s = 0; s < 4; s++) line(i - s / 2.0, j - 4 + s, i + s / 2.0, j - 4 + s, 0x3A5058, .8); }
                }
            }
        }
        // Estradas tracejadas
        for (Realm.Road road : r.roads) {
            double run = 0;
            for (int s = 0; s + 1 < road.points().size(); s++) {
                double[] a = road.points().get(s), b = road.points().get(s + 1);
                double l = Math.hypot(b[0] - a[0], b[1] - a[1]) / STEP;
                for (double t = 0; t < l; t += .5, run += .5) {
                    if (!road.main() && run % 5 > 3) continue;
                    double i = (a[0] + (b[0] - a[0]) * t / l - r.cx) / STEP + N / 2.0, j = (a[1] + (b[1] - a[1]) * t / l - r.cz) / STEP + N / 2.0;
                    dot((int) i, (int) j, 0x7A3A1A, .9);
                    if (road.main()) { dot((int) i + 1, (int) j, 0xF0DCA8, .75); dot((int) i, (int) j + 1, 0x7A3A1A, .5); }
                }
            }
        }
        // Rosa dos ventos
        int ox = N - 38, oy = N - 38;
        for (int d = 0; d < 8; d++) {
            double a = d * Math.PI / 4, l = d % 2 == 0 ? 24 : 13;
            for (int s = 0; s < l; s++) { double w = (l - s) / l * 3.4; for (double v = -w; v <= w; v += .5) dot((int) (ox + Math.sin(a) * s + Math.cos(a) * v), (int) (oy - Math.cos(a) * s + Math.sin(a) * v), v < 0 ? 0xB03A2A : 0x4A2E1C, .85); }
        }
        NativeImage im = new NativeImage(N, N, false);
        for (int j = 0; j < N; j++) for (int i = 0; i < N; i++) im.setPixelRGBA(i, j, abgr(px[j * N + i], 255));
        px = null;
        Minecraft.getInstance().getTextureManager().register(MAP, new DynamicTexture(im));
    }

    private static void tree(int i, int j, int c, int s) {
        dot(i, j, INK, .8); dot(i, j - 1, INK, .6);
        for (int y = -s; y <= 0; y++) for (int x = -s; x <= s; x++) if (x * x + y * y * 1.6 <= s * s) dot(i + x, j - 2 + y, mix(c, 0x201018, y == 0 ? .3 : x < 0 && y < -1 ? -.25 : 0), .85);
    }

    /** O desconhecido é pergaminho coberto de nuvens; a borda é irregular, como tinta secando. */
    private static void fog() {
        byte[] c = AkujoMapClient.state.cells();
        if (fog == null) { fog = new DynamicTexture(N, N, false); Minecraft.getInstance().getTextureManager().register(FOG, fog); }
        NativeImage im = fog.getPixels();
        double k = Explored.SIZE / (double) N;
        for (int j = 0; j < N; j++) for (int i = 0; i < N; i++) {
            double gx = i * k - .5, gz = j * k - .5;
            int x = (int) Math.floor(gx), z = (int) Math.floor(gz);
            double u = gx - x, v = gz - z, e = ((Explored.get(c, x, z) ? 1 - u : 0) + (Explored.get(c, x + 1, z) ? u : 0)) * (1 - v) + ((Explored.get(c, x, z + 1) ? 1 - u : 0) + (Explored.get(c, x + 1, z + 1) ? u : 0)) * v;
            e += (noise(i / 6.0, j / 6.0) - .5) * .55 * (e > 0 && e < 1 ? 1 : 0);
            double cloud = noise(i / 26.0, j / 15.0) * .65 + noise(i / 9.0, j / 6.0) * .35;
            int col = mix(0xE4CC98, 0xC8A870, cloud);
            double edge = Math.abs(cloud - .52);
            if (edge < .012) col = mix(col, 0x8A6238, .55);
            int a = e > .62 ? 0 : e > .5 ? 150 : 255;
            if (e > .4 && e <= .5) col = mix(col, 0x7A5228, .6);
            im.setPixelRGBA(i, j, abgr(col, a));
        }
        fog.upload();
    }

    private MapPainter() {}
}
