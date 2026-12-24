package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Dai-Tengu, senhor dos ventos: leque que arremessa, penas cortantes, mergulho e redemoinho. Guarda o selo de Ran. */
public class Tengu extends GroundBoss {
    public static final int GUST = 1, FEATHERS = 2, DIVE = 3, WHIRL = 4;
    private Vec3 eye = Vec3.ZERO;
    private boolean hit;

    public Tengu(EntityType<? extends Tengu> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder attributes() { return base(270, 10, 5, .33); }
    @Override protected SoundEvent roar() { return ModSounds.get("tengu_roar"); }

    @Override protected void choose(ServerLevel l, LivingEntity t) {
        double d = distanceTo(t);
        int r = random.nextInt(10);
        if (d < 8 && r < 4) setAction(GUST, 36);
        else if (r < 6) setAction(FEATHERS, 56);
        else if (r < 8) { setAction(DIVE, 66); hit = false; playSound(ModSounds.get("tengu_roar"), 2, 1.2f); }
        else { setAction(WHIRL, 90); eye = t.position(); }
    }

    @Override protected void act(ServerLevel l, LivingEntity t, int a, int left) {
        getNavigation().stop();
        fallDistance = 0;
        switch (a) {
            case GUST -> {
                if (left > 14) face(t);
                if (left == 14) {
                    playSound(ModSounds.get("gust"), 4, 1);
                    Vec3 f = Vec3.directionFromRotation(0, getYRot());
                    for (int i = 0; i < 60; i++) l.sendParticles(ParticleTypes.CLOUD, getX() + f.x, getY() + 1.2, getZ() + f.z, 0, f.x + random.nextGaussian() * .35, random.nextGaussian() * .12, f.z + random.nextGaussian() * .35, .9);
                    for (Player p : players(11)) if (p.position().subtract(position()).normalize().dot(f) > .5) { p.hurt(damageSources().mobAttack(this), 6); push(p, position(), 2.1, .75); }
                }
            }
            case FEATHERS -> {
                hover(4);
                face(t);
                if (left < 40 && left % (enraged() ? 4 : 6) == 0) { Vec3 m = position().add(0, 1.8, 0); for (int i = -2; i <= 2; i++) bolt(l, m, aim(t, m).yRot(i * .16f), "ran", 4, 1.4f, 2); playSound(ModSounds.get("whoosh"), 1, 1.5f); }
            }
            case DIVE -> {
                if (left > 34) { hover(8); face(t); if (left < 44) circle(l, t.position(), 2.5, ParticleTypes.CRIT); if (left == 35) eye = t.position(); }
                else if (!hit) {
                    Vec3 v = eye.subtract(position());
                    setDeltaMovement(v.normalize().scale(Math.min(1.5, v.length()))); hasImpulse = true;
                    if (v.length() < 1.6 || onGround() || left < 6) { hit = true; playSound(ModSounds.get("slam"), 3, 1.2f); wave(l, position(), 4, 11, .7, ParticleTypes.CLOUD); }
                }
            }
            case WHIRL -> { // puxa para o centro e arremessa no fim
                double r = 6;
                for (int i = 0; i < 14; i++) { double q = tickCount * .5 + i * .45, h = i * .42, w = .5 + i * .28; l.sendParticles(ParticleTypes.CLOUD, eye.x + Math.cos(q) * w, eye.y + h, eye.z + Math.sin(q) * w, 1, 0, 0, 0, 0); }
                if (left % 30 == 0) playSound(ModSounds.get("gust"), 3, .8f);
                for (Player p : players(16)) { Vec3 v = eye.subtract(p.position()); if (v.horizontalDistance() < r + 3 && left > 10) { Vec3 n = v.multiply(1, 0, 1).normalize(); p.push(n.x * .09 - n.z * .05, .012, n.z * .09 + n.x * .05); p.hurtMarked = true; if (v.horizontalDistance() < 1.8 && left % 10 == 0) p.hurt(damageSources().indirectMagic(this, this), 3); } }
                if (left == 10) wave(l, eye, 4, 7, 1.0, ParticleTypes.CLOUD);
            }
            default -> { }
        }
    }

    private void hover(double h) {
        double floor = level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, getBlockX(), getBlockZ());
        setDeltaMovement(getDeltaMovement().x * .8, Math.clamp((floor + h - getY()) * .12, -.4, .6), getDeltaMovement().z * .8);
    }

    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("tengu_idle"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get("tengu_hurt"); }
}
