package br.akujo.bestiary.client;

import br.akujo.bestiary.*;
import br.akujo.core.mesh.Mesh;
import br.akujo.core.mesh.Part;
import br.akujo.core.mesh.Tube;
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
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Renderizador comum: cuida de rotação, tombo ao morrer e cor de dano; cada criatura só define a pose. */
abstract class BeastRenderer<T extends LivingEntity> extends EntityRenderer<T> {
    private final ResourceLocation tex;
    protected final float scale;
    protected MultiBufferSource buffers;

    BeastRenderer(EntityRendererProvider.Context c, String name, float scale, float shadow) {
        super(c);
        tex = AkujoBestiary.id("textures/entity/" + name + ".png");
        this.scale = scale;
        shadowRadius = shadow;
    }

    @Override public ResourceLocation getTextureLocation(T e) { return tex; }
    protected RenderType type(T e) { return RenderType.entityCutoutNoCull(getTextureLocation(e)); }

    abstract void draw(T e, float t, float dt, float walk, float speed, float headYaw, float headPitch, PoseStack ps, VertexConsumer vc, int light, int overlay);

    @Override public void render(T e, float yaw, float dt, PoseStack ps, MultiBufferSource buf, int light) {
        float body = Mth.rotLerp(dt, e.yBodyRotO, e.yBodyRot);
        buffers = buf;
        ps.pushPose();
        if (!chained()) ps.mulPose(Axis.YP.rotationDegrees(-body));
        if (e.deathTime > 0) { float d = Math.min(1, (e.deathTime + dt) / 18f); if (chained()) ps.translate(0, -d, 0); else ps.mulPose(Axis.ZP.rotationDegrees(d * 90)); }
        ps.scale(scale, scale, scale);
        draw(e, e.tickCount + dt, dt, e.walkAnimation.position(dt), Math.min(1, e.walkAnimation.speed(dt)),
                Mth.clamp(Mth.wrapDegrees(Mth.rotLerp(dt, e.yHeadRotO, e.yHeadRot) - body), -60, 60) * Mth.DEG_TO_RAD, Mth.lerp(dt, e.xRotO, e.getXRot()) * Mth.DEG_TO_RAD,
                ps, buf.getBuffer(type(e)), light, LivingEntityRenderer.getOverlayCoords(e, 0));
        ps.popPose();
        super.render(e, yaw, dt, ps, buf, light);
    }

    /** Criaturas de corpo encadeado se orientam sozinhas, segmento por segmento. */
    protected boolean chained() { return false; }

    static Vec3 at(Boss b, int i, float dt) { return b.chainO[i].lerp(b.chain[i], dt).subtract(b.getPosition(dt)); }
    static void face(PoseStack ps, Vec3 dir) {
        ps.mulPose(Axis.YP.rotation((float) Math.atan2(dir.x, dir.z)));
        ps.mulPose(Axis.XP.rotation((float) -Math.atan2(dir.y, dir.horizontalDistance())));
    }

    static class DragonR extends BeastRenderer<CelestialDragon> {
        private static final ResourceLocation SKIN = AkujoBestiary.id("textures/entity/celestial_dragon_body.png");
        private final Beasts.Dragon m = new Beasts.Dragon();
        DragonR(EntityRendererProvider.Context c) { super(c, "celestial_dragon", 1, 1.6f); }
        @Override protected boolean chained() { return true; }
        @Override public boolean shouldRender(CelestialDragon e, Frustum f, double x, double y, double z) { return f.isVisible(e.getBoundingBox().inflate(16)); }

        @Override void draw(CelestialDragon e, float t, float dt, float walk, float speed, float hy, float hp, PoseStack ps, VertexConsumer vc, int light, int ov) {
            if (e.chain[0] == null) return;
            light = LightTexture.pack(Math.max(11, LightTexture.block(light)), LightTexture.sky(light)); // brilho próprio
            int n = e.chain.length;
            Vec3[] p = new Vec3[n];
            for (int i = 0; i < n; i++) {
                Vec3 side = i == 0 ? Vec3.ZERO : at(e, i - 1, dt).subtract(at(e, i, dt)).cross(new Vec3(0, 1, 0)).normalize();
                double w = Math.min(1, i / 4.0) * .45;
                p[i] = at(e, i, dt).add(side.scale(Math.sin(t * .12 - i * .55) * w)).add(0, 1.1 + Math.cos(t * .1 - i * .5) * w, 0);
            }
            final float S = 1.7f;
            // O corpo tem textura própria, comprida, para as escamas não esticarem
            VertexConsumer bv = buffers.getBuffer(RenderType.entityCutoutNoCull(SKIN));
            Tube body = Tube.of().seg(14);
            for (int i = 0; i < n; i++) {
                double k = i / (n - 1.0), r = 8.8 * (i == 0 ? .8 : 1) * (k < .35 ? .82 + k * .5 : 1 - Math.pow((k - .35) / .65, 1.6) * .93);
                body.to(p[i].x * 16, p[i].y * 16, p[i].z * 16, r);
            }
            Mesh mesh = body.smooth(3).build();
            mesh.render(ps.last(), bv, light, ov, -1, 0, 0);
            vc = buffers.getBuffer(type(e));
            // Crina ao longo do dorso
            for (int i = 1; i < n - 1; i++) {
                Vec3 dir = p[i - 1].subtract(p[i + 1]);
                ps.pushPose();
                ps.translate(p[i].x, p[i].y, p[i].z);
                face(ps, dir);
                ps.scale(S, S, S);
                double k = i / (n - 1.0), r = 5.2 * (k < .35 ? .82 + k * .5 : 1 - Math.pow((k - .35) / .65, 1.6) * .93);
                for (int q = 0; q < 4; q++) {
                    double z = 4 - q * 2.4;
                    Tube.of().uv(Beasts.A).seg(5).to(0, r - 1, z, 2.1, 1.1).to(Math.sin(t * .15 - i) * .6, r + 3.4, z - 3, 1.9, .9).to(Math.sin(t * .15 - i) * 1.4, r + 4.4 - k * 2, z - 8, .05).smooth(2).build().render(ps.last(), vc, light, ov, -1, 0, 0);
                }
                float paddle = Mth.sin(t * .14f + i) * .35f;
                if (i == 4) { m.foreL.rot(paddle, 0, 0); m.foreR.rot(-paddle, 0, 0); m.foreL.render(ps, vc, light, ov, -1); m.foreR.render(ps, vc, light, ov, -1); }
                if (i == 11) { ps.scale(.9f, .9f, .9f); m.legL.rot(-paddle, 0, 0); m.legR.rot(paddle, 0, 0); m.legL.render(ps, vc, light, ov, -1); m.legR.render(ps, vc, light, ov, -1); }
                if (i == n - 2) for (int q = 0; q < 7; q++) {
                    double a = q * Math.PI * 2 / 7;
                    Tube.of().uv(Beasts.A).seg(6).to(0, 0, 0, 1).to(Math.cos(a) * 4, Math.sin(a) * 4, -8, 1.8, .8).to(Math.cos(a) * 2.4, Math.sin(a) * 2.4 + Math.sin(t * .2) * 2, -20, .05).smooth(3).build().render(ps.last(), vc, light, ov, -1, 0, 0);
                }
                ps.popPose();
            }
            m.head.reset();
            boolean open = e.action() != 0;
            m.jaw.rot(open ? .5 + Math.sin(t * .5) * .06 : .08 + Math.sin(t * .06) * .05, 0, 0);
            m.whiskers[0].rot(Math.sin(t * .09) * .18, Math.sin(t * .07) * .16, 0); m.whiskers[1].rot(Math.sin(t * .09 + 1) * .18, -Math.sin(t * .07) * .16, 0);
            m.manes.rot(0, 0, Math.sin(t * .06) * .08);
            ps.pushPose();
            ps.translate(p[0].x, p[0].y, p[0].z);
            face(ps, Vec3.directionFromRotation(Mth.lerp(dt, e.xRotO, e.getXRot()), Mth.rotLerp(dt, e.yRotO, e.getYRot())));
            ps.scale(S, S, S);
            ps.translate(0, .1, .35);
            m.head.render(ps, vc, light, ov, -1);
            ps.popPose();
        }
    }

    static class QueenR extends BeastRenderer<KodokuQueen> {
        private final Beasts.Queen m = new Beasts.Queen();
        QueenR(EntityRendererProvider.Context c) { super(c, "kodoku_queen", 1, 1.3f); }
        @Override protected boolean chained() { return true; }
        @Override public boolean shouldRender(KodokuQueen e, Frustum f, double x, double y, double z) { return f.isVisible(e.getBoundingBox().inflate(7)); }

        @Override void draw(KodokuQueen e, float t, float dt, float walk, float speed, float hy, float hp, PoseStack ps, VertexConsumer vc, int light, int ov) {
            if (e.chain[0] == null) return;
            int n = e.chain.length;
            float rear = e.action() != 0 ? 1.15f : .75f;
            Vec3[] p = new Vec3[n];
            for (int i = 0; i < n; i++) p[i] = at(e, i, dt).add(0, .62 + Math.max(0, 1 - i / 3.5) * rear + Math.sin(t * .15 - i * .7) * .04, 0); // parte da frente erguida
            for (int i = 1; i < n; i++) {
                ps.pushPose();
                ps.translate(p[i].x, p[i].y, p[i].z);
                face(ps, p[i - 1].subtract(p[Math.min(n - 1, i + 1)]));
                float s = i < 3 ? .92f : 1.08f - Math.max(0, i - 6) * .07f;
                ps.scale(s, s, s);
                Part q = i == n - 1 ? m.tail : m.seg;
                float w = Mth.sin(t * (.18f + speed * .5f) - i * .9f) * (.12f + speed * .4f);
                m.legL.rot(0, w, i < 3 ? .5 : 0); m.legR.rot(0, w, i < 3 ? -.5 : 0);
                q.render(ps, vc, light, ov, -1);
                ps.popPose();
            }
            float snap = e.getAttackAnim(dt) > 0 ? Mth.sin(e.getAttackAnim(dt) * Mth.PI) * .7f : Mth.sin(t * .13f) * .1f;
            m.jawL.rot(0, snap, 0); m.jawR.rot(0, -snap, 0);
            ps.pushPose();
            ps.translate(p[0].x, p[0].y + .12, p[0].z);
            ps.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(dt, e.yHeadRotO, e.yHeadRot)));
            ps.mulPose(Axis.XP.rotation(hp * .7f + .1f));
            ps.scale(1.15f, 1.15f, 1.15f);
            m.head.render(ps, vc, light, ov, -1);
            ps.popPose();
        }
    }

    static class LionR extends BeastRenderer<TrialLion> {
        private final Beasts.Lion m = new Beasts.Lion();
        LionR(EntityRendererProvider.Context c) { super(c, "trial_lion", 1.18f, 1.1f); }
        @Override void draw(TrialLion e, float t, float dt, float walk, float sp, float hy, float hp, PoseStack ps, VertexConsumer vc, int light, int ov) {
            m.root.reset();
            float br = Mth.sin(t * .09f);
            m.body.oy = br * .15f + Math.abs(Mth.sin(walk * .5f)) * sp * .8f;
            m.head.rot(hp * .7 + br * .03, hy * .8, 0);
            m.mane.scale = 1 + br * .015f;
            m.tail.rot(Mth.sin(t * .07f) * .2, Mth.sin(t * .05f) * .5, 0);
            for (int i = 0; i < 4; i++) {
                float ph = (i == 0 || i == 3) ? 0 : Mth.PI, w = Mth.cos(walk * .5f + ph) * sp;
                m.legs[i].rot(w * .75, 0, 0);
                m.shins[i].rot(Math.max(0, Mth.sin(walk * .5f + ph)) * sp * .8, 0, 0);
            }
            float atk = Mth.sin(e.getAttackAnim(dt) * Mth.PI);
            if (atk > 0) { m.legs[1].rot(-1.3 * atk, 0, 0); m.jaw.rot(.6 * atk, 0, 0); }
            if (e.action() == TrialLion.ROAR) { m.head.rot(-.45, hy * .3, Mth.sin(t * 1.3f) * .05); m.jaw.rot(.75 + Math.sin(t * 1.7) * .08, 0, 0); m.mane.scale = 1.14f + Mth.sin(t * 1.5f) * .03f; }
            if (e.action() == TrialLion.LEAP) { m.body.rot(e.onGround() ? .12 : -.3, 0, 0); m.legs[0].rot(-.9, 0, 0); m.legs[1].rot(-.9, 0, 0); m.legs[2].rot(.8, 0, 0); m.legs[3].rot(.8, 0, 0); m.jaw.rot(.5, 0, 0); }
            m.root.render(ps, vc, light, ov, -1);
        }
    }

    static class SmallR extends BeastRenderer<KodokuLarva> {
        private final Beasts.Small m;
        private final boolean rat;
        SmallR(EntityRendererProvider.Context c, boolean rat) { super(c, rat ? "cursed_rat" : "kodoku_larva", 1, .3f); this.rat = rat; m = new Beasts.Small(rat); }
        @Override void draw(KodokuLarva e, float t, float dt, float walk, float sp, float hy, float hp, PoseStack ps, VertexConsumer vc, int light, int ov) {
            m.root.reset();
            m.front.rot(hp * .4, hy * .6 + (rat ? 0 : Mth.sin(t * .2f) * .1), 0);
            m.back.rot(0, rat ? Mth.sin(walk) * sp * .1 : -Mth.sin(t * .2f) * .15, 0);
            m.tail.rot(Mth.sin(t * .11f) * .15, Mth.sin(t * .13f) * .4, 0);
            for (int i = 0; i < 6; i++) { float w = Mth.sin(walk * 1.4f + i * 2.1f) * sp; if (rat) m.legs[i].rot(w * .8, 0, 0); else m.legs[i].rot(0, w * .5, 0); }
            m.root.render(ps, vc, light, ov, -1);
        }
    }

    static class GhostR extends BeastRenderer<Onryo> {
        private final Beasts.Ghost m = new Beasts.Ghost();
        GhostR(EntityRendererProvider.Context c) { super(c, "onryo", 1, .3f); }
        @Override protected RenderType type(Onryo e) { return RenderType.entityTranslucent(getTextureLocation(e)); }
        @Override void draw(Onryo e, float t, float dt, float walk, float sp, float hy, float hp, PoseStack ps, VertexConsumer vc, int light, int ov) {
            m.root.reset();
            m.root.oy = 4 + Mth.sin(t * .08f) * 1.4f;
            m.robe.rot(.12 + sp * .25, 0, Mth.sin(t * .05f) * .05);
            m.head.rot(hp * .5 + .12, hy, .16 + Mth.sin(t * .06f) * .07);
            m.hair.rot(-sp * .12 + Mth.sin(t * .07f) * .03, 0, 0);
            float reach = e.isAggressive() ? -1.35f : -.35f, atk = Mth.sin(e.getAttackAnim(dt) * Mth.PI);
            m.armL.rot(reach - atk * .5 + Mth.sin(t * .1f) * .08, -.12, .12); m.armR.rot(reach - atk * .5 + Mth.cos(t * .1f) * .08, .12, -.12);
            m.root.render(ps, vc, LightTexture.FULL_BRIGHT, ov, 0xD8FFFFFF);
        }
    }

    static class ButterflyR extends BeastRenderer<SpiritButterfly> {
        private static final int[] TINT = {0xFFFFC0E0, 0xFFFFE08A, 0xFF9AD4FF, 0xFFC8A8FF, 0xFFFFA078};
        ButterflyR(EntityRendererProvider.Context c) { super(c, "spirit_butterfly", 1, .1f); }
        @Override protected RenderType type(SpiritButterfly e) { return RenderType.entityTranslucentEmissive(getTextureLocation(e)); }
        @Override void draw(SpiritButterfly e, float t, float dt, float walk, float sp, float hy, float hp, PoseStack ps, VertexConsumer vc, int light, int ov) {
            ps.translate(0, .15, 0);
            float flap = Mth.sin((t + e.getId() * 3) * .9f) * 1.05f;
            for (int s = -1; s <= 1; s += 2) {
                ps.pushPose();
                ps.mulPose(Axis.ZP.rotation(s * (.25f + flap * .8f)));
                var p = ps.last();
                float[][] q = {{0, .26f}, {0, -.2f}, {s * .34f, -.2f}, {s * .34f, .26f}};
                float[][] uv = {{.5f, 0}, {.5f, 1}, {1, 1}, {1, 0}};
                for (int i = 0; i < 4; i++) vc.addVertex(p, q[i][0], 0, q[i][1]).setColor(TINT[e.variant()]).setUv(uv[i][0], uv[i][1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(p, 0, 1, 0);
                ps.popPose();
            }
        }
    }
}
