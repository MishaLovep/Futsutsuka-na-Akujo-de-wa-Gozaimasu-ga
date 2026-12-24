package br.akujo.wardrobe.client;

import br.akujo.core.Clan;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import br.akujo.wardrobe.Catalog;
import br.akujo.wardrobe.Look;
import br.akujo.wardrobe.Wardrobe;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.*;

/** O armário por dentro: abas por clã, prova em 3D e ajustes do corpo. */
public class WardrobeScreen extends Screen {
    private static final String[] TABS = {"kou", "shu", "kin", "ran", "gen", "legend", "other", "acc"};
    private static int tab = -1;
    private final Set<String> owned; private Look look, sent; private float yaw = 24; private boolean drag; private int left, top, w, h; private long moved;

    public WardrobeScreen(List<String> own) { super(Component.translatable("screen.akujo.wardrobe")); owned = new HashSet<>(own); }

    private Theme theme() { return tab < 5 ? Theme.of(Clan.byId(TABS[tab])) : Theme.mine(); }
    private List<Catalog.Piece> pieces() { return TABS[tab].equals("acc") ? List.copyOf(Catalog.ACCESSORIES.values()) : Catalog.OUTFITS.values().stream().filter(p -> p.group().equals(TABS[tab])).toList(); }
    private boolean acc() { return TABS[tab].equals("acc"); }
    private boolean has(Catalog.Piece p) { return owned.contains(acc() ? "acc:" + p.id() : p.id()); }

    @Override protected void init() {
        if (look == null) { look = sent = Looks.saved(minecraft.player); if (tab < 0) { tab = 6; for (int i = 0; i < 5; i++) if (Clan.byId(TABS[i]) == br.akujo.core.client.AkujoCoreClient.clan) tab = i; } }
        Looks.trying = look; w = Math.min(width - 16, 430); h = Math.min(height - 16, 232); left = (width - w) / 2; top = (height - h) / 2; Theme t = theme();
        int x = left + 144, y = top + h - 48, bw = (w - 152) / 2;
        addRenderableWidget(new Ui.Btn(x, y, bw - 2, 18, Component.translatable(look.dressed() ? "screen.akujo.closet.my_skin" : "screen.akujo.closet.my_skin_on"), t, () -> put(look.wear(""))).off(!look.dressed()));
        addRenderableWidget(new Ui.Btn(x + bw + 2, y, bw - 2, 18, Component.translatable("screen.akujo.closet.body" + look.body()), t, () -> put(look.body((look.body() + 1) % 3))));
        addRenderableWidget(new Ui.Btn(x, y + 21, bw - 2, 18, Component.translatable(look.armor() ? "screen.akujo.closet.armor_on" : "screen.akujo.closet.armor_off"), t, () -> put(look.armor(!look.armor()))));
        addRenderableWidget(new Ui.Btn(x + bw + 2, y + 21, bw - 2, 18, Component.translatable("screen.akujo.closet.done"), t, this::onClose));
    }

    private void put(Look n) { look = n; Looks.trying = n; minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.1f)); rebuildWidgets(); }
    /** A prova pode ter peças que ainda não são da pessoa; elas não saem do armário. */
    private Look mine() { Look s = look; if (s.dressed() && !owned.contains(s.outfit())) s = s.wear(sent.outfit()); if (!s.accessory().isEmpty() && !owned.contains("acc:" + s.accessory())) s = s.accessory(sent.accessory()); return s; }

    /** Vale para qualquer forma de sair da tela, também quando um golpe a fecha. */
    @Override public void removed() { Look m = mine(); Looks.trying = null; if (minecraft.player != null && !m.equals(sent)) { sent = m; ClientPlayNetworking.send(new Wardrobe.Wear(m)); Looks.put(minecraft.player.getUUID(), m); } }
    @Override public boolean isPauseScreen() { return false; }

    // Grade de peças
    private int cols() { return acc() ? 6 : 3; }
    private int[] cell(int i) { int c = cols(), gw = w - 152, cw = gw / c, ch = acc() ? 38 : 62; return new int[]{left + 144 + i % c * cw, top + 44 + i / c * ch, cw - 4, ch - 4}; }
    private static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && my >= y && mx < x + w && my < y + h; }
    private int tabX(int i) { return left + 144 + i * Math.min(24, (w - 152) / 8); }

    @Override public boolean mouseClicked(double mx, double my, int b) {
        if (super.mouseClicked(mx, my, b)) return true;
        for (int i = 0; i < 8; i++) if (in(mx, my, tabX(i), top + 20, 22, 22)) { tab = i; minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1)); rebuildWidgets(); return true; }
        var l = pieces(); for (int i = 0; i < l.size(); i++) { int[] c = cell(i); if (in(mx, my, c[0], c[1], c[2], c[3])) { String id = l.get(i).id(); put(acc() ? look.accessory(look.accessory().equals(id) ? "" : id) : look.wear(look.outfit().equals(id) ? "" : id)); return true; } }
        if (look.dressed()) for (int i = 0; i < 3; i++) if (in(mx, my, left + 44 + i * 18, top + h - 24, 14, 14)) { put(look.tone(i)); return true; }
        if (in(mx, my, left, top + 16, 138, h - 44)) { drag = true; return true; }
        return false;
    }
    @Override public boolean mouseReleased(double mx, double my, int b) { drag = false; return super.mouseReleased(mx, my, b); }
    @Override public boolean mouseDragged(double mx, double my, int b, double dx, double dy) { if (drag) { yaw += (float) dx * 1.6f; moved = System.currentTimeMillis(); return true; } return super.mouseDragged(mx, my, b, dx, dy); }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        super.renderTransparentBackground(g); Theme t = theme();
        Ui.panel(g, left, top, w, h, t); g.enableScissor(left + 6, top + 18, left + 138, top + h - 28); Ui.scene(g, t, left + 6, top + 18, 132, h - 46, .9f, .5f); g.fill(left + 6, top + 18, left + 138, top + h - 28, 0x50000000); g.disableScissor();
        Ui.plate(g, title, left + w / 2, top - 5, t);
        for (int i = 0; i < 8; i++) { int x = tabX(i), y = top + 20; boolean on = i == tab, hot = in(mx, my, x, y, 22, 22); g.fill(x, y, x + 22, y + 22, on ? 0xFF000000 | t.accent : hot ? 0x90FFFFFF : 0x60000000); g.fill(x + 1, y + 1, x + 21, y + 21, 0xD0201422); if (i < 5) Ui.crest(g, x + 2, y + 2, 18, Theme.of(Clan.byId(TABS[i]))); else icon(g, i == 5 ? "kyuubi" : i == 6 ? "travel" : "acc_crown", x + 3, y + 3, 16, 16, 1); }
    }
    private static void icon(GuiGraphics g, String n, int x, int y, int w, int h, float a) { boolean ac = n.startsWith("acc_"); com.mojang.blaze3d.systems.RenderSystem.enableBlend(); g.setColor(a, a, a, 1); int iw = 26, ih = ac ? 26 : 40; float k = Math.min(w / (float) iw, h / (float) ih); int dw = Math.round(iw * k), dh = Math.round(ih * k); g.blit(Wardrobe.id("textures/gui/outfit/" + n + ".png"), x + (w - dw) / 2, y + (h - dh) / 2, dw, dh, 0, 0, iw, ih, iw, ih); g.setColor(1, 1, 1, 1); }

    @Override public void render(GuiGraphics g, int mx, int my, float dt) {
        super.render(g, mx, my, dt); Theme t = theme(); if (!drag && System.currentTimeMillis() - moved > 2500) yaw += dt * .9f;
        g.enableScissor(left + 6, top + 18, left + 138, top + h - 28); body(g, left + 72, top + h - 40, Math.min(66, (h - 62) / 2.4f)); g.disableScissor();
        if (look.dressed()) { int[] c = {0xFFE8D0A0, 0xFF3A3468, 0xFFFFE4EC}; for (int i = 0; i < 3; i++) { int x = left + 44 + i * 18, y = top + h - 24; g.fill(x - 1, y - 1, x + 15, y + 15, look.tone() == i ? 0xFF000000 | t.accent : 0x80000000); g.fill(x, y, x + 14, y + 14, c[i]); if (in(mx, my, x, y, 14, 14)) g.renderTooltip(font, Component.translatable("screen.akujo.closet.tone" + i), mx, my); } }
        var l = pieces(); Catalog.Piece over = null;
        for (int i = 0; i < l.size(); i++) {
            int[] c = cell(i); Catalog.Piece p = l.get(i); boolean on = p.id().equals(acc() ? look.accessory() : look.outfit()), hot = in(mx, my, c[0], c[1], c[2], c[3]), own = has(p); if (hot) over = p;
            g.fill(c[0], c[1], c[0] + c[2], c[1] + c[3], on ? 0xFF000000 | t.accent : hot ? 0xB0FFFFFF : 0x70000000); g.fillGradient(c[0] + 1, c[1] + 1, c[0] + c[2] - 1, c[1] + c[3] - 1, 0xE03A2A40, 0xE0180F1E);
            icon(g, (acc() ? "acc_" : "") + p.id(), c[0] + 2, c[1] + 3, c[2] - 4, c[3] - 6, own ? 1 : .32f);
            if (!own) { int kx = c[0] + c[2] - 11, ky = c[1] + 5; g.fill(kx + 1, ky - 3, kx + 6, ky + 2, 0xFFD8B060); g.fill(kx + 2, ky - 2, kx + 5, ky + 2, 0xFF201420); g.fill(kx, ky + 1, kx + 7, ky + 7, 0xFFF0C868); }
        }
        boolean trial = !mine().equals(look); if (trial) { Component c = Component.translatable("screen.akujo.closet.trial"); g.drawString(font, c, left + 72 - font.width(c) / 2, top + 22, 0xFFFFC890); }
        if (over != null) { List<Component> tip = new ArrayList<>(); tip.add(Wardrobe.name(acc() ? "acc:" + over.id() : over.id())); if (!has(over)) { tip.add(Component.translatable("screen.akujo.closet.locked").withColor(0xFFB080)); tip.add(Wardrobe.need(over).copy().withColor(0xC8BCC8)); } g.renderTooltip(font, tip.stream().flatMap(c -> font.split(c, 200).stream()).toList(), mx, my); }
    }

    private void body(GuiGraphics g, int x, int y, float scale) {
        var p = minecraft.player; float a = p.yBodyRot, b = p.getYRot(), c = p.getXRot(), d = p.yHeadRotO, e = p.yHeadRot, f = p.yBodyRotO; float q = 180 + yaw;
        p.yBodyRot = p.yBodyRotO = q; p.setYRot(q); p.setXRot(0); p.yHeadRot = p.yHeadRotO = q;
        InventoryScreen.renderEntityInInventory(g, x, y - scale, scale, new Vector3f(0, p.getBbHeight() / 2, 0), new Quaternionf().rotateZ(Mth.PI).rotateX(-.08f), null, p);
        p.yBodyRot = a; p.setYRot(b); p.setXRot(c); p.yHeadRotO = d; p.yHeadRot = e; p.yBodyRotO = f;
    }
}
