package br.akujo.duel.client;

import br.akujo.core.client.AkujoCoreClient;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import br.akujo.duel.Duel;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;

public final class DuelClient implements ClientModInitializer {
    private static float vigor = Duel.MAX, shown = Duel.MAX, ghost = Duel.MAX; private static boolean guarding, charging; private static int held, cue; private static long cueAt;

    private static void say(String s) { ClientPlayNetworking.send(new Duel.Intent(s)); }
    private static boolean weapon(ItemStack s) { boolean[] ok = {false}; s.forEachModifier(EquipmentSlot.MAINHAND, (a, m) -> ok[0] |= a.is(Attributes.ATTACK_DAMAGE)); return ok[0]; }

    @Override public void onInitializeClient() {
        KeyMapping guard = AkujoCoreClient.key("guard", GLFW.GLFW_KEY_C), lock = AkujoCoreClient.key("lock", GLFW.GLFW_KEY_CAPS_LOCK);
        ClientPlayNetworking.registerGlobalReceiver(Duel.Status.TYPE, (s, c) -> { vigor = s.vigor(); if (s.cue() != 0) { cue = s.cue(); cueAt = System.currentTimeMillis(); } });
        ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> { LockOn.clear(); guarding = charging = false; held = 0; vigor = Duel.MAX; });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            shown += (vigor - shown) * .5f; ghost = Math.max(shown, ghost - 1.1f);
            if (mc.player == null) return;
            while (lock.consumeClick()) LockOn.toggle();
            LockOn.tick();
            boolean g = guard.isDown() && mc.screen == null && !mc.player.isUsingItem();
            if (g != guarding) { guarding = g; say(g ? "guard" : "open"); }
            // Segurar o ataque sem bloco na mira carrega o golpe
            boolean hold = mc.options.keyAttack.isDown() && mc.screen == null && !mc.player.isUsingItem() && !guarding && weapon(mc.player.getMainHandItem()) && (mc.hitResult == null || mc.hitResult.getType() != HitResult.Type.BLOCK || charging);
            if (hold) { if (++held == 6) { charging = true; say("charge"); } }
            else { if (charging) say(mc.screen == null && !guarding ? "release" : "drop"); charging = false; held = 0; }
        });
        WorldRenderEvents.LAST.register(LockOn::draw);
        HudRenderCallback.EVENT.register((g, dt) -> hud(g));
    }

    private static final int[] TONE = {0, 0xFFE27A, 0xFFB0D8, 0xFF7A6A, 0xFF5040};
    private static void hud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.player.isSpectator()) return;
        long age = System.currentTimeMillis() - cueAt;
        if (cue > 0 && age < 900) { float k = 1 - age / 900f; Ui.title(g, Component.translatable("duel.akujo.cue" + cue), g.guiWidth() / 2, g.guiHeight() / 2 + 26 - (int) (age / 90), 1.35f, TONE[cue] | (int) (255 * Math.max(.05f, k)) << 24); }
        if (mc.screen != null && !(mc.screen instanceof net.minecraft.client.gui.screens.ChatScreen)) return;
        int x = 42, y = Ui.statusY(g) + 24; Theme t = Theme.mine(); float f = Math.max(0, shown) / Duel.MAX, h = Math.max(0, ghost) / Duel.MAX;
        g.fill(x - 1, y - 1, x + 73, y + 5, 0xFF120A14); g.fill(x, y, x + 72, y + 4, 0xFF2A2230);
        g.fill(x, y, x + (int) (72 * h), y + 4, 0xFFE8D890);
        boolean low = vigor <= 0 && System.currentTimeMillis() / 160 % 2 == 0;
        g.fillGradient(x, y, x + (int) (72 * f), y + 4, low ? 0xFFFF6A5A : 0xFF9CF0A0, low ? 0xFFB02A2A : 0xFF3A9A58); g.fill(x, y, x + (int) (72 * f), y + 1, 0x50FFFFFF);
    }
}
