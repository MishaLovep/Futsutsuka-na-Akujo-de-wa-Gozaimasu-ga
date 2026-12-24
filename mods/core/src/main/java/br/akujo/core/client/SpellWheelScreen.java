package br.akujo.core.client;

import br.akujo.core.AkujoCore;
import br.akujo.core.magic.Spell;
import br.akujo.core.magic.Spells;
import br.akujo.core.net.CorePackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

/** Roda de artes: escolha com o mouse. */
public class SpellWheelScreen extends Screen {
    public SpellWheelScreen() { super(Component.translatable("key.akujo.wheel")); }

    private int hovered(double mx, double my) {
        List<String> s = AkujoCoreClient.spells;
        double dx = mx - width / 2.0, dy = my - height / 2.0;
        if (s.isEmpty() || dx * dx + dy * dy < 400) return -1;
        double a = Math.atan2(dy, dx) + Math.PI / 2;
        return Math.floorMod((int) Math.round(a / (Math.PI * 2) * s.size()), s.size());
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public boolean mouseClicked(double mx, double my, int b) {
        int h = hovered(mx, my);
        if (h >= 0) ClientPlayNetworking.send(new CorePackets.Action("select", AkujoCoreClient.spells.get(h)));
        onClose();
        return true;
    }

    @Override public void render(GuiGraphics g, int mx, int my, float dt) {
        super.render(g, mx, my, dt);
        List<String> s = AkujoCoreClient.spells;
        int cx = width / 2, cy = height / 2, h = hovered(mx, my);
        if (s.isEmpty()) { g.drawCenteredString(font, Component.translatable("screen.akujo.no_spells"), cx, cy, Ui.CREAM); return; }
        int r = Math.min(100, 46 + s.size() * 5);
        for (int i = 0; i < s.size(); i++) {
            Spell sp = Spells.get(s.get(i));
            if (sp == null) continue;
            double a = Math.PI * 2 * i / s.size() - Math.PI / 2;
            int x = cx + (int) (Math.cos(a) * r), y = cy + (int) (Math.sin(a) * r), k = i == h ? 19 : 16;
            g.fillGradient(x - k, y - k, x + k, y + k, Ui.mix(0xFF1A1016, sp.color() | 0xFF000000, i == h ? .7f : .35f), 0xFF150C12);
            g.renderOutline(x - k, y - k, k * 2, k * 2, sp.id.equals(AkujoCoreClient.selected) ? 0xFFFFFFFF : i == h ? Ui.GOLD : Ui.GOLD_DARK);
            g.blit(AkujoCore.id("textures/spell/" + sp.id + ".png"), x - 12, y - 12, 24, 24, 0, 0, 32, 32, 32, 32);
        }
        if (h >= 0) {
            Spell sp = Spells.get(s.get(h));
            g.drawCenteredString(font, sp.display(), cx, cy - 12, 0xFFFFFFFF);
            g.drawCenteredString(font, Component.translatable("tooltip.akujo.cost", sp.cost), cx, cy + 2, 0xFF7FC8E8);
            g.drawCenteredString(font, sp.description(), cx, cy + r + 30, Ui.CREAM);
        }
    }
}
