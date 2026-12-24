package br.akujo.harvest.client;

import br.akujo.core.Clan;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import br.akujo.harvest.farm.Crop;
import br.akujo.harvest.farm.Farm;
import br.akujo.seasons.AkujoSeasons;
import br.akujo.seasons.Season;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** O que plantar, onde e quando. As plantas da estação atual vêm em destaque. */
public class AlmanacScreen extends Screen {
    private Clan tab;
    private boolean all = true;

    public AlmanacScreen() { super(Component.translatable("screen.akujo.almanac")); }

    private Theme theme() { return all ? Theme.mine() : Theme.of(tab); }
    private int x() { return width / 2 - 190; }
    private int y() { return height / 2 - 106; }
    @Override public boolean isPauseScreen() { return false; }

    @Override protected void init() {
        addRenderableWidget(new Ui.Btn(x() + 12, y() + 14, 52, 16, Component.translatable("screen.akujo.almanac_all"), Theme.mine(), () -> { all = true; rebuildWidgets(); }).off(all));
        for (Clan c : Clan.values()) addRenderableWidget(new Ui.Btn(x() + 68 + c.ordinal() * 61, y() + 14, 58, 16, Component.translatable("clan.akujo." + c.id), Theme.of(c), () -> { all = false; tab = c; rebuildWidgets(); }).off(!all && tab == c));
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        super.renderBackground(g, mx, my, dt);
        Theme t = theme();
        int x = x(), y = y();
        Ui.petals(g, t, width, height, 22, .5f);
        Ui.panel(g, x, y, 380, 214, t);
        Ui.plate(g, title, width / 2, y - 10, t);
        Season now = Season.of(minecraft.level);
        List<Crop> l = Crop.ALL.values().stream().filter(c -> all || c.clan() == tab || c.clan() == null).toList();
        int cols = all ? 6 : 2, cw = 356 / cols, ch = all ? 38 : 36;
        for (int i = 0; i < l.size(); i++) {
            Crop c = l.get(i);
            int cx = x + 12 + i % cols * cw, cy = y + 36 + i / cols * ch;
            boolean on = c.seasons().contains(now);
            Theme ct = c.clan() == null ? Theme.COURT : Theme.of(c.clan());
            g.fill(cx, cy, cx + cw - 3, cy + ch - 3, on ? Ui.alpha(ct.accent, 90) : 0x40000000);
            g.renderOutline(cx, cy, cw - 3, ch - 3, Ui.alpha(ct.accent, on ? 255 : 90));
            g.renderItem(new ItemStack(Farm.item(c.id())), cx + 4, cy + 4);
            for (Season s : Season.values()) { g.setColor(1, 1, 1, c.seasons().contains(s) ? 1 : .16f); com.mojang.blaze3d.systems.RenderSystem.enableBlend(); g.blit(AkujoSeasons.id("textures/gui/season_" + s.id() + ".png"), cx + (all ? 24 + s.ordinal() % 2 * 14 : 4 + s.ordinal() * 13), cy + (all ? 3 + s.ordinal() / 2 * 13 : 21), 12, 12, 0, 0, 16, 16, 16, 16); g.setColor(1, 1, 1, 1); }
            if (!all) {
                g.drawString(font, new ItemStack(Farm.item(c.id())).getHoverName(), cx + 24, cy + 8, t.text, false);
                String d = c.days() + "d" + (c.regrow() > 0 ? " +" + c.regrow() + "d" : "") + "  ◎" + c.price();
                g.drawString(font, d, cx + cw - 8 - font.width(d), cy + 22, t.title, false);
            } else g.drawString(font, c.days() + "d", cx + 4, cy + 24, t.muted, false);
            if (mx >= cx && mx < cx + cw - 3 && my >= cy && my < cy + ch - 3) tip = new ItemStack(Farm.item(c.id() + "_seeds"));
        }
        int hy = y + 190;
        Ui.wrap(g, Component.translatable("screen.akujo.almanac_help"), x + 14, hy, 352, t.muted);
    }

    private ItemStack tip = ItemStack.EMPTY;
    @Override public void render(GuiGraphics g, int mx, int my, float dt) { tip = ItemStack.EMPTY; super.render(g, mx, my, dt); if (!tip.isEmpty()) g.renderTooltip(font, tip, mx, my); }
}
