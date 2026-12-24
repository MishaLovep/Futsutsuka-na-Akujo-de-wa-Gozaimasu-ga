package br.akujo.gates.client;

import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import br.akujo.gates.Code;
import br.akujo.gates.Gates;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** A tela de quem recebe: abre e fecha os portões, mostra o código e as visitas. */
public class GateScreen extends Screen {
    private final Screen back; private int left, top, w, h; private float doors; private long copied; private String shape = ""; private Link.State now;
    public GateScreen(Screen b) { super(Component.translatable("gate.akujo.title")); back = b; }

    private List<GameProfile> guests() {
        List<GameProfile> l = new ArrayList<>(); if (minecraft.getConnection() == null) return l; UUID me = minecraft.player.getUUID();
        for (var i : minecraft.getConnection().getOnlinePlayers()) if (!i.getProfile().getId().equals(me)) l.add(i.getProfile()); l.sort(java.util.Comparator.comparing(GameProfile::getName)); return l;
    }
    private String shape() { return Link.state() + "|" + Gates.KNOCKS.keySet() + "|" + guests().stream().map(GameProfile::getId).toList(); }

    @Override protected void init() {
        w = Math.min(width - 12, 400); h = Math.min(height - 16, 226); left = (width - w) / 2; top = (height - h) / 2; Theme t = Theme.mine(); shape = shape(); now = Link.state(); int x = left + 146, bw = w - 156, y = top + h - 28;
        var b = Gates.book;
        if (now == Link.State.CLOSED) {
            option(x, top + 78, bw, "gate.akujo.who" + (b.ask ? 1 : 0), () -> b.ask = !b.ask);
            option(x, top + 98, bw, "gate.akujo.pvp" + (b.pvp ? 1 : 0), () -> b.pvp = !b.pvp);
            option(x, top + 118, bw, "gate.akujo.commands" + (b.commands ? 1 : 0), () -> b.commands = !b.commands);
            addRenderableWidget(new Ui.Btn(x, y - 4, bw, 22, Component.translatable("gate.akujo.open"), t, () -> { click(SoundEvents.WOODEN_DOOR_OPEN); Link.open(); rebuildWidgets(); }));
        } else {
            int r = top + 88;
            if (now == Link.State.OPEN) addRenderableWidget(new Ui.Btn(x, top + 58, bw, 18, Component.translatable("gate.akujo.copy"), t, () -> { GatesClient.copy(); copied = System.currentTimeMillis(); }));
            else if (Link.HAS) addRenderableWidget(new Ui.Btn(x, top + 72, bw, 18, Component.translatable("gate.akujo.retry"), t, () -> { Link.retry(); rebuildWidgets(); }).off(now == Link.State.OPENING && Link.seconds() < 15));
            if (now != Link.State.OPEN) r += 14;
            for (Gates.Knock k : rows()) { addRenderableWidget(new Ui.Btn(x + bw - 104, r, 50, 16, Component.translatable("gate.akujo.let_in"), t, () -> GatesClient.reply(k, true))); addRenderableWidget(new Ui.Btn(x + bw - 52, r, 52, 16, Component.translatable("gate.akujo.turn_away"), t, () -> GatesClient.reply(k, false))); r += 18; }
            for (GameProfile p : guests()) { if (r > y - 22) break; addRenderableWidget(new Ui.Btn(x + bw - 70, r, 70, 16, Component.translatable("gate.akujo.kick"), t, () -> kick(p))); r += 18; }
            addRenderableWidget(new Ui.Btn(x, y, bw, 18, Component.translatable("gate.akujo.close"), t, () -> { click(SoundEvents.WOODEN_DOOR_CLOSE); Link.close(); rebuildWidgets(); }));
        }
        addRenderableWidget(new Ui.Btn(left + 10, y, 126, 18, Component.translatable("gui.back"), t, this::onClose));
    }
    private List<Gates.Knock> rows() { return Gates.KNOCKS.values().stream().sorted(java.util.Comparator.comparingInt(Gates.Knock::seconds)).limit(3).toList(); }
    private void option(int x, int y, int bw, String key, Runnable r) { addRenderableWidget(new Ui.Btn(x, y, bw, 18, Component.translatable(key), Theme.mine(), () -> { r.run(); Gates.save(); rebuildWidgets(); })); }
    private void click(net.minecraft.sounds.SoundEvent e) { minecraft.getSoundManager().play(SimpleSoundInstance.forUI(e, .8f)); }
    /** Despedir também tira o nome da lista: para voltar, é preciso bater de novo. */
    private void kick(GameProfile p) { var s = minecraft.getSingleplayerServer(); if (s != null) s.execute(() -> { Gates.forget(p.getId()); var g = s.getPlayerList().getPlayer(p.getId()); if (g != null) g.connection.disconnect(Component.translatable("gate.akujo.kicked")); }); }

    @Override public void tick() { if (!shape.equals(shape()) || now == Link.State.OPENING && Link.seconds() == 15) rebuildWidgets(); }
    @Override public void onClose() { minecraft.setScreen(back); }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        super.renderTransparentBackground(g); Theme t = Theme.mine(); Ui.panel(g, left, top, w, h, t);
        doors = Mth.lerp(Math.min(1, dt * .09f), doors, now == Link.State.CLOSED ? 0 : now == Link.State.OPENING ? .18f + .04f * Mth.sin(System.currentTimeMillis() / 300f) : 1);
        gate(g, t, left + 10, top + 20, 126, h - 58, doors); Ui.plate(g, title, left + w / 2, top - 5, t);
    }
    /** O portão da Corte, com a paisagem do clã atrás das folhas. */
    static void gate(GuiGraphics g, Theme t, int x, int y, int pw, int ph, float open) {
        g.enableScissor(x, y, x + pw, y + ph); Ui.scene(g, t, x, y, pw, ph, 1, .5f); Ui.petals(g, t, 0, 0, 0, 0);
        int gx = x + (pw - 126) / 2, gy = y + ph - 126; float o = open * open * (3 - 2 * open); int d = Math.max(5, Math.round(36 * (1 - o * .86f)));
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(Gates.id("textures/gui/door.png"), gx + 27, gy + 52, d, 70, 0, 0, 36, 70, 72, 70); g.blit(Gates.id("textures/gui/door.png"), gx + 99 - d, gy + 52, d, 70, 36, 0, 36, 70, 72, 70);
        g.blit(Gates.id("textures/gui/gate.png"), gx, gy, 0, 0, 126, 126, 126, 126); g.disableScissor();
    }

    @Override public void render(GuiGraphics g, int mx, int my, float dt) {
        super.render(g, mx, my, dt); Theme t = Theme.mine(); int x = left + 146, bw = w - 156, y = top + 22;
        switch (now) {
            case CLOSED -> { Ui.wrap(g, Component.translatable("gate.akujo.intro"), x, y, bw, t.text); int e = Ui.wrap(g, Component.translatable("gate.akujo.note"), x, top + 142, bw, t.muted); }
            case OPENING -> { g.drawString(font, Component.translatable("gate.akujo.opening").append(".".repeat((int) (System.currentTimeMillis() / 400 % 4))), x, y, t.title, !t.light); Ui.wrap(g, Component.translatable(Link.seconds() < 15 ? "gate.akujo.opening2" : "gate.akujo.slow"), x, y + 13, bw, t.text); }
            case LOCAL -> { g.drawString(font, Component.translatable("gate.akujo.local"), x, y, t.title, !t.light); Ui.wrap(g, Component.translatable(Link.HAS ? "gate.akujo.local2" : "gate.akujo.local3"), x, y + 13, bw, t.text); }
            case OPEN -> {
                g.drawString(font, Component.translatable(System.currentTimeMillis() - copied < 1800 ? "gate.akujo.copied" : "gate.akujo.your_code"), x, y - 2, t.text, !t.light);
                g.fill(x, y + 9, x + bw, y + 32, 0xFF000000 | t.accent); g.fill(x + 1, y + 10, x + bw - 1, y + 31, 0xF0180E1A); String c = Code.of(Link.address()); float s = Math.min(1.6f, (bw - 10f) / font.width(c));
                g.pose().pushPose(); g.pose().translate(x + bw / 2f, y + 21, 0); g.pose().scale(s, s, 1); g.drawString(font, c, -font.width(c) / 2, -4, 0xFFFFE6A8, true); g.pose().popPose();
            }
        }
        if (now == Link.State.CLOSED) return;
        int r = top + (now == Link.State.OPEN ? 88 : 102); int end = top + h - 50; List<GameProfile> l = guests(); var ks = rows();
        for (Gates.Knock k : ks) { row(g, t, k.who, x, r, Component.literal(k.who.getName() + " (" + k.seconds() + " s)")); r += 18; }
        for (GameProfile p : l) { if (r > end) break; row(g, t, p, x, r, Component.literal(p.getName())); r += 18; }
        if (l.isEmpty() && ks.isEmpty()) Ui.wrap(g, Component.translatable("gate.akujo.empty"), x, r + 4, bw, t.muted);
    }
    private void row(GuiGraphics g, Theme t, GameProfile p, int x, int y, Component c) { GatesClient.face(g, p, x, y, 16); g.drawString(font, c, x + 21, y + 4, t.text, !t.light); }
}
