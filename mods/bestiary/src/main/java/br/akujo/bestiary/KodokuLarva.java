package br.akujo.bestiary;

import br.akujo.core.ModSounds;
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

/** Criatura pequena e hostil. Serve às larvas de kodoku e aos ratos amaldiçoados. */
public class KodokuLarva extends Monster {
    public KodokuLarva(EntityType<? extends KodokuLarva> t, Level l) { super(t, l); xpReward = 4; }

    public static AttributeSupplier.Builder attributes(double hp, double dmg, double speed) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, hp).add(Attributes.ATTACK_DAMAGE, dmg).add(Attributes.MOVEMENT_SPEED, speed).add(Attributes.FOLLOW_RANGE, 18);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.3f));
        goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.1, false));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override public boolean doHurtTarget(Entity e) {
        boolean b = super.doHurtTarget(e);
        if (b && e instanceof LivingEntity l && random.nextInt(3) == 0) l.addEffect(new MobEffectInstance(ModEffects.KODOKU, 80), this);
        return b;
    }

    @Override public boolean canBeAffected(MobEffectInstance e) { return !ModEffects.CURSES.contains(e.getEffect()) && super.canBeAffected(e); }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("larva"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get("larva"); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.get("larva"); }
}
