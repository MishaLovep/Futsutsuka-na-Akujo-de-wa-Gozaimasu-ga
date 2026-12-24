package br.akujo.bestiary.client;

import br.akujo.bestiary.AkujoBestiary;
import br.akujo.bestiary.Boss;
import br.akujo.core.client.Ui;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Barra própria de cada chefe, com moldura, cores e apresentação do nome. */
final class BossBar {
    private static final class View { float hp = 1, ghost = 1; long since = System.currentTimeMillis(), hit; }
    private static final Map<Integer, View> SEEN = new HashMap<>();
    /** Cor do preenchimento: início, fim. */
    private static final Map<String, int[]> COLOR = Map.of("celestial_dragon", new int[]{0x1E6AB8, 0x8AF4FF}, "kodoku_queen", new int[]{0x5A1A78, 0xF070E0}, "trial_lion", new int[]{0xA04A14, 0xFFD060}, "yuki_onna", new int[]{0x4A8AD8, 0xF0FBFF}, "kyuubi", new int[]{0xC83A1A, 0xFFC050}, "shuten", new int[]{0x7A0A0A, 0xFF5A2A}, "tengu", new int[]{0x2A2A6A, 0xA88AF0}, "jorogumo", new int[]{0x7A1040, 0xF0C840});

    static void clear() { SEEN.clear(); }

    static void draw(GuiGraphics g) {
        Ui.topUsed = 0;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        List<Boss> l = new ArrayList<>();
        for (var e : mc.level.entitiesForRendering()) if (e instanceof Boss b && b.distanceToSqr(mc.player) < 64 * 64 && (b.isAlive() || b.deathTime < 20)) l.add(b);
        if (l.isEmpty()) { if (!SEEN.isEmpty()) SEEN.clear(); return; }
        l.sort(Comparator.comparingDouble(b -> b.distanceToSqr(mc.player)));
        for (int i = 0; i < Math.min(2, l.size()); i++) { bar(g, mc, l.get(i), 8 + i * 42, i == 0); Ui.topUsed = 44 + i * 42; }
    }

    private static void bar(GuiGraphics g, Minecraft mc, Boss b, int y, boolean first) {
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(b.getType()).getPath();
        View v = SEEN.computeIfAbsent(b.getId(), k -> new View());
        long now = System.currentTimeMillis();
        float hp = Mth.clamp(b.getHealth() / b.getMaxHealth(), 0, 1), in = Mth.clamp((now - v.since) / 700f, 0, 1);
        in = 1 - (1 - in) * (1 - in) * (1 - in);
        if (hp < v.hp - .001f) v.hit = now;
        v.hp += (hp - v.hp) * .3f; if (now - v.hit > 450) v.ghost += (v.hp - v.ghost) * .06f; v.ghost = Math.max(v.ghost, v.hp);
        int w = 244, cx = g.guiWidth() / 2, x = cx - 128, shake = now - v.hit < 160 ? (int) (Math.sin(now * .09) * 2) : 0;
        x += shake;
        RenderSystem.enableBlend();
        int[] c = COLOR.getOrDefault(id, new int[]{0x801010, 0xFF6060});
        int bx = x + 28, by = y + 19, bw = 200, fill = Math.round(bw * v.hp * in), gh = Math.round(bw * v.ghost * in);
        g.fill(bx, by, bx + bw, by + 7, 0xD0100810);
        g.fill(bx, by, bx + gh, by + 7, 0xFFFFF0D0);
        for (int i = 0; i < fill; i++) { int k = Ui.mix(c[0], c[1], i / (float) bw); g.fill(bx + i, by, bx + i + 1, by + 7, 0xFF000000 | k); }
        int glint = (int) (now / 9 % (bw + 90)) - 40; // reflexo que corre
        for (int i = 0; i < 24; i++) { int q = glint + i; if (q >= 0 && q < fill) g.fill(bx + q, by, bx + q + 1, by + 7, Ui.alpha(0xFFFFFF, (int) (90 * Math.sin(i / 24.0 * Math.PI)))); }
        g.fill(bx, by, bx + fill, by + 1, 0x60FFFFFF); g.fill(bx, by + 6, bx + fill, by + 7, 0x50000000);
        g.fill(bx + bw / 2, by, bx + bw / 2 + 1, by + 7, 0xC0100810); // marca da fúria
        if (id.equals("celestial_dragon")) g.fill(bx + bw / 3, by, bx + bw / 3 + 1, by + 7, 0xC0100810);
        g.blit(AkujoBestiary.id("textures/gui/boss_" + id + ".png"), x, y, 0, 0, 256, 40, 256, 40);
        Component name = b.getDisplayName();
        g.drawCenteredString(mc.font, name, cx + shake, y + 7, b.enraged() ? 0xFFFF9A7A : 0xFFFFF4DC);
        // Apresentação
        long age = now - v.since;
        if (age < 4200 && first) {
            float a = Mth.clamp(Math.min(age / 500f, (4200 - age) / 700f), 0, 1);
            int al = Math.max(5, (int) (255 * a)), my = g.guiHeight() / 3;
            g.fillGradient(0, my - 18, g.guiWidth(), my + 12, 0, Ui.alpha(0x000000, (int) (150 * a))); g.fillGradient(0, my + 12, g.guiWidth(), my + 44, Ui.alpha(0x000000, (int) (150 * a)), 0);
            Ui.title(g, name, cx, my, 2.4f + (1 - a) * .4f, Ui.alpha(c[1], al)); Component t = Component.translatable("boss.akujo." + id);
            g.drawString(mc.font, t, cx - mc.font.width(t) / 2, my + 25, Ui.alpha(0xF0E4D0, al));
        }
    }
    private BossBar() {}
}
