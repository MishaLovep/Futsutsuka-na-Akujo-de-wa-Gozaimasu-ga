package br.akujo.map.client;

import br.akujo.core.Clan;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import br.akujo.map.AkujoMap;
import br.akujo.map.Explored;
import br.akujo.map.MapPackets;
import br.akujo.realm.Realm;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/** O pergaminho aberto: arraste para mover, roda para aproximar, clique num lugar para marcar destino ou viajar. */
public class MapScreen extends Screen {
    private static final ResourceLocation FRAME = AkujoMap.id("scroll"), ICONS = AkujoMap.id("textures/gui/icons.png");
    private static final List<String> ICON = List.of("maiden_court", "residence_kou", "residence_shu", "residence_kin", "residence_ran", "residence_gen", "rest_stop", "wayside_shrine", "farmstead", "qixi_tower", "southern_village", "lion_arena", "shu_storehouse", "peony_stage", "tea_house", "great_library", "dragon_temple", "cursed_shrine", "watermill", "ember_springs", "moon_pavilion", "wisteria_treehouse", "ice_lodge", "lair_kou", "lair_shu", "lair_kin", "lair_ran", "lair_gen");
    private float zoom = 1;
    private double panX, panZ;
    private Realm.Site picked;
    private boolean centered;

    public MapScreen() { super(Component.translatable("item.akujo_map.realm_map")); }

    private Realm realm() { return AkujoMapClient.realm; }
    private int h() { return height - 44; }
    private int w() { return Math.min(width - 60, (int) (h() * 1.55)); }
    private int left() { return (width - w()) / 2; }
    private int top() { return 26; }
    /** Pixels da tela por ponto do desenho. */
    private float scale() { return h() / (float) MapPainter.N * zoom; }
    private double sx(double x) { return width / 2.0 + ((x - realm().cx) / MapPainter.STEP) * scale() + panX; }
    private double sy(double z) { return top() + h() / 2.0 + ((z - realm().cz) / MapPainter.STEP) * scale() + panZ; }

    @Override public boolean isPauseScreen() { return false; }

    @Override protected void init() {
        if (realm() == null) { onClose(); return; }
        MapPainter.ensure(realm());
        if (picked == null) return;
        Theme t = Theme.of(picked.clan());
        int y = top() + h() - 26, cx = width / 2;
        boolean target = AkujoMapClient.state.target().equals(picked.id());
        addRenderableWidget(new Ui.Btn(cx - 126, y, 122, 18, Component.translatable(target ? "screen.akujo.unmark" : "screen.akujo.mark"), t, () -> {
            ClientPlayNetworking.send(new MapPackets.Action("target", target ? "" : picked.id()));
            picked = null; rebuildWidgets();
        }));
        Realm.Site here = realm().siteNear(minecraft.player.getX(), minecraft.player.getZ(), 14);
        boolean can = here != null && here != picked && AkujoMap.hasStable(here) && AkujoMap.hasStable(picked);
        int cost = here == null ? 0 : AkujoMap.fare(Math.hypot(here.x() - picked.x(), here.z() - picked.z()));
        addRenderableWidget(new Ui.Btn(cx + 4, y, 122, 18, can ? Component.translatable("screen.akujo.travel", cost) : Component.translatable("screen.akujo.travel_no"), t, () -> {
            ClientPlayNetworking.send(new MapPackets.Action("travel", picked.id()));
            onClose();
        }).off(!can));
    }

    private boolean known(Realm.Site s) { return AkujoMapClient.state.sites().contains(s.id()); }

    private Realm.Site at(double mx, double my) {
        Realm.Site best = null;
        double d = 11;
        for (Realm.Site s : realm().sites) if (known(s)) { double k = Math.hypot(mx - sx(s.x()), my - sy(s.z())); if (k < d) { d = k; best = s; } }
        return best;
    }

    @Override public boolean mouseClicked(double x, double y, int b) {
        if (super.mouseClicked(x, y, b)) return true;
        picked = at(x, y);
        rebuildWidgets();
        return true;
    }
    @Override public boolean mouseDragged(double x, double y, int b, double dx, double dy) { panX += dx; panZ += dy; return true; }
    @Override public boolean mouseScrolled(double x, double y, double h, double v) {
        float old = zoom;
        zoom = Math.clamp(zoom * (v > 0 ? 1.2f : 1 / 1.2f), 1, 6);
        double ox = x - width / 2.0, oy = y - top() - h() / 2.0;
        panX = ox - (ox - panX) * zoom / old; panZ = oy - (oy - panZ) * zoom / old;
        return true;
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        super.renderBackground(g, mx, my, dt);
        if (realm() == null) return;
        MapPainter.ensure(realm());
        if (!centered) { centered = true; zoom = 2.2f; panX = -((minecraft.player.getX() - realm().cx) / MapPainter.STEP) * scale(); panZ = -((minecraft.player.getZ() - realm().cz) / MapPainter.STEP) * scale(); }
        int x = left(), y = top(), w = w(), h = h();
        double lim = MapPainter.N * scale() / 2;
        panX = Math.clamp(panX, -Math.max(0, lim - w / 2.0 + 10), Math.max(0, lim - w / 2.0 + 10));
        panZ = Math.clamp(panZ, -Math.max(0, lim - h / 2.0 + 10), Math.max(0, lim - h / 2.0 + 10));
        g.fill(x + 4, y + 5, x + w + 5, y + h + 6, 0x80000000);
        g.fill(x, y, x + w, y + h, 0xFFD8BC84);
        g.enableScissor(x, y, x + w, y + h);
        float s = scale();
        g.pose().pushPose();
        g.pose().translate(sx(realm().cx) - MapPainter.N * s / 2, sy(realm().cz) - MapPainter.N * s / 2, 0);
        g.pose().scale(s, s, 1);
        RenderSystem.enableBlend();
        g.blit(MapPainter.MAP, 0, 0, 0, 0, MapPainter.N, MapPainter.N, MapPainter.N, MapPainter.N);
        g.blit(MapPainter.FOG, 0, 0, 0, 0, MapPainter.N, MapPainter.N, MapPainter.N, MapPainter.N);
        g.pose().popPose();
        // Nome das regiões já pisadas
        for (int i = 0; i < 5; i++) {
            Clan c = realm().order[i];
            Realm.Site seat = realm().sites.stream().filter(q -> q.id().equals("residence_" + c.id)).findFirst().orElseThrow();
            double rx = realm().cx + (seat.x() - realm().cx) * 1.28, rz = realm().cz + (seat.z() - realm().cz) * 1.28;
            int gx = (int) ((rx - realm().cx) / Explored.CELL + Explored.SIZE / 2.0), gz = (int) ((rz - realm().cz) / Explored.CELL + Explored.SIZE / 2.0);
            if (!known(seat) && !Explored.get(AkujoMapClient.state.cells(), gx, gz)) continue;
            Ui.title(g, Component.literal(c.kanji), (int) sx(rx), (int) sy(rz) - 14, 3.2f, Ui.alpha(c.dark, 120), false);
            Ui.title(g, Component.translatable("clan.akujo." + c.id), (int) sx(rx), (int) sy(rz) + 14, 1, Ui.alpha(c.dark, 230), false);
        }
        Realm.Site hover = at(mx, my);
        for (Realm.Site q : realm().sites) {
            if (!known(q)) continue;
            int px = (int) sx(q.x()), py = (int) sy(q.z()), k = q == picked || q == hover ? 11 : zoom > 1.6f || q.structure().startsWith("res") || q.structure().equals("maiden_court") ? 9 : 6, i = Math.max(0, ICON.indexOf(q.structure()));
            if (q.id().equals(AkujoMapClient.state.target())) { double p = 13 + 2 * Math.sin(System.currentTimeMillis() / 180.0); for (int a = 0; a < 24; a++) g.fill((int) (px + Math.cos(a * .2618) * p), (int) (py + Math.sin(a * .2618) * p), (int) (px + Math.cos(a * .2618) * p) + 2, (int) (py + Math.sin(a * .2618) * p) + 2, 0xFFC02A1E); }
            g.blit(ICONS, px - k, py - k, k * 2, k * 2, i % 6 * 20, i / 6 * 20, 20, 20, 120, 100);
            if (zoom > 2.6f || q == hover) { Component n = Component.translatable("site.akujo." + q.structure() + ".short"); g.drawString(font, n, px - font.width(n) / 2, py + k + 2, 0xFF3A2010, false); }
        }
        // Amigos
        for (MapPackets.Friend f : AkujoMapClient.friends) {
            int px = (int) sx(f.x()), py = (int) sy(f.z()); var i = minecraft.getConnection().getPlayerInfo(f.id()); if (i == null) continue;
            g.fill(px - 7, py - 7, px + 7, py + 7, 0xFF2A1008); g.fill(px - 6, py - 6, px + 6, py + 6, 0xFFFFE090); net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g, i.getSkin(), px - 5, py - 5, 10);
            g.drawString(font, f.name(), px - font.width(f.name()) / 2, py + 9, 0xFF3A2010, false);
        }
        // Jogador
        g.pose().pushPose();
        g.pose().translate(sx(minecraft.player.getX()), sy(minecraft.player.getZ()), 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(minecraft.player.getYRot() + 180));
        for (int i = 0; i < 9; i++) g.fill(-i / 2 - 1, -7 + i, i / 2 + 2, -6 + i, 0xFF2A1008);
        for (int i = 0; i < 7; i++) g.fill(-i / 2, -5 + i, i / 2 + 1, -4 + i, 0xFFE03A2A);
        g.pose().popPose();
        g.disableScissor();
        g.blitSprite(FRAME, x - 16, y - 10, w + 32, h + 20);
        Theme th = Theme.of(realm().clanAt(minecraft.player.getX(), minecraft.player.getZ()));
        Ui.plate(g, title, width / 2, 4, th);
        int seen = 0, land = 0;
        for (int i = 0; i < Explored.SIZE; i += 2) for (int j = 0; j < Explored.SIZE; j += 2) if (realm().inland(realm().cx + (i - Explored.SIZE / 2.0) * Explored.CELL, realm().cz + (j - Explored.SIZE / 2.0) * Explored.CELL) > 0) { land++; if (Explored.get(AkujoMapClient.state.cells(), i, j)) seen++; }
        g.drawCenteredString(font, Component.translatable("screen.akujo.explored", seen * 100 / Math.max(1, land), AkujoMapClient.state.sites().size(), realm().sites.size()), width / 2, height - 13, 0xFFF0E0C0);
        if (picked != null) Ui.plate(g, AkujoMapClient.siteName(picked), width / 2, top() + h() - 46, Theme.of(picked.clan()));
    }

    @Override public void render(GuiGraphics g, int mx, int my, float dt) {
        super.render(g, mx, my, dt);
        if (realm() == null) return;
        Realm.Site s = at(mx, my);
        if (s == null) return;
        List<Component> t = new ArrayList<>();
        t.add(AkujoMapClient.siteName(s).copy().withColor(0xFFE0A0));
        if (s.clan() != null) t.add(s.clan().display());
        t.add(Component.translatable("sign.akujo.steps", (int) Math.hypot(s.x() - minecraft.player.getX(), s.z() - minecraft.player.getZ())).withColor(0xC8BBA0));
        g.renderComponentTooltip(font, t, mx, my);
    }
}
