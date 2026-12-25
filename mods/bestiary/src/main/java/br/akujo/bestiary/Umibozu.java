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

/** Umibōzu, a sombra que se ergue do mar: marés em lua, colunas de água e um redemoinho que arrasta. Chefe do Clã Gen. */
public class Umibozu extends GroundBoss {
    public static final int TIDE = 1, SPOUTS = 2, MAELSTROM = 3, FISTS = 4;
    public Umibozu(EntityType<? extends Umibozu> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder attributes() { return base(240, 10, 5, .25); }
    @Override protected SoundEvent roar() { return ModSounds.get("sea_roar"); }
    @Override protected boolean wet() { return true; }
    @Override protected int tone() { return 0x3AA4F0; }
    @Override protected double prefer() { return 6; }
    @Override public float poise() { return 100; }
    @Override protected List<Move> moves() { return List.of(Move.of(TIDE, 66, 4, 24, 6).chase(), Move.of(SPOUTS, 78, 3, 26, 5), Move.of(MAELSTROM, 80, 0, 15, 4), Move.of(FISTS, 58, 0, 11, 6)); }
    @Override protected void begin(ServerLevel l, LivingEntity t, int id) { lock(t); playSound(ModSounds.get("water"), 2, .8f); if (id == MAELSTROM) { Fx.send(l, Fx.GLYPH, floor(position()), tone(), 9, 74); Fx.attach(this, Fx.TORNADO, Vec3.ZERO, tone(), 4.5, 72); } }

    @Override protected void act(ServerLevel l, LivingEntity t, int a, int left) {
        getNavigation().stop();
        switch (a) {
            case TIDE -> { if (left == 50 || left == 34 || left == 18) { lock(t); swing(net.minecraft.world.InteractionHand.MAIN_HAND); playSound(ModSounds.get("water"), 3, 1); double w = left == 18 ? 6 : 3.6; crescent(position().add(forward()), forward(), 22, w, left == 18 ? 30 : 22, 8); if (enraged() && left != 18) crescent(position().add(forward()), forward().yRot(left == 50 ? .7f : -.7f), 20, 3, 22, 7); } }
            case SPOUTS -> { if (left > 14 && left % 6 == 0) { Vec3 v = t.position().subtract(t.xo, t.yo, t.zo).multiply(1, 0, 1); blast(t.position().add(v.scale(7)).add(random.nextGaussian(), 0, random.nextGaussian()), 2, 18, 7, Fx.PILLAR); blast(t.position().add(random.nextGaussian() * 6, 0, random.nextGaussian() * 6), 2.2, 20, 7, Fx.PILLAR); } }
            case MAELSTROM -> { // arrasta até ele e explode: corra ou esquive no fim
                if (left > 14) for (Player p : players(13)) { Vec3 v = position().subtract(p.position()).multiply(1, 0, 1); if (v.length() > 1.5) { v = v.normalize(); p.push(v.x * .055 - v.z * .035, 0, v.z * .055 + v.x * .035); p.hurtMarked = true; } }
                if (left == 34) warn(position(), 5.6, 20);
                if (left == 14) { wave(l, position(), 5.6, 12, .9, ParticleTypes.SPLASH); Fx.send(l, Fx.PILLAR, position(), tone(), 3, 24); if (enraged()) quake(position(), 14, 24, 7); }
            }
            case FISTS -> { // dois murros no chão e um terceiro com as duas mãos
                if (left == 56 || left == 38 || left == 22) { face(t); heading = getYRot(); locked = position().add(forward().scale(3.4)); warn(locked, left == 22 ? 4 : 2.6, left == 22 ? 14 : 12); }
                if (left == 44 || left == 26 || left == 8) { boolean big = left == 8; swing(net.minecraft.world.InteractionHand.MAIN_HAND); wave(l, locked, big ? 4 : 2.6, big ? 11 : 8, .5, ParticleTypes.SPLASH); if (big) spikes(locked, forward(), 9, 2.4, 6, 7); }
            }
            default -> { }
        }
    }
    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override public boolean isPushedByFluid() { return false; }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("water"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return net.minecraft.sounds.SoundEvents.GENERIC_SPLASH; }
    @Override public int getAmbientSoundInterval() { return 160; }
}
