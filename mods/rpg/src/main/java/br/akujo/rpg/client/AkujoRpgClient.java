package br.akujo.rpg.client;

import br.akujo.core.client.AkujoCoreClient;
import br.akujo.core.client.Ui;
import br.akujo.rpg.RpgData;
import br.akujo.rpg.RpgPackets;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class AkujoRpgClient implements ClientModInitializer {
    static RpgPackets.State state = new RpgPackets.State(1, 0, 0, List.of());

    @Override public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(RpgPackets.State.TYPE, (s, c) -> state = s);
        KeyMapping key = AkujoCoreClient.key("tree", GLFW.GLFW_KEY_K);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> { while (key.consumeClick()) mc.setScreen(new TreeScreen()); });
        HudRenderCallback.EVENT.register((g, dt) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.options.hideGui || mc.screen != null && !(mc.screen instanceof net.minecraft.client.gui.screens.ChatScreen) || mc.player.isSpectator()) return;
            int y = g.guiHeight() - 38;
            Ui.bar(g, 42, y + 27, 72, 2, state.xp() / (float) RpgData.needed(state.level()), 0xFF7A5A22, 0xFFFFE28A, br.akujo.core.client.Theme.mine());
            g.drawString(mc.font, String.valueOf(state.level()), 8, y - 7, 0xFFFFD66A);
            if (state.points() > 0) g.drawString(mc.font, "✦" + state.points(), 8, y - 17, 0xFF9AF0A0);
        });
    }
}
