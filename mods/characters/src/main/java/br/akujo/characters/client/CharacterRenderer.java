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
        if (Minecraft.getInstance().screen instanceof br.akujo.bonds.client.TalkScreen) return false;
        return super.shouldShowName(e) || cast.named() && entityRenderDispatcher.crosshairPickEntity == e;
    }

    @Override public void render(CourtNpc e, float yaw, float dt, PoseStack ps, MultiBufferSource buf, int light) {
        m = models[Math.floorMod(e.variant(), models.length)];
        float body = Mth.rotLerp(dt, e.yBodyRotO, e.yBodyRot), headYaw = Mth.wrapDegrees(Mth.rotLerp(dt, e.yHeadRotO, e.yHeadRot) - body);
        pose(e, dt, e.tickCount + dt + e.getId() * 17, e.walkAnimation.position(dt), Math.min(1, e.walkAnimation.speed(dt)),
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

    private void pose(CourtNpc e, float dt, float t, float walk, float speed, float hy, float hp, float attack) {
        m.root.reset();
        float br = Mth.sin(t * .067f), ph = walk * .6662f, step = Mth.cos(ph) * speed, run = Mth.clamp((speed - .55f) / .35f, 0, 1), still = 1 - Math.min(1, speed * 3);
        // Passo com joelhos, quadril que sobe e desce e tronco que acompanha
        m.legR.rot(-step * 1.1, 0, 0); m.legL.rot(step * 1.1, 0, 0);
        m.shinR.rot(Math.max(0, Mth.sin(ph + .4f)) * speed * 1.25, 0, 0); m.shinL.rot(Math.max(0, -Mth.sin(ph + .4f)) * speed * 1.25, 0, 0);
        m.root.oy = Math.abs(Mth.sin(ph)) * speed * .9f;
        m.torso.rot(run * .16 + speed * .04, Mth.cos(ph) * speed * .1 + Mth.sin(t * .023f) * .05 * still, Mth.sin(ph) * speed * .03 + Mth.sin(t * .019f) * .025 * still);
        m.torso.sy = 1 + br * .012f;
        m.head.rot(hp * .9 - run * .1, hy, Mth.sin(t * .027f) * .03);
        if (m.shoes[0] != null) {
            // O tecido acompanha o passo com atraso. O pé de apoio conserva o contato.
            for (int i=0; i<2; i++) {
                int side = i==0 ? 1 : -1;
                var shoe = m.shoes[i];
                float lift = Math.max(0, side * Mth.sin(ph)) * speed;
                shoe.oz = side * step * 5;
                shoe.oy = lift * 1.45f - m.root.oy;
                shoe.xr = -.18f * lift;
            }
            m.hem.rot(.055f * speed, .17f * speed * Mth.cos(ph-.55f), -.07f * step);
            m.hem.oy = (.3f + Math.abs(step)*.46f) * speed;
            m.hem.sz = 1 + .19f * speed;
        }
        m.skirt.sz = 1 + speed * .09f; m.skirt.rot(-step * .03, step * .08, Mth.sin(ph) * speed * .05);
        m.hair.rot(speed * .23 + Mth.clamp(-hp * .85f,-.48f,.75f) + br * .02, 0, Mth.sin(t * .05f) * .03 + Mth.cos(ph) * speed * .05);
        m.cloak.rot(speed * .45 + .05 + br * .015, 0, Mth.sin(t * .04f) * .02); m.shawl.rot(speed * .18 + Mth.sin(t * .05f) * .02, 0, 0);
        m.pendant.rot(.16 + speed * .2 + Mth.sin(ph*2-.9f)*speed*.09, 0,
                Mth.sin(ph-.7f)*speed*.33 + Mth.sin(t*.09f)*.055);
        float open = m.clasped ? Moves.ease(run) : 1;
        double fore = h(-.62, -.14 - speed * .3 - run * .75, open);
        m.armR.rot(h(-.42, step * .95, open) + br * .03, .5 * (1-open), (-.06 - br * .02)*open);
        m.armL.rot(h(-.42, -step * .95, open) + br * .03, -.5 * (1-open), (.06 + br * .02)*open);
        m.foreR.rot(fore, .3*(1-open), 0);
        m.foreL.rot(fore, -.3*(1-open), 0);
        float speaking = Moves.ease(e.speaking(dt));
        if (still > 0 && speaking < 1) idle(e, t, Moves.ease(still) * (1-speaking));
        if (speaking > 0) talk(t, speaking);
        float flinch = Mth.sin(Mth.clamp((e.hurtTime-dt)/10f,0,1)*Mth.PI);
        m.torso.turn(-.22 * flinch, 0, .1 * flinch);
        m.head.turn(.12 * flinch,0,0);
        if (e.isInWater()) {
            float stroke=Mth.sin(t*.22f);
            m.armR.turn(-.55+.5*stroke,0,-.38);
            m.armL.turn(-.55-.5*stroke,0,.38);
        } else if (!e.onGround() && !e.isPassenger()) {
            float rise=Mth.clamp((float)e.getDeltaMovement().y*2,-1,1);
            m.armL.turn(-.42*rise,0,.42);
            m.armR.turn(-.42*rise,0,-.42);
            m.hem.turn(-.14*rise,0,0);
        }
        if (m.sheathed != null) {
            boolean drawn = e.isAggressive() || attack > 0;
            m.sheathed.visible = !drawn;
            m.blade.visible = drawn;
            m.scabbard.turn(.055*step,0,0);
            if (drawn) {
                blend(m.armR, .86f,-.3+.21*step,-.23,-.32);
                blend(m.foreR, .9f,-.58,0,.1);
            }
        }
        m.bite.visible = false;
        m.held.visible = true;
        if (attack > 0) {
            float w = Moves.ease(attack / .3f) * (1 - Moves.ease((attack - .3f) / .3f)), c = Moves.ease((attack - .25f) / .35f) * (1 - Moves.ease((attack - .7f) / .3f)), k = Math.max(w, c);
            m.armR.rot(h(m.armR.xr, -2.4 * w - .8 * c, k), h(m.armR.yr, .5 * w - .8 * c, k), 0); m.foreR.rot(h(m.foreR.xr, -.8 * w - .1 * c, k), 0, 0); m.torso.turn(.2 * c, .4 * w - .5 * c, 0);
        }
        float p = Moves.progress(e, dt);
        if (p >= 0) act(Moves.name(e), p, t);
        if (cast == Cast.GRANDMOTHER) { // a bengala fica em pé, seja qual for o gesto
            blend(m.armR, 1, -.3 + .12 * step, -.1, -.1); blend(m.foreR, 1, -.42, 0, 0); m.held.xr = -(m.armR.xr + m.foreR.xr + m.torso.xr); m.held.zr = -(m.armR.zr + m.torso.zr);
        }
        m.lids.visible = (e.tickCount + e.getId() * 31) % 83 < 3 || Moves.name(e).equals("bow") && p > .3f && p < .7f;
    }

    /** Manias de quem espera: cada pessoa escolhe uma de tempos em tempos. */
    private void idle(CourtNpc e, float t, float weight) {
        int slot = (int) (t / 170), pick = Math.floorMod((slot * 7919 + e.getId() * 104729) >> 3, 9);
        float p = t / 170 - slot, k = weight * Moves.hold(p, .12f, .82f);
        switch (pick) {
            case 0 -> { m.head.turn(0, Mth.sin(p * 9) * .5 * k, 0); m.torso.turn(0, Mth.sin(p * 9 - .5f) * .15 * k, 0); } // olha em volta
            case 1 -> { // pensa: mão no queixo, ou no peito quando a manga é larga
                blend(m.armR, k, m.wide ? -.5 : -.62, m.wide ? -.35 : -.5, 0); blend(m.foreR, k, m.wide ? -1.15 : -1.6, m.wide ? -.35 : -.3, Mth.sin(t * .5f) * .08);
                m.head.turn(.12 * k, .15 * k, .1 * k); }
            case 2 -> { // espreguiça: braços abertos, sem cobrir a cabeça
                double up = 1.05; blend(m.armR, k, -.15, 0, -up); blend(m.armL, k, -.15, 0, up); blend(m.foreR, k, -.12, 0, -.15); blend(m.foreL, k, -.12, 0, .15);
                m.torso.turn(-.1 * k, 0, Mth.sin(t * .1f) * .06 * k); m.head.turn(-.25 * k, 0, 0); }
            case 3 -> { m.armR.rot(h(m.armR.xr, .1, k), 0, h(m.armR.zr, -.75, k)); m.armL.rot(h(m.armL.xr, .1, k), 0, h(m.armL.zr, .75, k)); m.foreR.rot(h(m.foreR.xr, -.3, k), 0, 1.5 * k); m.foreL.rot(h(m.foreL.xr, -.3, k), 0, -1.5 * k); } // mãos na cintura
            case 4 -> { m.head.turn(-.45 * k, .2 * k, 0); m.torso.turn(-.05 * k, 0, 0); } // olha o céu
            case 5 -> { blend(m.armR, k, -.55, .1, 0); blend(m.foreR, k, -1.15, 0, Mth.sin(t * .45f) * .4); m.head.turn(0, -.12 * k, .05 * k); } // abana-se
            default -> { }
        }
    }

    private static void blend(br.akujo.core.mesh.Part part, double k, double x, double y, double z) {
        part.rot(h(part.xr,x,k),h(part.yr,y,k),h(part.zr,z,k));
    }

    private void talk(float t, float k) {
        float a = .5f + .5f * Mth.sin(t * .09f), b = .5f + .5f * Mth.sin(t * .071f + 2);
        blend(m.armR, k, -.45 - .25*a, .1 - .25*a, -.12);
        blend(m.foreR, k, -.72 - .28*Mth.sin(t*.13f), 0, .2*a);
        blend(m.armL, k, -.35 - .25*b, -.1 + .2*b, .12);
        blend(m.foreL, k, -.7 - .28*Mth.sin(t*.11f+1), 0, -.2*b);
        m.head.turn(Mth.sin(t*.18f)*.06*k, 0, Mth.sin(t*.08f)*.06*k);
        m.torso.turn(.03*k, Mth.sin(t*.05f)*.08*k, 0);
    }

    private void act(String n, float p, float t) {
        float k = Moves.hold(p, .25f, .72f);
        switch (n) {
            case "bow" -> { m.torso.turn(.85 * k, 0, 0); m.head.turn(.25 * k, -m.head.yr * k, 0); m.skirt.turn(.12 * k, 0, 0); m.hair.turn(-.5 * k, 0, 0); m.armR.rot(h(m.armR.xr, -.5, k), h(m.armR.yr, .3, k), 0); m.armL.rot(h(m.armL.xr, -.5, k), h(m.armL.yr, -.3, k), 0); }
            case "eat" -> {
                float chew = Mth.sin(p * 32) * Moves.hold(p,.36f,.7f);
                blend(m.armR, k, -1.05, .57, .18);
                blend(m.foreR, k, -1.84 + chew*.08, 0, .23);
                blend(m.armL, k, -.62, -.55, -.09);
                blend(m.foreL, k, -.86, -.25, 0);
                m.head.turn(.19*k + .06*chew, -.08*k, .05*k);
                m.bite.visible = p < .68f;
                m.bite.scale = Moves.ease(p/.14f) * (1 - Moves.ease((p-.38f)/.3f));
                m.held.visible = false;
            }
            case "gift" -> { m.armR.rot(h(m.armR.xr, -1.25, k), h(m.armR.yr, .3, k), 0); m.armL.rot(h(m.armL.xr, -1.25, k), h(m.armL.yr, -.3, k), 0); m.foreR.rot(-.35 * k, 0, 0); m.foreL.rot(-.35 * k, 0, 0); m.head.turn(.15 * k, 0, Mth.sin(t * .2f) * .08 * k); m.root.oy += Math.abs(Mth.sin(p * 12)) * .8f * k; }
            case "hug" -> { m.armR.rot(h(m.armR.xr, -1.4, k), h(m.armR.yr, .5, k), 0); m.armL.rot(h(m.armL.xr, -1.4, k), h(m.armL.yr, -.5, k), 0); m.foreR.rot(h(m.foreR.xr, -.5, k), .5 * k, 0); m.foreL.rot(h(m.foreL.xr, -.5, k), -.5 * k, 0); m.torso.turn(.12 * k, 0, Mth.sin(t * .09f) * .05 * k); m.head.turn(0, 0, .2 * k); }
            case "wave" -> { blend(m.armR, k, -.3, 0, m.wide ? -1.75 : -2.35); blend(m.foreR, k, -.2, 0, Mth.sin(p * 26) * .45 - .1); m.head.turn(-.08 * k, 0, .08 * k); }
            case "cheer" -> { float j = Math.abs(Mth.sin(p * 16)); m.root.oy += j * 3 * k; double hi = m.wide ? 1.7 : 2.4; blend(m.armR, k, -.2, 0, -hi); blend(m.armL, k, -.2, 0, hi); m.foreR.rot(-.2, 0, Mth.sin(p * 26) * .3 * k); m.foreL.rot(-.2, 0, -Mth.sin(p * 26) * .3 * k); m.shinR.turn(.4 * j * k, 0, 0); m.shinL.turn(.4 * j * k, 0, 0); m.head.turn(-.25 * k, 0, 0); }
            case "chat" -> { talk(t,k);
                float laugh = Moves.ease((p-.5f)/.08f) * (1-Moves.ease((p-.69f)/.08f));
                m.head.turn(-.2*laugh, 0, 0);
                m.torso.turn((-.08 + Mth.sin(t*.9f)*.04)*laugh, 0, 0); }
            default -> { }
        }
    }
}
