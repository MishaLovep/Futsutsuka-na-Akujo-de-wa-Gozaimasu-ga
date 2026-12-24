package br.akujo.core.client.fx;

import br.akujo.core.net.Fx;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Desenha os efeitos de golpe com geometria própria: uma leva luminosa (soma de cor) e uma leva sólida. */
public final class FxRender {
    private record Live(Fx f, long born, net.minecraft.client.multiplayer.ClientLevel level) {}
    private static final List<Live> LIVE = new ArrayList<>();
    private static final double TAU = Math.PI * 2;
    /** Altura de um chão espelhado, ou NaN: os efeitos aparecem também refletidos. */
    public static double mirror = Double.NaN;
    private static float shake, flash; private static int flashColor;

    private static BufferBuilder glow, solid;
    private static Matrix4f m;
    private static Vec3 right, up;

    public static void init() {
        ClientPlayNetworking.registerGlobalReceiver(Fx.TYPE, (f, c) -> add(f));
        ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> LIVE.clear());
        WorldRenderEvents.AFTER_TRANSLUCENT.register(FxRender::draw);
        HudRenderCallback.EVENT.register((g, dt) -> {
            if (flash > .01f) g.fill(0, 0, g.guiWidth(), g.guiHeight(), flashColor & 0xFFFFFF | (int) (Math.min(.75f, flash) * 255) << 24);
        });
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(mc -> { shake *= .84f; flash *= .78f; });
    }

    public static void add(Fx f) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (f.kind() == Fx.FLASH) {
            float near = (float) Mth.clamp(1.25 - mc.player.position().distanceTo(f.at()) / 40, 0, 1) * mc.options.screenEffectScale().get().floatValue();
            shake = Math.max(shake, f.size() * near);
            if (f.color() != 0) { flash = Math.max(flash, .35f * near); flashColor = f.color(); }
            return;
        }
        if (LIVE.size() > 220) LIVE.removeFirst();
        LIVE.add(new Live(f, mc.level.getGameTime(), mc.level));
    }

    /** Tremor da câmera, em graus. */
    public static float shake() { return shake; }

    // ---------- Formas básicas

    private static int a(int rgb, double k) { return rgb & 0xFFFFFF | (int) (Mth.clamp(k, 0, 1) * 255) << 24; }
    private static int mix(int x, int y, double k) { int r = 0; for (int s = 0; s < 24; s += 8) r |= (int) Mth.lerp(k, x >> s & 255, y >> s & 255) << s; return r; }
    private static void v(BufferBuilder b, Vec3 p, int c) { b.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor(c); }
    private static void quad(BufferBuilder b, Vec3 p, Vec3 q, Vec3 r, Vec3 s, int cp, int cq, int cr, int cs) { v(b, p, cp); v(b, q, cq); v(b, r, cr); v(b, s, cs); }
    private static double ease(double x) { x = Mth.clamp(x, 0, 1); return 1 - (1 - x) * (1 - x) * (1 - x); }
    private static double smooth(double x) { x = Mth.clamp(x, 0, 1); return x * x * (3 - 2 * x); }
    /** Fita de p a q virada para a câmera. */
    private static void ribbon(Vec3 p, Vec3 q, double w, int cp, int cq) {
        Vec3 side = q.subtract(p).cross(p.add(q).scale(.5)).normalize().scale(w);
        int o = 0xFFFFFF;
        quad(glow, p.add(side), p, q, q.add(side), cp & o, cp, cq, cq & o); quad(glow, p, p.subtract(side), q.subtract(side), q, cp, cp & o, cq & o, cq);
    }
    private static void disc(Vec3 c, double r, int in, int out) {
        for (int i = 0; i < 14; i++) { double x = i * TAU / 14, y = (i + 1) * TAU / 14; Vec3 p = c.add(right.scale(Math.cos(x) * r)).add(up.scale(Math.sin(x) * r)), q = c.add(right.scale(Math.cos(y) * r)).add(up.scale(Math.sin(y) * r)); quad(glow, c, c, p, q, in, in, out, out); }
    }
    private static void band(Vec3 c, double r0, double r1, double y0, double y1, int in, int out, int n, double turn) {
        for (int i = 0; i < n; i++) { double x = turn + i * TAU / n, y = turn + (i + 1) * TAU / n;
            quad(glow, c.add(Math.cos(x) * r0, y0, Math.sin(x) * r0), c.add(Math.cos(y) * r0, y0, Math.sin(y) * r0), c.add(Math.cos(y) * r1, y1, Math.sin(y) * r1), c.add(Math.cos(x) * r1, y1, Math.sin(x) * r1), in, in, out, out); }
    }
    /** Cubo sombreado por face, com giro. */
    private static void cube(BufferBuilder b, Vec3 c, double s, double spin, int rgb, double al) {
        if (c.lengthSqr() < 1.8) return; // nada colado na câmera
        Vec3 x = new Vec3(Math.cos(spin), Math.sin(spin * .7) * .6, Math.sin(spin)).normalize(), z = x.cross(new Vec3(.2, 1, .1)).normalize(), y = z.cross(x);
        x = x.scale(s); y = y.scale(s); z = z.scale(s);
        Vec3[][] f = {{x, y, z}, {x.scale(-1), y, z}, {y, x, z}, {y.scale(-1), x, z}, {z, x, y}, {z.scale(-1), x, y}};
        double[] sh = {.82, .7, 1.12, .5, .92, .62};
        for (int i = 0; i < 6; i++) { Vec3 o = c.add(f[i][0]), u = f[i][1], w = f[i][2]; int col = a(shade(rgb, sh[i]), al); quad(b, o.add(u).add(w), o.add(u).subtract(w), o.subtract(u).subtract(w), o.subtract(u).add(w), col, col, col, col); }
    }
    private static int shade(int rgb, double k) { return k <= 1 ? mix(0, rgb, k) : mix(rgb, 0xFFFFFF, (k - 1) * 2.2); }

    // ---------- Quadro

    private static void draw(WorldRenderContext ctx) {
        if (LIVE.isEmpty()) return;
        var level = ctx.world(); long now = level.getGameTime(); float dt = ctx.tickCounter().getGameTimeDeltaPartialTick(false);
        LIVE.removeIf(x -> x.level != level || now - x.born > x.f.life() || now < x.born);
        if (LIVE.isEmpty()) return;
        Vec3 cam = ctx.camera().getPosition();
        var l = ctx.camera().getLeftVector(); right = new Vec3(-l.x, -l.y, -l.z); var u = ctx.camera().getUpVector(); up = new Vec3(u.x, u.y, u.z);
        m = ctx.matrixStack().last().pose();
        ByteBufferBuilder ga = new ByteBufferBuilder(262144), sa = new ByteBufferBuilder(131072);
        glow = new BufferBuilder(ga, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR); solid = new BufferBuilder(sa, VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (Live x : LIVE) {
            Vec3 at = x.f.at();
            if (x.f.source() >= 0) { var e = level.getEntity(x.f.source()); if (e == null) continue; at = at.yRot(-e.getViewYRot(dt) * Mth.DEG_TO_RAD).add(e.getPosition(dt)); }
            shape(x.f, at.subtract(cam), now - x.born + dt);
            if (!Double.isNaN(mirror) && at.y > mirror - .5 && cam.y > mirror) { Matrix4f keep = m; m = new Matrix4f(m).translate(0, (float) (2 * (mirror - cam.y)), 0).scale(1, -1, 1); shape(x.f, at.subtract(cam), now - x.born + dt); m = keep; }
        }
        RenderSystem.setShader(GameRenderer::getPositionColorShader); RenderSystem.enableDepthTest(); RenderSystem.disableCull(); RenderSystem.enableBlend(); RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.defaultBlendFunc(); RenderSystem.depthMask(true);
        MeshData sd = solid.build(); if (sd != null) BufferUploader.drawWithShader(sd);
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE); RenderSystem.depthMask(false);
        MeshData gd = glow.build(); if (gd != null) BufferUploader.drawWithShader(gd);
        RenderSystem.defaultBlendFunc(); RenderSystem.depthMask(true); RenderSystem.enableCull(); RenderSystem.disableBlend();
        ga.close(); sa.close();
    }

    private static void shape(Fx f, Vec3 c, double t) {
        double p = Mth.clamp(t / Math.max(1, f.life()), 0, 1), s = f.size(); int col = f.color(), hot = mix(col, 0xFFFFFF, .72);
        Random r = new Random(f.seed());
        switch (f.kind()) {
            case Fx.SLASH -> {
                double yaw = Math.atan2(-f.dir().x, f.dir().z), tilt = Math.toRadians(f.seed()), pitch = Math.asin(Mth.clamp(f.dir().y, -1, 1)), head = -1.9 + 3.8 * ease(p * 1.5), fade = 1 - smooth((p - .35) / .65);
                for (int k = 0; k < 3; k++) for (int i = 0; i < 26; i++) {
                    double x = i / 26., y = (i + 1) / 26., ax = head - 2.3 * (1 - x), ay = head - 2.3 * (1 - y);
                    double wx = Math.sin(x * Math.PI) * s * (k == 0 ? .5 : k == 1 ? .28 : .1), wy = Math.sin(y * Math.PI) * s * (k == 0 ? .5 : k == 1 ? .28 : .1), lift = (k == 0 ? .05 : 0) * s;
                    if (ay < -1.75 || ax > 1.75) continue;
                    int in = a(k == 2 ? 0xFFFFFF : k == 1 ? hot : col, fade * x * (k == 0 ? .55 : .95)), out = a(col, 0);
                    quad(glow, c.add(arc(ax, s, tilt, yaw, pitch, 0)), c.add(arc(ay, s, tilt, yaw, pitch, 0)), c.add(arc(ay, s - wy, tilt, yaw, pitch, lift)), c.add(arc(ax, s - wx, tilt, yaw, pitch, lift)), in, in, out, out);
                }
            }
            case Fx.RING -> {
                double q = f.seed() == 1 ? p : ease(p), R = s * q, h = (1.1 + s * .16) * (1 - p) * Math.min(1, t / 2);
                band(c, R, R + h * .35, .04, h, a(hot, .85 * (1 - p)), a(col, 0), 44, 0); band(c, R, Math.max(0, R - 1.2 - s * .2), .06, .05, a(col, .75 * (1 - p)), a(col, 0), 44, 0);
                band(c, R * .72, R * .72 + .2, .04, h * .5, a(col, .4 * (1 - p)), a(col, 0), 36, .1);
                for (int i = 0; i < s * 5; i++) { double x = r.nextDouble() * TAU, k = .55 + r.nextDouble() * .5, hop = Math.sin(p * Math.PI) * (.5 + r.nextDouble() * 1.3); cube(solid, c.add(Math.cos(x) * R * k, hop, Math.sin(x) * R * k), (.05 + r.nextDouble() * .1) * (1 - p * .7), t * .3 + i, mix(col, 0x2A2028, .35 + r.nextDouble() * .4), 1); }
            }
            case Fx.PILLAR -> {
                double w = s * Math.min(1, t / 3) * (1 - smooth((p - .45) / .55)), H = 9 + s * 5, al = (1 - smooth((p - .5) / .5)) * Mth.clamp((c.horizontalDistance() - .4) / 4, .16, 1);
                band(c, w, w * 1.08, 0, H, a(col, .55 * al), a(col, 0), 20, t * .05); band(c, w * .6, w * .6, 0, H * .9, a(hot, .6 * al), a(col, 0), 16, -t * .08); band(c, w * .26, w * .26, 0, H, a(0xFFFFFF, .9 * al), a(0xFFFFFF, 0), 10, 0);
                band(c, w, w + s * 1.4, .06, .05, a(hot, .7 * al), a(col, 0), 32, 0);
                for (int k = 0; k < 3; k++) for (int i = 0; i < 22; i++) { double x = i * .34 + t * .4 + k * TAU / 3, y = x + .34, R = w * 1.25; quad(glow, c.add(Math.cos(x) * R, i * H / 26, Math.sin(x) * R), c.add(Math.cos(y) * R, (i + 1) * H / 26, Math.sin(y) * R), c.add(Math.cos(y) * R, (i + 1) * H / 26 + .3, Math.sin(y) * R), c.add(Math.cos(x) * R, i * H / 26 + .3, Math.sin(x) * R), a(hot, .7 * al), a(hot, .7 * al), a(col, 0), a(col, 0)); }
            }
            case Fx.SPIKES -> {
                double len = f.dir().length(); int n = len > .1 ? (int) (len * 1.7) : (int) (5 + s * s * 1.5); Vec3 d = len > .1 ? f.dir().scale(1 / len) : Vec3.ZERO, side = new Vec3(-d.z, 0, d.x);
                for (int i = 0; i < n; i++) {
                    double k = (i + .5) / n, delay = len > .1 ? k * 6 : 0, x = r.nextDouble() * TAU, q = Math.sqrt(r.nextDouble()) * s;
                    Vec3 b = len > .1 ? c.add(d.scale(k * len)).add(side.scale((r.nextDouble() - .5) * s)) : c.add(Math.cos(x) * q, 0, Math.sin(x) * q);
                    double grow = ease((t - delay) / 4) * (1 - smooth((p - .72) / .28)), h = (1.1 + r.nextDouble() * 1.7) * (len > .1 ? .8 + s * .3 : 1.35 - q / (s + .01) * .6) * grow, w = .16 + h * .13;
                    Vec3 tip = b.add((len > .1 ? (r.nextDouble() - .5) * .6 : Math.cos(x) * .3 * h), h, (len > .1 ? (r.nextDouble() - .5) * .6 : Math.sin(x) * .3 * h));
                    double rot = r.nextDouble() * TAU; if (h < .05) continue;
                    for (int j = 0; j < 4; j++) { Vec3 u = b.add(Math.cos(rot + j * TAU / 4) * w, -.1, Math.sin(rot + j * TAU / 4) * w), z = b.add(Math.cos(rot + (j + 1) * TAU / 4) * w, -.1, Math.sin(rot + (j + 1) * TAU / 4) * w); int lo = a(shade(col, .45 + j * .13), 1), hi = a(shade(hot, .8 + j * .1), 1); quad(solid, u, z, tip, tip, lo, lo, hi, hi); }
                }
                band(c, 0, s * .9, .05, .05, a(col, len > .1 ? 0 : .45 * (1 - p)), a(col, 0), 24, 0);
            }
            case Fx.BOLT -> {
                Random z = new Random(f.seed() + (long) (t / 2)); double al = 1 - smooth((p - .3) / .7); bolt(z, c, c.add(f.dir()), s, al, col, hot, 11);
                for (int i = 0; i < 3; i++) { double k = .2 + z.nextDouble() * .6; Vec3 o = c.add(f.dir().scale(k)); bolt(z, o, o.add((z.nextDouble() - .5) * 6, -z.nextDouble() * 4, (z.nextDouble() - .5) * 6), s * .45, al * .7, col, hot, 5); }
            }
            case Fx.CRACK -> {
                double g = ease(t / 5), al = 1 - smooth((p - .3) / .7);
                for (int i = 0; i < 9; i++) { double x = i * TAU / 9 + r.nextDouble() * .5, y = x; Vec3 o = c.add(0, .06, 0); double w = .16 * s / 3;
                    for (int j = 0; j < 6; j++) { double st = s * g / 6 * (.7 + r.nextDouble() * .6); y += (r.nextDouble() - .5) * 1.1; Vec3 q = o.add(Math.cos(y) * st, 0, Math.sin(y) * st), n = new Vec3(-Math.sin(y), 0, Math.cos(y)); double w0 = w * (1 - j / 6.), w1 = w * (1 - (j + 1) / 6.);
                        quad(solid, o.add(n.scale(w0 * 1.5)), o.subtract(n.scale(w0 * 1.5)), q.subtract(n.scale(w1 * 1.5)), q.add(n.scale(w1 * 1.5)), a(0x120810, al * .9), a(0x120810, al * .9), a(0x120810, al * .9), a(0x120810, al * .9));
                        quad(glow, o.add(n.scale(w0)).add(0, .02, 0), o.subtract(n.scale(w0)).add(0, .02, 0), q.subtract(n.scale(w1)).add(0, .02, 0), q.add(n.scale(w1)).add(0, .02, 0), a(hot, al), a(col, al), a(col, al), a(hot, al)); o = q; } }
                band(c, 0, s * .8 * g, .08, .08, a(col, .5 * al), a(col, 0), 24, 0);
            }
            case Fx.BURST -> { int n = (int) (12 + s * 10); for (int i = 0; i < n; i++) { double x = r.nextDouble() * TAU, sp = (.05 + r.nextDouble() * .16) * s, vy = .12 + r.nextDouble() * .24 * Math.min(2, s * .6); Vec3 q = c.add(Math.cos(x) * sp * t * (1 - p * .4), vy * t - .018 * t * t, Math.sin(x) * sp * t * (1 - p * .4)); double z = (.06 + r.nextDouble() * .14) * (1 - p * p); cube(i % 3 == 0 ? glow : solid, q, z, t * .4 + i, i % 2 == 0 ? col : mix(col, i % 5 == 0 ? 0xFFFFFF : 0x201820, .4), i % 3 == 0 ? .8 : 1); } }
            case Fx.GLYPH -> {
                double al = Math.min(1, t / 6) * (1 - smooth((p - .82) / .18)), R = s * (.8 + .2 * ease(t / 8)), T = t * .035; Vec3 o = c.add(0, .07, 0);
                band(o, R, R - .16 - s * .02, 0, 0, a(hot, al), a(col, al * .2), 48, T); band(o, R * .82, R * .82 - .1, 0, 0, a(col, al * .9), a(col, 0), 40, -T); band(o, R * .4, R * .4 - .1, 0, 0, a(hot, al * .9), a(col, 0), 28, T); band(o, 0, R, -.01, -.01, a(col, al * .22), a(col, al * .05), 32, 0);
                for (int k = 0; k < 2; k++) for (int i = 0; i < 5; i++) { double x = T * (k == 0 ? 1.6 : -1.1) + i * TAU / 5, y = x + TAU * 2 / 5, q = R * (k == 0 ? .8 : .4); flat(o.add(Math.cos(x) * q, .01, Math.sin(x) * q), o.add(Math.cos(y) * q, .01, Math.sin(y) * q), .05 + s * .008, a(k == 0 ? col : hot, al)); }
                for (int i = 0; i < 20; i++) { double x = -T * 1.4 + i * TAU / 20, w = i % 4 == 0 ? .16 : .07; flat(o.add(Math.cos(x) * R * .86, 0, Math.sin(x) * R * .86), o.add(Math.cos(x) * R * .95, 0, Math.sin(x) * R * .95), w, a(hot, al)); }
                for (int i = 0; i < 6; i++) { double x = r.nextDouble() * TAU, q = r.nextDouble() * R, h = (t * .05 + r.nextDouble() * 3) % 2.4; ribbon(o.add(Math.cos(x) * q, h, Math.sin(x) * q), o.add(Math.cos(x) * q, h + .5, Math.sin(x) * q), .04, a(col, 0), a(hot, al * (1 - h / 2.4))); }
            }
            case Fx.BEAM -> {
                Vec3 d = f.dir(), n = d.normalize(), x = n.cross(Math.abs(n.y) > .9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize(), y = n.cross(x); double w = s * Math.min(1, t / 2) * (1 - smooth((p - .6) / .4)) * (1 + .08 * Math.sin(t * 2.3)), al = 1 - smooth((p - .7) / .3), len = d.length();
                for (int k = 0; k < 3; k++) { double q = w * (k == 0 ? 1 : k == 1 ? .6 : .28); int co = a(k == 2 ? 0xFFFFFF : k == 1 ? hot : col, al * (k == 0 ? .35 : .75)); for (int i = 0; i < 10; i++) { double e = i * TAU / 10, g = (i + 1) * TAU / 10; Vec3 u = x.scale(Math.cos(e) * q).add(y.scale(Math.sin(e) * q)), z = x.scale(Math.cos(g) * q).add(y.scale(Math.sin(g) * q)); quad(glow, c.add(u), c.add(z), c.add(d).add(z), c.add(d).add(u), co, co, a(co, al * .3), a(co, al * .3)); } }
                if (s > .2) for (int k = 0; k < 2; k++) for (int i = 0; i < len * 1.5; i++) { double e = i * .55 - t * .7 + k * Math.PI, g = e + .55, q = w * 1.35; ribbon(c.add(n.scale(i / 1.5)).add(x.scale(Math.cos(e) * q)).add(y.scale(Math.sin(e) * q)), c.add(n.scale((i + 1) / 1.5)).add(x.scale(Math.cos(g) * q)).add(y.scale(Math.sin(g) * q)), .09 + s * .05, a(hot, al), a(hot, al)); }
                disc(c, w * 2.2, a(hot, .7 * al), a(col, 0)); disc(c.add(d), w * 2.8, a(0xFFFFFF, .7 * al), a(col, 0));
            }
            case Fx.WAVE -> {
                Vec3 n = f.dir().normalize(), side = new Vec3(-n.z, 0, n.x), o = c.add(f.dir().scale(p)); double al = Math.min(1, t / 3) * (1 - smooth((p - .8) / .2)), H = 1.2 + s * .22;
                for (int i = 0; i < 18; i++) { double x = i / 9. - 1, y = (i + 1) / 9. - 1; Vec3 u = o.add(side.scale(x * s)).subtract(n.scale(x * x * s * .45)), z = o.add(side.scale(y * s)).subtract(n.scale(y * y * s * .45)); double hx = H * (1 - x * x * .8) * (1 + .14 * Math.sin(t * .9 + i)), hy = H * (1 - y * y * .8) * (1 + .14 * Math.sin(t * .9 + i + 1)); Vec3 lean = n.scale(.55);
                    quad(solid, u, z, z.add(lean).add(0, hy, 0), u.add(lean).add(0, hx, 0), a(shade(col, .6), al * .5), a(shade(col, .6), al * .5), a(col, al * .85), a(col, al * .85));
                    quad(glow, u.add(lean).add(0, hx * .72, 0), z.add(lean).add(0, hy * .72, 0), z.add(lean).add(0, hy * 1.18, 0), u.add(lean).add(0, hx * 1.18, 0), a(hot, 0), a(hot, 0), a(0xFFFFFF, al * .9), a(0xFFFFFF, al * .9));
                    quad(glow, u, z, z.subtract(n.scale(2.2)), u.subtract(n.scale(2.2)), a(col, al * .5), a(col, al * .5), a(col, 0), a(col, 0)); }
            }
            case Fx.TORNADO -> {
                double al = Math.min(1, t / 6) * (1 - smooth((p - .85) / .15)), H = 3 + s * 1.7;
                for (int k = 0; k < 5; k++) for (int i = 0; i < 26; i++) { double h0 = i / 26., h1 = (i + 1) / 26., e = h0 * 7 - t * .55 + k * TAU / 5, g = h1 * 7 - t * .55 + k * TAU / 5, r0 = s * (.22 + h0 * .8) * (1 + .1 * Math.sin(t * .3 + h0 * 6)), r1 = s * (.22 + h1 * .8) * (1 + .1 * Math.sin(t * .3 + h1 * 6)), w = .22 + s * .07;
                    int co = a(k % 2 == 0 ? hot : col, al * .6 * Math.sin(h0 * Math.PI)), cu = a(k % 2 == 0 ? hot : col, al * .6 * Math.sin(h1 * Math.PI)); Vec3 u = c.add(Math.cos(e) * r0, h0 * H, Math.sin(e) * r0), z = c.add(Math.cos(g) * r1, h1 * H, Math.sin(g) * r1); quad(glow, u, z, z.add(0, w, 0), u.add(0, w, 0), co, cu, a(col, 0), a(col, 0)); }
                for (int i = 0; i < 14; i++) { double h = r.nextDouble(), e = r.nextDouble() * TAU - t * .5, q = s * (.3 + h * .8); cube(solid, c.add(Math.cos(e) * q, h * H, Math.sin(e) * q), .06 + r.nextDouble() * .1, t * .4 + i, mix(col, 0x2A2420, .5), al); }
            }
            case Fx.IMPACT -> {
                double g = ease(p * 1.4), al = 1 - smooth((p - .25) / .75); disc(c, s * .55 * (1 - p * .5), a(0xFFFFFF, al), a(col, 0));
                for (int i = 0; i < 12; i++) { double x = i * TAU / 12 + r.nextDouble() * .4, L = s * (i % 3 == 0 ? 1.7 : .9) * (.6 + r.nextDouble() * .5); Vec3 d = right.scale(Math.cos(x)).add(up.scale(Math.sin(x))); ribbon(c.add(d.scale(L * g * .45)), c.add(d.scale(L * g + .05)), .05 + s * .05 * (1 - p), a(0xFFFFFF, al), a(col, 0)); }
                double R = s * g * 1.1; for (int i = 0; i < 24; i++) { double x = i * TAU / 24, y = (i + 1) * TAU / 24; Vec3 u = right.scale(Math.cos(x)).add(up.scale(Math.sin(x))), z = right.scale(Math.cos(y)).add(up.scale(Math.sin(y))); quad(glow, c.add(u.scale(R)), c.add(z.scale(R)), c.add(z.scale(R * .82)), c.add(u.scale(R * .82)), a(hot, al), a(hot, al), a(col, 0), a(col, 0)); }
            }
            case Fx.CHARGE -> {
                double al = Math.min(1, t / 4), w = s * (.25 + .75 * p) * (1 + .1 * Math.sin(t * 1.9)); disc(c, w * 1.9, a(col, .55 * al), a(col, 0)); disc(c, w, a(hot, .9 * al), a(col, .15)); disc(c, w * .5, a(0xFFFFFF, al), a(hot, .5 * al));
                for (int i = 0; i < 16; i++) { double x = r.nextDouble() * TAU, e = r.nextDouble() * Math.PI, q = 1 - (t * .06 + r.nextDouble()) % 1; Vec3 d = new Vec3(Math.cos(x) * Math.sin(e), Math.cos(e), Math.sin(x) * Math.sin(e)); double R = s * 4.5 * q; ribbon(c.add(d.scale(R)), c.add(d.scale(R + s * .8)), .05, a(hot, al * (1 - q)), a(col, 0)); }
            }
            case Fx.METEOR -> {
                double q = p * p; Vec3 o = c.add(f.dir().scale(1 - q)), b = f.dir().normalize(); cube(solid, o, s * .55, t * .3, mix(col, 0x301810, .45), 1); disc(o, s * 1.5, a(hot, .8), a(col, 0));
                for (int i = 0; i < 5; i++) { double x = i * TAU / 5 + t * .3; Vec3 k = new Vec3(Math.cos(x), 0, Math.sin(x)).scale(s * .45); ribbon(o.add(k), o.add(k.scale(.2)).add(b.scale(s * 5)), s * .35, a(i % 2 == 0 ? hot : col, .8), a(col, 0)); }
            }
            case Fx.PETALS -> { int n = (int) (14 + s * 9); for (int i = 0; i < n; i++) { double x = r.nextDouble() * TAU + t * (.05 + r.nextDouble() * .1), q = s * (.2 + r.nextDouble()) * ease(p * 1.3), h = .2 + r.nextDouble() * 2.4 + Math.sin(t * .15 + i) * .3 + p * 1.2 * r.nextDouble(), w = (.09 + r.nextDouble() * .09) * (1 - smooth((p - .7) / .3)); Vec3 o = c.add(Math.cos(x) * q, h, Math.sin(x) * q); if (o.lengthSqr() < 3) continue; double z = t * .3 + i; Vec3 u = new Vec3(Math.cos(z), Math.sin(z * .8) * .7, Math.sin(z)).scale(w * 1.6), k = new Vec3(-Math.sin(z), .5, Math.cos(z)).scale(w); int co = a(i % 3 == 0 ? hot : mix(col, 0x301020, r.nextDouble() * .25), 1); quad(solid, o.add(u), o.add(k), o.subtract(u), o.subtract(k), co, co, co, co); } }
            default -> { }
        }
    }

    private static Vec3 arc(double ang, double r, double tilt, double yaw, double pitch, double lift) {
        double x = Math.sin(ang) * r, z = Math.cos(ang) * r, y = lift, X = x * Math.cos(tilt) - y * Math.sin(tilt), Y = x * Math.sin(tilt) + y * Math.cos(tilt);
        double Y2 = Y * Math.cos(pitch) + z * Math.sin(pitch), Z2 = z * Math.cos(pitch) - Y * Math.sin(pitch);
        return new Vec3(X * Math.cos(yaw) - Z2 * Math.sin(yaw), Y2, X * Math.sin(yaw) + Z2 * Math.cos(yaw));
    }
    private static void flat(Vec3 p, Vec3 q, double w, int c) { Vec3 d = q.subtract(p).normalize(), n = new Vec3(-d.z, 0, d.x).scale(w); quad(glow, p.add(n), p.subtract(n), q.subtract(n), q.add(n), c, c, c, c); }
    private static void bolt(Random z, Vec3 p, Vec3 q, double w, double al, int col, int hot, int n) {
        Vec3 o = p, d = q.subtract(p); double j = d.length() / n * .55;
        for (int i = 1; i <= n; i++) { Vec3 e = i == n ? q : p.add(d.scale(i / (double) n)).add((z.nextDouble() - .5) * j * 2, (z.nextDouble() - .5) * j, (z.nextDouble() - .5) * j * 2); ribbon(o, e, w * 1.6, a(col, .7 * al), a(col, .7 * al)); ribbon(o, e, w * .5, a(0xFFFFFF, al), a(hot, al)); o = e; }
    }
    private FxRender() {}
}
