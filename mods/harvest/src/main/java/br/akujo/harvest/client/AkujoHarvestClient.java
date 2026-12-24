package br.akujo.harvest.client;

import br.akujo.harvest.AkujoHarvest;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.RenderType;

public class AkujoHarvestClient implements ClientModInitializer {
    @Override public void onInitializeClient() { AkujoHarvest.BLOCKS.values().forEach(b -> BlockRenderLayerMap.INSTANCE.putBlock(b, RenderType.cutout())); }
}
