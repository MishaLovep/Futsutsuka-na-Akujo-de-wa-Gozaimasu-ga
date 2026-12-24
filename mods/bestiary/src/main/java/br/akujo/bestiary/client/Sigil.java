package br.akujo.bestiary.client;

import br.akujo.bestiary.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import java.util.ArrayList;
import java.util.List;

/** Sinais desenhados por lote. Continuam legíveis com as partículas desligadas. */
final class Sigil {
    private record Mark(Signal s,long time,int tone,net.minecraft.client.multiplayer.ClientLevel level) {}
    private static final List<Mark> active = new ArrayList<>();

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(Signal.TYPE,(s,ctx) -> {
            var l=ctx.client().level;
            if (l==null || !(l.getEntity(s.source()) instanceof Boss boss)) return;
            int rgb=switch (boss) {
                case YukiOnna ice -> 0x68EFFF;
                case Shuten fire -> 0xFF532C;
                case Kyuubi fox -> 0xFF9228;
                case Tengu wind -> 0xBD97FF;
                case TrialLion lion -> 0xFFD159;
                case Jorogumo spider -> 0xFF4875;
                case KodokuQueen queen -> 0xEE71FF;
                default -> 0x47FFD2;
            };
            if (active.size()>=100) active.removeFirst();
            active.add(new Mark(s,l.getGameTime(),rgb,l));
        });
        WorldRenderEvents.AFTER_TRANSLUCENT.register(Sigil::draw);
    }

    static void clear() { active.clear(); }

    private static void draw(WorldRenderContext ctx) {
        if (active.isEmpty()) return;
        var level=ctx.world();
        long now=level.getGameTime();
        active.removeIf(m -> m.level!=level || now-m.time>=Math.abs(m.s.ticks()) ||
            m.s.ticks()>0 && (!(level.getEntity(m.s.source()) instanceof Boss boss) || !boss.isAlive() || boss.action()==Boss.FURY));
        if(active.isEmpty()) return;
        var ps=ctx.matrixStack();
        var cam=ctx.camera().getPosition();
        float dt=ctx.tickCounter().getGameTimeDeltaPartialTick(false);
        RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.enableDepthTest();
        RenderSystem.depthMask(false); RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        var b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(var mark:active) {
            var s=mark.s;
            var pos=s.center().subtract(cam);
            ps.pushPose();
            ps.translate(pos.x,pos.y+.16,pos.z);
            ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-s.yaw()));
            paint(b,ps.last().pose(),s,(now-mark.time+dt)/Math.abs(s.ticks()),mark.tone);
            ps.popPose();
        }
        var mesh=b.build();
        if (mesh!=null) BufferUploader.drawWithShader(mesh);
        RenderSystem.enableCull(); RenderSystem.depthMask(true); RenderSystem.disableBlend();
    }
    private static void paint(BufferBuilder b,Matrix4f m,Signal s,float p,int col) {
        float r=s.radius();
        float k=1-(1-p)*(1-p);
        boolean hit=s.ticks()<0;
        if(s.angle()<0) {
            float w=-s.angle();
            quad(b,m,-w,w,0,r,col,32);
            for(int side:new int[]{-1,1}) {
                float x=side*w;
                quad(b,m,x-.055f,x+.055f,0,r,col,220);
                quad(b,m,x-.025f,x+.025f,0,r*p,0xFFFFEC,240);
            }
            for(int i=0;i<5;i++) {
                float z=r*((i+p)%5)/5;
                quad(b,m,-w*.35f,w*.35f,z,z+.13f,col,190);
            }
            return;
        }
        float span=s.angle()>0?s.angle():Mth.PI;
        int count=s.angle()>0?32:64;
        float fade=hit?1-p:1;
        if (hit) r*=.14f+.86f*k;
        // O arco pode passar atrás da câmera. As bordas mostram onde sair mesmo de dentro do cone.
        if (!hit && s.angle()>0) {
            for (int side=-1;side<=1;side+=2) {
                float a=side*span;
                float w=Math.min(.055f,.08f/r);
                band(b,m,a-w,a+w,.15f,r,.012f,.012f,col,230,255);
                band(b,m,a-w*.55f,a+w*.55f,.15f,r*p,.018f,.018f,0xFFFFE4,200,248);
            }
        }
        for(int i=0;i<count;i++) {
            float a=span*(2f*i/count-1), z=span*(2f*(i+1)/count-1);
            float h=hit ? (i%4==0?1.7f:.84f)*fade : .15f+.4f*p;
            band(b,m,a,z,r,r,0,h,col,(int)(155*fade),0);
            band(b,m,a,z,r-.09f,r,0,0,col,(int)(238*fade),(int)(238*fade));
            if(hit) {
                band(b,m,a,z,r*.52f,r,.04f,.04f,col,0,(int)(135*fade));
                if(i%4==0) band(b,m,a,z,r*.83f,r*1.03f,0,h,0xFFF4DE,(int)(210*fade),0);
            } else {
                band(b,m,a,z,0,r-.1f,0,0,col,29,74);
                if(s.angle()>0) band(b,m,a,z,r*p*.88f,r*p,.02f,.02f,col,0,148);
                if(i%4<2) band(b,m,a,z,r*.77f,r*.82f,0,0,col,95,190);
                if(i+1<=p*count) band(b,m,a,z,r-.16f,r-.075f,.01f,.01f,0xFFFFFF,190,245);
                if (i%8==0 && span==Mth.PI) {
                    float q=a+p*1.35f;
                    band(b,m,q-.065f,q+.065f,r*.32f,r*.72f,.012f,.012f,col,30,210);
                }
            }
        }
    }
    private static void band(BufferBuilder b,Matrix4f m,float a,float z,float r,float r2,float y,float y2,int col,int start,int end) {
        float x=Mth.sin(a),v=Mth.cos(a), x2=Mth.sin(z),v2=Mth.cos(z);
        b.addVertex(m,r*x,y,r*v).setColor(col|start<<24);
        b.addVertex(m,r*x2,y,r*v2).setColor(col|start<<24);
        b.addVertex(m,r2*x2,y2,r2*v2).setColor(col|end<<24);
        b.addVertex(m,r2*x,y2,r2*v).setColor(col|end<<24);
    }
    private static void quad(BufferBuilder b,Matrix4f m,float x,float u,float z,float v,int c,int a) {
        int col=c|a<<24;
        b.addVertex(m,x,0,z).setColor(col); b.addVertex(m,u,0,z).setColor(col);
        b.addVertex(m,u,0,v).setColor(col); b.addVertex(m,x,0,v).setColor(col);
    }
}
