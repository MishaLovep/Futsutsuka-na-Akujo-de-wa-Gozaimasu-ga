package br.akujo.core.mesh;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.List;

/**
 * Malha com normais suaves. É o que permite aos personagens terem contornos arredondados,
 * em vez dos cubos do modelo padrão do jogo. Unidades: 1/16 de bloco, com Y para cima e a frente em +Z.
 */
public final class Mesh {
    /** Por vértice: x y z u v nx ny nz. Quatro vértices por face. */
    private final float[] d;

    private Mesh(float[] d) { this.d = d; }

    /** Constrói a partir de uma grade [linha][coluna]{x,y,z,u,v}. Os extremos coincidentes compartilham a normal. */
    static Mesh grid(float[][][] p, boolean closed) {
        int rows = p.length, cols = p[0].length;
        float[][][] n = new float[rows][cols][];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                int cp = c + 1, cm = c - 1;
                if (closed) { if (cp >= cols) cp = 1; if (cm < 0) cm = cols - 2; }
                else { cp = Math.min(cp, cols - 1); cm = Math.max(cm, 0); }
                float[] a = p[r][cm], b = p[r][cp], u = p[Math.max(0, r - 1)][c], w = p[Math.min(rows - 1, r + 1)][c];
                float ax = b[0] - a[0], ay = b[1] - a[1], az = b[2] - a[2], bx = w[0] - u[0], by = w[1] - u[1], bz = w[2] - u[2];
                float x = by * az - bz * ay, y = bz * ax - bx * az, z = bx * ay - by * ax;
                float l = (float) Math.sqrt(x * x + y * y + z * z);
                if (l < 1e-6f) { x = 0; y = r == 0 ? 1 : -1; z = 0; l = 1; }
                n[r][c] = new float[]{x / l, y / l, z / l};
            }
        float[] out = new float[(rows - 1) * (cols - 1) * 32];
        int i = 0;
        int[][] corner = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
        for (int r = 0; r < rows - 1; r++)
            for (int c = 0; c < cols - 1; c++)
                for (int[] k : corner) {
                    float[] v = p[r + k[0]][c + k[1]], m = n[r + k[0]][c + k[1]];
                    out[i++] = v[0] / 16f; out[i++] = v[1] / 16f; out[i++] = v[2] / 16f; out[i++] = v[3]; out[i++] = v[4];
                    out[i++] = m[0]; out[i++] = m[1]; out[i++] = m[2];
                }
        return new Mesh(out);
    }

    /** Inclina as normais para cima: a luz do jogo escurece demais superfícies voltadas para a frente. */
    Mesh lift(float k) {
        if (k == 0) return this;
        for (int i = 0; i < d.length; i += 8) {
            float x = d[i + 5], y = d[i + 6] + k, z = d[i + 7], l = Math.max(1e-4f, (float) Math.sqrt(x * x + y * y + z * z));
            d[i + 5] = x / l; d[i + 6] = y / l; d[i + 7] = z / l;
        }
        return this;
    }

    public static Mesh merge(List<Mesh> ms) {
        float[] o = new float[ms.stream().mapToInt(m -> m.d.length).sum()];
        int i = 0;
        for (Mesh m : ms) { System.arraycopy(m.d, 0, o, i, m.d.length); i += m.d.length; }
        return new Mesh(o);
    }

    public void render(PoseStack.Pose pose, VertexConsumer vc, int light, int overlay, int color, float du, float dv) {
        for (int i = 0; i < d.length; i += 8)
            vc.addVertex(pose, d[i], d[i + 1], d[i + 2]).setColor(color).setUv(d[i + 3] + du, d[i + 4] + dv)
                    .setOverlay(overlay).setLight(light).setNormal(pose, d[i + 5], d[i + 6], d[i + 7]);
    }
}
