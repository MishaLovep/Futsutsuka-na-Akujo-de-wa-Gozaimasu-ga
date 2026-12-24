package br.akujo.duel.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Comparator;

/** Trava de mira: a câmera acompanha o inimigo escolhido. */
public final class LockOn {
    private static LivingEntity target; private static double flick; private static int blind;
    public static boolean active() { return target != null; }
    public static LivingEntity target() { return target; }
    static void clear() { target = null; }

    private static Vec3 point(LivingEntity e, float dt) { return e.getPosition(dt).add(0, e.getBbHeight() * .55, 0); }
    private static boolean fits(LivingEntity e) { var mc = Minecraft.getInstance(); return e != mc.player && e.isAlive() && e instanceof Enemy && !e.isInvisible() && e.distanceTo(mc.player) < 34; }
    private static double angle(LivingEntity e) { var p = Minecraft.getInstance().player; Vec3 d = point(e, 1).subtract(p.getEyePosition()); return Mth.wrapDegrees(Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG - 90 - p.getYRot()); }

    static void toggle() {
        if (target != null) { target = null; return; }
        pick(e -> Math.abs(angle(e)) < 65, Comparator.comparingDouble(e -> Math.abs(angle(e)) * .5 + e.distanceTo(Minecraft.getInstance().player) - (e.getMaxHealth() > 100 ? 20 : 0)));
    }
    private static void pick(java.util.function.Predicate<LivingEntity> f, Comparator<LivingEntity> c) {
        var mc = Minecraft.getInstance(); if (mc.level == null || mc.player == null) return;
        mc.level.getEntitiesOfClass(LivingEntity.class, mc.player.getBoundingBox().inflate(34), e -> fits(e) && f.test(e) && mc.player.hasLineOfSight(e)).stream().min(c).ifPresent(e -> { target = e; blind = 0; flick = 0; });
    }

    static void tick() {
        var mc = Minecraft.getInstance(); if (target == null) return;
        if (mc.player == null || target.level() != mc.level || !fits(target)) { LivingEntity old = target; target = null; if (mc.player != null && !old.isAlive()) pick(e -> e.distanceTo(mc.player) < 16, Comparator.comparingDouble(e -> e.distanceTo(mc.player))); return; }
        blind = mc.player.hasLineOfSight(target) ? 0 : blind + 1; if (blind > 60) { target = null; return; }
        if (!mc.mouseHandler.isMouseGrabbed() && mc.screen == null) frame(0, .05);
        flick *= .7;
    }

    /** A cada quadro: gira com suavidade; um puxão no mouse passa ao vizinho daquele lado. */
    public static void frame(double dx, double t) {
        var mc = Minecraft.getInstance(); var p = mc.player; if (p == null || target == null) return;
        flick += dx;
        if (Math.abs(flick) > 260) { double s = Math.signum(flick); LivingEntity now = target; flick = 0; pick(e -> e != now && angle(e) * s > 2, Comparator.comparingDouble(e -> Math.abs(angle(e)))); }
        Vec3 d = point(target, mc.getTimer().getGameTimeDeltaPartialTick(true)).subtract(p.getEyePosition(mc.getTimer().getGameTimeDeltaPartialTick(true)));
        float yaw = (float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90, pitch = (float) Mth.clamp(-(Mth.atan2(d.y, d.horizontalDistance()) * Mth.RAD_TO_DEG), -70, 70), k = (float) (1 - Math.exp(-Math.max(t, .004) * 13));
        float dy = Mth.wrapDegrees(yaw - p.getYRot()) * k, dp = (pitch - p.getXRot()) * k;
        p.setYRot(p.getYRot() + dy); p.setXRot(p.getXRot() + dp); p.yRotO += dy; p.xRotO += dp;
    }

    /** Losango sobre o alvo, desenhado por cima de tudo. */
    static void draw(WorldRenderContext c) {
        if (target == null || Minecraft.getInstance().options.hideGui) return;
        float dt = c.tickCounter().getGameTimeDeltaPartialTick(false); Vec3 o = point(target, dt).subtract(c.camera().getPosition()); double z = o.length(); o = o.scale(Math.max(.2, 1 - (target.getBbWidth() * .7 + .3) / z));
        var l = c.camera().getLeftVector(); var u = c.camera().getUpVector(); double s = o.length() * .018; Vec3 R = new Vec3(-l.x, -l.y, -l.z).scale(s), U = new Vec3(u.x, u.y, u.z).scale(s); Matrix4f m = c.matrixStack().last().pose();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR); double spin = (System.currentTimeMillis() % 6283) / 1000.;
        for (int k = 0; k < 2; k++) for (int i = 0; i < 4; i++) { double a = i * Math.PI / 2 + (k == 0 ? spin * .5 : 0), g = a + Math.PI / 2, r0 = k == 0 ? 1.5 : .62, r1 = k == 0 ? 1.28 : .2, gap = k == 0 ? .28 : 0;
            Vec3 x = R.scale(Math.cos(a + gap)).add(U.scale(Math.sin(a + gap))), y = R.scale(Math.cos(g - gap)).add(U.scale(Math.sin(g - gap))); int col = k == 0 ? 0xE0FFE6A8 : 0xF0FF5A48;
            for (Vec3 v : new Vec3[]{x.scale(r0), y.scale(r0), y.scale(r1), x.scale(r1)}) { Vec3 q = o.add(v); b.addVertex(m, (float) q.x, (float) q.y, (float) q.z).setColor(col); } }
        RenderSystem.disableDepthTest(); RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.disableCull(); RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferUploader.drawWithShader(b.buildOrThrow()); RenderSystem.enableDepthTest(); RenderSystem.enableCull(); RenderSystem.disableBlend();
    }
    private LockOn() {}
}
