package br.akujo.bonds.client;

import br.akujo.bonds.BondPackets;
import br.akujo.bonds.Bonds;
import br.akujo.core.Clan;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Diário: missões em curso e relações. */
public class JournalScreen extends Screen {
    private final BondPackets.Journal j;
    private final Theme theme = Theme.mine();
    private boolean relations;
    private int page;

    public JournalScreen(BondPackets.Journal j) { super(Component.translatable("key.akujo.journal")); this.j = j; }

    private int x() { return width / 2 - 170; }
    private int y() { return Math.max(16, height / 2 - 110); }
    private int per() { return relations ? 5 : 3; }
    private int size() { return relations ? j.relations().size() : j.quests().size(); }

    @Override protected void init() {
        clearWidgets();
        addRenderableWidget(new Ui.Btn(x() + 14, y() + 12, 100, 16, Component.translatable("screen.akujo.quests"), theme, () -> { relations = false; page = 0; init(); }).off(!relations));
        addRenderableWidget(new Ui.Btn(x() + 118, y() + 12, 100, 16, Component.translatable("screen.akujo.relations"), theme, () -> { relations = true; page = 0; init(); }).off(relations));
        if (page > 0) addRenderableWidget(new Ui.Btn(x() + 256, y() + 12, 30, 16, Component.literal("<"), theme, () -> { page--; init(); }));
        if ((page + 1) * per() < size()) addRenderableWidget(new Ui.Btn(x() + 290, y() + 12, 30, 16, Component.literal(">"), theme, () -> { page++; init(); }));
        if (!relations) for (int i = 0; i < per() && page * per() + i < size(); i++) {
            var q = j.quests().get(page * per() + i);
            addRenderableWidget(new Ui.Btn(x() + 256, y() + 38 + i * 58, 68, 14, Component.translatable("screen.akujo.abandon"), theme,
                    () -> ClientPlayNetworking.send(new BondPackets.Choose(0, q.id()))));
        }
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        super.renderBackground(g, mx, my, dt);
        Ui.panel(g, x() - 6, y() - 8, 352, Math.min(238, height - y() + 4), theme);
        Ui.plate(g, title, width / 2, y() - 15, theme);
        if (size() == 0) g.drawCenteredString(font, Component.translatable(relations ? "screen.akujo.no_relations" : "screen.akujo.no_quests"), width / 2, height / 2, theme.muted);
        for (int i = 0; i < per() && page * per() + i < size(); i++) {
            int k = page * per() + i;
            if (relations) {
                var r = j.relations().get(k);
                Theme t = Theme.of(Clan.byId(r.clan()));
                int ry = y() + 36 + i * 34;
                Ui.scene(g, t, x() + 14, ry, 312, 30, 1, .3f);
                g.fillGradient(x() + 14, ry, x() + 326, ry + 30, 0xA0000000, 0xC0000000);
                g.renderOutline(x() + 14, ry, 312, 30, 0xFF000000 | t.accent);
                Ui.crest(g, x() + 17, ry + 2, 26, t);
                g.drawString(font, r.name(), x() + 50, ry + 5, 0xFFFFE9B8);
                g.drawString(font, r.title(), x() + 50, ry + 17, 0xFFD0C0B0);
                Bonds.Tier b = Bonds.Tier.of(r.affection());
                Component tc = Component.translatable("tier.akujo." + b.id);
                g.drawString(font, tc, x() + 320 - font.width(tc), ry + 5, 0xFFFFC7DC);
                Ui.bar(g, x() + 238, ry + 19, 80, 4, Math.max(0, r.affection()) / 180f, 0xFF8A2F55, 0xFFFFB0CC, t);
            } else {
                var q = j.quests().get(k);
                int ry = y() + 36 + i * 58;
                g.fillGradient(x() + 14, ry, x() + 326, ry + 54, Ui.alpha(theme.accent, 70), Ui.alpha(theme.accent, 20));
                g.renderOutline(x() + 14, ry, 312, 54, Ui.alpha(theme.accent, 150));
                g.drawString(font, q.title(), x() + 20, ry + 5, theme.title, !theme.light);
                Ui.wrap(g, Component.literal(q.desc()), x() + 20, ry + 17, 232, theme.text);
                g.drawString(font, q.giver(), x() + 258, ry + 20, theme.muted, false);
                Ui.bar(g, x() + 260, ry + 33, 60, 4, q.progress() / (float) q.count(), 0xFF6E1018, 0xFFE8B23A, theme);
                g.drawString(font, q.progress() + "/" + q.count(), x() + 258, ry + 43, theme.text, false);
            }
        }
        Component d = Component.translatable("screen.akujo.done", j.done());
        g.drawString(font, d, width / 2 - font.width(d) / 2, Math.min(y() + 211, height - 26), theme.muted, false);
    }
}
