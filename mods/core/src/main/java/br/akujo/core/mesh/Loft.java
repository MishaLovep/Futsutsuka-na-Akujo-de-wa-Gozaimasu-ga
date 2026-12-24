package br.akujo.core.mesh;

import java.util.ArrayList;
import java.util.List;

/** Superfície gerada por anéis empilhados de cima para baixo; cada anel é uma superelipse (2 = elipse, 5 = quase quadrado). */
public final class Loft {
    private record Ring(float y, float hw, float hd, float cx, float cz, float pow) {}

    private final List<Ring> rings = new ArrayList<>();
    private int seg = 16;
    private float a0 = 0, a1 = 1, pow = 3, u0, v0, u1 = 1, v1 = 1;
    private boolean byLength;

    public static Loft of() { return new Loft(); }
    public Loft seg(int s) { seg = s; return this; }
    public Loft pow(double p) { pow = (float) p; return this; }
    /** Limita a volta: 0 é a nuca, 0.5 a frente, 0.25 o lado direito do personagem. */
    public Loft arc(double from, double to) { a0 = (float) from; a1 = (float) to; return this; }
    /** Região da textura, em frações de 0 a 1. */
    public Loft uv(float[] r) { u0 = r[0]; v0 = r[1]; u1 = r[2]; v1 = r[3]; return this; }
    /** Distribui V pelo comprimento do perfil, e não pela altura. */
    public Loft byLength() { byLength = true; return this; }
    public Loft ring(double y, double hw, double hd) { return ring(y, hw, hd, 0, 0); }
    public Loft ring(double y, double hw, double hd, double cx, double cz) {
        rings.add(new Ring((float) y, (float) hw, (float) hd, (float) cx, (float) cz, pow));
        return this;
    }

    private static float[] point(Ring r, double u) {
        double a = u * Math.PI * 2, s = -Math.sin(a), c = -Math.cos(a);
        double e = 2.0 / r.pow;
        return new float[]{(float) (r.cx + r.hw * Math.signum(s) * Math.pow(Math.abs(s), e)), r.y,
                (float) (r.cz + r.hd * Math.signum(c) * Math.pow(Math.abs(c), e))};
    }

    private static float dist(float[] a, float[] b) {
        float x = a[0] - b[0], y = a[1] - b[1], z = a[2] - b[2];
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    public Mesh build() {
        Ring big = rings.getFirst();
        for (Ring r : rings) if (r.hw + r.hd > big.hw + big.hd) big = r;
        // U acompanha o comprimento de arco do maior anel, para a textura não esticar nos cantos.
        float[] len = new float[seg + 1];
        float[] prev = point(big, a0);
        for (int s = 1; s <= seg; s++) {
            for (int k = 1; k <= 6; k++) {
                float[] q = point(big, a0 + (a1 - a0) * (s - 1 + k / 6f) / seg);
                len[s] += dist(prev, q);
                prev = q;
            }
            len[s] += len[s - 1];
        }
        int n = rings.size();
        float[] v = new float[n];
        for (int r = 1; r < n; r++) {
            Ring a = rings.get(r - 1), b = rings.get(r);
            v[r] = v[r - 1] + (byLength ? (float) Math.hypot(a.y - b.y, Math.max(a.hw - b.hw, 0) + Math.max(b.hw - a.hw, 0)) : Math.abs(a.y - b.y));
        }
        float total = Math.max(v[n - 1], 1e-4f);
        float[][][] g = new float[n][seg + 1][];
        for (int r = 0; r < n; r++)
            for (int s = 0; s <= seg; s++) {
                float[] p = point(rings.get(r), a0 + (a1 - a0) * s / seg);
                g[r][s] = new float[]{p[0], p[1], p[2], u0 + (u1 - u0) * len[s] / len[seg], v0 + (v1 - v0) * v[r] / total};
            }
        return Mesh.grid(g, a1 - a0 >= 0.999f);
    }

    public static Mesh ellipsoid(double x, double y, double z, double rx, double ry, double rz, float[] uv) {
        Loft l = of().seg(10).pow(2).uv(uv);
        for (int i = 0; i <= 6; i++) {
            double a = Math.PI * i / 6;
            l.ring(y + Math.cos(a) * ry, Math.sin(a) * rx + 0.001, Math.sin(a) * rz + 0.001, x, z);
        }
        return l.build();
    }
}
