package br.akujo.bonds.client;

import br.akujo.bonds.BondPackets;
import br.akujo.bonds.Bonds;
import br.akujo.core.Clan;
import br.akujo.core.client.Ui;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Diário: missões em curso e relações. */
public class JournalScreen extends Screen {
    private final BondPackets.Journal j;
    private boolean relations;
    private int page;

    public JournalScreen(BondPackets.Journal j) { super(Component.translatable("key.akujo.journal")); this.j = j; }

    private int x() { return width / 2 - 170; }
    private int y() { return height / 2 - 110; }
    private int per() { return relations ? 5 : 3; }
    private int size() { return relations ? j.relations().size() : j.quests().size(); }

    @Override protected void init() {
        clearWidgets();
        addRenderableWidget(new Ui.Btn(x() + 14, y() + 12, 100, 16, Component.translatable("screen.akujo.quests"), relations ? 0x553333 : 0xD8362F, () -> { relations = false; page = 0; init(); }));
        addRenderableWidget(new Ui.Btn(x() + 118, y() + 12, 100, 16, Component.translatable("screen.akujo.relations"), relations ? 0xD8362F : 0x553333, () -> { relations = true; page = 0; init(); }));
        if (page > 0) addRenderableWidget(new Ui.Btn(x() + 256, y() + 12, 30, 16, Component.literal("<"), 0xB08D3C, () -> { page--; init(); }));
        if ((page + 1) * per() < size()) addRenderableWidget(new Ui.Btn(x() + 290, y() + 12, 30, 16, Component.literal(">"), 0xB08D3C, () -> { page++; init(); }));
        if (!relations) for (int i = 0; i < per() && page * per() + i < size(); i++) {
            var q = j.quests().get(page * per() + i);
            addRenderableWidget(new Ui.Btn(x() + 256, y() + 38 + i * 58, 68, 14, Component.translatable("screen.akujo.abandon"), 0x7A2020,
                    () -> ClientPlayNetworking.send(new BondPackets.Choose(0, q.id()))));
        }
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        super.renderBackground(g, mx, my, dt);
        Ui.panel(g, x(), y(), 340, 220, 0xB08D3C);
        if (size() == 0) g.drawCenteredString(font, Component.translatable(relations ? "screen.akujo.no_relations" : "screen.akujo.no_quests"), width / 2, height / 2, Ui.MUTED);
        for (int i = 0; i < per() && page * per() + i < size(); i++) {
            int k = page * per() + i;
            if (relations) {
                var r = j.relations().get(k);
                Clan c = Clan.byId(r.clan());
                int ry = y() + 36 + i * 34, col = c == null ? 0x888888 : c.color;
                g.fillGradient(x() + 14, ry, x() + 326, ry + 30, Ui.alpha(col, 80), 0x40000000);
                g.fillGradient(x() + 14, ry, x() + 40, ry + 30, Ui.alpha(col, 255), Ui.alpha(c == null ? 0 : c.dark, 255));
                if (c != null) Ui.title(g, Component.literal(c.kanji), x() + 27, ry + 8, 1.8f, 0xFFFFF6DC);
                g.drawString(font, r.name(), x() + 48, ry + 5, 0xFFFFE9B8);
                g.drawString(font, r.title(), x() + 48, ry + 17, Ui.MUTED);
                Bonds.Tier t = Bonds.Tier.of(r.affection());
                Component tc = Component.translatable("tier.akujo." + t.id);
                g.drawString(font, tc, x() + 318 - font.width(tc), ry + 5, 0xFFFFC7DC);
                Ui.bar(g, x() + 238, ry + 18, 80, 5, Math.max(0, r.affection()) / 180f, 0xFF8A2F55, 0xFFFFB0CC);
            } else {
                var q = j.quests().get(k);
                int ry = y() + 36 + i * 58;
                g.fillGradient(x() + 14, ry, x() + 326, ry + 54, 0x50D9B25A, 0x30000000);
                g.drawString(font, q.title(), x() + 20, ry + 5, 0xFFFFE9B8);
                Ui.wrap(g, Component.literal(q.desc()), x() + 20, ry + 17, 232, Ui.CREAM);
                g.drawString(font, q.giver(), x() + 258, ry + 20, Ui.MUTED);
                Ui.bar(g, x() + 258, ry + 33, 60, 5, q.progress() / (float) q.count(), 0xFF6E1018, 0xFFE8B23A);
                g.drawString(font, q.progress() + "/" + q.count(), x() + 258, ry + 42, Ui.CREAM);
            }
        }
        g.drawCenteredString(font, Component.translatable("screen.akujo.done", j.done()), width / 2, y() + 206, Ui.MUTED);
    }
}
