package br.akujo.origins.client;

import br.akujo.origins.AkujoOrigins;
import br.akujo.rpg.client.StatusScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.network.chat.Component;

public class AkujoOriginsClient implements ClientModInitializer {
    static AkujoOrigins.Standing standing = new AkujoOrigins.Standing("", "", "", 0);
    private static AkujoOrigins.Story pending;
    /** Espera o dragão cair antes de contar o fim. */
    private static int ending;

    @Override public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(AkujoOrigins.Story.TYPE, (s, c) -> pending = s);
        ClientPlayNetworking.registerGlobalReceiver(AkujoOrigins.Epilogue.TYPE, (s, c) -> ending = 110);
        ClientPlayNetworking.registerGlobalReceiver(AkujoOrigins.Standing.TYPE, (s, c) -> standing = s);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (ending > 0 && --ending == 0 && mc.player != null) mc.setScreen(new EpilogueScreen());
            if (pending != null && mc.player != null && !(mc.screen instanceof ReceivingLevelScreen)) { mc.setScreen(new RebirthScreen(pending)); pending = null; }
        });
        // A ficha do RPG mostra a posição social
        StatusScreen.standing = () -> {
            if (standing.clan().isEmpty()) return null;
            int next = switch (standing.rank()) { case "common" -> 120; case "court" -> 350; case "noble" -> 900; default -> 0; };
            int floor = switch (standing.rank()) { case "court" -> 120; case "noble" -> 350; case "heir" -> 900; default -> 0; };
            return new StatusScreen.Standing(Component.translatable("rank.akujo." + standing.rank()), Component.translatable("screen.akujo.born", Component.translatable("rank.akujo." + standing.birth())),
                    next == 0 ? 1 : Math.clamp((standing.renown() - floor) / (float) (next - floor), 0f, 1f), next == 0 ? "" + standing.renown() : standing.renown() + "/" + next);
        };
    }
}
