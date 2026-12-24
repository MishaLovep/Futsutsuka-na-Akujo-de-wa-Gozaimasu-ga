package br.akujo.core.mesh;

import java.util.ArrayList;
import java.util.List;

/** Tubo ou fita ao longo de um caminho: chifres, bigodes, caudas, laços de cabelo, faixas de seda. */
public final class Tube {
    private final List<float[]> pts = new ArrayList<>();
    private int seg = 8;
    private float[] uv = {0, 0, 1, 1};

    public static Tube of() { return new Tube(); }
    public Tube seg(int s) { seg = s; return this; }
    public Tube uv(float[] r) { uv = r; return this; }
    public Tube to(double x, double y, double z, double r) { return to(x, y, z, r, r); }
    /** rx é a largura e ry a espessura da seção. */
    public Tube to(double x, double y, double z, double rx, double ry) {
        pts.add(new float[]{(float) x, (float) y, (float) z, (float) rx, (float) ry});
        return this;
    }

    /** Suaviza o caminho com Catmull-Rom. */
    public Tube smooth(int steps) {
        List<float[]> src = new ArrayList<>(pts);
        pts.clear();
        for (int i = 0; i < src.size() - 1; i++) {
            float[] a = src.get(Math.max(0, i - 1)), b = src.get(i), c = src.get(i + 1), d = src.get(Math.min(src.size() - 1, i + 2));
            for (int k = 0; k < steps; k++) {
                float t = k / (float) steps, t2 = t * t, t3 = t2 * t;
                float[] o = new float[5];
                for (int j = 0; j < 5; j++)
                    o[j] = 0.5f * (2 * b[j] + (c[j] - a[j]) * t + (2 * a[j] - 5 * b[j] + 4 * c[j] - d[j]) * t2 + (3 * b[j] - a[j] - 3 * c[j] + d[j]) * t3);
                o[3] = Math.max(o[3], 0.01f); o[4] = Math.max(o[4], 0.01f);
                pts.add(o);
            }
        }
        pts.add(src.getLast());
        return this;
    }

    private static float[] cross(float[] a, float[] b) {
        return new float[]{a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static float[] norm(float[] a) {
        float l = (float) Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
        return l < 1e-5f ? null : new float[]{a[0] / l, a[1] / l, a[2] / l};
    }

    public Mesh build() {
        int n = pts.size();
        float[][][] g = new float[n][seg + 1][];
        float[] side = null;
        for (int i = 0; i < n; i++) {
            float[] a = pts.get(Math.max(0, i - 1)), b = pts.get(Math.min(n - 1, i + 1)), p = pts.get(i);
            float[] t = norm(new float[]{b[0] - a[0], b[1] - a[1], b[2] - a[2]});
            if (t == null) t = new float[]{0, -1, 0};
            if (side == null) {
                side = norm(cross(new float[]{0, 0, 1}, t));
                if (side == null) side = new float[]{1, 0, 0};
            } else {
                float dot = side[0] * t[0] + side[1] * t[1] + side[2] * t[2];
                float[] s2 = norm(new float[]{side[0] - t[0] * dot, side[1] - t[1] * dot, side[2] - t[2] * dot});
                if (s2 != null) side = s2;
            }
            float[] up = cross(t, side);
            for (int s = 0; s <= seg; s++) {
                double ang = Math.PI * 2 * s / seg;
                float c = (float) Math.cos(ang) * p[3], q = (float) Math.sin(ang) * p[4];
                g[i][s] = new float[]{p[0] + side[0] * c + up[0] * q, p[1] + side[1] * c + up[1] * q, p[2] + side[2] * c + up[2] * q,
                        uv[0] + (uv[2] - uv[0]) * s / seg, uv[1] + (uv[3] - uv[1]) * i / (n - 1)};
            }
        }
        return Mesh.grid(g, true);
    }
}
