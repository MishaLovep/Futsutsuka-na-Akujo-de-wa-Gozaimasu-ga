package br.akujo.bestiary.client;

import br.akujo.bestiary.AkujoBestiary;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class AkujoBestiaryClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        EntityRendererRegistry.register(AkujoBestiary.CELESTIAL_DRAGON, BeastRenderer.DragonR::new);
        EntityRendererRegistry.register(AkujoBestiary.KODOKU_QUEEN, BeastRenderer.QueenR::new);
        EntityRendererRegistry.register(AkujoBestiary.TRIAL_LION, BeastRenderer.LionR::new);
        EntityRendererRegistry.register(AkujoBestiary.KODOKU_LARVA, c -> new BeastRenderer.SmallR(c, false));
        EntityRendererRegistry.register(AkujoBestiary.CURSED_RAT, c -> new BeastRenderer.SmallR(c, true));
        EntityRendererRegistry.register(AkujoBestiary.ONRYO, BeastRenderer.GhostR::new);
        EntityRendererRegistry.register(AkujoBestiary.SPIRIT_BUTTERFLY, BeastRenderer.ButterflyR::new);
    }
}
