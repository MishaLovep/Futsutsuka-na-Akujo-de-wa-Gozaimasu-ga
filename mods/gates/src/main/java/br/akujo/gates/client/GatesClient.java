package br.akujo.gates.client;

import br.akujo.core.client.AkujoCoreClient;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import br.akujo.gates.Code;
import br.akujo.gates.Gates;
import br.akujo.gates.mixin.StatusAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientLoginNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class GatesClient implements ClientModInitializer {
    private static KeyMapping yes, no; private static final Set<UUID> heard = new HashSet<>();

    @Override public void onInitializeClient() {
        yes = AkujoCoreClient.key("gate_yes", GLFW.GLFW_KEY_ENTER); no = AkujoCoreClient.key("gate_no", GLFW.GLFW_KEY_BACKSPACE);
        ClientLoginNetworking.registerGlobalReceiver(Gates.HELLO, (mc, h, b, l) -> { var r = PacketByteBufs.create(); r.writeUtf(Gates.VERSION); return CompletableFuture.completedFuture(r); });
        ClientLoginNetworking.registerGlobalReceiver(Gates.HOLD, (mc, h, b, l) -> { String n = b.readUtf(64); ((StatusAccessor) h).akujo$status().accept(Component.translatable("gate.akujo.waiting", n)); return CompletableFuture.completedFuture(PacketByteBufs.create()); });
        ScreenEvents.AFTER_INIT.register((mc, s, w, h) -> {
            if (s instanceof TitleScreen) swap(s, "menu.online", "gate.akujo.join", () -> new JoinScreen(s), false);
            else if (s instanceof PauseScreen && mc.getSingleplayerServer() != null) { if (!swap(s, "menu.shareToLan", Link.published() && !Gates.closed ? "gate.akujo.manage" : "gate.akujo.open", () -> new GateScreen(s), true)) swap(s, "menu.playerReporting", Gates.closed ? "gate.akujo.open" : "gate.akujo.manage", () -> new GateScreen(s), true); }
            else if (s instanceof JoinMultiplayerScreen) Screens.getButtons(s).add(Button.builder(Component.translatable("gate.akujo.join"), b -> mc.setScreen(new JoinScreen(s))).bounds(w - 128, 6, 122, 20).build());
            if (mc.level != null && !(s instanceof GateScreen)) ScreenEvents.afterRender(s).register((x, g, mx, my, dt) -> card(g, true));
        });
        HudRenderCallback.EVENT.register((g, dt) -> { if (Minecraft.getInstance().screen == null) card(g, false); });
        ClientPlayConnectionEvents.DISCONNECT.register((h, mc) -> { Link.reset(); heard.clear(); });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.player == null) return;
            for (Gates.Knock k : Gates.KNOCKS.values()) if (heard.add(k.who.getId())) { mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BELL_BLOCK, .9f, 1)); }
            heard.retainAll(Gates.KNOCKS.keySet());
            boolean y = false, n = false; while (yes.consumeClick()) y = true; while (no.consumeClick()) n = true;
            Gates.Knock k = first(); if (k != null && y != n) reply(k, y);
        });
    }

    private static boolean swap(Screen s, String key, String label, java.util.function.Supplier<Screen> to, boolean live) {
        var l = Screens.getButtons(s);
        for (int i = 0; i < l.size(); i++) { AbstractWidget w = l.get(i); if (!(w.getMessage().getContents() instanceof TranslatableContents t) || !t.getKey().equals(key)) continue;
            l.set(i, Button.builder(Component.translatable(label), b -> Minecraft.getInstance().setScreen(to.get())).bounds(w.getX(), w.getY(), w.getWidth(), w.getHeight()).build()); return true; }
        return false;
    }

    static Gates.Knock first() { return Gates.KNOCKS.values().stream().max(java.util.Comparator.comparingInt(k -> -k.seconds())).orElse(null); }
    static void reply(Gates.Knock k, boolean y) { var s = Minecraft.getInstance().getSingleplayerServer(); if (s != null) s.execute(() -> Gates.answer(k, y)); Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(y ? SoundEvents.WOODEN_DOOR_OPEN : SoundEvents.WOODEN_DOOR_CLOSE, 1)); }
    static void face(GuiGraphics g, com.mojang.authlib.GameProfile p, int x, int y, int size) { PlayerFaceRenderer.draw(g, Minecraft.getInstance().getSkinManager().getInsecureSkin(p), x, y, size); }

    /** Cartão no alto da tela: quem bate e o que apertar. */
    private static void card(GuiGraphics g, boolean menu) {
        Gates.Knock k = first(); Minecraft mc = Minecraft.getInstance(); if (k == null || mc.getSingleplayerServer() == null || mc.options.hideGui && !menu) return; Theme t = Theme.mine();
        Component a = Component.translatable("gate.akujo.knock", k.who.getName()), b = menu ? Component.translatable("gate.akujo.knock_menu", k.seconds()) : Component.translatable("gate.akujo.knock_keys", yes.getTranslatedKeyMessage(), no.getTranslatedKeyMessage(), k.seconds());
        int w = Math.max(mc.font.width(a), mc.font.width(b)) + 54, x = (g.guiWidth() - w) / 2, y = menu ? 6 : Math.max(x < 130 ? 34 : 6, Ui.topUsed + 6); // em janela estreita, desce para não cobrir a estação
        g.pose().pushPose(); g.pose().translate(0, 0, 400); Ui.panel(g, x, y, w, 36, t); face(g, k.who, x + 8, y + 8, 20); g.drawString(mc.font, a, x + 36, y + 8, t.title, !t.light); g.drawString(mc.font, b, x + 36, y + 20, t.text, !t.light); g.pose().popPose();
    }

    static void copy() { Minecraft.getInstance().keyboardHandler.setClipboard(Code.of(Link.address())); }
    static void opened() { Minecraft mc = Minecraft.getInstance(); copy(); mc.gui.getChat().addMessage(Component.translatable("gate.akujo.opened", Component.literal(Code.of(Link.address())).withColor(0xFFD870)).withColor(0xE8E0D0)); mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BELL_RESONATE, 1.2f)); }
    static void failed() { Minecraft.getInstance().gui.getChat().addMessage(Component.translatable("gate.akujo.failed").withColor(0xF0A080)); }
}
