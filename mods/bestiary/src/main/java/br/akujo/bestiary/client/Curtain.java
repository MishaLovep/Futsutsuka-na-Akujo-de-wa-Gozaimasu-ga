package br.akujo.bestiary.client;

import br.akujo.bestiary.Domain;
import br.akujo.core.ModSounds;
import br.akujo.core.client.Ui;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** Passagem entre os mundos: a tinta fecha pelas bordas, some o mundo, e do outro lado ela se abre. */
final class Curtain {
    private static float ink; private static int phase = -1; private static long since; private static String domain = ""; private static long word = -1; private static int kind;

    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(Domain.Veil.TYPE, (v, c) -> {
            switch (v.phase()) {
                case 0 -> { phase = 0; since = now(); domain = v.domain(); }
                case 1 -> { phase = 1; since = now() + 500; }
                case 2 -> { phase = 1; since = now() + 1900; ink = 1; word = now(); kind = 2; c.client().getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.get("stagger"), .5f)); }
                case 3 -> { word = now() + 700; kind = 3; c.client().getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.get("boss_win"), 1)); }
                default -> { }
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> { phase = -1; ink = 0; word = -1; });
        HudRenderCallback.EVENT.register((g, dt) -> draw(g));
        // Também por cima da tela de carregamento, para o mundo só reaparecer pronto
        ScreenEvents.AFTER_INIT.register((mc, s, w, h) -> ScreenEvents.afterRender(s).register((x, g, mx, my, d) -> { if (ink > 0) { g.pose().pushPose(); g.pose().translate(0, 0, 900); draw(g); g.pose().popPose(); } }));
    }
    private static long now() { return System.currentTimeMillis(); }

    private static void draw(GuiGraphics g) {
        long t = now();
        if (phase == 0) { ink = Mth.clamp((t - since) / 1900f, 0, 1); if (t - since > 9000) phase = 1; }
        else if (phase == 1) { ink = 1 - Mth.clamp((t - since) / 1500f, 0, 1); if (ink <= 0) phase = -1; }
        int w = g.guiWidth(), h = g.guiHeight();
        if (ink > 0) {
            if (ink >= .995f) g.fill(0, 0, w, h, 0xFF050308);
            else {
                g.fill(0, 0, w, h, Ui.alpha(0x050308, (int) (Math.min(1, ink * 1.25f) * 190)));
                int c = 12, nx = w / c + 1, ny = h / c + 1; float k = ink * 1.45f; // manchas que crescem das bordas para o meio
                for (int x = 0; x < nx; x++) for (int y = 0; y < ny; y++) {
                    float dx = (x + .5f) / nx * 2 - 1, dy = (y + .5f) / ny * 2 - 1, edge = 1.25f - Mth.sqrt(dx * dx * .8f + dy * dy * .8f), n = Math.floorMod(x * 7919 ^ y * 104729 ^ (x + y) * 31, 97) / 97f, s = Mth.clamp((k - edge * .85f - n * .3f + .22f) * 4, 0, 1);
                    if (s <= 0) continue; int r = Math.round(c * .5f * s + 1), cx = x * c + c / 2, cy = y * c + c / 2; g.fill(cx - r, cy - r, cx + r, cy + r, 0xFF050308);
                }
            }
            if (phase == 0 && ink > .55f || phase == 1 && kind != 2 && ink > .5f && !domain.isEmpty()) { float a = Mth.clamp((ink - .55f) * 3, 0, 1); Ui.title(g, Component.translatable("domain.akujo." + domain), w / 2, h / 2 - 14, 2, Ui.alpha(0xF4E4C4, Math.max(5, (int) (255 * a)))); Component q = Component.translatable("domain.akujo." + domain + ".line"); var f = Minecraft.getInstance().font; g.drawString(f, q, (w - f.width(q)) / 2, h / 2 + 14, Ui.alpha(0xB8A898, Math.max(5, (int) (255 * a)))); }
        }
        if (word > 0 && t > word) { // CAIU / VENCIDO
            float p = (t - word) / 3600f; if (p >= 1) { word = -1; kind = 0; return; }
            float a = Math.min(1, p * 5) * Math.min(1, (1 - p) * 4); int col = kind == 2 ? 0xC02030 : 0xFFD87A, y = h / 2 - 12;
            g.fillGradient(0, y - 30, w, y + 10, 0, Ui.alpha(0, (int) (170 * a))); g.fillGradient(0, y + 10, w, y + 50, Ui.alpha(0, (int) (170 * a)), 0);
            Ui.title(g, Component.translatable(kind == 2 ? "domain.akujo.fell" : "domain.akujo.won"), w / 2, y - 4, 2.4f + p * .35f, Ui.alpha(col, Math.max(5, (int) (255 * a))));
        }
    }
    private Curtain() {}
}
