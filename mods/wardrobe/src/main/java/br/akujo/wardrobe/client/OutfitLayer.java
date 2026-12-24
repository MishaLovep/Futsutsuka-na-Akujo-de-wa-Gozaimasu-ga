package br.akujo.wardrobe.client;

import br.akujo.core.mesh.Part;
import br.akujo.core.mesh.Rig;
import br.akujo.wardrobe.Look;
import br.akujo.wardrobe.Wardrobe;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;

import java.util.Map;

/** Desenha a roupa presa às partes do corpo do jogador, acompanhando qualquer movimento dele. */
public final class OutfitLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public OutfitLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> p) { super(p); }

    /** Passa para o espaço do modelo da roupa: Y para cima, frente em +Z, na altura do encaixe da peça. */
    private static void enter(PoseStack ps, ModelPart m, float px, float py) { ps.pushPose(); m.translateAndRotate(ps); ps.mulPose(Axis.XP.rotationDegrees(180)); ps.translate(-px / 16f, -py / 16f, 0); }

    @Override public void render(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p, float walk, float speed, float dt, float age, float yaw, float pitch) {
        if (p.isInvisible() || p.isSpectator()) return;
        Look l = Looks.of(p); int ov = LivingEntityRenderer.getOverlayCoords(p, 0); PlayerModel<?> m = getParentModel();
        if (!l.accessory().isEmpty()) {
            Rig a = Looks.rig("acc_" + l.accessory()); a.reset(); a.get("veil").turn(.06 + speed * .35 + Math.max(0, pitch * Mth.DEG_TO_RAD) * .6 + Mth.sin(age * .06f) * .03, 0, 0);
            enter(ps, m.head, 0, 24); VertexConsumer v = buf.getBuffer(RenderType.entityCutoutNoCull(Wardrobe.id("textures/entity/acc_" + l.accessory() + ".png"))); a.get("head").render(ps, v, light, ov, -1); ps.popPose();
        }
        if (!l.dressed()) return;
        Rig r = Looks.rig(l.outfit()); r.reset(); move(r, m, p, walk, speed, age, dt);
        VertexConsumer v = buf.getBuffer(RenderType.entityCutoutNoCull(Looks.texture(l))); String arm = Looks.slim(p, l) ? "_s" : "_w"; int skin = Looks.skin(p);
        enter(ps, m.body, 0, 24);
        for (Map.Entry<String, Part> e : r.bones.entrySet()) { String n = e.getKey(); if (!r.roots.contains(e.getValue()) || n.startsWith("arm") || n.startsWith("hand") || n.startsWith("leg") || n.startsWith("sk")) continue; e.getValue().render(ps, v, light, ov, n.equals("neck") ? skin : -1); }
        ps.popPose();
        enter(ps, m.rightArm, -5, 22); r.get("armR" + arm).render(ps, v, light, ov, -1); r.get("handR" + arm).render(ps, v, light, ov, skin); ps.popPose();
        enter(ps, m.leftArm, 5, 22); r.get("armL" + arm).render(ps, v, light, ov, -1); r.get("handL" + arm).render(ps, v, light, ov, skin); ps.popPose();
        enter(ps, m.rightLeg, -1.9f, 12); r.get("legR").render(ps, v, light, ov, -1); ps.popPose();
        enter(ps, m.leftLeg, 1.9f, 12); r.get("legL").render(ps, v, light, ov, -1); ps.popPose();
        if (r.has("skF")) { // a saia nasce no quadril, entre as duas pernas, e gira só com o tronco
            ps.pushPose(); ps.translate((m.rightLeg.x + m.leftLeg.x) / 32f, (m.rightLeg.y + m.leftLeg.y) / 32f, (m.rightLeg.z + m.leftLeg.z) / 32f); ps.mulPose(Axis.YP.rotation(m.body.yRot)); ps.mulPose(Axis.XP.rotationDegrees(180)); ps.translate(0, -12 / 16f, 0);
            for (String n : new String[]{"skF", "skB", "skL", "skR"}) r.get(n).render(ps, v, light, ov, -1);
            ps.popPose();
        }
    }

    /** Panos, capas, caudas e asas têm movimento próprio. */
    private static void move(Rig r, PlayerModel<?> m, AbstractClientPlayer p, float walk, float speed, float age, float dt) {
        float lo = Math.min(m.rightLeg.xRot, m.leftLeg.xRot), hi = Math.max(m.rightLeg.xRot, m.leftLeg.xRot), sway = Mth.sin(walk * .6662f) * speed, air = p.onGround() || p.isPassenger() ? 0 : (float) Mth.clamp(-p.getDeltaMovement().y, 0, 1), air2 = p.onGround() ? 0 : 1;
        r.get("skF").turn(Mth.clamp(lo * .92f, -1.5f, 0) - .03, 0, 0); r.get("skB").turn(Mth.clamp(hi * .92f, 0, 1.2f) + .03 + air * .5, 0, 0);
        r.get("skL").turn(0, 0, .05 + speed * .08 + air * .3); r.get("skR").turn(0, 0, -.05 - speed * .08 - air * .3);
        r.get("cloak").turn(.07 + speed * .55 + air * .9 + Mth.sin(age * .06f) * .03, 0, sway * .06); r.get("ribbon").turn(-.05 - Math.max(0, -lo) * .8, 0, sway * .2 + Mth.sin(age * .08f) * .04);
        r.get("bandL").turn(speed * .4 + air * .6, 0, .06 + sway * .08); r.get("bandR").turn(speed * .4 + air * .6, 0, -.06 + sway * .08);
        for (int i = 0; i < 3; i++) r.get("tail" + i).turn(Mth.sin(age * .08f + i) * .1 + speed * .4 + air * .5, Mth.sin(age * .06f + i * 1.7f) * .16 + sway * .2, 0);
        r.get("tail1b").turn(Mth.sin(age * .08f - .8f) * .18, Mth.sin(age * .06f - .6f) * .3 + sway * .3, 0);
        float flap = air2 > 0 ? Mth.sin(age * .7f) * .5f : Mth.sin(age * .07f) * .07f; r.get("wingL").turn(0, air2 * -.5, flap); r.get("wingR").turn(0, air2 * .5, -flap); r.get("tipL").turn(0, -.3 + air2 * .4, flap * .6); r.get("tipR").turn(0, .3 - air2 * .4, -flap * .6);
        for (int i = 0; i < 2; i++) { r.get("spider" + i + "L").turn(0, Mth.sin(age * .09f + i) * .1, Mth.sin(age * .07f + i * 2) * .1); r.get("spider" + i + "R").turn(0, -Mth.sin(age * .09f + i + 1) * .1, -Mth.sin(age * .07f + i * 2 + 1) * .1); }
        r.get("orbit").turn(0, age * .045, 0); r.get("orbit").oy = Mth.sin(age * .09f) * 1.2f;
    }

    /** Braço em primeira pessoa. */
    public static void hand(PoseStack ps, MultiBufferSource buf, int light, AbstractClientPlayer p, ModelPart arm, boolean right) {
        Look l = Looks.of(p); Rig r = Looks.rig(l.outfit()); r.reset(); String s = (right ? "R" : "L") + (Looks.slim(p, l) ? "_s" : "_w"); VertexConsumer v = buf.getBuffer(RenderType.entityCutoutNoCull(Looks.texture(l)));
        enter(ps, arm, right ? -5 : 5, 22); r.get("arm" + s).render(ps, v, light, OverlayTexture.NO_OVERLAY, -1); r.get("hand" + s).render(ps, v, light, OverlayTexture.NO_OVERLAY, Looks.skin(p)); ps.popPose();
    }
}
