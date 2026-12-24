package br.akujo.seasons.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/** Folhas, pétalas, brasas e vaga-lumes: tudo que flutua com o vento. */
public class DriftParticle extends TextureSheetParticle {
    /** fall é a queda por tick, sway o balanço, spin o giro e glow o brilho próprio. */
    public record Style(float size, float fall, float sway, float spin, boolean glow, int life) {}
    private final Style s;
    private final float phase;

    DriftParticle(ClientLevel l, double x, double y, double z, double vx, double vy, double vz, SpriteSet set, Style s) {
        super(l, x, y, z);
        this.s = s;
        phase = random.nextFloat() * 6.28f;
        pickSprite(set);
        quadSize = s.size * (.75f + random.nextFloat() * .5f);
        lifetime = s.life + random.nextInt(s.life / 2 + 1);
        gravity = 0; hasPhysics = true;
        xd = vx; yd = vy - s.fall; zd = vz;
        roll = oRoll = random.nextFloat() * 6.28f;
        alpha = 0;
    }

    @Override public void tick() {
        xo = x; yo = y; zo = z; oRoll = roll;
        if (age++ >= lifetime) { remove(); return; }
        float t = age * .08f + phase;
        double wind = AkujoSeasonsClient.wind;
        if (!onGround) move(xd + Mth.sin(t) * s.sway + wind, yd + Mth.sin(t * 1.7f) * s.sway * .4, zd + Mth.cos(t * .8f) * s.sway + wind * .4);
        if (!onGround) roll += s.spin * (Mth.sin(t * .6f) + (float)wind * 4);
        else if (s.fall > 0) roll += (float)Math.sin(phase)*.016f;
        if (onGround && lifetime - age > 30) lifetime = age + 30;
        alpha = Mth.clamp(Math.min(age / 12f, (lifetime - age) / 14f), 0, 1) * (s.glow && s.fall == 0 ? .55f + .45f * Mth.sin(t * 2.4f) : 1);
    }

    @Override public int getLightColor(float dt) { return s.glow ? 0xF000F0 : super.getLightColor(dt); }
    @Override public ParticleRenderType getRenderType() { return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT; }

    public record Provider(SpriteSet set, Style style) implements ParticleProvider<SimpleParticleType> {
        @Override public Particle createParticle(SimpleParticleType t, ClientLevel l, double x, double y, double z, double vx, double vy, double vz) { return new DriftParticle(l, x, y, z, vx, vy, vz, set, style); }
    }
}
