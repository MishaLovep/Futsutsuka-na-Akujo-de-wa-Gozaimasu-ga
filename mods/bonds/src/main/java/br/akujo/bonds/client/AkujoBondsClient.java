package br.akujo.bonds.client;

import br.akujo.bonds.BondPackets;
import br.akujo.core.client.AkujoCoreClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class AkujoBondsClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(BondPackets.Talk.TYPE, (t, ctx) -> {
            if (ctx.client().screen instanceof TalkScreen s) s.show(t); else ctx.client().setScreen(new TalkScreen(t));
        });
        ClientPlayNetworking.registerGlobalReceiver(BondPackets.Journal.TYPE, (j, ctx) -> ctx.client().setScreen(new JournalScreen(j)));
        KeyMapping journal = AkujoCoreClient.key("journal", GLFW.GLFW_KEY_J);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (journal.consumeClick()) ClientPlayNetworking.send(new BondPackets.Choose(-2, ""));
        });
    }
}
