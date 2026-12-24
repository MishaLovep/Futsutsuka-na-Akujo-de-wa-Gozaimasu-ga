package br.akujo.decor.client;

import br.akujo.decor.AkujoDecor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

public class AkujoDecorClient implements ClientModInitializer {
    @Override public void onInitializeClient() { AkujoDecor.CUTOUT.forEach(b -> BlockRenderLayerMap.INSTANCE.putBlock(b, RenderType.cutout())); }
}
