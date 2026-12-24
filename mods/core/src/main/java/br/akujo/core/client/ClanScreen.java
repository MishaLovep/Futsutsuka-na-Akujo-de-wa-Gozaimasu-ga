package br.akujo.core.client;

import br.akujo.core.AkujoCore;
import br.akujo.core.Clan;
import br.akujo.core.magic.Spells;
import br.akujo.core.net.CorePackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;

import java.util.EnumMap;
import java.util.Map;

/** Escolha do clã. A tela inteira muda de paisagem, moldura e cores conforme o clã selecionado. */
public class ClanScreen extends Screen {
    private static final String[] HOST = {"reirin", "keigetsu", "seika", "houshun", "kasui"};
    private Clan picked;
    private Theme theme = Theme.COURT, before = Theme.COURT;
    private long since;
    private final Map<Clan, LivingEntity> hosts = new EnumMap<>(Clan.class);

    public ClanScreen() { super(Component.translatable("screen.akujo.clan")); }

    private int listX() { return Math.max(8, width / 2 - 208); }
    private int listY() { return height / 2 - 78; }
    private int cardX() { return listX() + 104; }
    private int cardW() { return Math.min(312, width - cardX() - 8); }
    private int cardY() { return height / 2 - 88; }
    private int cardH() { return 184; }

    private void pick(Clan c) {
        if (picked == c) return;
        before = theme; theme = Theme.of(c); picked = c; since = System.currentTimeMillis();
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, .8f + c.ordinal() * .12f));
        rebuildWidgets();
    }

    @Override protected void init() {
        for (Clan c : Clan.values())
            addRenderableWidget(new Ui.Btn(listX() + 20, listY() + c.ordinal() * 32 + 3, 78, 22, Component.translatable("clan.akujo." + c.id), Theme.of(c), () -> pick(c)));
        if (picked != null) addRenderableWidget(new Ui.Btn(cardX() + cardW() / 2 - 80, cardY() + cardH() - 32, 160, 20,
                Component.translatable("screen.akujo.swear", Component.translatable("clan.akujo." + picked.id)), theme, () -> {
            ClientPlayNetworking.send(new CorePackets.Action("clan", picked.id));
            onClose();
        }));
    }

    private LivingEntity host(Clan c) {
        return hosts.computeIfAbsent(c, k -> BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.fromNamespaceAndPath("akujo_characters", HOST[k.ordinal()]))
                .map(t -> t.create(minecraft.level)).filter(LivingEntity.class::isInstance).map(LivingEntity.class::cast).orElse(null));
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        float f = Math.min(1, (System.currentTimeMillis() - since) / 650f);
        if (f < 1) Ui.scene(g, before, 0, 0, width, height, 1, .5f);
        Ui.scene(g, theme, 0, 0, width, height, f, .5f);
        Ui.petals(g, theme, width, height, 46, .9f);
        g.fillGradient(0, 0, width, 44, 0x90000000, 0);
        g.fillGradient(0, height - 40, width, height, 0, 0x90000000);
        Ui.plate(g, title, width / 2, Math.max(6, cardY() - 38), theme);
        g.drawCenteredString(font, Component.translatable("screen.akujo.clan.sub"), width / 2, Math.max(26, cardY() - 16), 0xFFFFFFFF);
        for (Clan c : Clan.values()) {
            int y = listY() + c.ordinal() * 32, s = c == picked ? 32 : 26;
            if (c == picked) g.fill(listX() - 4, y - 3, listX() + 102, y + 31, Ui.alpha(Theme.of(c).accent, 90));
            Ui.crest(g, listX() + 9 - s / 2, y + 14 - s / 2, s, Theme.of(c));
        }
        int x = cardX(), y = cardY(), w = cardW(), h = cardH();
        Ui.panel(g, x, y, w, h, theme);
        if (picked == null) {
            Ui.crest(g, x + w / 2 - 30, y + 26, 60, theme);
            int ty = y + 100;
            for (var l : font.split(Component.translatable("screen.akujo.clan.hint"), w - 60)) { g.drawString(font, l, x + (w - font.width(l)) / 2, ty, theme.text, true); ty += 11; }
            return;
        }
        // Retrato da donzela diante da paisagem do clã
        int px = x + w - 104, py = y + 14, pw = 88, ph = h - 54;
        g.fill(px - 2, py - 2, px + pw + 2, py + ph + 2, 0xFF000000 | theme.accent);
        Ui.scene(g, theme, px, py, pw, ph, 1, .15f);
        LivingEntity e = host(picked);
        if (e != null) InventoryScreen.renderEntityInInventoryFollowsMouse(g, px, py, px + pw, py + ph, 54, 0.12f, mx, my, e);
        // Texto
        Ui.title(g, Component.literal(picked.kanji), x + 38, y + 15, 4f, Ui.alpha(theme.accent, 255), !theme.light);
        g.drawString(font, Component.translatable("clan.akujo." + picked.id), x + 66, y + 18, theme.title, !theme.light);
        g.drawString(font, Component.translatable("screen.akujo.element", Component.translatable("element.akujo." + picked.id)), x + 66, y + 30, theme.muted, false);
        int tw = px - x - 24, ty = Ui.wrap(g, Component.translatable("clan.akujo." + picked.id + ".land"), x + 14, y + 52, tw, theme.muted) + 3;
        ty = Ui.wrap(g, Component.translatable("clan.akujo." + picked.id + ".desc"), x + 14, ty, tw, theme.text) + 4;
        ty = Ui.wrap(g, Component.translatable("clan.akujo." + picked.id + ".motto"), x + 14, ty, tw, theme.title) + 5;
        String spell = CorePackets.firstArt(picked);
        Ui.slot(g, x + 14, ty, theme);
        g.blit(AkujoCore.id("textures/spell/" + spell + ".png"), x + 15, ty + 1, 16, 16, 0, 0, 32, 32, 32, 32);
        g.drawString(font, Component.translatable("screen.akujo.first_art"), x + 37, ty, theme.muted, false);
        g.drawString(font, Component.translatable("spell.akujo." + spell), x + 37, ty + 10, theme.text, !theme.light);
    }
}
