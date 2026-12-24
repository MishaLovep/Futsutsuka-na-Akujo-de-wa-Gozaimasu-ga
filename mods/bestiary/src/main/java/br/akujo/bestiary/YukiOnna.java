package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Yuki-onna, a Dama da Neve: lascas de gelo, nevasca em volta e passos que somem no branco. Guarda o selo de Gen. */
public class YukiOnna extends GroundBoss {
    public static final int SHARDS = 1, BLIZZARD = 2, VANISH = 3;
    private Vec3 mark;

    public YukiOnna(EntityType<? extends YukiOnna> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder attributes() { return base(260, 8, 4, .3); }
    @Override protected SoundEvent roar() { return ModSounds.get("yuki_roar"); }

    @Override protected void choose(ServerLevel l, LivingEntity t) {
        double d = distanceTo(t);
        int r = random.nextInt(10);
        if (d < 6 && r < 5) { setAction(BLIZZARD, 70); playSound(ModSounds.get("yuki_laugh"), 2, 1); }
        else if (r < 7) setAction(SHARDS, 44);
        else { setAction(VANISH, 46); playSound(ModSounds.get("yuki_laugh"), 2, 1.15f); }
    }

    @Override protected void act(ServerLevel l, LivingEntity t, int a, int left) {
        getNavigation().stop();
        switch (a) {
            case SHARDS -> {
                getLookControl().setLookAt(t);
                if (left==43) { lock(t); Signal.send(this,position(),Math.min(16,distanceTo(t)+2),heading,.27f,18); }
                if (left <= 26 && left % (enraged() ? 5 : 8) == 0) { Vec3 m = position().add(0, 2, 0); for (int i = -1; i <= 1; i++) bolt(l, m.add(locked.add(0,1,0).subtract(m).normalize().yRot(1.5f * i)), locked.add(0,1,0).subtract(m).yRot(.13f * i), "gen", 4, 1.14f, 2); playSound(ModSounds.get("ice"), 1.5f, 1.1f); }
            }
            case BLIZZARD -> {
                double r = 7 * Math.min(1, (70 - left) / 24.0);
                if (left==69) warn(position(),7,21);
                l.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 1.5, getZ(), 12, r / 2, 1.2, r / 2, .08);
                if (left % 12 == 0 && left < 50) for (Player p : players(8)) if (distanceTo(p) < 7 && hasLineOfSight(p)) {
                    p.hurt(damageSources().indirectMagic(this, this), 2.5f);
                    p.setTicksFrozen(Math.min(p.getTicksRequiredToFreeze() + 60, p.getTicksFrozen() + 60));
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 0), this);
                }
            }
            case VANISH -> {
                if (left == 40) { l.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.4, getZ(), 50, .5, 1, .5, .05); Vec3 b = t.position().subtract(Vec3.directionFromRotation(0, t.getYRot()).scale(3)); if (randomTeleport(b.x, b.y, b.z, false)) face(t); mark = t.position(); playSound(ModSounds.get("ice"), 2, .8f); }
                if (left==40) warn(mark,3.4,28);
                if (mark != null && left == 12) { l.sendParticles(ParticleTypes.ITEM_SNOWBALL, mark.x, mark.y + 1, mark.z, 90, 1.4, 1, 1.4, .2); playSound(ModSounds.get("ice"), 3, .6f); wave(l, mark, 3.4, 8, .6, ParticleTypes.SNOWFLAKE); mark = null; }
            }
            default -> { }
        }
    }

    @Override public boolean canFreeze() { return false; }
    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override public void aiStep() {
        super.aiStep();
        if (level().isClientSide) level().addParticle(ParticleTypes.SNOWFLAKE, getRandomX(1.2), getY() + random.nextDouble() * 2.4, getRandomZ(1.2), 0, -.02, 0);
        else if (!onGround() && getDeltaMovement().y < 0) setDeltaMovement(getDeltaMovement().multiply(1, .6, 1)); // plana
    }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("yuki_idle"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get("yuki_hurt"); }
}
