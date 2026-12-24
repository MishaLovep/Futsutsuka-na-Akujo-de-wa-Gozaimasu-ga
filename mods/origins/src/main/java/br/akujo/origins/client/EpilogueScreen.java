package br.akujo.origins.client;

import br.akujo.core.ModSounds;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Epílogo: a passagem se abre, e a escolha é de quem viveu a história. */
public class EpilogueScreen extends Screen {
    private int page;
    private boolean peeked;
    private long since = System.currentTimeMillis();

    public EpilogueScreen() { super(Component.empty()); }
    private float age() { return (System.currentTimeMillis() - since) / 1000f; }
    private void go(int p) { page = p; since = System.currentTimeMillis(); rebuildWidgets(); }

    @Override protected void init() {
        if (page == 0) minecraft.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.get("boss_win"), 1));
        if (page == 2) {
            addRenderableWidget(new Ui.Btn(width / 2 - 170, height - 40, 160, 20, Component.translatable("screen.akujo.stay"), Theme.mine(), () -> go(4)));
            addRenderableWidget(new Ui.Btn(width / 2 + 10, height - 40, 160, 20, Component.translatable("screen.akujo.peek"), Theme.COURT, () -> { peeked = true; go(3); }));
        }
        if (page == 5) addRenderableWidget(new Ui.Btn(width / 2 - 70, height - 40, 140, 20, Component.translatable("screen.akujo.live"), Theme.mine(), this::onClose));
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean mouseClicked(double x, double y, int b) {
        if (super.mouseClicked(x, y, b)) return true;
        if (page != 2 && page < 5 && age() > 1) go(page == 1 ? 2 : page + 1);
        return true;
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        g.fill(0, 0, width, height, 0xFF050308);
        float t = age(), in = Mth.clamp(t / 1.2f, 0, 1);
        if (page >= 4) { Ui.scene(g, Theme.mine(), 0, 0, width, height, in, .5f); Ui.petals(g, Theme.mine(), width, height, 60, .9f); }
        else {
            float k = Math.max(width / 384f, height / 216f) * 1.05f; int w = (int) (384 * k), h = (int) (216 * k);
            com.mojang.blaze3d.systems.RenderSystem.enableBlend(); g.setColor(1, 1, 1, in);
            g.blit(ResourceLocation.fromNamespaceAndPath("akujo_origins", "textures/gui/story/scene_" + (page == 0 ? 1 : page == 3 ? 0 : 2) + ".png"), (width - w) / 2, (height - h) / 2, w, h, 0, 0, 384, 216, 384, 216);
            g.setColor(1, 1, 1, 1); Ui.petals(g, Theme.COURT, width, height, 30, .6f);
        }
        if (page == 5) { Ui.title(g, Component.translatable("story.akujo.end"), width / 2, height / 3, 3, 0xFFFFF0D0); Ui.title(g, Component.translatable(peeked ? "story.akujo.end_peek" : "story.akujo.end_stay"), width / 2, height / 3 + 36, 1, 0xFFFFE0C0); return; }
        g.fillGradient(0, height - 104, width, height, 0, 0xE0000000);
        int y = height - (page == 2 ? 82 : 62), a = (int) (255 * Mth.clamp(t / .9f, .03f, 1));
        for (var l : font.split(Component.translatable("story.akujo.epilogue_" + page), Math.min(380, width - 60))) { g.drawString(font, l, (width - font.width(l)) / 2, y, 0xFFF4E8 | a << 24, true); y += 12; }
    }
}
