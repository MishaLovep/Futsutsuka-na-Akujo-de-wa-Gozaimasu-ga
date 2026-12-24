package br.akujo.harvest.client;

import br.akujo.core.client.AkujoCoreClient;
import br.akujo.harvest.AkujoHarvest;
import br.akujo.harvest.farm.Farm;
import br.akujo.harvest.farm.FarmTools;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import org.lwjgl.glfw.GLFW;

public class AkujoHarvestClient implements ClientModInitializer {
    @Override public void onInitializeClient() { AkujoHarvest.BLOCKS.values().forEach(b -> BlockRenderLayerMap.INSTANCE.putBlock(b, RenderType.cutout()));
        Farm.CROPS.values().forEach(b -> BlockRenderLayerMap.INSTANCE.putBlock(b, RenderType.cutout()));
        BlockRenderLayerMap.INSTANCE.putBlock(BuiltInRegistries.BLOCK.get(AkujoHarvest.id("withered_crop")), RenderType.cutout());
        FarmTools.openAlmanac = () -> Minecraft.getInstance().setScreen(new AlmanacScreen());
        KeyMapping key = AkujoCoreClient.key("almanac", GLFW.GLFW_KEY_B);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> { while (key.consumeClick()) mc.setScreen(new AlmanacScreen()); });
    }
}
