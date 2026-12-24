package br.akujo.characters.client;

import br.akujo.characters.AkujoCharacters;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class AkujoCharactersClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        AkujoCharacters.TYPES.forEach((c, t) -> EntityRendererRegistry.register(t, ctx -> new CharacterRenderer(ctx, c)));
    }
}
