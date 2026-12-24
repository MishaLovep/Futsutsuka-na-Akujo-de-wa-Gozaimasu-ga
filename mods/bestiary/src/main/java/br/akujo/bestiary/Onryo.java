package br.akujo.bestiary;

import br.akujo.core.ModEffects;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Espírito vingativo: desliza devagar e às vezes surge às costas da vítima. Some ao amanhecer. */
public class Onryo extends Monster {
    public Onryo(EntityType<? extends Onryo> t, Level l) { super(t, l); xpReward = 8; }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 26).add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.MOVEMENT_SPEED, 0.24).add(Attributes.FOLLOW_RANGE, 24).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            if (random.nextInt(4) == 0) level().addParticle(net.minecraft.core.particles.ParticleTypes.SOUL, getRandomX(.6), getY() + random.nextDouble() * 1.6, getRandomZ(.6), 0, .02, 0);
            return;
        }
        LivingEntity t = getTarget();
        if (t != null && tickCount % 110 == 0 && distanceToSqr(t) > 25) {
            Vec3 b = t.position().subtract(Vec3.directionFromRotation(0, t.getYRot()).scale(2.5));
            if (randomTeleport(b.x, b.y, b.z, false)) playSound(SoundEvents.SOUL_ESCAPE.value(), 2, .6f);
        }
        if (isSunBurnTick()) hurt(damageSources().magic(), 4);
    }

    @Override public boolean doHurtTarget(Entity e) {
        boolean b = super.doHurtTarget(e);
        if (b && e instanceof LivingEntity l) l.addEffect(new MobEffectInstance(random.nextBoolean() ? ModEffects.FRAILTY : ModEffects.ILL_OMEN, 160), this);
        return b;
    }

    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override public boolean canBeAffected(MobEffectInstance e) { return !ModEffects.CURSES.contains(e.getEffect()) && super.canBeAffected(e); }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.VEX_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.VEX_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.VEX_DEATH; }
    @Override public float getVoicePitch() { return 0.55f; }
}
