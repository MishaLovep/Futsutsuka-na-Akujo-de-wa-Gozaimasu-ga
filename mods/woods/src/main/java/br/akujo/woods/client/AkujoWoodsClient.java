package br.akujo.woods.client;

import br.akujo.woods.AkujoWoods;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

public class AkujoWoodsClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        AkujoWoods.CUTOUT.forEach(b -> BlockRenderLayerMap.INSTANCE.putBlock(b, RenderType.cutout()));
        AkujoWoods.LEAVES.forEach(b -> BlockRenderLayerMap.INSTANCE.putBlock(b, RenderType.cutoutMipped()));
    }
}
