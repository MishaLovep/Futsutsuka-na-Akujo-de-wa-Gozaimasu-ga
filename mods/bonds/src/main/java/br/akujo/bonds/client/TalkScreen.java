package br.akujo.bonds.client;

import br.akujo.bonds.BondPackets;
import br.akujo.bonds.Bonds;
import br.akujo.core.Clan;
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
    private Clan clan = Clan.KOU;
    private float shown;
    private boolean built;

    public TalkScreen(BondPackets.Talk t) { super(Component.empty()); show(t); }

    public void show(BondPackets.Talk t) {
        talk = t;
        String[] h = t.header().split("\\|", -1);
        name = h[0]; title2 = h[1];
        Clan c = Clan.byId(h[2]);
        if (c != null) clan = c;
        shown = 0; built = false;
        clearWidgets();
    }

    private int boxW() { return Math.min(width - 20, 430); }
    private int boxX() { return (width - boxW()) / 2; }
    private int textX() { return boxX() + 112; }
    private int textW() { return boxW() - 126; }
    private int optH() { return Math.max(1, talk.options().size()) * 17 + 6; }
    private int textH() { return Math.max(52, font.split(Component.literal(talk.text()), textW()).size() * 10 + 34); }
    private int boxH() { return Math.max(132, textH() + optH() + 6); }
    private int boxY() { return height - boxH() - 12; }

    @Override protected void init() { built = false; }

    private void buildOptions() {
        built = true;
        if (talk.options().isEmpty()) {
            addRenderableWidget(new Ui.Btn(textX(), boxY() + textH() + 2, textW(), 15, Component.translatable("screen.akujo.leave"), clan.color, true, this::onClose));
            return;
        }
        for (int i = 0; i < talk.options().size(); i++) {
            int k = i;
            addRenderableWidget(new Ui.Btn(textX(), boxY() + textH() + 2 + i * 17, textW(), 15, Component.literal(talk.options().get(i)), clan.color, true, () -> {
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
        Ui.panel(g, x, y, w, h, clan.color);
        // Retrato
        int px = x + 9, py = y + 9, pw = 94, ph = h - 18;
        g.fillGradient(px, py, px + pw, py + ph, Ui.alpha(Ui.mix(clan.color, 0xFFF3DC, .35f), 255), Ui.alpha(clan.dark, 255));
        Ui.title(g, Component.literal(clan.kanji), px + pw / 2, py + ph / 2 - 34, 8f, 0x30FFFFFF);
        if (minecraft.level.getEntity(talk.entity()) instanceof LivingEntity e)
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, px + 1, py + 1, px + pw - 1, py + ph - 1, 66, 0.36f, mx, my, e);
        g.renderOutline(px, py, pw, ph, Ui.GOLD);
        // Nome, título e laço
        g.drawString(font, Component.literal(name).withColor(0xFFE9B8), textX(), y + 10, 0xFFFFFFFF);
        g.drawString(font, title2, textX() + font.width(name) + 6, y + 10, Ui.MUTED);
        Bonds.Tier t = Bonds.Tier.of(talk.affection());
        Component tier = Component.translatable("tier.akujo." + t.id);
        g.drawString(font, tier, x + w - 12 - font.width(tier), y - 11, 0xFFFFC7DC);
        float f = t == Bonds.Tier.SWORN ? 1 : t == Bonds.Tier.FOE ? 0 : (talk.affection() - t.min) / (float) (t.next() - t.min);
        Ui.bar(g, x + w - 20 - font.width(tier) - 60, y - 10, 56, 5, f, 0xFF8A2F55, 0xFFFFB0CC);
        g.fill(textX(), y + 21, x + w - 12, y + 22, Ui.GOLD_DARK);
        Ui.wrap(g, Component.literal(talk.text().substring(0, (int) shown)), textX(), y + 27, textW(), Ui.CREAM);
    }
}
