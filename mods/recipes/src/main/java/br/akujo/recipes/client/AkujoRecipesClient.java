package br.akujo.recipes.client;

import br.akujo.core.client.AkujoCoreClient;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import br.akujo.recipes.AkujoRecipes;
import br.akujo.recipes.mixin.ContainerAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;

public class AkujoRecipesClient implements ClientModInitializer {
    static KeyMapping open, recipes, uses;

    @Override public void onInitializeClient() {
        open = AkujoCoreClient.key("compendium", GLFW.GLFW_KEY_H);
        recipes = AkujoCoreClient.key("item_recipes", GLFW.GLFW_KEY_Y);
        uses = AkujoCoreClient.key("item_uses", GLFW.GLFW_KEY_U);
        ClientPlayNetworking.registerGlobalReceiver(AkujoRecipes.Open.TYPE, (o, c) -> c.client().setScreen(new CompendiumScreen(null)));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> { while (open.consumeClick()) mc.setScreen(new CompendiumScreen(null)); });
        ScreenEvents.AFTER_INIT.register((mc, s, w, h) -> {
            if (!(s instanceof AbstractContainerScreen<?> cs)) return;
            Screens.getButtons(s).add(new Ui.Btn(4, h - 24, 84, 20, Component.translatable("item.akujo_recipes.compendium.short"), Theme.mine(), () -> mc.setScreen(new CompendiumScreen(s))));
            // Y mostra como fazer o item sob o cursor; U mostra para que ele serve
            ScreenKeyboardEvents.allowKeyPress(s).register((scr, key, scan, mod) -> {
                if (typing(scr)) return true;
                Slot slot = ((ContainerAccessor) cs).akujo$hovered();
                boolean r = recipes.matches(key, scan), u = uses.matches(key, scan);
                if (!r && !u || slot == null || !slot.hasItem()) return true;
                CompendiumScreen c = new CompendiumScreen(s);
                c.show(slot.getItem(), u);
                mc.setScreen(c);
                return false;
            });
        });
    }

    private static boolean typing(Screen s) { return s instanceof CreativeModeInventoryScreen c && c.getFocused() instanceof EditBox || s.getFocused() instanceof EditBox e && e.isFocused(); }
}
