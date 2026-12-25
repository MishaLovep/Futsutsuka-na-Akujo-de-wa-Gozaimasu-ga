package br.akujo.bestiary.client;

import br.akujo.bestiary.AkujoBestiary;
import br.akujo.bestiary.Boss;
import br.akujo.bestiary.Domain;
import br.akujo.core.client.fx.FxRender;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.DimensionRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Random;

/** Céu, luz e reflexo de cada domínio. */
final class Skies {
    private static final ResourceLocation CLOUDS = AkujoBestiary.id("textures/environment/clouds.png"), MOON = AkujoBestiary.id("textures/environment/moon.png");
    /** Do fundo ao topo: horizonte, meio e zênite; depois a cor das nuvens (luz e sombra). */
    private record Look(int low, int mid, int high, int cloud, int shade, float stars) {}
    private static final Look DUSK = new Look(0xFFC49A, 0xC88AC0, 0x3C4796, 0xFFE2CC, 0xB86C94, .25f), STORM = new Look(0x3E78C4, 0x173A82, 0x070F34, 0x5C8AD8, 0x0C1A48, 1);
    private static Look look(Domain d) {
        return switch (d) {
            case CELESTIAL_DRAGON -> DUSK;
            case YUKI_ONNA -> new Look(0x7CB8E0, 0x1A3C74, 0x050A22, 0x9CC4EC, 0x2A4A86, 1);
            case KYUUBI -> new Look(0xF08A3C, 0x7A2E5C, 0x180C34, 0xE07A4A, 0x4A1C4A, .7f);
            case SHUTEN -> new Look(0xFF6420, 0x64140E, 0x0C0406, 0x7A2A1A, 0x18080A, 0);
            case JOROGUMO -> new Look(0xB04474, 0x44154E, 0x0A0418, 0x7A3A74, 0x1E0A2E, .8f);
            case TENGU -> new Look(0xF4E4C4, 0x6CA4E0, 0x1C3C84, 0xFFFFFF, 0xA8BCE0, .1f);
        };
    }
    private static float storm; private static Domain before;

    static void init() {
        for (Domain d : Domain.values()) {
            int f = look(d).low; Vec3 fog = new Vec3((f >> 16 & 255) / 255., (f >> 8 & 255) / 255., (f & 255) / 255.).scale(d == Domain.SHUTEN || d == Domain.JOROGUMO || d == Domain.KYUUBI ? .55 : d == Domain.YUKI_ONNA ? .7 : .92);
            DimensionRenderingRegistry.registerDimensionEffects(AkujoBestiary.id(d.id), new DimensionSpecialEffects(Float.NaN, true, DimensionSpecialEffects.SkyType.NONE, false, false) {
                @Override public Vec3 getBrightnessDependentFogColor(Vec3 v, float b) { return d == Domain.CELESTIAL_DRAGON ? fog.lerp(new Vec3(.2, .4, .72), storm) : fog; }
                @Override public boolean isFoggyAt(int x, int z) { return false; }
            });
            DimensionRenderingRegistry.registerSkyRenderer(d.level, c -> draw(c, d));
            DimensionRenderingRegistry.registerCloudRenderer(d.level, c -> { });
            DimensionRenderingRegistry.registerWeatherRenderer(d.level, c -> { });
        }
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            boolean dragon = mc.level != null && Domain.of(mc.level) == Domain.CELESTIAL_DRAGON; FxRender.mirror = dragon ? 64 : Double.NaN;
            float to = 0; if (dragon) for (Entity e : mc.level.entitiesForRendering()) if (e instanceof Boss b && b.enraged()) to = 1;
            Domain here = mc.level == null ? null : Domain.of(mc.level);
            if (here != null) { // recado para o shader próprio
                br.akujo.core.client.ShaderState.color(0, switch (here) { case KYUUBI -> 0xFFB060; case SHUTEN -> 0xFF6A3A; case JOROGUMO -> 0xE07AC0; case TENGU -> 0xC8D8FF; case YUKI_ONNA -> 0x9AD0FF; case CELESTIAL_DRAGON -> storm > .5f ? 0x6AA4FF : 0xFFB8A8; }, .8f);
                br.akujo.core.client.ShaderState.color(4, 0xFFFFFF, 0); for (int i = 16; i < 24; i++) br.akujo.core.client.ShaderState.set(i, 0); for (int i = 8; i < 12; i++) br.akujo.core.client.ShaderState.set(i, 0); br.akujo.core.client.ShaderState.set(12, 1); br.akujo.core.client.ShaderState.set(13, storm);
            }
            if (here != before) { before = here; br.akujo.core.client.ShaderState.jump(); }
            storm = dragon ? Mth.approach(storm, to, .012f) : 0;
        });
        WorldRenderEvents.AFTER_ENTITIES.register(Skies::reflect);
    }

    /** Sob a superfície do mar, cada corpo aparece de cabeça para baixo. */
    private static void reflect(WorldRenderContext c) {
        var mc = Minecraft.getInstance(); if (Double.isNaN(FxRender.mirror) || c.consumers() == null) return;
        Vec3 cam = c.camera().getPosition(); if (cam.y < 64) return;
        float dt = c.tickCounter().getGameTimeDeltaPartialTick(false); var ps = c.matrixStack(); var r = mc.getEntityRenderDispatcher();
        ps.pushPose(); ps.translate(0, 2 * (64 - cam.y), 0); ps.scale(1, -1, 1); r.setRenderShadow(false);
        for (Entity e : c.world().entitiesForRendering()) {
            if (e.isInvisible() || e.distanceToSqr(cam) > 80 * 80 || e.getY() < 63.5) continue;
            Vec3 p = e.getPosition(dt);
            r.render(e, p.x - cam.x, p.y - cam.y, p.z - cam.z, Mth.rotLerp(dt, e.yRotO, e.getYRot()), dt, ps, c.consumers(), r.getPackedLightCoords(e, dt));
        }
        r.setRenderShadow(true); ps.popPose();
    }

    // ---------- Céu

    private static int mix(int a, int b, float t) { t = Mth.clamp(t, 0, 1); int r = 0; for (int s = 0; s < 24; s += 8) r |= (int) Mth.lerp(t, a >> s & 255, b >> s & 255) << s; return r; }
    private static int tone(Look l, float e) { return e < .16f ? mix(l.low, l.mid, e / .16f * .75f) : e < .5f ? mix(mix(l.low, l.mid, .75f), l.high, (e - .16f) / .34f * .8f) : mix(mix(mix(l.low, l.mid, .75f), l.high, .8f), l.high, (e - .5f) * 2); }

    private static void draw(WorldRenderContext c, Domain d) {
        Look a = look(d); float s = d == Domain.CELESTIAL_DRAGON ? storm : 0, t = (c.world().getGameTime() % 100000) + c.tickCounter().getGameTimeDeltaPartialTick(false);
        if (s > 0) a = new Look(mix(a.low, STORM.low, s), mix(a.mid, STORM.mid, s), mix(a.high, STORM.high, s), mix(a.cloud, STORM.cloud, s), mix(a.shade, STORM.shade, s), Mth.lerp(s, a.stars, STORM.stars));
        Matrix4f m = c.positionMatrix(); boolean mirror = d == Domain.CELESTIAL_DRAGON;
        RenderSystem.depthMask(false); RenderSystem.disableCull(); RenderSystem.disableDepthTest(); RenderSystem.setShaderColor(1, 1, 1, 1); net.minecraft.client.renderer.FogRenderer.setupNoFog();
        RenderSystem.setShader(GameRenderer::getPositionColorShader); RenderSystem.disableBlend();
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = -10; i < 10; i++) for (int j = 0; j < 28; j++) { // abóbada
            float e0 = i / 10f, e1 = (i + 1) / 10f; for (int k = 0; k < 4; k++) { float e = k == 0 || k == 3 ? e0 : e1, z = (j + (k > 1 ? 1 : 0)) * Mth.TWO_PI / 28; int col = e >= 0 ? tone(a, e) : mirror ? mix(tone(a, -e), 0x0A1030, .22f) : mix(mix(a.low, a.mid, .4f), a.high, Math.min(1, -e * 2.4f)); float y = Mth.sin(e * Mth.HALF_PI), r = Mth.cos(e * Mth.HALF_PI); b.addVertex(m, Mth.cos(z) * r * 90, y * 90, Mth.sin(z) * r * 90).setColor(0xFF000000 | col); }
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableBlend(); RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR); Random r = new Random(77);
        for (int i = 0; i < 520; i++) { float az = r.nextFloat() * Mth.TWO_PI, el = r.nextFloat() * 1.5f + .06f, sz = .12f + r.nextFloat() * .26f, tw = .55f + .45f * Mth.sin(t * .07f * (.5f + r.nextFloat()) + i); int al = (int) (255 * a.stars * tw); if (al < 6) continue; star(b, m, az, el, sz, al << 24 | 0xF4F8FF); if (mirror) star(b, m, az, -el, sz, al / 2 << 24 | 0xF4F8FF); }
        for (int i = 0; i < 40; i++) { star(b, m, i, .5f, 0, 0); } // mantém o lote válido mesmo sem estrelas
        if (s > .05f) for (int i = 0; i < 9; i++) { float q = (t * .012f + i * .37f) % 1; float az = -1.57f + Mth.sin(i * 5.1f) * 1.1f, el = 1.25f - q * .6f; streak(b, m, az, el, (int) (200 * s * Mth.sin(q * Mth.PI))); } // riscos de luz pela abertura
        if (d == Domain.YUKI_ONNA) aurora(b, m, t);
        if (d == Domain.JOROGUMO) for (int i = 0; i < 12; i++) { ray(b, m, -1.3f, .72f, i * Mth.TWO_PI / 12); }
        BufferUploader.drawWithShader(b.buildOrThrow());
        // Astro
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        float size = switch (d) { case KYUUBI -> 34; case YUKI_ONNA -> 24; case JOROGUMO -> 20; case CELESTIAL_DRAGON -> 15; default -> 0; };
        if (size > 0) { RenderSystem.setShaderTexture(0, MOON); int col = switch (d) { case KYUUBI -> 0xFFFFC46A; case JOROGUMO -> 0xFFE8A8D8; case CELESTIAL_DRAGON -> 0xFFFFF4E0; default -> 0xFFF0F8FF; }; float az = d == Domain.KYUUBI ? -1.57f : d == Domain.CELESTIAL_DRAGON ? -2.2f : -1.3f, el = d == Domain.KYUUBI ? .36f : .72f;
            b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR); board(b, m, az, el, size, size, 0, 0, 1, 1, col, false); if (mirror) board(b, m, az, -el, size, size, 0, 1, 1, 0, 0x90FFFFFF & col, true); BufferUploader.drawWithShader(b.buildOrThrow()); }
        // Nuvens
        RenderSystem.defaultBlendFunc(); RenderSystem.setShaderTexture(0, CLOUDS);
        b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR); r = new Random(d.ordinal() * 31L + 5);
        int n = switch (d) { case CELESTIAL_DRAGON -> 22; case TENGU -> 34; case YUKI_ONNA -> 7; case SHUTEN -> 20; case KYUUBI -> 12; default -> 9; };
        for (int i = 0; i < n; i++) {
            float az = i * 2.399f + t * .00006f * (1 + r.nextFloat()), k = r.nextFloat(), w = 34 + r.nextFloat() * 42, el = d == Domain.TENGU ? (i % 3 > 0 ? -.12f - k * .5f : .1f + k * .3f) : .08f + k * k * .42f; if (i % 5 == 0) { w *= 1.35f; el = d == Domain.TENGU ? el : .2f + k * .12f; }
            if (s > 0 && i < 9) { el += s * .45f; w *= 1 + s * .5f; }
            int q = r.nextInt(4), col = mix(a.shade, a.cloud, .45f + k * .55f), al = (int) (255 * (d == Domain.YUKI_ONNA || d == Domain.JOROGUMO ? .45f : .94f)); float v0 = q / 4f, v1 = v0 + .25f;
            board(b, m, az, el, w, w * .5f, 0, v0, 1, v1, al << 24 | col, false); if (mirror) board(b, m, az, -el - .012f, w, w * .5f, 0, v1, 1, v0, al * 2 / 3 << 24 | mix(col, 0x1A2450, .25f), true);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        if (s > .02f) { RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE); RenderSystem.setShaderTexture(0, CLOUDS); b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR); for (int i = 0; i < 3; i++) board(b, m, -1.6f + i * .14f, .8f + i * .06f, 64 - i * 10, 34 - i * 5, 0, i / 4f, 1, i / 4f + .25f, (int) (150 * s) << 24 | 0xE8F4FF, false); BufferUploader.drawWithShader(b.buildOrThrow()); RenderSystem.defaultBlendFunc(); }
        RenderSystem.enableDepthTest(); RenderSystem.enableCull(); RenderSystem.disableBlend(); RenderSystem.depthMask(true);
    }

    private static Vec3 at(float az, float el) { return new Vec3(Math.cos(az) * Math.cos(el), Math.sin(el), Math.sin(az) * Math.cos(el)); }
    private static void v(BufferBuilder b, Matrix4f m, Vec3 p, int c) { b.addVertex(m, (float) p.x, (float) p.y, (float) p.z).setColor(c); }
    private static void star(BufferBuilder b, Matrix4f m, float az, float el, float s, int c) { Vec3 o = at(az, el).scale(88), x = new Vec3(-Math.sin(az), 0, Math.cos(az)).scale(s), y = o.normalize().cross(x); v(b, m, o.add(x), c); v(b, m, o.add(y), c); v(b, m, o.subtract(x), c); v(b, m, o.subtract(y), c); }
    private static void streak(BufferBuilder b, Matrix4f m, float az, float el, int al) { if (al < 4) return; Vec3 o = at(az, el).scale(86), q = at(az + .03f, el - .16f).scale(86), x = new Vec3(-Math.sin(az), 0, Math.cos(az)).scale(.28); v(b, m, o.subtract(x), 0xCFE8FF); v(b, m, o.add(x), 0xCFE8FF); v(b, m, q.add(x), al << 24 | 0xE8F6FF); v(b, m, q.subtract(x), al << 24 | 0xE8F6FF); }
    private static void ray(BufferBuilder b, Matrix4f m, float az, float el, float a) { Vec3 o = at(az, el).scale(87), x = new Vec3(-Math.sin(az), 0, Math.cos(az)), y = o.normalize().cross(x), d = x.scale(Math.cos(a)).add(y.scale(Math.sin(a))), n = x.scale(-Math.sin(a)).add(y.scale(Math.cos(a))).scale(.16); v(b, m, o.add(n), 0x60FFD8F0); v(b, m, o.subtract(n), 0x60FFD8F0); v(b, m, o.add(d.scale(46)).subtract(n), 0xFFD8F0); v(b, m, o.add(d.scale(46)).add(n), 0xFFD8F0); }
    private static void aurora(BufferBuilder b, Matrix4f m, float t) {
        int[] hue = {0x4AFFC0, 0x5AB8FF, 0xB07CFF};
        for (int k = 0; k < 3; k++) for (int i = 0; i < 40; i++) { float a0 = -2.9f + i * .07f, a1 = a0 + .07f, e0 = el(k, a0, t), e1 = el(k, a1, t), h = .34f; int al = (int) (78 * Mth.sin((i + .5f) / 40 * Mth.PI) * (.7f + .3f * Mth.sin(t * .03f + i * .5f + k))), c = al << 24 | hue[k]; v(b, m, at(a0, e0).scale(84), c); v(b, m, at(a1, e1).scale(84), c); v(b, m, at(a1, e1 + h).scale(84), hue[k]); v(b, m, at(a0, e0 + h).scale(84), hue[k]); }
    }
    private static float el(int k, float a, float t) { return .42f + k * .17f + .09f * Mth.sin(a * 3.1f + t * .008f + k * 2) + .05f * Mth.sin(a * 7.3f - t * .013f); }
    private static void board(BufferBuilder b, Matrix4f m, float az, float el, float w, float h, float u0, float v0, float u1, float v1, int c, boolean under) {
        Vec3 o = at(az, el).scale(82), x = new Vec3(-Math.sin(az), 0, Math.cos(az)).scale(w / 2), y = x.normalize().cross(o.normalize()).scale(h / 2); if (y.y < 0) y = y.scale(-1);
        b.addVertex(m, (float) (o.x - x.x + y.x), (float) (o.y - x.y + y.y), (float) (o.z - x.z + y.z)).setUv(u0, v0).setColor(c); b.addVertex(m, (float) (o.x + x.x + y.x), (float) (o.y + x.y + y.y), (float) (o.z + x.z + y.z)).setUv(u1, v0).setColor(c);
        b.addVertex(m, (float) (o.x + x.x - y.x), (float) (o.y + x.y - y.y), (float) (o.z + x.z - y.z)).setUv(u1, v1).setColor(c); b.addVertex(m, (float) (o.x - x.x - y.x), (float) (o.y - x.y - y.y), (float) (o.z - x.z - y.z)).setUv(u0, v1).setColor(c);
    }
    private Skies() {}
}
