package br.akujo.bestiary;

import br.akujo.core.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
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

/** Leão da Provação, a fera do rito em que réu e animal dividem a mesma jaula. */
public class TrialLion extends Boss {
    public static final int ROAR = 1, LEAP = 2;

    public TrialLion(EntityType<? extends TrialLion> t, Level l) { super(t, l, BossEvent.BossBarColor.YELLOW, 0, 1); }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 160).add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.ARMOR, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.33).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity t = getTarget();
        if (t == null) return;
        double d = distanceTo(t);
        if (action() == 0 && cooldown == 0) {
            if (d < 7 && random.nextInt(2) == 0) { setAction(ROAR, 34); getNavigation().stop(); playSound(SoundEvents.RAVAGER_ROAR, 3, 0.9f); }
            else if (d > 4 && d < 16 && onGround()) setAction(LEAP, 34);
            else cooldown = 15;
        }
        if (action() == ROAR && actionTicks == 16) {
            for (Player p : players(8)) {
                p.hurt(damageSources().mobAttack(this), 5);
                p.addEffect(new MobEffectInstance(ModEffects.ILL_OMEN, 200), this);
                push(p, position(), 1.3, 0.45);
            }
            for (int i = 0; i < 40; i++) {
                double a = i * Math.PI / 20;
                ((ServerLevel) level()).sendParticles(ParticleTypes.CLOUD, getX() + Math.cos(a) * 2, getY() + .4, getZ() + Math.sin(a) * 2, 0, Math.cos(a), 0, Math.sin(a), 0.7);
            }
        }
        if (action() == LEAP && actionTicks == 22) {
            Vec3 v = t.position().subtract(position());
            setDeltaMovement(v.x * 0.16, 0.55, v.z * 0.16);
            hasImpulse = true;
        }
        if (action() == LEAP && actionTicks < 18 && getBoundingBox().inflate(.6).intersects(t.getBoundingBox())) {
            doHurtTarget(t);
            push(t, position(), .8, .35);
            actionTicks = 1;
        }
    }

    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.POLAR_BEAR_WARNING; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.RAVAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
}
