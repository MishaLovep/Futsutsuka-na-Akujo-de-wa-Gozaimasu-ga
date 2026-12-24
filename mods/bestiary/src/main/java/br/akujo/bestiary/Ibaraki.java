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

/** Ibaraki-dōji, braço direito de Shuten: um oni que perdeu o braço e luta com outro feito de fogo. Chefe do Clã Shu. */
public class Ibaraki extends GroundBoss {
    public static final int PALM = 1, LEAP = 2, ARM = 3, RUSH = 4;
    private Vec3 fist = Vec3.ZERO, aimed = Vec3.ZERO;
    public Ibaraki(EntityType<? extends Ibaraki> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder attributes() { return base(210, 9, 6, .32); }
    @Override protected SoundEvent roar() { return ModSounds.get("oni_roar"); }
    @Override protected int tone() { return 0xFF6A1E; }
    @Override protected List<Move> moves() { return List.of(Move.of(PALM, 46, 3, 20, 5).chase(), Move.of(LEAP, 48, 5, 20, 5).chase(), Move.of(ARM, 70, 4, 18, 4), Move.of(RUSH, 66, 0, 12, 5)); }
    @Override protected void begin(ServerLevel l, LivingEntity t, int id) { lock(t); Fx.attach(this, Fx.CHARGE, new Vec3(-.9, 1.4, .7), tone(), .6, 18); if (id == LEAP) playSound(roar(), 2, 1.3f); }

    @Override protected void act(ServerLevel l, LivingEntity t, int a, int left) {
        getNavigation().stop();
        switch (a) {
            case PALM -> { if (left == 28 || left == 12 && enraged()) { lock(t); swing(net.minecraft.world.InteractionHand.MAIN_HAND); crescent(position().add(forward()), forward(), 18, 2.8, 20, 7); slash(3.6, left == 28 ? -20 : 20); playSound(ModSounds.get("flame"), 2, .9f); } }
            case LEAP -> { // salta, cai e racha o chão
                if (left == 46) warn(locked, 3.6, 28);
                if (left == 34) { Vec3 v = locked.subtract(position()); setDeltaMovement(v.x * .085, .85, v.z * .085); hasImpulse = true; playSound(ModSounds.get("whoosh"), 2, .8f); }
                if (left < 28 && left > 3 && onGround()) { wave(l, position(), 3.6, 9, .5, ParticleTypes.FLAME); quake(position(), 11, 20, 6); actionTicks = 3; }
            }
            case ARM -> { // o braço em chamas vai e volta
                if (left == 66) Signal.send(this, position(), 14, heading, -1.5f, 14);
                if (left == 50) { fist = position().add(0, 1.2, 0); aimed = forward(); playSound(ModSounds.get("flame"), 3, .7f); }
                if (left <= 50 && left > 6) {
                    boolean back = left < 28; Vec3 to = back ? position().add(0, 1.2, 0).subtract(fist).normalize() : aimed; fist = fist.add(to.scale(.72)); if (left % 2 == 0) Fx.send(l, Fx.IMPACT, fist, tone(), 1.3, 7); l.sendParticles(ParticleTypes.FLAME, fist.x, fist.y, fist.z, 5, .3, .3, .3, .02); l.sendParticles(ParticleTypes.LAVA, fist.x, fist.y, fist.z, 1, .2, .2, .2, 0);
                    for (Player p : players(24)) if (p.getBoundingBox().getCenter().distanceTo(fist) < 1.6 && p.hurt(damageSources().mobAttack(this), 7)) { p.igniteForSeconds(2); push(p, fist.subtract(to), .7, .35); }
                }
            }
            case RUSH -> { // três socos em avanço, o último com atraso
                int k = left > 44 ? left - 44 : left > 24 ? left - 24 : left;
                if (left == 64 || left == 44 || left == 24) { lock(t); Signal.send(this, position(), 6, heading, -1.4f, left == 24 ? 16 : 11); }
                int hit = left <= 24 ? 7 : 9;
                if (k == hit) { dash(forward(), 1.5); swing(net.minecraft.world.InteractionHand.MAIN_HAND); slash(3.4, left > 24 ? -30 : 85); playSound(ModSounds.get("whoosh"), 2, 1.1f); }
                if (k < hit && k > hit - 5) for (Player p : players(.9)) if (inArc(p, 3.6, .1) && p.hurt(damageSources().mobAttack(this), left <= 24 ? 10 : 6)) push(p, position().subtract(forward()), left <= 24 ? 1.1 : .3, .35);
                if (left == 3) blast(position().add(forward().scale(2)), 2.6, 4, 6, Fx.PILLAR);
            }
            default -> { }
        }
    }
    @Override public boolean fireImmune() { return true; }
    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("oni_idle"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get("oni_hurt"); }
}
