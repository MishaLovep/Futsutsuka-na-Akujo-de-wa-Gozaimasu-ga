package br.akujo.bestiary;

import br.akujo.core.ModEffects;
import br.akujo.core.magic.SpiritBolt;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Rainha Kodoku: o inseto que sobrou no jarro. Envenena, cospe maldição e chama larvas. */
public class KodokuQueen extends Boss {
    public static final int SPIT = 1, BROOD = 2;

    public KodokuQueen(EntityType<? extends KodokuQueen> t, Level l) { super(t, l, BossEvent.BossBarColor.PURPLE, 13, 0.62); }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 240).add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.ARMOR, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 36).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, KodokuLarva.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        LivingEntity t = getTarget();
        if (t == null) return;
        ServerLevel l = (ServerLevel) level();
        if (action() == 0 && cooldown == 0) {
            int brood = l.getEntitiesOfClass(KodokuLarva.class, getBoundingBox().inflate(20)).size();
            if (brood < 6 && random.nextInt(3) == 0) setAction(BROOD, 40); else if (distanceTo(t) > 4 || random.nextBoolean()) setAction(SPIT, 40); else cooldown = 20;
        }
        if (action() == SPIT && (actionTicks == 20 || enraged() && actionTicks == 8)) {
            for (int i = -2; i <= 2; i++) {
                SpiritBolt b = new SpiritBolt(l, this, "curse", 4);
                Vec3 m = position().add(0, 1.8, 0).add(getLookAngle()), d = t.getEyePosition().subtract(m).yRot(i * 0.2f);
                b.setPos(m);
                b.shoot(d.x, d.y, d.z, 1.0f, 2);
                l.addFreshEntity(b);
            }
            playSound(SoundEvents.LLAMA_SPIT, 2, 0.5f);
        }
        if (action() == BROOD && actionTicks == 10) for (int i = 0; i < (enraged() ? 4 : 2); i++) {
            KodokuLarva k = AkujoBestiary.KODOKU_LARVA.spawn(l, blockPosition().offset(random.nextInt(5) - 2, 1, random.nextInt(5) - 2), MobSpawnType.MOB_SUMMONED);
            if (k != null) k.setTarget(t);
            l.sendParticles(ParticleTypes.WITCH, getX(), getY() + 1, getZ(), 30, 1.5, .6, 1.5, .1);
        }
    }

    @Override public boolean doHurtTarget(Entity e) {
        boolean b = super.doHurtTarget(e);
        if (b && e instanceof LivingEntity l) l.addEffect(new MobEffectInstance(ModEffects.KODOKU, 140, enraged() ? 1 : 0), this);
        return b;
    }

    @Override public boolean canBeAffected(MobEffectInstance e) { return !ModEffects.CURSES.contains(e.getEffect()) && super.canBeAffected(e); }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.SPIDER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.SPIDER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SPIDER_DEATH; }
    @Override public float getVoicePitch() { return 0.45f; }
}
