package br.akujo.wardrobe.client;

import br.akujo.wardrobe.Wardrobe;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;

public final class WardrobeClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((t, r, h, c) -> { if (r instanceof PlayerRenderer p) h.register(new OutfitLayer(p)); });
        ClientPlayNetworking.registerGlobalReceiver(Wardrobe.Seen.TYPE, (s, c) -> Looks.put(s.who(), s.look()));
        ClientPlayNetworking.registerGlobalReceiver(Wardrobe.Open.TYPE, (o, c) -> c.client().setScreen(new WardrobeScreen(o.owned())));
        ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> Looks.clear());
    }
}
