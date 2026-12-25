package br.akujo.core.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Peças visuais compartilhadas pelas telas; a aparência vem do {@link Theme}. */
public final class Ui {
    /** Espaço já ocupado no alto da tela pelas barras de chefe. */
    public static int topUsed;

    /** O Qi e a vocação ficam ao lado da barra de atalhos; em telas estreitas vão para o alto, longe do chat e sob as barras de chefe. */
    public static int statusY(GuiGraphics g) {
        return g.guiWidth() >= 500 ? g.guiHeight() - 34 : topUsed > 0 ? 20 + 45 * Math.max(1, (topUsed - 3) / 45) : 47;
    }

    public static int mix(int a, int b, float t) {
        int r = 0;
        for (int s = 0; s <= 24; s += 8) {
            int x = a >>> s & 255, y = b >>> s & 255;
            r |= ((int) (x + (y - x) * t) & 255) << s;
        }
        return r;
    }

    public static int alpha(int rgb, int a) { return rgb & 0xFFFFFF | a << 24; }

    public static void panel(GuiGraphics g, int x, int y, int w, int h, Theme t) {
        g.fill(x + 3, y + 3, x + w + 3, y + h + 3, 0x70000000);
        g.blitSprite(t.sprite("panel"), x, y, w, h);
    }

    public static void plate(GuiGraphics g, Component c, int cx, int y, Theme t) {
        Font f = Minecraft.getInstance().font;
        int w = f.width(c) + 26;
        g.blitSprite(t.sprite("plate"), cx - w / 2, y, w, 17);
        g.drawString(f, c, cx - f.width(c) / 2, y + 5, t.title, !t.light);
    }

    public static void slot(GuiGraphics g, int x, int y, Theme t) { g.blitSprite(t.sprite("slot"), x, y, 18, 18); }

    public static void crest(GuiGraphics g, int x, int y, int size, Theme t) { g.blit(t.crest(), x, y, size, size, 0, 0, 40, 40, 40, 40); }

    /** Barra com moldura do tema em volta da área útil (x, y, w, h). */
    public static void bar(GuiGraphics g, int x, int y, int w, int h, float f, int from, int to, Theme t) {
        // Tudo com preenchimento simples: mods que juntam os desenhos da tela (ImmediatelyFast) põem as imagens por cima das cores
        if (h >= 4) { int e = 0xFF000000 | t.accent; g.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFF1A0E16); g.fill(x - 2, y - 2, x + w + 2, y - 1, e); g.fill(x - 2, y + h + 1, x + w + 2, y + h + 2, mix(e, 0xFF000000, .3f) | 0xFF000000); g.fill(x - 2, y - 1, x - 1, y + h + 1, e); g.fill(x + w + 1, y - 1, x + w + 2, y + h + 1, e); }
        else g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xC0100A10);
        int fw = Math.round(w * Math.clamp(f, 0f, 1f));
        for (int i = 0; i < fw; i++) g.fill(x + i, y, x + i + 1, y + h, mix(from, to, i / (float) w) | 0xFF000000);
        if (h > 2) g.fill(x, y, x + fw, y + 1, 0x60FFFFFF);
    }

    /** Texto que encolhe quando não cabe na largura. align: 0 esquerda, 1 centro, 2 direita. */
    public static void fit(GuiGraphics g, Component c, int x, int y, int w, int color, boolean shadow, int align) {
        Font f = Minecraft.getInstance().font; int n = f.width(c); float s = n <= w ? 1 : Math.max(.5f, w / (float) n);
        g.pose().pushPose(); g.pose().translate(x - n * s * align / 2f, y + (1 - s) * 4, 0); g.pose().scale(s, s, 1); g.drawString(f, c, 0, 0, color, shadow); g.pose().popPose();
    }

    /** Paisagem do clã cobrindo a área, recortada para não distorcer. */
    public static void scene(GuiGraphics g, Theme t, int x, int y, int w, int h, float a, float focusX) {
        float s = Math.max(w / 384f, h / 216f);
        int uw = (int) (w / s), uh = (int) (h / s);
        RenderSystem.enableBlend();
        g.setColor(1, 1, 1, a);
        g.blit(t.scene(), x, y, w, h, (384 - uw) * focusX, (216 - uh) * .6f, uw, uh, 384, 216);
        g.setColor(1, 1, 1, 1);
    }

    /** Pétalas, brasas ou neve caindo, conforme o tema. */
    public static void petals(GuiGraphics g, Theme t, int w, int h, int n, float a) {
        double time = System.currentTimeMillis() / 1000.0;
        RenderSystem.enableBlend();
        for (int i = 0; i < n; i++) {
            double p = i * 7.31, sp = 9 + i * 5 % 13, up = t == Theme.SHU ? -1 : 1;
            int y = (int) Math.floorMod((long) (p * 41 + time * sp * up), h + 16) - 8, x = (int) (Math.floorMod((long) (p * 97), w + 40) - 20 + Math.sin(time * .8 + p) * 14);
            g.setColor(1, 1, 1, a * (.55f + .45f * (float) Math.sin(time + p)));
            g.blit(t.petal(), x, y, 0, 0, 8, 8, 8, 8);
        }
        g.setColor(1, 1, 1, 1);
    }

    public static void title(GuiGraphics g, Component c, int cx, int y, float scale, int color) { title(g, c, cx, y, scale, color, true); }
    public static void title(GuiGraphics g, Component c, int cx, int y, float scale, int color, boolean shadow) {
        Font f = Minecraft.getInstance().font;
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(f, c, -f.width(c) / 2, 0, color, shadow);
        g.pose().popPose();
    }

    /** Desenha texto quebrado em linhas e devolve o próximo y. */
    public static int wrap(GuiGraphics g, Component c, int x, int y, int w, int color) {
        Font f = Minecraft.getInstance().font;
        for (FormattedCharSequence s : f.split(c, w)) { g.drawString(f, s, x, y, color, false); y += 10; }
        return y;
    }

    public static class Btn extends AbstractButton {
        private final Runnable action;
        private final Theme theme;
        private final boolean left;

        public Btn(int x, int y, int w, int h, Component c, Theme t, boolean left, Runnable r) { super(x, y, w, h, c); action = r; theme = t; this.left = left; }
        public Btn(int x, int y, int w, int h, Component c, Theme t, Runnable r) { this(x, y, w, h, c, t, false, r); }
        public Btn off(boolean off) { active = !off; return this; }

        @Override public void onPress() { action.run(); }

        @Override protected void renderWidget(GuiGraphics g, int mx, int my, float dt) {
            boolean hot = isHoveredOrFocused() && active;
            g.blitSprite(theme.sprite(!active ? "button_off" : hot ? "button_hover" : "button"), getX(), getY(), width, height);
            Font f = Minecraft.getInstance().font;
            int col = !active ? theme.muted : hot ? theme.light ? 0xFF2A1808 : 0xFFFFFFFF : theme.text;
            if (left) {
                g.drawString(f, "◆", getX() + 6, getY() + (height - 8) / 2, hot ? theme.title : theme.muted, false);
                var lines = f.split(getMessage(), width - 24);
                int y = getY() + (height - lines.size() * 10) / 2 + 1;
                for (var l : lines) { g.drawString(f, l, getX() + 17, y, col, !theme.light); y += 10; }
            } else fit(g, getMessage(), getX() + width / 2, getY() + (height - 8) / 2, width - 6, col, !theme.light, 1);
        }

        @Override protected void updateWidgetNarration(NarrationElementOutput o) { defaultButtonNarrationText(o); }
    }

    private Ui() {}
}
