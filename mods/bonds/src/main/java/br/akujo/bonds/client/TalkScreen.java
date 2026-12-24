package br.akujo.bonds.client;

import br.akujo.bonds.BondPackets;
import br.akujo.bonds.Bonds;
import br.akujo.core.Clan;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;

/** Conversa: retrato vivo à esquerda, fala escrita aos poucos e respostas embaixo. */
public class TalkScreen extends Screen {
    private BondPackets.Talk talk;
    private String name = "", title2 = "";
    private Theme theme = Theme.COURT;
    private float shown;
    private boolean built;

    public TalkScreen(BondPackets.Talk t) { super(Component.empty()); show(t); }

    public void show(BondPackets.Talk t) {
        talk = t;
        String[] h = t.header().split("\\|", -1);
        name = h[0]; title2 = h[1];
        Clan c = Clan.byId(h[2]);
        theme = Theme.of(c);
        shown = 0; built = false;
        clearWidgets();
    }

    private int boxW() { return Math.min(width - 20, 430); }
    private int boxX() { return (width - boxW()) / 2; }
    private int textX() { return boxX() + 112; }
    private int textW() { return boxW() - 126; }
    private int optH() { return Math.max(1, talk.options().size()) * 17 + 12; }
    private int textH() { return Math.max(54, font.split(Component.literal(talk.text()), textW()).size() * 10 + 36); }
    private int boxH() { return Math.max(132, textH() + optH() + 6); }
    private int boxY() { return height - boxH() - 12; }

    @Override protected void init() { built = false; }

    private void buildOptions() {
        built = true;
        if (talk.options().isEmpty()) {
            addRenderableWidget(new Ui.Btn(textX(), boxY() + textH() + 2, textW(), 15, Component.translatable("screen.akujo.leave"), theme, true, this::onClose));
            return;
        }
        for (int i = 0; i < talk.options().size(); i++) {
            int k = i;
            addRenderableWidget(new Ui.Btn(textX(), boxY() + textH() + 2 + i * 17, textW(), 15, Component.literal(talk.options().get(i)), theme, true, () -> {
                clearWidgets();
                ClientPlayNetworking.send(new BondPackets.Choose(k, ""));
            }));
        }
    }

    @Override public void tick() {
        int len = talk.text().length();
        if (shown < len) {
            shown = Math.min(len, shown + 2.6f);
            if ((int) shown % 3 == 0) minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BAMBOO_WOOD_BUTTON_CLICK_ON, 1.7f, 0.12f));
        } else if (!built) buildOptions();
    }

    @Override public boolean mouseClicked(double x, double y, int b) {
        if (shown < talk.text().length()) { shown = talk.text().length(); return true; }
        return super.mouseClicked(x, y, b);
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void onClose() {
        ClientPlayNetworking.send(new BondPackets.Choose(-1, ""));
        super.onClose();
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        g.fillGradient(0, height / 3, width, height, 0x00000000, 0xB0000000);
        int x = boxX(), y = boxY(), w = boxW(), h = boxH();
        Ui.petals(g, theme, width, height, 18, .5f);
        Ui.panel(g, x, y, w, h, theme);
        // Retrato diante da paisagem do clã
        int px = x + 13, py = y + 13, pw = 88, ph = h - 26;
        g.fill(px - 2, py - 2, px + pw + 2, py + ph + 2, 0xFF000000 | theme.accent);
        Ui.scene(g, theme, px, py, pw, ph, 1, .2f);
        if (minecraft.level.getEntity(talk.entity()) instanceof LivingEntity e)
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, px, py, px + pw, py + ph, 60, 0.3f, mx, my, e);
        Ui.crest(g, px - 7, py - 7, 22, theme);
        // Nome, título e laço
        g.drawString(font, name, textX(), y + 14, theme.title, !theme.light);
        g.drawString(font, title2, textX() + font.width(name) + 6, y + 14, theme.muted, false);
        Bonds.Tier t = Bonds.Tier.of(talk.affection());
        Component tier = Component.translatable("tier.akujo." + t.id);
        Ui.plate(g, tier, x + w - font.width(tier) / 2 - 24, y - 13, theme);
        float f = t == Bonds.Tier.SWORN ? 1 : t == Bonds.Tier.FOE ? 0 : (talk.affection() - t.min) / (float) (t.next() - t.min);
        Ui.bar(g, x + w - 118 - font.width(tier), y - 6, 62, 4, f, 0xFF8A2F55, 0xFFFFB0CC, theme);
        g.fill(textX(), y + 25, x + w - 14, y + 26, Ui.alpha(theme.accent, 160));
        Ui.wrap(g, Component.literal(talk.text().substring(0, (int) shown)), textX(), y + 30, textW(), theme.text);
    }
}
