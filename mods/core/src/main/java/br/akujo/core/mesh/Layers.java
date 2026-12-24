package br.akujo.core.mesh;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Separa caixas que terminam no mesmo plano. Duas faces na mesma profundidade disputam cada pixel e piscam;
 * aqui a caixa mais nova cresce uma fração de pixel até ninguém mais dividir o plano com ela.
 */
final class Layers {
    /** Em pixels do modelo: distância mínima entre planos e quanto cada camada cresce. */
    private static final float NEAR = .06f, STEP = .075f;
    private record Box(float[] data, Matrix4f at) {
        /** Cantos das seis faces com a caixa crescida em g. */
        Vector3f[][] faces(float g) {
            Vector3f lo = new Vector3f(Float.MAX_VALUE), hi = new Vector3f(-Float.MAX_VALUE);
            for (int o = 0; o < 192; o += 8) { Vector3f v = new Vector3f(data[o], data[o + 1], data[o + 2]).mul(16); lo.min(v); hi.max(v); }
            Vector3f[][] f = new Vector3f[6][4];
            for (int i = 0; i < 24; i++) { Vector3f v = new Vector3f(data[i * 8], data[i * 8 + 1], data[i * 8 + 2]).mul(16); f[i / 4][i % 4] = at.transformPosition(grow(v, lo, hi, g)); }
            return f;
        }
        static Vector3f grow(Vector3f v, Vector3f lo, Vector3f hi, float g) {
            return new Vector3f(v.x > (lo.x + hi.x) / 2 ? v.x + g : v.x - g, v.y > (lo.y + hi.y) / 2 ? v.y + g : v.y - g, v.z > (lo.z + hi.z) / 2 ? v.z + g : v.z - g);
        }
        void apply(float g) {
            Vector3f lo = new Vector3f(Float.MAX_VALUE), hi = new Vector3f(-Float.MAX_VALUE);
            for (int o = 0; o < 192; o += 8) { Vector3f v = new Vector3f(data[o], data[o + 1], data[o + 2]); lo.min(v); hi.max(v); }
            for (int o = 0; o < 192; o += 8) { Vector3f v = grow(new Vector3f(data[o], data[o + 1], data[o + 2]), lo, hi, g / 16); data[o] = v.x; data[o + 1] = v.y; data[o + 2] = v.z; }
        }
    }

    static void settle(Part root) {
        List<Box> todo = new ArrayList<>();
        collect(root, new Matrix4f(), todo);
        List<Vector3f[][]> done = new ArrayList<>();
        for (int n = 0; n < todo.size(); n++) {
            Box b = todo.get(n);
            Vector3f[][] pick = null;
            int best = Integer.MAX_VALUE, chosen = 0;
            for (int layer = 0; layer < 7 && best > 0; layer++) {
                Vector3f[][] f = b.faces(layer * STEP);
                int cost = 0; // vizinhas no mesmo osso andam sempre juntas e pesam mais
                for (int i = 0; i < n; i++) if (clash(f, done.get(i))) cost += todo.get(i).at == b.at ? 20 : 1;
                if (cost < best) { best = cost; pick = f; chosen = layer; }
            }
            if (chosen > 0) b.apply(chosen * STEP);
            done.add(pick);
        }
    }

    private static void collect(Part p, Matrix4f m, List<Box> out) {
        Matrix4f k = new Matrix4f(m).translate(p.px, p.py, p.pz).rotateZ(p.bz).rotateY(p.by).rotateX(p.bx);
        for (Mesh mesh : p.pending) if (mesh.data().length == 192) out.add(new Box(mesh.data(), k));
        for (Part c : p.children) collect(c, k, out);
    }

    private static Vector3f normal(Vector3f[] q) { return new Vector3f(q[1]).sub(q[0]).cross(new Vector3f(q[2]).sub(q[0])).normalize(); }

    private static boolean clash(Vector3f[][] a, Vector3f[][] b) {
        for (Vector3f[] p : a) {
            Vector3f n = normal(p);
            for (Vector3f[] q : b) {
                if (Math.abs(n.dot(normal(q))) < .9995f || Math.abs(new Vector3f(p[0]).sub(q[0]).dot(n)) > NEAR) continue;
                if (overlap(p, q)) return true;
            }
        }
        return false;
    }

    /** Eixos separadores no plano: há sobreposição se nenhum lado das duas faces as separa. */
    private static boolean overlap(Vector3f[] p, Vector3f[] q) {
        for (Vector3f[] s : new Vector3f[][]{p, q}) for (int i = 0; i < 2; i++) {
            Vector3f ax = new Vector3f(s[i + 1]).sub(s[i]); if (ax.length() < 1e-4f) return false; ax.normalize();
            float a0 = 1e9f, a1 = -1e9f, b0 = 1e9f, b1 = -1e9f;
            for (Vector3f v : p) { a0 = Math.min(a0, v.dot(ax)); a1 = Math.max(a1, v.dot(ax)); }
            for (Vector3f v : q) { b0 = Math.min(b0, v.dot(ax)); b1 = Math.max(b1, v.dot(ax)); }
            if (Math.min(a1, b1) - Math.max(a0, b0) < .12f) return false;
        }
        return true;
    }
    private Layers() {}
}
