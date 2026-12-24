package br.akujo.core.client;

import br.akujo.core.Clan;
import br.akujo.core.net.CorePackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class ClanScreen extends Screen {
    public ClanScreen() { super(Component.translatable("screen.akujo.clan")); }

    private int cardW() { return Math.min(94, (width - 40) / 5); }
    private int left() { return (width - cardW() * 5) / 2; }

    @Override protected void init() {
        for (Clan c : Clan.values())
            addRenderableWidget(new Ui.Btn(left() + c.ordinal() * cardW() + 8, height / 2 + 72, cardW() - 16, 18,
                    Component.translatable("screen.akujo.choose"), c.color, () -> {
                ClientPlayNetworking.send(new CorePackets.Action("clan", c.id));
                onClose();
            }));
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        super.renderBackground(g, mx, my, dt);
        Ui.title(g, title, width / 2, height / 2 - 118, 1.5f, Ui.GOLD);
        g.drawCenteredString(font, Component.translatable("screen.akujo.clan.sub"), width / 2, height / 2 - 101, Ui.MUTED);
        int top = height / 2 - 88;
        for (Clan c : Clan.values()) {
            int x = left() + c.ordinal() * cardW(), w = cardW() - 4;
            boolean hot = mx >= x && mx < x + w && my >= top && my < top + 184;
            int lift = hot ? 3 : 0;
            Ui.panel(g, x + 2, top - lift, w, 184, c.color);
            g.fillGradient(x + 6, top + 4 - lift, x + w - 2, top + 58 - lift, Ui.alpha(c.color, 200), Ui.alpha(c.dark, 200));
            Ui.title(g, Component.literal(c.kanji), x + 2 + w / 2, top + 13 - lift, 4f, 0xFFFFF6DC);
            Ui.title(g, c.display(), x + 2 + w / 2, top + 64 - lift, 1f, 0xFFFFFFFF);
            Ui.title(g, c.element(), x + 2 + w / 2, top + 76 - lift, 1f, 0xFFFFFFFF);
            Ui.wrap(g, Component.translatable("clan.akujo." + c.id + ".desc"), x + 9, top + 90 - lift, w - 12, Ui.CREAM);
        }
    }
}
