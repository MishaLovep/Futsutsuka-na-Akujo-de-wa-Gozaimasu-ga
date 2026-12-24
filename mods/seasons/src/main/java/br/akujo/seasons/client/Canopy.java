package br.akujo.seasons.client;

import br.akujo.core.Clan;
import br.akujo.seasons.Sky;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;

/** Abóbada de nuvens. A textura é periódica e cada banco tem sua própria velocidade. */
public final class Canopy {
    private static final int N = 128;
    private static final float[] map = new float[N*N];
    static {
        var random = new java.util.Random(2817);
        for (int i=0;i<map.length;i++) map[i]=random.nextFloat();
    }
    private static float sample(int x,int z) { return map[(z&127)*N+(x&127)]; }
    private static float noise(float x,float z) {
        int i=Mth.floor(x), j=Mth.floor(z);
        float u=x-i,v=z-j;
        return Mth.lerp(v*v*(3-2*v), Mth.lerp(u*u*(3-2*u),sample(i,j),sample(i+1,j)),
                Mth.lerp(u*u*(3-2*u),sample(i,j+1),sample(i+1,j+1)));
    }
    public static float cover(float dt) {
        var mc=Minecraft.getInstance();
        if (mc.level==null || mc.level.dimension()!=Level.OVERWORLD || mc.options.cloudStatus().get()==CloudStatus.OFF) return 0;
        return Math.max(mc.level.getRainLevel(dt), AkujoSeasonsClient.sky==Sky.WONDER ? AkujoSeasonsClient.haze*.7f : 0);
    }
    public static void draw(Matrix4f view,float dt) {
        float cover=cover(dt);
        if (cover<.01f) return;
        var l=Minecraft.getInstance().level;
        float storm=l.getThunderLevel(dt), sun=l.getSkyDarken(dt);
        boolean snow=AkujoSeasonsClient.sky==Sky.SNOW;
        boolean ash=AkujoSeasonsClient.sky==Sky.WONDER && AkujoSeasonsClient.here()==Clan.SHU;
        float t=((l.getGameTime()%128000)+dt)/1000f;
        float flash=l.getSkyFlashTime()>0 && !Minecraft.getInstance().options.hideLightningFlash().get() ? .24f : 0;
        int n=Minecraft.useFancyGraphics()?96:56, steps=n/4;
        RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.disableCull(); RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.setShaderColor(1,1,1,1);
        var b=Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_STRIP,DefaultVertexFormat.POSITION_COLOR);
        for (int row=0;row<steps;row++) {
            // Anda em ziguezague para que as junções entre faixas tenham área zero.
            for (int col=0;col<=n;col++) {
                float a=(row%2==0?col:n-col)*Mth.TWO_PI/n;
                for (int off=0;off<2;off++) {
                    float pitch=(row+off)*Mth.HALF_PI/steps, y=Mth.sin(pitch);
                    float x=Mth.cos(a)*Mth.cos(pitch),z=Mth.sin(a)*Mth.cos(pitch);
                    float u=x*5/(y+.39f),v=z*5/(y+.39f);
                    float density=noise(u-t,v)*.49f+noise(2*u-4*t,2*v-t)*.31f+noise(5*u-8*t,5*v)*.2f;
                    float edge=Mth.clamp((density-.29f)*2.5f,0,1);
                    float light=(.48f+sun*.52f)*((snow?.94f:.72f)-storm*.19f-edge*.31f-y*.09f);
                    light+=flash*(1-edge*.6f);
                    float alpha=cover*Math.min(1,y*6)*(.48f+.45f*edge+.07f*storm);
                    b.addVertex(view, x*48,y*48,z*48).setColor(
                        Math.min(1,light*(ash?1.25f:.78f)), light*.88f, Math.min(1,light+(ash?0:.085f)),alpha);
                }
            }
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.depthMask(true); RenderSystem.enableCull(); RenderSystem.disableBlend();
    }
    private Canopy() {}
}
