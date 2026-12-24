package br.akujo.devtest;

import br.akujo.bestiary.Boss;
import br.akujo.duel.Duel;
import br.akujo.duel.client.LockOn;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

import java.util.*;

/** Jogador de teste: mira, aproxima, ataca, esquiva com reflexo imperfeito e se cura. Serve para medir as lutas. */
final class Bot {
    static int left; private static long born; private static int t, dodge, start, falls; private static float dealt, hurt, last; private static final Map<Integer, Integer> SEEN = new TreeMap<>(); private static int act; private static Random r = new Random(5); private static String name = "";
    private static int shot, pics; private static float skill = .6f;

    static void begin(int ticks, float s) { left = ticks; skill = s; t = 0; falls = 0; hurt = 0; last = -1; SEEN.clear(); act = shot = pics = 0; name = ""; }
    private static KeyMapping key(Minecraft mc, String n) { return Arrays.stream(mc.options.keyMappings).filter(k -> k.getName().equals(n)).findFirst().orElseThrow(); }
    private static void stop(Minecraft mc) { for (KeyMapping k : new KeyMapping[]{mc.options.keyUp, mc.options.keyLeft, mc.options.keyRight, mc.options.keyJump, mc.options.keyUse, mc.options.keyAttack, mc.options.keyDown}) k.setDown(false); }

    static void tick(Minecraft mc) {
        left--; t++; var p = mc.player; if (p == null || mc.level == null) return;
        Boss b = null; for (var e : mc.level.entitiesForRendering()) if (e instanceof Boss x && x.isAlive() && (b == null || x.distanceTo(p) < b.distanceTo(p))) b = x;
        if (last >= 0 && p.getHealth() < last) hurt += last - p.getHealth(); last = p.getHealth();
        if (b == null) { if (!name.isEmpty()) { System.out.println("[expect] LUTA " + name + " acabou em " + (mc.level.getGameTime() - born) / 20 + "s; dano sofrido " + (int) hurt + "; vida " + p.getHealth() + "; mundo " + mc.level.dimension().location().getPath() + "; golpes " + SEEN); left = 0; } stop(mc); return; }
        if (name.isEmpty()) born = mc.level.getGameTime(); name = b.getType().toShortString();
        if (b.action() != act) { act = b.action(); if (act > 0) SEEN.merge(act, 1, Integer::sum); if (act > 0 && act < Boss.EVADE && r.nextFloat() < skill) dodge = 10 + r.nextInt(12); }
        if (t % 200 == 0) System.out.println("[expect] " + (mc.level.getGameTime() - born) / 20 + "s " + name + " " + (int) b.getHealth() + "/" + (int) b.getMaxHealth() + " eu " + (int) p.getHealth() + " postura " + (int) (b.posture() * 100) + " dist " + (int) b.distanceTo(p));
        if (b.action() > 0 && b.action() < Boss.EVADE && b.action() != shot && b.actionAge == 22 && pics < 14) { shot = b.action(); net.minecraft.client.Screenshot.grab(mc.gameDirectory, "f_" + name + "_" + b.action() + "_" + pics++ % 2 + ".png", mc.getMainRenderTarget(), c -> { }); }
        if (LockOn.target() != b) { if (LockOn.active()) KeyMapping.click(KeyBindingHelper.getBoundKeyOf(key(mc, "key.akujo.lock"))); Vec3 d = b.position().subtract(p.position()); p.setYRot((float) (Math.atan2(d.z, d.x) * 180 / Math.PI) - 90); if (!LockOn.active()) KeyMapping.click(KeyBindingHelper.getBoundKeyOf(key(mc, "key.akujo.lock"))); }
        double dist = b.distanceTo(p) - b.getBbWidth() / 2; stop(mc);
        if (p.getHealth() < 9 && dist > 4 || p.isUsingItem()) { for (int i = 0; i < 9; i++) if (p.getInventory().getItem(i).is(Duel.GOURD) && p.getInventory().getItem(i).getDamageValue() < 5) { p.getInventory().selected = i; mc.options.keyUse.setDown(true); mc.options.keyDown.setDown(true); return; } }
        p.getInventory().selected = 0;
        if (dodge > 0 && --dodge == 0) { (r.nextBoolean() ? mc.options.keyLeft : mc.options.keyRight).setDown(true); p.input.tick(false, 1); KeyMapping.click(KeyBindingHelper.getBoundKeyOf(key(mc, "key.akujo.dodge"))); return; }
        if (b.action() > 0 && b.action() < Boss.EVADE) { (t / 30 % 2 == 0 ? mc.options.keyLeft : mc.options.keyRight).setDown(true); if (t % 37 == 0) mc.options.keyJump.setDown(true); if (p.getHealth() < 9) { mc.options.keyDown.setDown(true); return; } }
        if (dist > 2.6) mc.options.keyUp.setDown(true);
        if (dist < 3.2 && p.getAttackStrengthScale(0) > .95f && Math.abs(b.getY() - p.getY()) < 3.5 && b.getBoundingBox().distanceToSqr(p.getEyePosition()) < 9.5) { mc.gameMode.attack(p, b); p.swing(InteractionHand.MAIN_HAND); }
    }
    private Bot() {}
}
