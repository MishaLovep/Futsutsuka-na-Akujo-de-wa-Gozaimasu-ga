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

/** Jubokko, a árvore que bebeu sangue de batalha: raízes, sementes e um pólen que sufoca. Chefe do Clã Ran. */
public class Jubokko extends GroundBoss {
    public static final int ROOTS = 1, SEEDS = 2, GRASP = 3, POLLEN = 4, STRIDE = 5;
    private Vec3 to = Vec3.ZERO;
    public Jubokko(EntityType<? extends Jubokko> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder attributes() { return base(260, 10, 8, .19); }
    @Override protected SoundEvent roar() { return ModSounds.get("tree_roar"); }
    @Override protected int tone() { return enraged() ? 0xE84A5A : 0x8AD85A; }
    @Override protected double prefer() { return 5.5; }
    @Override public float poise() { return 105; }
    @Override protected boolean submerged() { return action() == STRIDE && actionTicks < 36 && actionTicks > 12; }
    @Override protected List<Move> moves() { return List.of(Move.of(ROOTS, 60, 3, 22, 6), Move.of(SEEDS, 66, 5, 26, 4), Move.of(GRASP, 76, 0, 26, 5), Move.of(POLLEN, 70, 0, 7, 4), Move.of(STRIDE, 48, 11, 40, 9).chase()); }
    @Override protected void begin(ServerLevel l, LivingEntity t, int id) { lock(t); Fx.attach(this, Fx.PETALS, Vec3.ZERO, tone(), 3, 34); if (id == POLLEN) { Fx.attach(this, Fx.TORNADO, Vec3.ZERO, tone(), 5.5, 66); Fx.attach(this, Fx.GLYPH, Vec3.ZERO, tone(), 6.5, 66); } }

    @Override protected void act(ServerLevel l, LivingEntity t, int a, int left) {
        getNavigation().stop();
        switch (a) {
            case ROOTS -> { if (left == 58 || left == 36 || left == 16 && enraged()) { lock(t); swing(net.minecraft.world.InteractionHand.MAIN_HAND); playSound(ModSounds.get("roots"), 3, .8f); int n = left == 58 ? 1 : 2; for (int i = -n; i <= n; i++) spikes(position().add(forward()), forward().yRot(i * .36f), 18, 1.9, 16, 8); } }
            case SEEDS -> { if (left > 18 && left % 8 == 0) { playSound(ModSounds.get("whoosh"), 1.4f, 1.3f); blast(t.position().add(random.nextGaussian() * 2.5, 0, random.nextGaussian() * 2.5), 2.4, 26, 8, Fx.METEOR); blast(t.position().add(random.nextGaussian() * 6, 0, random.nextGaussian() * 6), 2.4, 28, 8, Fx.METEOR); } }
            case GRASP -> { if (left % 15 == 10 && left > 12) { Vec3 v = t.position().subtract(t.xo, t.yo, t.zo).multiply(1, 0, 1); blast(t.position().add(v.scale(5)), 1.9, 15, 7, Fx.SPIKES); playSound(ModSounds.get("roots"), 2, 1.1f); } if (left == 12) for (int i = 0; i < 8; i++) { double q = i * Math.PI / 4; blast(t.position().add(Math.cos(q) * 3.6, 0, Math.sin(q) * 3.6), 1.5, 18, 7, Fx.SPIKES); } }
            case POLLEN -> { if (left == 69) warn(position(), 6.5, 20); if (left < 48 && left % 10 == 0) for (Player p : players(6.5)) if (p.position().subtract(position()).horizontalDistance() < 6.6) { p.hurt(damageSources().indirectMagic(this, this), 3); p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 50, 0), this); } }
            case STRIDE -> { // afunda e renasce perto do alvo
                if (left == 40) { Fx.send(l, Fx.CRACK, floor(position()), tone(), 4, 30); playSound(ModSounds.get("roots"), 3, .6f); }
                if (left == 32) { double q = random.nextDouble() * 6.28; to = floor(t.position().add(Math.cos(q) * 3, 0, Math.sin(q) * 3)); warn(to, 3.4, 20); }
                if (left == 14) teleportTo(to.x, to.y, to.z);
                if (left == 11) { face(t); wave(l, position(), 3.4, 9, .7, ParticleTypes.CLOUD); Fx.send(l, Fx.SPIKES, position(), tone(), 3.4, 30); }
            }
            default -> { }
        }
    }
    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("roots"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return net.minecraft.sounds.SoundEvents.WOOD_BREAK; }
    @Override public int getAmbientSoundInterval() { return 160; }
}
