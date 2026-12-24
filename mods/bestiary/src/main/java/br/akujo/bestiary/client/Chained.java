package br.akujo.bestiary.client;

import br.akujo.bestiary.AkujoBestiary;
import br.akujo.bestiary.Boss;
import br.akujo.bestiary.CelestialDragon;
import br.akujo.core.mesh.Part;
import br.akujo.core.mesh.Rig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Dragão e Rainha: cada bloco do corpo segue o anterior e se orienta sozinho. */
abstract class Chained<T extends Boss> extends EntityRenderer<T> {
    protected final Rig r;
    private final ResourceLocation tex;

    Chained(EntityRendererProvider.Context c, String n, float shadow) { super(c); r = new Rig(AkujoBestiary.id(n)); tex = AkujoBestiary.id("textures/entity/" + n + ".png"); shadowRadius = shadow; }
    @Override public ResourceLocation getTextureLocation(T e) { return tex; }
    @Override public boolean shouldRender(T e, Frustum f, double x, double y, double z) { return f.isVisible(e.getBoundingBox().inflate(16)); }

    static Vec3 at(Boss b, int i, float dt) { return b.chainO[i].lerp(b.chain[i], dt).subtract(b.getPosition(dt)); }
    static void face(PoseStack ps, Vec3 d) { ps.mulPose(Axis.YP.rotation((float) Math.atan2(d.x, d.z))); ps.mulPose(Axis.XP.rotation((float) -Math.atan2(d.y, d.horizontalDistance()))); }
    void draw(String bone, PoseStack ps, Vec3 p, Vec3 dir, float s, VertexConsumer vc, int light, int ov) { ps.pushPose(); ps.translate(p.x, p.y, p.z); face(ps, dir); ps.scale(s, s, s); r.get(bone).render(ps, vc, light, ov, -1); ps.popPose(); }

    abstract void chain(T e, float t, float dt, PoseStack ps, VertexConsumer vc, int light, int ov);

    @Override public void render(T e, float yaw, float dt, PoseStack ps, MultiBufferSource buf, int light) {
        if (e.chain[0] != null) {
            ps.pushPose();
            if (e.deathTime > 0) ps.translate(0, -Math.min(1, (e.deathTime + dt) / 18f), 0);
            r.reset();
            chain(e, e.tickCount + dt, dt, ps, buf.getBuffer(RenderType.entityCutoutNoCull(tex)), light, LivingEntityRenderer.getOverlayCoords(e, 0));
            ps.popPose();
        }
        super.render(e, yaw, dt, ps, buf, light);
    }

    private static float roar(Boss e, float dt) { float a = e.actionAge + dt; return e.action() == Boss.INTRO ? Mth.clamp((a - 22) / 8, 0, 1) * Mth.clamp((60 - a) / 8, 0, 1) : e.action() == Boss.FURY ? Mth.clamp((a - 6) / 8, 0, 1) * Mth.clamp((40 - a) / 8, 0, 1) : 0; }

    static class Dragon extends Chained<CelestialDragon> {
        Dragon(EntityRendererProvider.Context c) { super(c, "celestial_dragon", 1.6f); }

        @Override void chain(CelestialDragon e, float t, float dt, PoseStack ps, VertexConsumer vc, int light, int ov) {
            light = LightTexture.pack(Math.max(e.unsealed() ? 15 : 11, LightTexture.block(light)), LightTexture.sky(light)); // brilho próprio
            int n = e.chain.length;
            Vec3[] p = new Vec3[n];
            for (int i = 0; i < n; i++) { // ondulação que corre pelo corpo
                Vec3 side = i == 0 ? Vec3.ZERO : at(e, i - 1, dt).subtract(at(e, i, dt)).cross(new Vec3(0, 1, 0)).normalize();
                double w = Math.min(1, i / 4.0) * .5;
                p[i] = at(e, i, dt).add(side.scale(Math.sin(t * .12 - i * .55) * w)).add(0, 1.1 + Math.cos(t * .1 - i * .5) * w, 0);
            }
            for (int i = 1; i < n; i++) {
                Vec3 dir = p[i - 1].subtract(p[Math.min(n - 1, i + 1)]);
                float k = i / (n - 1f), s = i == n - 1 ? 1 : i > 13 ? 1.12f - (i - 13) * .06f : k < .3f ? .82f + k * .7f : 1.05f - (k - .3f) * .3f;
                r.get("leg" + "L").reset(); r.get("legR").reset();
                draw(i == n - 1 ? "tail" : i > 13 ? "thin" : "seg", ps, p[i], dir, s, vc, light, ov);
                if (i == 4 || i == 11) {
                    float pad = Mth.sin(t * .14f + i) * .35f;
                    for (int q = -1; q <= 1; q += 2) { Part l = r.get(q > 0 ? "legL" : "legR"); l.rot(.5 + pad * q, 0, .3 * q); r.get(q > 0 ? "clawL" : "clawR").rot(.2 - pad * q * .8, 0, 0); }
                    draw("legL", ps, p[i], dir, s, vc, light, ov); draw("legR", ps, p[i], dir, s, vc, light, ov);
                }
            }
            float a = e.actionAge + dt, q = roar(e, dt), open = Math.max(q, e.action() == CelestialDragon.BREATH ? Mth.clamp((a - 6) / 9, 0, 1) : e.action() == CelestialDragon.DIVE || e.action() == CelestialDragon.SEALS ? .7f : 0);
            r.get("jaw").rot(.06 + Math.sin(t * .06) * .04 + open * (.55 + Math.sin(t * .8) * .05), 0, 0); r.get("head").rot(-.45 * q, 0, Math.sin(t * .05) * .05);
            r.get("mane").rot(Math.sin(t * .09) * .06 - .2 * q, 0, Math.sin(t * .06) * .06); r.get("mane").scale = 1 + .15f * q;
            for (int s = -1; s <= 1; s += 2) { String x = s > 0 ? "L" : "R"; r.get("whisker" + x).rot(Math.sin(t * .09 + s) * .2, Math.sin(t * .07) * .22 * s, 0); r.get("whisk2" + x).rot(Math.sin(t * .09 + s - .9) * .3, Math.sin(t * .07 - .8) * .3 * s, 0); }
            ps.pushPose();
            ps.translate(p[0].x, p[0].y, p[0].z);
            face(ps, Vec3.directionFromRotation(Mth.lerp(dt, e.xRotO, e.getXRot()), Mth.rotLerp(dt, e.yRotO, e.getYRot())));
            ps.scale(1.25f, 1.25f, 1.25f); ps.translate(0, .1, .25);
            r.get("head").render(ps, vc, light, ov, -1);
            ps.popPose();
        }
    }

    static class Queen extends Chained<br.akujo.bestiary.KodokuQueen> {
        Queen(EntityRendererProvider.Context c) { super(c, "kodoku_queen", 1.3f); }

        @Override void chain(br.akujo.bestiary.KodokuQueen e, float t, float dt, PoseStack ps, VertexConsumer vc, int light, int ov) {
            int n = e.chain.length;
            float speed = Math.min(1, e.walkAnimation.speed(dt)), q = roar(e, dt), a = e.actionAge + dt, rear = .75f + .7f * Math.max(q, e.action() != 0 ? Mth.clamp(a / 10, 0, 1) * .6f : 0);
            Vec3[] p = new Vec3[n];
            for (int i = 0; i < n; i++) p[i] = at(e, i, dt).add(0, .55 + Math.max(0, 1 - i / 3.5) * rear + Math.sin(t * .15 - i * .7) * .05, 0); // parte da frente erguida
            for (int i = n - 1; i > 0; i--) {
                float w = Mth.sin(t * (.18f + speed * .5f) - i * .9f), lift = Math.max(0, Mth.cos(t * (.18f + speed * .5f) - i * .9f)) * (.1f + speed * .5f), s = i < 3 ? .86f : .98f - Math.max(0, i - 6) * .05f;
                for (int g = -1; g <= 1; g += 2) { String x = g > 0 ? "L" : "R"; r.get("leg" + x).rot(0, w * (.12f + speed * .4f) * g, ((i < 3 ? .55 : 0) + lift) * g); r.get("foot" + x).rot(0, 0, -lift * .6 * g); }
                draw(i == n - 1 ? "tail" : "seg", ps, p[i], p[i - 1].subtract(p[Math.min(n - 1, i + 1)]), s, vc, light, ov);
            }
            float at = e.getAttackAnim(dt), snap = e.preparation(dt)>0 ? .74f*e.preparation(dt) : at > 0 ? Mth.sin(at * Mth.PI) * .75f : Mth.sin(t * .13f) * .1f + q * .7f;
            r.get("jawL").rot(0, snap, 0); r.get("jawR").rot(0, -snap, 0); r.get("antL").rot(Math.sin(t * .11) * .2, 0, Math.sin(t * .07) * .15); r.get("antR").rot(Math.sin(t * .11 + 1) * .2, 0, -Math.sin(t * .07 + 1) * .15);
            ps.pushPose();
            ps.translate(p[0].x, p[0].y + .1, p[0].z);
            ps.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(dt, e.yHeadRotO, e.yHeadRot))); ps.mulPose(Axis.XP.rotation(Mth.lerp(dt, e.xRotO, e.getXRot()) * Mth.DEG_TO_RAD * .7f + .1f - .5f * q + Mth.sin(at * Mth.PI) * .4f));
            r.get("head").render(ps, vc, light, ov, -1);
            ps.popPose();
        }
    }
}
