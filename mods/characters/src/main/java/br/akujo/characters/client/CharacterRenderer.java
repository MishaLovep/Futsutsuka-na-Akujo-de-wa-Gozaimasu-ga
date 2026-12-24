package br.akujo.characters.client;

import br.akujo.characters.AkujoCharacters;
import br.akujo.characters.Cast;
import br.akujo.characters.CourtNpc;
import br.akujo.core.mesh.Part;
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
    private final CharacterModel m;
    private final Cast cast;

    public CharacterRenderer(EntityRendererProvider.Context c, Cast cast) {
        super(c);
        this.cast = cast;
        m = new CharacterModel(cast);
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
        float breath = Mth.sin(t * 0.07f), sway = Mth.sin(t * 0.035f), step = Mth.cos(walk * 0.75f) * speed;
        m.root.oy = Math.abs(Mth.sin(walk * 0.75f)) * speed * 0.5f;
        m.torso.sy = 1 + breath * 0.008f;
        m.torso.sz = 1 + breath * 0.015f;
        m.torso.rot(speed * 0.06, step * 0.06, sway * 0.012);
        m.head.rot(hp * 0.8 + breath * 0.012, hy, sway * 0.03);
        m.footR.oz = step * 3.2f; m.footL.oz = -step * 3.2f;
        m.footR.oy = Math.max(0, -Mth.sin(walk * 0.75f)) * speed * 1.4f; m.footL.oy = Math.max(0, Mth.sin(walk * 0.75f)) * speed * 1.4f;
        m.skirt.rot(-speed * 0.05, step * 0.08, sway * 0.01);
        m.skirt.sx = 1 + speed * 0.04f; m.skirt.sz = 1 + speed * 0.12f;
        m.backHair.rot(speed * 0.22 - hp * 0.5 + breath * 0.02, 0, sway * 0.03 - step * 0.04);
        m.shawl.rot(speed * 0.12, 0, sway * 0.03);

        if (m.clasped) {
            // Mãos unidas à frente, dentro das mangas
            m.armR.rot(-0.42 + breath * 0.015, 0.1, -0.1); m.armL.rot(-0.42 + breath * 0.015, -0.1, 0.1);
            m.foreR.rot(-1.0, 0.72, 0); m.foreL.rot(-1.0, -0.72, 0);
        } else {
            m.armR.rot(-step * 0.5 + breath * 0.02, 0, -0.13); m.armL.rot(step * 0.5 + breath * 0.02, 0, 0.13);
            m.foreR.rot(-0.22 - speed * 0.25, 0, 0); m.foreL.rot(-0.22 - speed * 0.25, 0, 0);
        }
        if (cast == Cast.GYOUMEI && speed < 0.2f) { m.armL.rot(0.35, 0, 0.3); m.foreL.rot(-0.2, 1.1, 0); }
        if (e.isTalking()) {
            float g = Mth.sin(t * 0.11f), up = 0.5f + 0.5f * g;
            m.armR.rot(-0.55 - up * 0.3, -0.15, -0.22); m.foreR.rot(-1.1 - up * 0.25, 0.2, 0);
            m.head.xr += Mth.sin(t * 0.19f) * 0.05f;
            m.head.zr += Mth.sin(t * 0.08f) * 0.05f;
        }
        if (attack > 0) {
            float a = Mth.sin(attack * Mth.PI);
            m.armR.rot(-2.2 * a - 0.3, 0.3 * a, -0.2); m.foreR.rot(-0.4, 0, 0);
            m.torso.yr = -0.35f * a;
        }
        // Expressão: pisca de tempos em tempos e move a boca ao falar
        Part f = m.skin;
        float cyc = t % 83;
        if (cyc < 3.2f) f.dv = CharacterModel.BLINK_V;
        else if (e.isTalking() && Mth.sin(t * 0.8f) + Mth.sin(t * 0.37f) > 0.3f) { f.du = CharacterModel.TALK_U; f.dv = CharacterModel.BLINK_V; }
    }
}
