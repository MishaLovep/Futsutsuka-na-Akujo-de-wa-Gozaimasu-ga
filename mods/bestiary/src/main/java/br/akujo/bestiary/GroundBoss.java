package br.akujo.bestiary;

import br.akujo.core.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Chefe que anda e luta de perto entre um golpe especial e outro. */
public abstract class GroundBoss extends Boss {
    protected GroundBoss(EntityType<? extends GroundBoss> t, Level l) { super(t, l, 0, 1); }

    protected static AttributeSupplier.Builder base(double hp, double dmg, double armor, double speed) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, hp).add(Attributes.ATTACK_DAMAGE, dmg).add(Attributes.ARMOR, armor).add(Attributes.MOVEMENT_SPEED, speed)
                .add(Attributes.FOLLOW_RANGE, 36).add(Attributes.KNOCKBACK_RESISTANCE, .85).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        meleeGoal();
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, .6) {
            @Override public boolean canUse() { return getTarget()==null && !committed() && super.canUse(); }
            @Override public boolean canContinueToUse() { return getTarget()==null && !committed() && super.canContinueToUse(); }
        });
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 14));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, Monster.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override public boolean canBeAffected(MobEffectInstance e) { return !ModEffects.CURSES.contains(e.getEffect()) && super.canBeAffected(e); }
}
