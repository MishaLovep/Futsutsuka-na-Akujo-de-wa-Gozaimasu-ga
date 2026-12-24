package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import br.akujo.core.net.Fx;
import br.akujo.core.ModEffects;
import br.akujo.core.magic.SpiritBolt;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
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

import java.util.List;

/** Rainha Kodoku: o inseto que sobrou no jarro. Envenena, cospe maldição e chama larvas. */
public class KodokuQueen extends Boss {
    public static final int SPIT = 1, BROOD = 2, POOLS = 3, COIL = 4;

    public KodokuQueen(EntityType<? extends KodokuQueen> t, Level l) { super(t, l, 13, 0.62); }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 240).add(Attributes.ATTACK_DAMAGE, 8).add(Attributes.ARMOR, 8)
                .add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 36).add(Attributes.KNOCKBACK_RESISTANCE, 0.9).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, KodokuLarva.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override protected SoundEvent roar() { return ModSounds.get("queen_roar"); }

    @Override protected int tone() { return 0xD85CFF; }
    @Override protected List<Move> moves() { return List.of(Move.of(SPIT, 40, 3, 22, 5).chase(), Move.of(BROOD, 40, 0, 26, 2), Move.of(POOLS, 70, 0, 24, 5), Move.of(COIL, 50, 0, 7, 5)); }
    @Override protected boolean usable(ServerLevel l, LivingEntity t, Move m) { return m.id() != BROOD || l.getEntitiesOfClass(KodokuLarva.class, getBoundingBox().inflate(20)).size() < 5; }

    @Override protected void act(ServerLevel l, LivingEntity t, int a, int left) {
        getNavigation().stop();
        if (a == POOLS && left > 12 && left % 8 == 0) { blast(t.position(), 2, 20, 6, Fx.PILLAR); blast(t.position().add(random.nextGaussian() * 5, 0, random.nextGaussian() * 5), 2.2, 22, 6, Fx.PILLAR); }
        if (a == COIL) { if (left == 49) warn(position(), 5.4, 22); if (left == 26) { wave(l, position(), 5.4, 8, .5, ParticleTypes.WITCH); quake(position(), 12, 22, 6); } }
        if (a==SPIT && left==39) {
            lock(t);
            Signal.send(this,position(),Math.min(15,distanceTo(t)+3),heading,.48f,19);
        }
        if (a==BROOD && left==39) warn(position(),3,29);
        if (a == SPIT && (left == 20 || enraged() && left == 8)) {
            Vec3 m = position().add(0, 1.8, 0).add(getLookAngle());
            for (int i = -2; i <= 2; i++) bolt(l, m, locked.add(0,1,0).subtract(m).yRot(i * .2f), "curse", 4, 1, 2);
            playSound(ModSounds.get("queen_hurt"), 2, .8f);
        }
        if (a == BROOD && left == 10) for (int i = 0; i < (enraged() ? 4 : 2); i++) {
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
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("queen_idle"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get("queen_hurt"); }
}
