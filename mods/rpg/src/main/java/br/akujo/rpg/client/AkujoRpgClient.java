package br.akujo.rpg.client;

import br.akujo.core.client.AkujoCoreClient;
import br.akujo.core.client.Ui;
import br.akujo.rpg.RpgData;
import br.akujo.rpg.RpgPackets;
import br.akujo.rpg.Vocation;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class AkujoRpgClient implements ClientModInitializer {
    static RpgPackets.State state = new RpgPackets.State(1, 0, 0, List.of(), List.of(), "");
    private static int cooldown, total = 1;

    @Override public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(RpgPackets.State.TYPE, (s, c) -> state = s);
        ClientPlayNetworking.registerGlobalReceiver(RpgPackets.Cooldown.TYPE, (s, c) -> { cooldown = s.ticks(); total = Math.max(1, s.ticks()); });
        KeyMapping sheet = AkujoCoreClient.key("sheet", GLFW.GLFW_KEY_N), art = AkujoCoreClient.key("technique", GLFW.GLFW_KEY_X), dodge = AkujoCoreClient.key("dodge", GLFW.GLFW_KEY_LEFT_ALT);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (cooldown > 0) cooldown--;
            while (sheet.consumeClick()) mc.setScreen(new StatusScreen());
            while (art.consumeClick()) ClientPlayNetworking.send(new RpgPackets.Act("technique", ""));
            while (dodge.consumeClick()) if (mc.player != null) ClientPlayNetworking.send(new RpgPackets.Act("dodge", "", mc.player.input.leftImpulse, mc.player.input.forwardImpulse));
        });
        KeyMapping key = AkujoCoreClient.key("tree", GLFW.GLFW_KEY_K);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> { while (key.consumeClick()) mc.setScreen(new TreeScreen()); });
        HudRenderCallback.EVENT.register((g, dt) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui || mc.screen != null && !(mc.screen instanceof net.minecraft.client.gui.screens.ChatScreen) || mc.player.isSpectator()) return;
            int y = Ui.statusY(g);
            Ui.bar(g, 42, y + 31, 72, 1, state.xp() / (float) RpgData.needed(state.level()), 0xFF7A5A22, 0xFFFFE28A, br.akujo.core.client.Theme.mine());
            { String n = net.minecraft.network.chat.Component.translatable("hud.akujo.level", state.level()).getString(); g.drawString(mc.font, n, 114 - mc.font.width(n), y - 7, 0xFFFFD66A); }
            if (state.points() + state.free() > 0) g.drawString(mc.font, "✦" + (state.points() + state.free()), 8, y - 9, 0xFF9AF0A0);
            Vocation v = Vocation.byId(state.vocation());
            if (v != null) { // técnica e recarga
                var t = br.akujo.core.client.Theme.mine();
                Ui.slot(g, 118, y + 13, t);
                g.renderFakeItem(StatusScreen.icon(v.icon), 119, y + 14);
                if (cooldown > 0) { int h = Math.round(16f * cooldown / total); g.pose().pushPose(); g.pose().translate(0, 0, 200); g.fill(119, y + 14, 135, y + 14 + h, 0xB0100810); g.drawCenteredString(mc.font, "" + (cooldown + 19) / 20, 127, y + 18, 0xFFFFFFFF); g.pose().popPose(); }
            }
        });
    }
}
