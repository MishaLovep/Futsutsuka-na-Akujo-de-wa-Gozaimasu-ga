package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import br.akujo.core.net.Fx;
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

import java.util.List;

/** Dai-Tengu, senhor dos ventos: leque que arremessa, penas cortantes, mergulho e redemoinho. Guarda o selo de Ran. */
public class Tengu extends GroundBoss {
    public static final int GUST = 1, FEATHERS = 2, DIVE = 3, WHIRL = 4, BLADES = 5, FLASH = 6;
    private Vec3 eye = Vec3.ZERO;
    private boolean hit;

    public Tengu(EntityType<? extends Tengu> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder attributes() { return base(360, 10, 6, .33); }
    @Override protected SoundEvent roar() { return ModSounds.get("tengu_roar"); }

    @Override protected int tone() { return 0xB48CFF; }
    @Override protected double prefer() { return 6; }
    @Override protected List<Move> moves() { return List.of(Move.of(GUST, 36, 0, 9, 5), Move.of(FEATHERS, 56, 4, 26, 4), Move.of(DIVE, 66, 3, 26, 5).chase(), Move.of(WHIRL, 90, 0, 20, 3), Move.of(BLADES, 62, 3, 22, 5).chase(), Move.of(FLASH, 78, 0, 26, 6).rage().chase()); }
    @Override protected void begin(ServerLevel l, LivingEntity t, int id) {
        if (id == DIVE) { hit = false; playSound(ModSounds.get("tengu_roar"), 2, 1.2f); }
        if (id == WHIRL) { eye = t.position(); Fx.send(l, Fx.TORNADO, floor(eye), tone(), 5.5, 90); Fx.send(l, Fx.GLYPH, floor(eye), tone(), 6, 86); }
        if (id == FEATHERS || id == BLADES) Fx.attach(this, Fx.PETALS, Vec3.ZERO, 0x3A2E5A, 3, 40);
    }

    @Override protected void act(ServerLevel l, LivingEntity t, int a, int left) {
        getNavigation().stop();
        fallDistance = 0;
        switch (a) {
            case GUST -> {
                if (left==35) { lock(t); Signal.send(this,position(),11,heading,1.0472f,21); }
                if (left == 14) {
                    playSound(ModSounds.get("gust"), 4, 1);
                    Vec3 f = Vec3.directionFromRotation(0, heading);
                    crescent(position().add(f), f, 13, 5, 12, 6); Fx.send(l, Fx.SLASH, position().add(0, 1.4, 0), f, tone(), 6, 12, 0);
                    for (int i = 0; i < 20; i++) l.sendParticles(ParticleTypes.CLOUD, getX() + f.x, getY() + 1.2, getZ() + f.z, 0, f.x + random.nextGaussian() * .35, random.nextGaussian() * .12, f.z + random.nextGaussian() * .35, .9);
                }
            }
            case FEATHERS -> {
                if (left==55) { lock(t); Signal.send(this,position(),Math.min(16,distanceTo(t)+2),heading,.39f,17); }
                hover(4);
                face(t);
                if (left < 40 && left % (enraged() ? 4 : 6) == 0) { Vec3 m = position().add(0, 1.8, 0); for (int i = -2; i <= 2; i++) bolt(l, m, locked.add(0,1,0).subtract(m).yRot(i * .16f), "ran", 4, 1.4f, 2); playSound(ModSounds.get("whoosh"), 1, 1.5f); }
            }
            case DIVE -> {
                if (left > 34) { hover(8); face(t); if (left==54) { eye=t.position(); warn(eye,4,26); } }
                else if (!hit) {
                    Vec3 v = eye.subtract(position());
                    setDeltaMovement(v.normalize().scale(Math.min(1.5, v.length()))); hasImpulse = true;
                    if (v.length() < 1.6 || onGround() || left < 6) { hit = true; playSound(ModSounds.get("slam"), 3, 1.2f); wave(l, eye, 4, 9, .7, ParticleTypes.CLOUD); }
                }
            }
            case WHIRL -> { // puxa para o centro e arremessa no fim
                double r = 6;
                if (left==89) warn(eye,4,79);
                for (int i = 0; i < 4; i++) { double q = tickCount * .5 + i * .45, h = i * .42, w = .5 + i * .28; l.sendParticles(ParticleTypes.CLOUD, eye.x + Math.cos(q) * w, eye.y + h, eye.z + Math.sin(q) * w, 1, 0, 0, 0, 0); }
                if (left % 30 == 0) playSound(ModSounds.get("gust"), 3, .8f);
                for (Player p : players(16)) { Vec3 v = eye.subtract(p.position()); if (v.horizontalDistance() < r + 3 && left > 10) { Vec3 n = v.multiply(1, 0, 1).normalize(); p.push(n.x * .09 - n.z * .05, .012, n.z * .09 + n.x * .05); p.hurtMarked = true; if (v.horizontalDistance() < 1.8 && left % 10 == 0) p.hurt(damageSources().indirectMagic(this, this), 3); } }
                if (left == 10) wave(l, eye, 4, 7, 1.0, ParticleTypes.CLOUD);
            }
            case BLADES -> { // luas de vento cruzadas
                if (left % 17 == 10 && left > 8) { lock(t); swing(net.minecraft.world.InteractionHand.MAIN_HAND); slash(4.5, left > 40 ? -30 : 30); crescent(position().add(forward()), forward(), 22, 3, 22, 7); if (enraged()) { crescent(position().add(forward()), forward().yRot(.6f), 20, 2.2, 22, 7); crescent(position().add(forward()), forward().yRot(-.6f), 20, 2.2, 22, 7); } }
            }
            case FLASH -> { // some e atravessa: três cortes em linha reta
                int k = left % 25;
                if (k == 22) { Vec3 c = t.position(); double q = random.nextDouble() * 6.28; l.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + 1.2, getZ(), 24, .4, .8, .4, .02); Fx.send(l, Fx.PETALS, position(), 0x3A2E5A, 2.4, 22); teleportTo(c.x + Math.cos(q) * 8, c.y, c.z + Math.sin(q) * 8); face(t); lock(t); eye = position(); Signal.send(this, position(), 16, heading, -1.4f, 14); playSound(ModSounds.get("whoosh"), 2, 1.6f); }
                if (k == 8 && eye.distanceTo(position()) < 3) { Vec3 d = forward(); add(Hazard.line(this, eye, d, 16, 2.4, 1, 8, Fx.BEAM)); Vec3 e = floor(eye.add(d.scale(15))); if (arena == null || e.subtract(arena).horizontalDistance() < arenaRadius) teleportTo(e.x, e.y, e.z); else teleportTo(t.getX() + d.x * 4, t.getY(), t.getZ() + d.z * 4); playSound(ModSounds.get("blade"), 3, .8f); Fx.shake(l, position(), 1, 1); }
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
