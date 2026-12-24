package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import br.akujo.core.net.Fx;
import br.akujo.core.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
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

import java.util.List;

/** Leão da Provação, a fera do rito em que réu e animal dividem a mesma jaula. */
public class TrialLion extends GroundBoss {
    public static final int ROAR = 1, LEAP = 2, PAWS = 3;

    public TrialLion(EntityType<? extends TrialLion> t, Level l) { super(t, l); }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 160).add(Attributes.ATTACK_DAMAGE, 9).add(Attributes.ARMOR, 4)
                .add(Attributes.MOVEMENT_SPEED, 0.33).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.KNOCKBACK_RESISTANCE, 0.7).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override protected SoundEvent roar() { return ModSounds.get("lion_roar"); }

    @Override protected int tone() { return 0xFFC845; }
    @Override protected List<Move> moves() { return List.of(Move.of(ROAR, 34, 0, 8, 4), Move.of(LEAP, 34, 4, 17, 6).chase(), Move.of(PAWS, 54, 0, 10, 5)); }
    @Override protected void begin(ServerLevel l, LivingEntity t, int id) { if (id == ROAR) playSound(roar(), 3, 1.1f); if (id == PAWS) lock(t); }

    @Override protected void act(ServerLevel l, LivingEntity t, int a, int left) {
        if (a == PAWS) { // três patadas que rasgam o chão
            getNavigation().stop();
            if (left == 52 || left == 34 || left == 16) { lock(t); swing(net.minecraft.world.InteractionHand.MAIN_HAND); slash(3.6, left == 34 ? 35 : -35); for (int i = -1; i <= 1; i++) spikes(position().add(forward()), forward().yRot(i * .22f), 8, 1.1, 10, 6); }
            return;
        }
        if (a == ROAR) {
            getNavigation().stop();
            if (left==33) warn(position(),8,17);
            if (left == 16) { wave(l, position(), 8, 6, .45, ParticleTypes.CLOUD); for (Player p : players(8)) if (distanceTo(p)<=8 && hasLineOfSight(p)) p.addEffect(new MobEffectInstance(ModEffects.ILL_OMEN, 200), this); }
            return;
        }
        if (left==33) { getNavigation().stop(); lock(t); lane(1.55f,11); }
        if (left == 22) { Vec3 v = locked.subtract(position()); setDeltaMovement(v.x * .16, .55, v.z * .16); hasImpulse = true; playSound(ModSounds.get("whoosh"), 2, .8f); }
        if (left < 18 && left > 1 && getBoundingBox().inflate(.6).intersects(t.getBoundingBox())) { doHurtTarget(t); push(t, position(), .8, .35); actionTicks = 1; }
    }

    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("lion_idle"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get("lion_hurt"); }
}
