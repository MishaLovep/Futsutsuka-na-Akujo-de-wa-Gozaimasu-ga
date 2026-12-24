package br.akujo.core.mesh;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import java.util.ArrayList;
import java.util.List;

/** Nó articulado do esqueleto: pivô, rotação (radianos) e malhas. */
public final class Part {
    public final float px, py, pz;
    public float xr, yr, zr, ox, oy, oz, scale = 1, sx = 1, sy = 1, sz = 1;
    /** Deslocamento de textura, usado para trocar de expressão. */
    public float du, dv;
    public boolean visible = true;
    /** Clareia a peça inclinando as normais; definir antes do primeiro desenho. */
    public float lift;
    /** Pose de repouso, somada à animação. */
    public float bx, by, bz;
    private Mesh mesh;
    final List<Mesh> pending = new ArrayList<>();
    public final List<Part> children = new ArrayList<>();

    public Part(double x, double y, double z) { px = (float) x; py = (float) y; pz = (float) z; }

    public Part add(Mesh m) { pending.add(m); return this; }

    public Part child(double x, double y, double z) {
        Part p = new Part(x, y, z);
        p.lift = lift;
        children.add(p);
        return p;
    }

    /** Chamar uma vez, com o modelo pronto: tira as faces que dividiriam o mesmo plano. */
    public Part settle() { Layers.settle(this); return this; }

    public void rot(double x, double y, double z) { xr = (float) x; yr = (float) y; zr = (float) z; }

    /** Soma à rotação atual, para misturar movimentos. */
    public void turn(double x, double y, double z) { xr += (float) x; yr += (float) y; zr += (float) z; }

    public void reset() {
        xr = yr = zr = ox = oy = oz = du = dv = 0;
        scale = sx = sy = sz = 1;
        children.forEach(Part::reset);
    }

    public void render(PoseStack ps, VertexConsumer vc, int light, int overlay, int color) {
        if (!visible) return;
        if (!pending.isEmpty()) {
            mesh = Mesh.merge(pending).lift(lift);
            pending.clear();
        }
        ps.pushPose();
        ps.translate((px + ox) / 16f, (py + oy) / 16f, (pz + oz) / 16f);
        if (zr + bz != 0) ps.mulPose(Axis.ZP.rotation(zr + bz));
        if (yr + by != 0) ps.mulPose(Axis.YP.rotation(yr + by));
        if (xr + bx != 0) ps.mulPose(Axis.XP.rotation(xr + bx));
        if (scale != 1 || sx != 1 || sy != 1 || sz != 1) ps.scale(scale * sx, scale * sy, scale * sz);
        if (mesh != null) mesh.render(ps.last(), vc, light, overlay, color, du, dv);
        for (Part c : children) c.render(ps, vc, light, overlay, color);
        ps.popPose();
    }
}
