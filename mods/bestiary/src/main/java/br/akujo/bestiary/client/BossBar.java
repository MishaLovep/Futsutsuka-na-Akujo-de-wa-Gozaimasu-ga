package br.akujo.bestiary.client;

import br.akujo.bestiary.AkujoBestiary;
import br.akujo.bestiary.Boss;
import br.akujo.core.client.Ui;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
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
    private static final int WIDTH = 204;
    private static final class View {
        final ResourceLocation atlas;
        final long since = Util.getMillis();
        long last = since, hit = since - 1000;
        float hp, ghost, target;
        boolean engaged;

        View(String id, float health) {
            atlas = AkujoBestiary.id("textures/gui/boss_" + id + ".png");
            hp = ghost = target = health;
        }

        void update(float health, long now) {
            if (health < target - .001f) hit = now;
            target = health;
            hp += (health - hp) * (1 - (float) Math.exp((last - now) / 80.0));
            long elapsed = Math.max(0, now - Math.max(last, hit + 400));
            ghost = Math.max(hp, hp + (ghost - hp) * (float) Math.exp(-elapsed / 240.0));
            last = now;
        }
    }
    private static final Map<Integer, View> SEEN = new HashMap<>();
    /** Luz usada no título de entrada e na porcentagem. */
    private static final Map<String, Integer> COLOR = Map.ofEntries(
            Map.entry("celestial_dragon", 0x8AF4FF), Map.entry("kodoku_queen", 0xFF9CEF), Map.entry("trial_lion", 0xFFD060), Map.entry("yuki_onna", 0xF0FBFF),
            Map.entry("kyuubi", 0xFFC050), Map.entry("shuten", 0xFFAA6D), Map.entry("tengu", 0xD4BCFF), Map.entry("jorogumo", 0xF0C840),
            Map.entry("ibaraki", 0xFFB070), Map.entry("namazu", 0xF0D090), Map.entry("musha", 0xFFE8A0), Map.entry("jubokko", 0xFFA8A8), Map.entry("umibozu", 0x9ADCFF));

    static void clear() { SEEN.clear(); }

    static void draw(GuiGraphics g) {
        Ui.topUsed = 0;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        List<Boss> l = new ArrayList<>();
        for (var e : mc.level.entitiesForRendering()) if (e instanceof Boss b && b.distanceToSqr(mc.player) < 64 * 64 && (b.isAlive() || b.deathTime < 20)) l.add(b);
        SEEN.keySet().removeIf(id -> l.stream().noneMatch(b -> b.getId() == id));
        if (l.isEmpty()) return;
        l.sort(Comparator.comparingDouble(b -> b.distanceToSqr(mc.player)));
        for (int i = 0; i < Math.min(2, l.size()); i++) {
            Ui.topUsed=48+i*45;
            bar(g, mc, l.get(i), 4+i*45, i==0);
        }
    }

    private static void bar(GuiGraphics g, Minecraft mc, Boss b, int y, boolean first) {
        String id = BuiltInRegistries.ENTITY_TYPE.getKey(b.getType()).getPath();
        float hp = Mth.clamp(b.getHealth() / b.getMaxHealth(), 0, 1);
        View v = SEEN.computeIfAbsent(b.getId(), k -> new View(id, hp));
        long now = Util.getMillis(), age = now - v.since;
        v.update(hp, now);
        float enter = 1 - (float) Math.pow(1 - Math.min(1, age / 650f), 3);
        int cx = g.guiWidth() / 2;
        int shake = now - v.hit < 140 ? Math.round(Mth.sin((now - v.hit) * .08f) * 1.5f) : 0;
        int x = cx - 144 + shake, bx = x + 41, by = y + 20;
        int fill = Math.round(WIDTH * v.hp * enter);
        int accent = COLOR.getOrDefault(id, 0xFFF4DC);
        RenderSystem.enableBlend();
        g.blit(v.atlas, x, y, 0, 0, 288, 44, 288, 64);
        int end = Math.round(WIDTH * v.ghost * enter);
        if (end > fill) g.fill(bx + fill, by, bx + end, by + 7, 0xFFFFE1B4);
        // Duas ondas sobrepostas completam o ciclo em 84 pixels.
        int u = (int) (age / 38 % 84);
        if (fill > 0) g.blit(v.atlas, bx, by, u, 44, fill, 7, 288, 64);
        marker(g, bx + WIDTH / 2, by);
        if (id.equals("celestial_dragon")) marker(g, bx + Math.round(WIDTH * .34f), by);
        motes(g, v.atlas, id, bx, by, age, b.enraged());
        // Postura: cresce do centro para as pontas; cheia, o chefe perde o equilíbrio
        float stance = b.action() == Boss.STAGGER ? 1 : b.posture();
        if (stance > .01f) { int half = Math.round(70 * stance), sy = by + 9, hue = b.action() == Boss.STAGGER ? (now / 120 % 2 == 0 ? 0xFFFF5A48 : 0xFFFFD0A0) : stance > .75f ? 0xFFFF9A3A : 0xFFF0C860; g.fill(cx - 71, sy - 1, cx + 71, sy + 3, 0xC0100A14); g.fill(cx - half, sy, cx + half, sy + 2, hue); g.fill(cx - 1, sy - 1, cx + 1, sy + 3, 0xFFFFF4D0); }
        Component name = b.getDisplayName();
        String percent = (int)Math.ceil(hp * 100) + "%";
        g.drawCenteredString(mc.font, mc.font.plainSubstrByWidth(name.getString(), 154), bx + 87, y + 8, b.enraged() ? 0xFFFF9A7A : 0xFFFFF4DC);
        g.drawString(mc.font, percent, bx + 193 - mc.font.width(percent), y + 8, 0xFF000000 | accent);
        if (first && SEEN.size()==1 && b.action()>0 && b.action()<Boss.EVADE) {
            var cue=Component.translatable("cue.akujo."+id+"."+b.action());
            int width=mc.font.width(cue)+16;
            int left=cx-width/2;
            g.fill(left,y+42,left+width,y+56,0xD70E0B1B);
            g.fill(left,y+42,left+2,y+56,0xFF000000|accent);
            g.fill(left+width-2,y+42,left+width,y+56,0xFF000000|accent);
            g.drawCenteredString(mc.font,cue,cx,y+45,0xFF000000|accent);
            Ui.topUsed=Math.max(Ui.topUsed,y+59);
        }
        // Apresentação
        if (b.action()!=0 && b.action()!=Boss.INTRO || b.preparation(1)>0 || b.hurtTime>0) v.engaged=true;
        if (age < 4200 && first && !v.engaged) {
            float a = Mth.clamp(Math.min(age / 500f, (4200 - age) / 700f), 0, 1);
            int al = Math.max(5, (int) (255 * a)), my = Math.max(Math.min(2, SEEN.size()) * 45 + 10, g.guiHeight() / 3);
            g.fillGradient(0, my - 18, g.guiWidth(), my + 12, 0, Ui.alpha(0x000000, (int) (150 * a))); g.fillGradient(0, my + 12, g.guiWidth(), my + 44, Ui.alpha(0x000000, (int) (150 * a)), 0);
            Ui.title(g, name, cx, my, Math.min(2.4f + (1 - a) * .4f, (g.guiWidth() - 12f) / Math.max(1, mc.font.width(name))), Ui.alpha(accent, al)); Component t = Component.translatable("boss.akujo." + id);
            g.drawString(mc.font, t, cx - mc.font.width(t) / 2, my + 25, Ui.alpha(0xF0E4D0, al));
        }
    }

    private static void marker(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y, x + 2, y + 7, 0xA0151022);
        g.fill(x, y - 2, x + 1, y + 2, 0xFFFFE7AD);
    }

    private static void motes(GuiGraphics g, ResourceLocation atlas, String id, int x, int y, long age, boolean rage) {
        for (int i = 0; i < (rage ? 10 : 6); i++) {
            float p = (age % 1800 / 1800f + i * .38197f) % 1;
            float wave = Mth.sin(p * Mth.TWO_PI);
            int dx = (i * 79 + 8) % 190, dy = 7;
            switch (id) {
                case "yuki_onna" -> { dx += (int)(wave * 6); dy += (int)(p * 15); }
                case "shuten" -> dy -= (int)(p * 13);
                case "kyuubi" -> { dx += (int)(wave * 7); dy += (int)(4 * Mth.cos(p * Mth.TWO_PI)); }
                case "jorogumo" -> dy += (int)(p * 7);
                case "tengu" -> { dx = (int)(p * WIDTH); dy += (int)(wave * 5); }
                case "kodoku_queen" -> { dx += (int)(wave * 2); dy -= (int)(p * p * 11); }
                case "trial_lion" -> dy += (int)(wave * 2);
                case "celestial_dragon" -> { dx = (int)((1-p) * WIDTH); dy += (int)(Mth.sin(p * 19) * 4); }
            }
            g.setColor(1, 1, 1, Mth.sin(p * Mth.PI) * .85f);
            g.blit(atlas, x + dx - 4, y + dy - 4, (int)(p * 8) * 10, 53, 9, 9, 288, 64);
        }
        g.setColor(1, 1, 1, 1);
    }
    private BossBar() {}
}
