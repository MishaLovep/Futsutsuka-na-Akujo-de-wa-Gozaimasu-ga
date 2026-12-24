package br.akujo.devtest;

import br.akujo.core.mesh.Mesh;
import br.akujo.core.mesh.Part;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/** Procura faces de um modelo que ocupam o mesmo plano: no jogo elas piscam. */
final class MeshAudit {
    /** Seis faces de uma caixa já posicionada. */
    private record Box(Vector3f[][] q, Vector3f[] n, String at) {
        boolean holds(Vector3f p) { for (int i = 0; i < 6; i++) if (new Vector3f(p).sub(q[i][0]).dot(n[i]) > -.02f) return false; return true; }
    }

    @SuppressWarnings("unchecked") private static void collect(Part p, Matrix4f m, List<Box> out, String at) throws Exception {
        if (!p.visible) return;
        Matrix4f k = new Matrix4f(m).translate(p.px, p.py, p.pz).rotateZ(p.bz).rotateY(p.by).rotateX(p.bx);
        var f = Part.class.getDeclaredField("pending"); f.setAccessible(true);
        var g = Part.class.getDeclaredField("mesh"); g.setAccessible(true);
        var d = Mesh.class.getDeclaredField("d"); d.setAccessible(true);
        List<Mesh> ms = new ArrayList<>((List<Mesh>) f.get(p)); if (g.get(p) != null) ms.add((Mesh) g.get(p));
        int no = 0;
        for (Mesh mesh : ms) { float[] v = (float[]) d.get(mesh);
            for (int b = 0; b + 192 <= v.length; b += 192) {
                Vector3f[][] q = new Vector3f[6][4]; Vector3f[] n = new Vector3f[6]; Vector3f c = new Vector3f();
                for (int i = 0; i < 24; i++) { int o = b + i * 8; q[i / 4][i % 4] = k.transformPosition(new Vector3f(v[o] * 16, v[o + 1] * 16, v[o + 2] * 16)); c.add(q[i / 4][i % 4]); }
                c.div(24);
                for (int i = 0; i < 6; i++) { n[i] = new Vector3f(q[i][1]).sub(q[i][0]).cross(new Vector3f(q[i][2]).sub(q[i][0])).normalize(); if (new Vector3f(q[i][0]).sub(c).dot(n[i]) < 0) n[i].negate(); }
                out.add(new Box(q, n, at + "#" + no++));
            } }
        int i = 0; for (Part ch : p.children) collect(ch, k, out, at + "/" + i++);
    }

    private static boolean inside(Vector3f p, Vector3f[] q, Vector3f n) {
        int s = 0;
        for (int i = 0; i < 4; i++) { float c = new Vector3f(q[(i + 1) % 4]).sub(q[i]).cross(new Vector3f(p).sub(q[i])).dot(n); if (Math.abs(c) < 1e-3) return false; if (c > 0) s++; else s--; }
        return Math.abs(s) == 4;
    }

    static int run(String name, List<Part> roots) {
        try {
            List<Box> all = new ArrayList<>(); int r = 0;
            for (Part p : roots) { all.clear(); collect(p, new Matrix4f(), all, "" + r++); var hits = new TreeMap<String, Integer>();
                for (int a = 0; a < all.size(); a++) for (int b = a + 1; b < all.size(); b++) { Box A = all.get(a), B = all.get(b);
                    for (int i = 0; i < 6; i++) for (int j = 0; j < 6; j++) {
                        if (Math.abs(A.n[i].dot(B.n[j])) < .9995f || Math.abs(new Vector3f(A.q[i][0]).sub(B.q[j][0]).dot(B.n[j])) > .055f) continue;
                        int seen = 0; Vector3f at = null;
                        for (int x = 0; x < 12; x++) for (int y = 0; y < 12; y++) {
                            float u = (x + .5f) / 12, w = (y + .5f) / 12;
                            Vector3f s = new Vector3f(A.q[i][0]).lerp(A.q[i][1], u).lerp(new Vector3f(A.q[i][3]).lerp(A.q[i][2], u), w);
                            if (!inside(s, B.q[j], B.n[j])) continue;
                            boolean open = false;
                            for (int k = -1; k <= 1 && !open; k += 2) { Vector3f e = new Vector3f(A.n[i]).mul(.12f * k).add(s); boolean hid = false; for (Box z : all) if (z.holds(e)) { hid = true; break; } open = !hid; }
                            if (open) { seen++; at = s; }
                        }
                        float area = new Vector3f(A.q[i][1]).sub(A.q[i][0]).length() * new Vector3f(A.q[i][2]).sub(A.q[i][1]).length() * seen / 144;
                        if (area > .35f) hits.merge(A.at + " x " + B.at + String.format(" em (%.1f %.1f %.1f)", at.x, at.y, at.z), Math.round(area * 10), Math::max);
                    } }
                if (!hits.isEmpty()) { System.out.println("[expect] malha " + name + ": " + hits.size() + " pares"); hits.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).limit(7).forEach(h -> System.out.println("[expect]    " + h.getValue() / 10f + " " + h.getKey())); }
            }
            return 0;
        } catch (Exception e) { throw new IllegalStateException(e); }
    }

    static void all() {
        for (var c : br.akujo.characters.Cast.values()) for (int v = 0; v < (c.suitor() ? 5 : 1); v++) run(c + "" + v, List.of(new br.akujo.characters.client.CharacterModel(c, v).root));
        for (String n : "trial_lion kyuubi yuki_onna shuten tengu jorogumo kodoku_queen celestial_dragon kodoku_larva cursed_rat onryo oni karakasa kappa spirit_butterfly".split(" ")) run(n, new br.akujo.core.mesh.Rig(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("akujo_bestiary", n)).roots);
        for (String n : "unicorn kirin ember_steed snow_wolf moss_stag celestial_crane".split(" ")) run(n, new br.akujo.core.mesh.Rig(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("akujo_mounts", n)).roots);
    }
    private MeshAudit() {}
}
