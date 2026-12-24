package br.akujo.arsenal;

import br.akujo.core.Clan;
import br.akujo.core.client.anim.PlayerAnim;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.InteractionHand;
import org.joml.Matrix4f;

/** Rastro de uma fração de segundo. Sem colisão e sem mudar o alcance da arma. */
public final class BladeTrail implements ClientModInitializer {
    @Override public void onInitializeClient() { WorldRenderEvents.AFTER_TRANSLUCENT.register(BladeTrail::draw); }

    private static void draw(WorldRenderContext ctx) {
        var mc=Minecraft.getInstance();
        if (mc.options.particles().get()==ParticleStatus.MINIMAL) return;
        var ps=ctx.matrixStack();
        float dt=ctx.tickCounter().getGameTimeDeltaPartialTick(false);
        var cam=ctx.camera().getPosition();
        BufferBuilder b=null;
        for (var player:ctx.world().players()) {
            if (player.isSpectator() || player.isInvisible() || player.distanceToSqr(cam)>1024 ||
                player.swingingArm==InteractionHand.OFF_HAND) continue;
            float t=player.getAttackAnim(dt);
            if (t<=.12f || t>=.9f) continue;
            var item=AkujoArsenal.PIECES.get(player.getMainHandItem().getItem());
            if (item==null || item.gear()!=Gear.WEAPON && item.gear()!=Gear.SIDEARM) continue;
            if (b==null) b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
            var pos=player.getPosition(dt).subtract(cam);
            ps.pushPose();
            ps.translate(pos.x,pos.y+player.getEyeHeight()*.78,pos.z);
            ps.mulPose(Axis.YP.rotationDegrees(-player.getViewYRot(dt)));
            ps.mulPose(Axis.XP.rotationDegrees(player.getViewXRot(dt)*.68f));
            int sign=player.getMainArm()==HumanoidArm.LEFT?-1:1;
            float tilt=switch (PlayerAnim.combo(player)%3) {case 0 -> 19; case 1 -> -28; default -> 58;};
            ps.mulPose(Axis.ZP.rotationDegrees(tilt*sign));
            float size=1.55f+(float)item.gear().reach(item.clan())*.35f;
            int color=switch(item.clan()) {
                case GEN -> 0x4BDFFF; case SHU -> 0xFF4925; case KOU -> 0xFFBD38;
                case KIN -> 0xFFE8AE; case RAN -> 0x5DF0A0;
            };
            var mat=ps.last().pose();
            float p=(t-.12f)/.78f;
            arc(b,mat,p,sign,size,color);
            if(item.grade()==Grade.LEGEND) arc(b,mat,p,sign,size-.21f,item.clan().color & 0xFFFFFF);
            ps.popPose();
        }
        if (b==null) return;
        RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.disableCull(); RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.depthMask(true); RenderSystem.enableCull(); RenderSystem.disableBlend();
    }

    private static void arc(BufferBuilder b, Matrix4f m,float p,int sign,float r,int col) {
        float a=(p*2-1)*1.7f;
        for(int i=0;i<24;i++) {
            float t=i/24f, u=(i+1)/24f, x=(a-1.5f*(1-t))*sign, y=(a-1.5f*(1-u))*sign;
            float fade=Mth.sin(p*Mth.PI)*Mth.sin(t*Mth.PI);
            int alpha=(int)(188*fade);
            float width=.19f*fade;
            b.addVertex(m,Mth.sin(x)*r,0,Mth.cos(x)*r).setColor(0xFFF9EA|alpha<<24);
            b.addVertex(m,Mth.sin(y)*r,0,Mth.cos(y)*r).setColor(0xFFF9EA|alpha<<24);
            b.addVertex(m,Mth.sin(y)*(r-width),0,Mth.cos(y)*(r-width)).setColor(col|(alpha/3)<<24);
            b.addVertex(m,Mth.sin(x)*(r-width),0,Mth.cos(x)*(r-width)).setColor(col|(alpha/3)<<24);
        }
    }
}
