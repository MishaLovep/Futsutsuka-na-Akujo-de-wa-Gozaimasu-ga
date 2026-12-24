package br.akujo.seasons.client;

import br.akujo.core.Clan;
import br.akujo.seasons.Sky;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** Cortinas de luz no céu de Gen, nas noites de aurora. */
final class Aurora {
    private static float previous, shown;

    static void tick(boolean visible) {
        previous = shown;
        shown += ((visible ? 1 : 0) - shown) * .035f;
    }

    static void clear() { previous = shown = 0; }

    static void render(WorldRenderContext c) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float opacity = Mth.lerp(c.tickCounter().getGameTimeDeltaPartialTick(false), previous, shown);
        if (opacity < .02f) return;
        float t = (mc.level.getGameTime() + c.tickCounter().getGameTimeDeltaPartialTick(false)) * .012f, far = Math.min(190, mc.options.getEffectiveRenderDistance() * 16 * .9f);
        Matrix4f m = c.matrixStack().last().pose();
        RenderSystem.enableBlend(); RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.disableCull(); RenderSystem.enableDepthTest(); RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int k = 0; k < 3; k++) {
            float r0 = far * (.55f + k * .18f), base = 46 + k * 12;
            int n = 56;
            for (int i = 0; i < n; i++) {
                float[] p = at(i, k, t, r0), q = at(i + 1, k, t, r0);
                float a0 = p[2] * opacity, a1 = q[2] * opacity, h0 = 30 + 16 * Mth.sin(i * .5f + t + k), h1 = 30 + 16 * Mth.sin((i + 1) * .5f + t + k);
                b.addVertex(m, p[0], base, p[1]).setColor(.25f, 1f, .62f, a0); b.addVertex(m, q[0], base, q[1]).setColor(.25f, 1f, .62f, a1);
                b.addVertex(m, q[0], base + h1, q[1]).setColor(.62f, .34f, 1f, 0); b.addVertex(m, p[0], base + h0, p[1]).setColor(.62f, .34f, 1f, 0);
            }
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.depthMask(true); RenderSystem.enableCull(); RenderSystem.defaultBlendFunc(); RenderSystem.disableBlend();
    }

    private static float[] at(int i, int k, float t, float r) {
        float a = i * .085f + k * 1.7f + t * .05f, w = r + 12 * Mth.sin(i * .32f + t * 1.3f + k * 2);
        float edge = Mth.sin(Mth.clamp(i / 56f, 0, 1) * Mth.PI);
        return new float[]{Mth.cos(a) * w, Mth.sin(a) * w, edge * (.3f + .2f * Mth.sin(i * .9f + t * 3 + k))};
    }
    private Aurora() {}
}
