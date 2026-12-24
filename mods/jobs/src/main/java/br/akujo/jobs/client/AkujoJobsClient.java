package br.akujo.jobs.client;

import br.akujo.core.client.AkujoCoreClient;
import br.akujo.jobs.JobPackets;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Map;

public class AkujoJobsClient implements ClientModInitializer {
    static JobPackets.State state = new JobPackets.State(List.of(), Map.of(), Map.of(), false);

    @Override public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(JobPackets.State.TYPE, (s, c) -> {
            state = s;
            if (s.open()) c.client().setScreen(new JobsScreen());
            else if (c.client().screen instanceof JobsScreen j) j.refresh();
        });
        KeyMapping key = AkujoCoreClient.key("jobs", GLFW.GLFW_KEY_O);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> { while (key.consumeClick()) mc.setScreen(new JobsScreen()); });
    }
}
