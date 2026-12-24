package br.akujo.seasons.client;

import br.akujo.core.Clan;
import br.akujo.seasons.AkujoSeasons;
import br.akujo.seasons.Sky;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Random;

/** Desenha a chuva e a neve de cada região no lugar das do jogo. */
public final class SkyRender {
    private static int soundTime;

    private static boolean snows(ClientLevel l, Clan c, BlockPos p) {
        if (AkujoSeasonsClient.sky == Sky.SNOW) return true;
        return l.getBiome(p).value().coldEnoughToSnow(p) && br.akujo.seasons.Season.of(l) != br.akujo.seasons.Season.SUMMER;
    }

    static boolean dry(ClientLevel l, BlockPos p) { return l.getBiome(p).value().getPrecipitationAt(p) == Biome.Precipitation.NONE; }

    public static void render(LightTexture light, float dt, double cx, double cy, double cz, int ticks) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel l = mc.level;
        float f = l.getRainLevel(dt);
        if (f <= 0) return;
        light.turnOnLightLayer();
        int bx = Mth.floor(cx), by = Mth.floor(cy), bz = Mth.floor(cz), r = Minecraft.useFancyGraphics() ? 10 : 5;
        Clan clan = AkujoSeasonsClient.region(bx, bz);
        String id = clan == null ? "plain" : clan.id;
        RenderSystem.disableCull(); RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.enableDepthTest();
        RenderSystem.depthMask(Minecraft.useShaderTransparency());
        RenderSystem.setShader(GameRenderer::getParticleShader);
        for (int pass = 0; pass < 2; pass++) {
            boolean snow = pass == 1;
            RenderSystem.setShaderTexture(0, AkujoSeasons.id("textures/environment/" + (snow ? "snow_" : "rain_") + id + ".png"));
            BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
            boolean fire = clan == Clan.SHU, any = false;
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int z = bz - r; z <= bz + r; z++) for (int x = bx - r; x <= bx + r; x++) {
                p.set(x, by, z);
                if (dry(l, p)) continue;
                int top = l.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), y0 = Math.max(by - r, top), y1 = Math.max(by + r, top);
                if (y0 == y1) continue;
                p.set(x, Math.max(top, by), z);
                if (snows(l, clan, p) != snow) continue;
                double dx = x + .5 - cx, dz = z + .5 - cz;
                float len = Math.max(.01f, Mth.sqrt((float) ((x - bx) * (x - bx) + (z - bz) * (z - bz)))), ox = -(z - bz) / len * .5f, oz = (x - bx) / len * .5f;
                if (x == bx && z == bz) { ox = .5f; oz = 0; }
                Random q = new Random(x * x * 3121 + x * 45238971 ^ z * z * 418711 + z * 13761);
                // Máscara estável no mundo evita piscar quando o jogador gira.
                boolean storm = AkujoSeasonsClient.sky == Sky.STORM;
                if (!snow && q.nextFloat() > (storm ? .56f : .34f)) continue;
                float d = (float) Math.sqrt(dx * dx + dz * dz) / r, t = ticks + dt, u = 0, v;
                float a = ((1 - d * d) * (snow ? .3f : .5f) + .5f) * f;
                // O deslocamento contínuo evita os saltos de UV de 32 em 32 ticks.
                float gust = (float)AkujoSeasonsClient.wind;
                float flutter = Mth.sin(t*.045f + x*.27f + z*.33f);
                float near = Mth.clamp((float)(dx*dx+dz*dz)*.25f,0,1);
                a = Mth.clamp(a,0,1) * near * (snow ? .49f : storm ? .33f : .24f) * Mth.clamp((1-d)*3,0,1);
                if (snow) {
                    float speed = (.003f + q.nextFloat()*.004f) * (clan == Clan.GEN ? 1.7f : 1);
                    v = q.nextFloat() + t * speed * (fire ? .35f : -1);
                    u = q.nextFloat() + flutter*.09f + t*.003f*(q.nextFloat()-.5f);
                } else {
                    float speed = (.06f + q.nextFloat()*.025f) * (clan == Clan.KOU || clan == Clan.RAN ? .55f : 1);
                    v = q.nextFloat() - t * speed;
                }
                u -= Math.floor(u);
                v -= Math.floor(v);
                int lt = fire || clan == Clan.KOU && !snow ? 0xF000F0 : LevelRenderer.getLightColor(l, p);
                float X0 = (float) (dx - ox), X1 = (float) (dx + ox), Z0 = (float) (dz - oz), Z1 = (float) (dz + oz), lo = (float) (y0 - cy), hi = (float) (y1 - cy);
                float drift = gust * (snow ? 1.4f : .65f) * (hi-lo) * (1+.18f*flutter);
                b.addVertex(X0-drift, hi, Z0-drift*.4f).setUv(u, y0 * .25f + v).setColor(1f, 1f, 1f, a).setLight(lt);
                b.addVertex(X1-drift, hi, Z1-drift*.4f).setUv(1 + u, y0 * .25f + v).setColor(1f, 1f, 1f, a).setLight(lt);
                b.addVertex(X1, lo, Z1).setUv(1 + u, y1 * .25f + v).setColor(1f, 1f, 1f, a).setLight(lt);
                b.addVertex(X0, lo, Z0).setUv(u, y1 * .25f + v).setColor(1f, 1f, 1f, a).setLight(lt);
                any = true;
            }
            MeshData md = b.build();
            if (any && md != null) BufferUploader.drawWithShader(md);
        }
        RenderSystem.enableCull(); RenderSystem.disableBlend(); RenderSystem.depthMask(true);
        light.turnOffLightLayer();
    }

    /** Respingos e som. */
    public static void tick(Camera cam) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel l = mc.level;
        float f = l.getRainLevel(1) / (Minecraft.useFancyGraphics() ? 1 : 2);
        if (f <= 0) return;
        BlockPos at = BlockPos.containing(cam.getPosition());
        RandomSource r = RandomSource.create(l.getGameTime() * 312987231L);
        BlockPos hit = null;
        int n = (int) ((AkujoSeasonsClient.sky==Sky.STORM ? 38 : 18) * f * f) / (mc.options.particles().get() == net.minecraft.client.ParticleStatus.DECREASED ? 2 : 1);
        for (int i = 0; i < n; i++) {
            BlockPos p = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, at.offset(r.nextInt(21) - 10, 0, r.nextInt(21) - 10));
            if (p.getY() <= l.getMinBuildHeight() || p.getY() > at.getY() + 10 || p.getY() < at.getY() - 10 || dry(l, p)) continue;
            Clan c = AkujoSeasonsClient.region(p.getX(), p.getZ());
            if (snows(l, c, p)) continue;
            hit = p;
            if (mc.options.particles().get() == net.minecraft.client.ParticleStatus.MINIMAL) break;
            if (r.nextInt(c == null ? 1 : 2) == 0) l.addParticle(c == Clan.SHU ? ParticleTypes.SMALL_FLAME : ParticleTypes.RAIN, p.getX() + r.nextDouble(), p.getY() + .05, p.getZ() + r.nextDouble(), 0, 0, 0);
        }
        if (hit != null && r.nextInt(3) < soundTime++) {
            soundTime = 0;
            boolean above = hit.getY() > at.getY() + 1;
            l.playLocalSound(hit, above ? SoundEvents.WEATHER_RAIN_ABOVE : SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, above ? .1f : .2f, above ? .5f : 1, false);
        }
    }
    private SkyRender() {}
}
