package br.akujo.characters.client;

import br.akujo.characters.AkujoCharacters;
import br.akujo.characters.Cast;
import br.akujo.characters.CourtNpc;
import br.akujo.core.client.anim.Moves;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class CharacterRenderer extends EntityRenderer<CourtNpc> {
    private final CharacterModel[] models;
    private CharacterModel m;
    private final Cast cast;

    public CharacterRenderer(EntityRendererProvider.Context c, Cast cast) {
        super(c);
        this.cast = cast;
        models = new CharacterModel[cast.suitor() ? 5 : 1];
        for (int i = 0; i < models.length; i++) models[i] = new CharacterModel(cast, i);
        m = models[0];
        shadowRadius = 0.42f;
    }

    @Override public ResourceLocation getTextureLocation(CourtNpc e) {
        return AkujoCharacters.id("textures/entity/" + cast.id() + (cast.named() ? "" : "_" + e.variant()) + ".png");
    }

    @Override protected boolean shouldShowName(CourtNpc e) {
        if (net.minecraft.client.Minecraft.getInstance().screen instanceof br.akujo.bonds.client.TalkScreen) return false;
        return super.shouldShowName(e) || cast.named() && entityRenderDispatcher.crosshairPickEntity == e;
    }

    @Override public void render(CourtNpc e, float yaw, float dt, PoseStack ps, MultiBufferSource buf, int light) {
        m = models[Math.floorMod(e.variant(), models.length)];
        float body = Mth.rotLerp(dt, e.yBodyRotO, e.yBodyRot), headYaw = Mth.wrapDegrees(Mth.rotLerp(dt, e.yHeadRotO, e.yHeadRot) - body);
        pose(e, e.tickCount + dt + e.getId() * 17, e.walkAnimation.position(dt), Math.min(1, e.walkAnimation.speed(dt)),
                Mth.clamp(headYaw, -65, 65) * Mth.DEG_TO_RAD, Mth.lerp(dt, e.xRotO, e.getXRot()) * Mth.DEG_TO_RAD, e.getAttackAnim(dt));
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(-body));
        float s = 0.94f * cast.scale;
        ps.scale(s, s, s);
        m.root.render(ps, buf.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(e))), light, LivingEntityRenderer.getOverlayCoords(e, 0), -1);
        ps.popPose();
        super.render(e, yaw, dt, ps, buf, light);
    }

    private static double h(double a, double b, double k) { return a + (b - a) * k; }

    private void pose(CourtNpc e, float t, float walk, float speed, float hy, float hp, float attack) {
        m.root.reset();
        float br = Mth.sin(t * .067f), ph = walk * .6662f, step = Mth.cos(ph) * speed, run = Mth.clamp((speed - .55f) / .35f, 0, 1), still = 1 - Math.min(1, speed * 3);
        // Passo com joelhos, quadril que sobe e desce e tronco que acompanha
        m.legR.rot(-step * 1.1, 0, 0); m.legL.rot(step * 1.1, 0, 0);
        m.shinR.rot(Math.max(0, Mth.sin(ph + .4f)) * speed * 1.25, 0, 0); m.shinL.rot(Math.max(0, -Mth.sin(ph + .4f)) * speed * 1.25, 0, 0);
        m.root.oy = Math.abs(Mth.sin(ph)) * speed * .9f;
        m.torso.rot(run * .16 + speed * .04, Mth.cos(ph) * speed * .1 + Mth.sin(t * .023f) * .05 * still, Mth.sin(ph) * speed * .03 + Mth.sin(t * .019f) * .025 * still);
        m.torso.sy = 1 + br * .012f;
        m.head.rot(hp * .9 - run * .1, hy, Mth.sin(t * .027f) * .03);
        m.skirt.sz = 1 + speed * .14f; m.skirt.rot(-step * .03, step * .08, Mth.sin(ph) * speed * .05);
        m.hair.rot(speed * .28 - Math.min(0, hp) * .5 + br * .02, 0, Mth.sin(t * .05f) * .03 + Mth.cos(ph) * speed * .05);
        m.cloak.rot(speed * .45 + .05 + br * .015, 0, Mth.sin(t * .04f) * .02); m.shawl.rot(speed * .18 + Mth.sin(t * .05f) * .02, 0, 0);
        if (m.clasped && run < .5) { // mãos unidas à frente
            m.armR.rot(-.42 + br * .02, .5, 0); m.armL.rot(-.42 + br * .02, -.5, 0); m.foreR.rot(-.62, .3, 0); m.foreL.rot(-.62, -.3, 0);
        } else {
            m.armR.rot(step * .95 + br * .03, 0, -.06 - br * .02); m.armL.rot(-step * .95 + br * .03, 0, .06 + br * .02);
            m.foreR.rot(-.14 - speed * .3 - run * .75, 0, 0); m.foreL.rot(-.14 - speed * .3 - run * .75, 0, 0);
        }
        if (still > .9f && !e.isTalking()) idle(e, t);
        if (e.isTalking()) talk(t);
        if (attack > 0) {
            float w = Moves.ease(attack / .3f) * (1 - Moves.ease((attack - .3f) / .3f)), c = Moves.ease((attack - .25f) / .35f) * (1 - Moves.ease((attack - .7f) / .3f)), k = Math.max(w, c);
            m.armR.rot(h(m.armR.xr, -2.4 * w - .8 * c, k), h(m.armR.yr, .5 * w - .8 * c, k), 0); m.foreR.rot(h(m.foreR.xr, -.8 * w - .1 * c, k), 0, 0); m.torso.turn(.2 * c, .4 * w - .5 * c, 0);
        }
        float p = Moves.progress(e, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
        if (p >= 0) act(Moves.name(e), p, t);
        m.lids.visible = (e.tickCount + e.getId() * 31) % 83 < 3 || Moves.name(e).equals("bow") && p > .3f && p < .7f;
    }

    /** Manias de quem espera: cada pessoa escolhe uma de tempos em tempos. */
    private void idle(CourtNpc e, float t) {
        int slot = (int) (t / 170), pick = Math.floorMod((slot * 7919 + e.getId() * 104729) >> 3, 9);
        float p = t / 170 - slot, k = Moves.hold(p, .12f, .82f);
        switch (pick) {
            case 0 -> { m.head.turn(0, Mth.sin(p * 9) * .5 * k, 0); m.torso.turn(0, Mth.sin(p * 9 - .5f) * .15 * k, 0); } // olha em volta
            case 1 -> { m.armR.rot(h(m.armR.xr, -1.9, k), h(m.armR.yr, -.45, k), 0); m.foreR.rot(h(m.foreR.xr, -1.5, k), 0, Mth.sin(t * .5f) * .12 * k); m.head.turn(.12 * k, .15 * k, .1 * k); } // pensa, mão no queixo
            case 2 -> { m.armR.rot(h(m.armR.xr, -2.8, k), 0, h(m.armR.zr, .45, k)); m.armL.rot(h(m.armL.xr, -2.8, k), 0, h(m.armL.zr, -.45, k)); m.foreR.rot(h(m.foreR.xr, -.2, k), 0, 0); m.foreL.rot(h(m.foreL.xr, -.2, k), 0, 0); m.torso.turn(-.12 * k, 0, Mth.sin(t * .1f) * .06 * k); m.head.turn(-.3 * k, 0, 0); } // espreguiça
            case 3 -> { m.armR.rot(h(m.armR.xr, .1, k), 0, h(m.armR.zr, -.75, k)); m.armL.rot(h(m.armL.xr, .1, k), 0, h(m.armL.zr, .75, k)); m.foreR.rot(h(m.foreR.xr, -.3, k), 0, 1.5 * k); m.foreL.rot(h(m.foreL.xr, -.3, k), 0, -1.5 * k); } // mãos na cintura
            case 4 -> { m.head.turn(-.45 * k, .2 * k, 0); m.torso.turn(-.05 * k, 0, 0); } // olha o céu
            case 5 -> { m.armR.rot(h(m.armR.xr, -1.0, k), h(m.armR.yr, .1, k), 0); m.foreR.rot(h(m.foreR.xr, -1.3, k), 0, Mth.sin(t * .45f) * .4 * k); m.head.turn(0, -.12 * k, .05 * k); } // abana-se
            default -> { }
        }
    }

    private void talk(float t) {
        float a = .5f + .5f * Mth.sin(t * .09f), b = .5f + .5f * Mth.sin(t * .071f + 2);
        m.armR.rot(-.75 - .35 * a, .15 - .3 * a, -.1); m.foreR.rot(-.75 - .4 * Mth.sin(t * .13f), 0, .25 * a); m.armL.rot(-.5 - .3 * b, -.15 + .25 * b, .1); m.foreL.rot(-.7 - .35 * Mth.sin(t * .11f + 1), 0, -.25 * b);
        m.head.turn(Mth.sin(t * .18f) * .06, 0, Mth.sin(t * .08f) * .06); m.torso.turn(.03, Mth.sin(t * .05f) * .08, 0);
    }

    private void act(String n, float p, float t) {
        float k = Moves.hold(p, .25f, .72f);
        switch (n) {
            case "bow" -> { m.torso.turn(.85 * k, 0, 0); m.head.turn(.25 * k, -m.head.yr * k, 0); m.skirt.turn(.12 * k, 0, 0); m.hair.turn(-.5 * k, 0, 0); m.armR.rot(h(m.armR.xr, -.5, k), h(m.armR.yr, .3, k), 0); m.armL.rot(h(m.armL.xr, -.5, k), h(m.armL.yr, -.3, k), 0); }
            case "gift" -> { m.armR.rot(h(m.armR.xr, -1.25, k), h(m.armR.yr, .3, k), 0); m.armL.rot(h(m.armL.xr, -1.25, k), h(m.armL.yr, -.3, k), 0); m.foreR.rot(-.35 * k, 0, 0); m.foreL.rot(-.35 * k, 0, 0); m.head.turn(.15 * k, 0, Mth.sin(t * .2f) * .08 * k); m.root.oy += Math.abs(Mth.sin(p * 12)) * .8f * k; }
            case "hug" -> { m.armR.rot(h(m.armR.xr, -1.4, k), h(m.armR.yr, .5, k), 0); m.armL.rot(h(m.armL.xr, -1.4, k), h(m.armL.yr, -.5, k), 0); m.foreR.rot(h(m.foreR.xr, -.5, k), .5 * k, 0); m.foreL.rot(h(m.foreL.xr, -.5, k), -.5 * k, 0); m.torso.turn(.12 * k, 0, Mth.sin(t * .09f) * .05 * k); m.head.turn(0, 0, .2 * k); }
            case "wave" -> { m.armR.rot(h(m.armR.xr, -2.7, k), 0, h(m.armR.zr, .55, k)); m.foreR.rot(h(m.foreR.xr, -.3, k), 0, Mth.sin(p * 26) * .55 * k); m.head.turn(-.08 * k, 0, .08 * k); }
            case "cheer" -> { float j = Math.abs(Mth.sin(p * 16)); m.root.oy += j * 3 * k; m.armR.rot(h(m.armR.xr, -2.8, k), 0, .6 * k); m.armL.rot(h(m.armL.xr, -2.8, k), 0, -.6 * k); m.foreR.rot(-.2, 0, Mth.sin(p * 26) * .3 * k); m.foreL.rot(-.2, 0, -Mth.sin(p * 26) * .3 * k); m.shinR.turn(.4 * j * k, 0, 0); m.shinL.turn(.4 * j * k, 0, 0); m.head.turn(-.25 * k, 0, 0); }
            case "chat" -> { talk(t); if (p > .55f && p < .75f) { m.head.turn(-.2, 0, 0); m.torso.turn(-.08 + Mth.sin(t * .9f) * .04, 0, 0); } }
            default -> { }
        }
    }
}
