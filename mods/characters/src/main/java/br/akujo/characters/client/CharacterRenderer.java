package br.akujo.characters.client;

import br.akujo.characters.AkujoCharacters;
import br.akujo.characters.Cast;
import br.akujo.characters.CourtNpc;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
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

    private void pose(CourtNpc e, float t, float walk, float speed, float hy, float hp, float attack) {
        m.root.reset();
        float breath = Mth.sin(t * 0.067f), step = Mth.cos(walk * 0.6662f) * speed;
        m.head.rot(hp * 0.9, hy, 0);
        m.legR.rot(-step * 1.1, 0, 0); m.legL.rot(step * 1.1, 0, 0);
        m.skirt.sz = 1 + speed * 0.14f;
        m.skirt.rot(0, step * 0.05, 0);
        m.hair.rot(speed * 0.28 - Math.min(0, hp) * 0.5 + breath * 0.015, 0, 0);
        m.cloak.rot(speed * 0.35 + 0.05 + breath * 0.01, 0, 0);
        m.shawl.rot(speed * 0.14, 0, 0);
        if (m.clasped) {
            // Mãos unidas à frente
            m.armR.rot(-0.62 + breath * 0.02, 0.62, 0.0); m.armL.rot(-0.62 + breath * 0.02, -0.62, 0.0);
        } else {
            m.armR.rot(step + breath * 0.03, 0, -0.06 - breath * 0.02); m.armL.rot(-step + breath * 0.03, 0, 0.06 + breath * 0.02);
        }
        if (e.isTalking()) {
            m.armR.rot(-0.9 - 0.35 * Mth.sin(t * 0.12f), 0.1, -0.15);
            m.head.xr += Mth.sin(t * 0.18f) * 0.06f;
            m.head.zr = Mth.sin(t * 0.08f) * 0.05f;
        }
        if (attack > 0) { float a = Mth.sin(attack * Mth.PI); m.armR.rot(-2.1 * a - 0.2, 0.3 * a, -0.1); m.torso.yr = -0.25f * a; }
        m.lids.visible = t % 83 < 3.2f;
    }
}
