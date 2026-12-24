package br.akujo.map.client;

import br.akujo.core.Clan;
import br.akujo.core.client.AkujoCoreClient;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import br.akujo.map.AkujoMap;
import br.akujo.map.MapPackets;
import br.akujo.realm.Realm;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;
import java.util.List;

public class AkujoMapClient implements ClientModInitializer {
    static MapPackets.State state = new MapPackets.State(0, new byte[2048], List.of(), "", false);
    static List<MapPackets.Friend> friends = List.of();
    static Realm realm;
    private static final ArrayDeque<MapPackets.Notice> NOTICES = new ArrayDeque<>();
    private static long noticeSince;

    static Component siteName(Realm.Site s) { return Component.translatable("site.akujo." + s.structure()); }

    @Override public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(MapPackets.State.TYPE, (s, c) -> {
            state = s;
            if (s.key() == 0) realm = null; else if (realm == null || realm.key != s.key()) realm = new Realm(s.key());
            MapPainter.fogDirty = true;
            if (s.open()) c.client().setScreen(new MapScreen());
        });
        ClientPlayNetworking.registerGlobalReceiver(MapPackets.Notice.TYPE, (n, c) -> { if (n.kind().equals("region") && net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("akujo_seasons")) return; if (NOTICES.isEmpty()) noticeSince = System.currentTimeMillis(); if (NOTICES.size() < 4) NOTICES.add(n); });
        ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> { realm = null; friends = List.of(); NOTICES.clear(); });
        ClientPlayNetworking.registerGlobalReceiver(MapPackets.Friends.TYPE, (f, c) -> friends = f.all());
        KeyMapping key = AkujoCoreClient.key("map", GLFW.GLFW_KEY_M);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> { while (key.consumeClick()) ClientPlayNetworking.send(new MapPackets.Action("open", "")); });
        HudRenderCallback.EVENT.register((g, dt) -> hud(g));
    }

    private static void hud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.screen != null) return;
        notice(g, mc);
        // Bússola do destino, enquanto o mapa estiver na mão
        if (realm == null || state.target().isEmpty() || !mc.player.isHolding(AkujoMap.MAP)) return;
        Realm.Site t = realm.sites.stream().filter(s -> s.id().equals(state.target())).findFirst().orElse(null);
        if (t == null) return;
        double dx = t.x() - mc.player.getX(), dz = t.z() - mc.player.getZ();
        float rel = Mth.wrapDegrees((float) (Math.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90 - mc.player.getYRot());
        int cx = g.guiWidth() / 2, y = g.guiHeight() - 74;
        Theme th = Theme.of(t.clan());
        Component c = Component.translatable("hud.akujo.target", siteName(t), (int) Math.hypot(dx, dz));
        Ui.plate(g, c, cx, y, th);
        g.pose().pushPose();
        g.pose().translate(cx, y - 9, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(rel));
        for (int i = 0; i < 6; i++) g.fill(-i, -7 + i, i + 1, -6 + i, 0xFF000000 | th.accent);
        g.fill(-1, -1, 2, 5, 0xFF000000 | th.accent);
        g.pose().popPose();
    }

    private static void notice(GuiGraphics g, Minecraft mc) {
        MapPackets.Notice n = NOTICES.peek();
        if (n == null) return;
        long age = System.currentTimeMillis() - noticeSince;
        if (age > 3600) { NOTICES.poll(); noticeSince = System.currentTimeMillis(); return; }
        float a = Math.min(1, Math.min(age / 350f, (3600 - age) / 500f));
        Theme t = Theme.of(Clan.byId(n.clan()));
        Component name = Component.translatable(n.kind().equals("region") ? "biome.akujo_realm." + n.name() : "site.akujo." + n.name()), sub = Component.translatable("notice.akujo." + n.kind());
        int w = Math.max(mc.font.width(name) * 3 / 2, mc.font.width(sub)) + 74, x = (g.guiWidth() - w) / 2, y = 72 + Ui.topUsed - (int) ((1 - a) * 120);
        Ui.scene(g, t, x + 6, y + 6, w - 12, 34, 1, .5f);
        g.fill(x + 6, y + 6, x + w - 6, y + 40, 0x90000000);
        g.renderOutline(x + 5, y + 5, w - 10, 36, 0xFF000000 | t.accent);
        Ui.crest(g, x - 2, y + 5, 36, t); Ui.crest(g, x + w - 34, y + 5, 36, t);
        Ui.title(g, name, g.guiWidth() / 2, y + 11, 1.5f, 0xFFFFF0D0);
        g.drawCenteredString(mc.font, sub, g.guiWidth() / 2, y + 28, 0xFFD8C8B0);
    }
}
