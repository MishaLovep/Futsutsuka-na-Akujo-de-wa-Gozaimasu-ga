package br.akujo.core.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** Peças visuais compartilhadas: painéis de laca escura com filete dourado. */
public final class Ui {
    public static final int GOLD = 0xFFD9B25A, GOLD_DARK = 0xFF7A5A22, CREAM = 0xFFF3E7CC, MUTED = 0xFFB8A888;

    public static int mix(int a, int b, float t) {
        int r = 0;
        for (int s = 0; s <= 24; s += 8) {
            int x = a >>> s & 255, y = b >>> s & 255;
            r |= ((int) (x + (y - x) * t) & 255) << s;
        }
        return r;
    }

    public static int alpha(int rgb, int a) { return rgb & 0xFFFFFF | a << 24; }

    public static void panel(GuiGraphics g, int x, int y, int w, int h, int accent) {
        g.fill(x + 3, y + 3, x + w + 3, y + h + 3, 0x66000000);
        g.fillGradient(x, y, x + w, y + h, 0xF2321A1C, 0xF2150C12);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + Math.min(h - 1, 26), alpha(accent, 90), alpha(accent, 0));
        g.renderOutline(x, y, w, h, GOLD_DARK);
        g.renderOutline(x + 2, y + 2, w - 4, h - 4, GOLD);
        // Cantoneiras em grega
        for (int cx = 0; cx < 2; cx++)
            for (int cy = 0; cy < 2; cy++) {
                int ax = cx == 0 ? x + 4 : x + w - 11, ay = cy == 0 ? y + 4 : y + h - 11;
                g.renderOutline(ax, ay, 7, 7, GOLD_DARK);
                g.fill(ax + 2, ay + 2, ax + 5, ay + 5, GOLD);
            }
    }

    public static void bar(GuiGraphics g, int x, int y, int w, int h, float f, int from, int to) {
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, GOLD_DARK);
        g.fill(x, y, x + w, y + h, 0xFF1A1016);
        int fw = Math.round(w * Math.clamp(f, 0f, 1f));
        for (int i = 0; i < fw; i++) g.fill(x + i, y, x + i + 1, y + h, mix(from, to, i / (float) w) | 0xFF000000);
        g.fill(x, y, x + fw, y + 1, 0x55FFFFFF);
    }

    public static void title(GuiGraphics g, Component c, int cx, int y, float scale, int color) {
        Font f = Minecraft.getInstance().font;
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(f, c, -f.width(c) / 2, 0, color);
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
        private final int accent;
        private final boolean left;

        public Btn(int x, int y, int w, int h, Component c, int accent, boolean left, Runnable r) {
            super(x, y, w, h, c);
            this.action = r; this.accent = accent; this.left = left;
        }
        public Btn(int x, int y, int w, int h, Component c, int accent, Runnable r) { this(x, y, w, h, c, accent, false, r); }

        @Override public void onPress() { action.run(); }

        @Override protected void renderWidget(GuiGraphics g, int mx, int my, float dt) {
            boolean hot = isHoveredOrFocused() && active;
            int top = mix(0xFF2A1A1E, accent | 0xFF000000, hot ? 0.55f : active ? 0.25f : 0.05f);
            g.fillGradient(getX(), getY(), getX() + width, getY() + height, top, mix(top, 0xFF000000, 0.45f));
            g.renderOutline(getX(), getY(), width, height, hot ? GOLD : GOLD_DARK);
            Font f = Minecraft.getInstance().font;
            int col = active ? hot ? 0xFFFFFFFF : CREAM : 0xFF77685A;
            if (left) {
                if (hot) g.fill(getX() + 3, getY() + height / 2 - 2, getX() + 7, getY() + height / 2 + 2, GOLD);
                var lines = f.split(getMessage(), width - 18);
                int y = getY() + (height - lines.size() * 10) / 2 + 1;
                for (var l : lines) { g.drawString(f, l, getX() + 11, y, col, false); y += 10; }
            } else g.drawCenteredString(f, getMessage(), getX() + width / 2, getY() + (height - 8) / 2, col);
        }

        @Override protected void updateWidgetNarration(NarrationElementOutput o) { defaultButtonNarrationText(o); }
    }

    private Ui() {}
}
