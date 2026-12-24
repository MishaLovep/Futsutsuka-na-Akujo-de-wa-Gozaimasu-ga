package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Yokai comuns: karakasa, que anda aos pulos, e kappa, à vontade na água. */
public class Yokai extends Monster {
    private final String voice;
    private final boolean hopper;

    public Yokai(EntityType<? extends Yokai> t, Level l, String voice, boolean hopper) { super(t, l); this.voice = voice; this.hopper = hopper; xpReward = 6; }

    public static AttributeSupplier.Builder attributes(double hp, double dmg, double speed) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, hp).add(Attributes.ATTACK_DAMAGE, dmg).add(Attributes.MOVEMENT_SPEED, speed).add(Attributes.FOLLOW_RANGE, 20).add(Attributes.STEP_HEIGHT, 1.1).add(Attributes.WATER_MOVEMENT_EFFICIENCY, .8);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1, false));
        goalSelector.addGoal(6, new RandomStrollGoal(this, .8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override public void aiStep() {
        super.aiStep();
        if (hopper && !level().isClientSide && onGround() && getNavigation().isInProgress() && tickCount % 9 == 0) setDeltaMovement(getDeltaMovement().add(0, .36, 0));
    }

    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get(voice); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get(voice); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.get(voice); }
    @Override public float getVoicePitch() { return super.getVoicePitch() * (hurtTime > 0 ? 1.3f : 1); }
}
