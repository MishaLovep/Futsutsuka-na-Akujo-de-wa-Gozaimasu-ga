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

/** Namazu, o bagre que faz a terra tremer: mergulha no chão, rebenta por baixo e pede pulo. Chefe do Clã Kou. */
public class Namazu extends GroundBoss {
    public static final int BURROW = 1, QUAKE = 2, TAIL = 3, ROCKS = 4;
    private Vec3 under = Vec3.ZERO;
    public Namazu(EntityType<? extends Namazu> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder attributes() { return base(250, 9, 9, .24); }
    @Override protected SoundEvent roar() { return ModSounds.get("catfish_roar"); }
    @Override protected int tone() { return 0xE0A440; }
    @Override public float poise() { return 95; }
    @Override protected boolean submerged() { return action() == BURROW && actionTicks < 74 && actionTicks > 14; }
    @Override protected List<Move> moves() { return List.of(Move.of(BURROW, 90, 4, 32, 5).chase(), Move.of(QUAKE, 62, 0, 14, 5), Move.of(TAIL, 36, 0, 6, 6), Move.of(ROCKS, 72, 4, 24, 4)); }
    @Override protected void begin(ServerLevel l, LivingEntity t, int id) { lock(t); if (id == QUAKE || id == BURROW) playSound(roar(), 2.5f, 1); }

    @Override protected void act(ServerLevel l, LivingEntity t, int a, int left) {
        getNavigation().stop();
        switch (a) {
            case BURROW -> {
                if (left == 78) { Fx.send(l, Fx.BURST, position(), 0x8A6238, 3, 24); Fx.send(l, Fx.CRACK, floor(position()), tone(), 4, 40); playSound(ModSounds.get("slam"), 3, .7f); under = position(); }
                if (left < 74 && left > 30) { // o rastro de terra segue o jogador
                    Vec3 d = t.position().subtract(under).multiply(1, 0, 1); double n = d.length(), v = enraged() ? .5 : .4; under = under.add(n < v ? d : d.scale(v / n)); teleportTo(under.x, floor(new Vec3(under.x, t.getY(), under.z)).y, under.z);
                    if (left % 3 == 0) { Fx.send(l, Fx.BURST, floor(under), 0x8A6238, .9, 14); playSound(ModSounds.get("roots"), 1, .8f); }
                }
                if (left == 30) { warn(under = floor(position()), 3.8, 15); Fx.send(l, Fx.CRACK, under, tone(), 4, 30); }
                if (left == 14) { wave(l, position(), 3.8, 12, 1.0, ParticleTypes.CLOUD); Fx.send(l, Fx.BURST, position(), 0x8A6238, 4, 30); setDeltaMovement(0, .75, 0); hasImpulse = true; playSound(roar(), 3, 1.2f); if (enraged()) quake(position(), 13, 22, 7); }
            }
            case QUAKE -> { if (left == 60) warn(position(), 3, 16); if (left == 42 || left == 28 || left == 14) { quake(position(), 15, left == 28 ? 17 : 24, 8); setDeltaMovement(0, .32, 0); hasImpulse = true; } }
            case TAIL -> { if (left == 35) warn(position(), 5, 18); if (left == 16) { playSound(ModSounds.get("whoosh"), 3, .6f); Fx.send(l, Fx.SLASH, position().add(0, .9, 0), forward().scale(-1), tone(), 5.6, 14, 0); Fx.send(l, Fx.SLASH, position().add(0, .9, 0), forward(), tone(), 5.6, 14, 0); wave(l, position(), 5, 9, .6, ParticleTypes.CLOUD); } }
            case ROCKS -> { if (left > 14 && left % 9 == 0) { blast(t.position(), 2.3, 24, 8, Fx.METEOR); for (int i = 0; i < (enraged() ? 3 : 1); i++) blast(t.position().add(random.nextGaussian() * 6, 0, random.nextGaussian() * 6), 2.3, 26, 8, Fx.METEOR); } }
            default -> { }
        }
    }
    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override public boolean isInWall() { return false; }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("catfish_roar"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get("slam"); }
    @Override public int getAmbientSoundInterval() { return 220; }
}
