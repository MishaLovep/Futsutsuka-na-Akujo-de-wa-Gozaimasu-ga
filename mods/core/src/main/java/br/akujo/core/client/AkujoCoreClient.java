package br.akujo.core.client;

import br.akujo.core.AkujoCore;
import br.akujo.core.Clan;
import br.akujo.core.Cultivator;
import br.akujo.core.magic.Spell;
import br.akujo.core.magic.Spells;
import br.akujo.core.net.CorePackets;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import org.lwjgl.glfw.GLFW;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import br.akujo.core.ModItems;

import java.util.List;

public class AkujoCoreClient implements ClientModInitializer {
    public static final String KEYS = "key.categories.akujo";
    public static float qi, shownQi;
    public static Clan clan;
    public static List<String> spells = List.of();
    public static String selected = "";
    private static long lastCast;

    public static KeyMapping key(String id, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyMapping("key.akujo." + id, InputConstants.Type.KEYSYM, code, KEYS));
    }

    @Override public void onInitializeClient() {
        ItemProperties.register(ModItems.EXORCIST_BOW,ResourceLocation.withDefaultNamespace("pulling"),
                (stack,level,user,seed) -> user!=null && user.isUsingItem() && user.getUseItem()==stack ? 1f:0f);
        ItemProperties.register(ModItems.EXORCIST_BOW,ResourceLocation.withDefaultNamespace("pull"),
                (stack,level,user,seed) -> user!=null && user.getUseItem()==stack ? user.getTicksUsingItem()/20f:0f);
        ClientPlayNetworking.registerGlobalReceiver(br.akujo.core.net.Anims.Play.TYPE, (a, c) -> br.akujo.core.client.anim.Moves.start(a.entity(), a.name()));
        net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> br.akujo.core.client.anim.Moves.clear());
        br.akujo.core.client.fx.FxRender.init(); ShaderState.init();
        EntityRendererRegistry.register(AkujoCore.SPIRIT_BOLT, c -> new ThrownItemRenderer<>(c, 0.9f, true));
        ClientPlayNetworking.registerGlobalReceiver(CorePackets.Sync.TYPE, (s, ctx) -> {
            qi = s.qi(); clan = Clan.byId(s.clan()); spells = s.spells(); selected = s.selected();
        });
        ClientPlayNetworking.registerGlobalReceiver(CorePackets.OpenClans.TYPE, (s, ctx) -> ctx.client().setScreen(new ClanScreen()));
        ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> { spells = List.of(); selected = ""; clan = null; });

        KeyMapping cast = key("cast", GLFW.GLFW_KEY_R), next = key("next", GLFW.GLFW_KEY_G), wheel = key("wheel", GLFW.GLFW_KEY_V);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            shownQi += (qi - shownQi) * 0.3f;
            while (cast.consumeClick()) if (!selected.isEmpty()) {
                ClientPlayNetworking.send(new CorePackets.Action("cast", ""));
                lastCast = System.currentTimeMillis();
            }
            while (next.consumeClick()) if (!spells.isEmpty()) {
                int d = mc.player != null && mc.player.isCrouching() ? -1 : 1;
                ClientPlayNetworking.send(new CorePackets.Action("select", spells.get(Math.floorMod(spells.indexOf(selected) + d, spells.size()))));
            }
            while (wheel.consumeClick()) mc.setScreen(new SpellWheelScreen());
        });
        HudRenderCallback.EVENT.register((g, dt) -> hud(g));
    }

    private static void hud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.screen != null && !(mc.screen instanceof net.minecraft.client.gui.screens.ChatScreen) || mc.player.isSpectator()) return;
        Theme t = Theme.mine();
        int x = 6, y = Ui.statusY(g), accent = clan == null ? 0xC79BFF : clan == Clan.GEN ? 0x7E9AD0 : clan.color, dark = clan == null ? 0x3A2060 : clan.dark;
        float max = Math.max(1, Cultivator.maxQi(mc.player));
        // Brasão do clã com a arte selecionada
        boolean flash = System.currentTimeMillis() - lastCast < 160;
        g.fillGradient(x+15, y-9, x+111, y+32, 0xAD241225, 0xD21A0C1D);
        g.fill(x+15, y-10, x+111, y-9, Ui.alpha(t.accent,190));
        g.fill(x+15, y+32, x+111, y+33, Ui.alpha(t.accent,190));
        Ui.crest(g, x, y, 32, t);
        if (flash) g.fill(x + 6, y + 6, x + 26, y + 26, 0x60FFFFFF);
        Spell s = Spells.get(selected);
        if (s != null) { Ui.slot(g, x + 7, y + 7, t); g.blit(AkujoCore.id("textures/spell/" + s.id + ".png"), x + 8, y + 8, 16, 16, 0, 0, 32, 32, 32, 32); }
        Ui.bar(g, x + 36, y + 15, 72, 5, shownQi / max, 0xFF000000 | dark, 0xFF000000 | Ui.mix(accent, 0xFFFFFF, 0.25f), t);
        if (s != null) Ui.fit(g, s.display(), x + 34, y + 4, 75, 0xFFFFFFFF, true, 0);
        g.drawString(mc.font, "氣 " + Math.min(Math.round(shownQi), Math.round(max)) + "/" + Math.round(max), x + 34, y - 7, 0xFFFFF0D0);
    }
}
