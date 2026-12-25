package br.akujo.core.client;

import br.akujo.core.AkujoCore;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;

/**
 * Recado do jogo para o shader Luz do Reino: uma textura de oito pontos com o clã da região, a estação, o tempo e o domínio.
 * Os mods escrevem o que querem em want; aqui os valores mudam aos poucos. Sem shader, não faz diferença nenhuma.
 */
public final class ShaderState {
    /** 0 a 3 cor do clã e força; 4 a 7 cor da estação e força; 8 nublado, 9 névoa, 10 fenômeno; 12 domínio, 13 tempestade; 16 a 19 cor do clima da região e força; 20 chuva, 21 neve, 22 trovoada. */
    private static final float[] want = new float[32], now = new float[32];
    private static DynamicTexture tex; private static int last;

    public static void color(int at, int rgb, float force) { want[at] = (rgb >> 16 & 255) / 255f; want[at + 1] = (rgb >> 8 & 255) / 255f; want[at + 2] = (rgb & 255) / 255f; want[at + 3] = force; }
    public static void set(int at, float v) { want[at] = v; }
    /** Sem transição: ao trocar de dimensão. */
    public static void jump() { System.arraycopy(want, 0, now, 0, 32); }

    static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.level == null) return;
            if (tex == null) { tex = new DynamicTexture(8, 1, false); Minecraft.getInstance().getTextureManager().register(AkujoCore.id("dynamic/light"), tex); last = -1; }
            int sum = 1; NativeImage im = tex.getPixels(); if (im == null) return;
            for (int i = 0; i < 32; i++) now[i] += (want[i] - now[i]) * .045f;
            now[15] = .5f; // assinatura que o shader confere
            for (int i = 0; i < 8; i++) { int v = 0; for (int k = 0; k < 4; k++) v |= Math.round(Math.clamp(now[i * 4 + k], 0f, 1f) * 255) << k * 8; im.setPixelRGBA(i, 0, v); sum = sum * 31 + v; }
            if (sum != last) { last = sum; tex.upload(); }
        });
    }
    private ShaderState() {}
}
