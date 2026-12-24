package br.akujo.bestiary;

import br.akujo.core.magic.SpiritBolt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** Dragão Celestial: circula no céu, mergulha, sopra qi e invoca raios anunciados por um clarão. */
public class CelestialDragon extends Boss {
    public static final int DIVE = 1, BREATH = 2, STORM = 3;
    private final List<BlockPos> marks = new ArrayList<>();
    private boolean bitten;

    public CelestialDragon(EntityType<? extends CelestialDragon> t, Level l) { super(t, l, BossEvent.BossBarColor.BLUE, 20, 0.95); setNoGravity(true); noPhysics = true; }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 340).add(Attributes.ATTACK_DAMAGE, 11).add(Attributes.ARMOR, 6)
                .add(Attributes.FOLLOW_RANGE, 48).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override protected void registerGoals() {
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel l = (ServerLevel) level();
        var t = getTarget();
        Vec3 goal;
        double speed = enraged() ? 0.62 : 0.48;
        double a = tickCount * (enraged() ? 0.035 : 0.026);
        if (t == null || !t.isAlive()) goal = Vec3.atCenterOf(home).add(Math.cos(a) * 13, 12 + Math.sin(a * 2) * 2, Math.sin(a) * 13);
        else {
            if (action() == 0 && cooldown == 0) {
                int pick = random.nextInt(enraged() ? 3 : 5);
                if (pick == 0) { setAction(STORM, 90); playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 4, 1.4f); }
                else if (pick <= 1) setAction(BREATH, 60);
                else { setAction(DIVE, 70); bitten = false; playSound(SoundEvents.ENDER_DRAGON_GROWL, 3, 1.5f); }
            }
            Vec3 tp = t.position();
            goal = switch (action()) {
                case DIVE -> bitten ? tp.add(getDeltaMovement().multiply(1, 0, 1).normalize().scale(14)).add(0, 12, 0) : tp.add(0, 1, 0);
                case BREATH, STORM -> tp.add(Math.cos(a) * 10, 7, Math.sin(a) * 10);
                default -> tp.add(Math.cos(a) * 14, 10 + Math.sin(a * 2.3) * 2, Math.sin(a) * 14);
            };
            if (action() == DIVE && !bitten) {
                speed = 1.0;
                if (getBoundingBox().inflate(0.8).intersects(t.getBoundingBox())) {
                    bitten = true;
                    if (doHurtTarget(t)) push(t, position(), 1.1, 0.5);
                }
            }
            if (action() == BREATH && actionTicks < 45 && actionTicks % (enraged() ? 4 : 6) == 0) {
                Vec3 m = mouth(), d = t.getEyePosition().subtract(m);
                SpiritBolt b = new SpiritBolt(l, this, actionTicks % 12 == 0 ? "kin" : "gen", 6);
                b.setPos(m);
                b.shoot(d.x, d.y, d.z, 1.3f, 4);
                l.addFreshEntity(b);
                playSound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2, 0.7f);
            }
            if (action() == STORM) storm(l, t.blockPosition());
        }
        Vec3 want = goal.subtract(position());
        double n = want.length();
        if (n > 0.1) setDeltaMovement(getDeltaMovement().lerp(want.scale(Math.min(speed, n * 0.25) / n), 0.09));
        Vec3 v = getDeltaMovement();
        Vec3 look = action() == BREATH && t != null ? t.position().subtract(position()) : v;
        if (look.horizontalDistanceSqr() > 1e-4) {
            float yaw = (float) (Mth.atan2(look.z, look.x) * Mth.RAD_TO_DEG) - 90;
            setYRot(Mth.approachDegrees(getYRot(), yaw, 9));
            setXRot(Mth.approachDegrees(getXRot(), (float) -(Mth.atan2(look.y, look.horizontalDistance()) * Mth.RAD_TO_DEG), 6));
            yBodyRot = yHeadRot = getYRot();
        }
    }

    /** Marca o chão com faíscas e, um segundo depois, o raio cai: dá tempo de sair. */
    private void storm(ServerLevel l, BlockPos around) {
        if (actionTicks % 22 == 20) {
            marks.clear();
            marks.add(around);
            for (int i = 0; i < (enraged() ? 6 : 3); i++) marks.add(around.offset(random.nextInt(13) - 6, 0, random.nextInt(13) - 6));
            marks.replaceAll(p -> l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, p));
        }
        for (BlockPos p : marks) l.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + .5, p.getY() + .2, p.getZ() + .5, 5, .6, .1, .6, .05);
        if (actionTicks % 22 == 1) {
            for (BlockPos p : marks) {
                LightningBolt b = EntityType.LIGHTNING_BOLT.create(l);
                if (b == null) continue;
                b.moveTo(Vec3.atBottomCenterOf(p));
                b.setVisualOnly(true); // sem fogo nas construções
                l.addFreshEntity(b);
                for (Player q : l.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(p).inflate(1.6, 3, 1.6))) q.hurt(damageSources().indirectMagic(this, this), 8);
            }
            marks.clear();
        }
    }

    public Vec3 mouth() { return position().add(0, 1, 0).add(getLookAngle().scale(2.4)); }

    @Override public void travel(Vec3 v) { move(MoverType.SELF, getDeltaMovement()); }
    @Override public boolean hurt(DamageSource s, float f) { return !s.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING) && !s.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL) && super.hurt(s, f); }
    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override public boolean onClimbable() { return false; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ENDER_DRAGON_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ENDER_DRAGON_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ENDER_DRAGON_GROWL; }
    @Override protected float getSoundVolume() { return 2.5f; }
}
