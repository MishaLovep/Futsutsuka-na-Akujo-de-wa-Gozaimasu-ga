package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import br.akujo.core.magic.SpiritBolt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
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
    public static final int DIVE = 1, BREATH = 2, STORM = 3, SEALS = 4;
    private final List<BlockPos> marks = new ArrayList<>();
    private boolean bitten;

    public CelestialDragon(EntityType<? extends CelestialDragon> t, Level l) { super(t, l, 20, 0.95); setNoGravity(true); noPhysics = true; }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 640).add(Attributes.ATTACK_DAMAGE, 13).add(Attributes.ARMOR, 8)
                .add(Attributes.FOLLOW_RANGE, 48).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override protected void registerGoals() {
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    private static final String[] FIVE = {"kou", "shu", "kin", "ran", "gen"};
    @Override protected SoundEvent roar() { return ModSounds.get("dragon_roar"); }
    /** Último terço da vida: os cinco selos se rompem. */
    public boolean unsealed() { return getHealth() < getMaxHealth() * .34f; }

    @Override protected void choose(ServerLevel l, net.minecraft.world.entity.LivingEntity t) {
        int pick = random.nextInt(enraged() ? 4 : 6);
        if (unsealed() && random.nextInt(3) == 0) { setAction(SEALS, 110); playSound(roar(), 5, 1.2f); }
        else if (pick == 0) { setAction(STORM, 90); playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 4, 1.4f); }
        else if (pick <= 1) setAction(BREATH, 60);
        else { setAction(DIVE, 70); bitten = false; playSound(roar(), 3, 1.3f); }
    }

    /** Espiral com os cinco elementos. */
    @Override protected void act(ServerLevel l, net.minecraft.world.entity.LivingEntity t, int a, int left) {
        if (a != SEALS || left > 90 || left % 4 != 0) return;
        Vec3 c = position();
        for (int i = 0; i < 5; i++) { double q = left * .11 + i * Math.PI * 2 / 5; Vec3 p = c.add(Math.cos(q) * 2.5, 0, Math.sin(q) * 2.5), d = new Vec3(Math.cos(q), (t.getY() + 1 - c.y) / 14, Math.sin(q)); bolt(l, p, d, FIVE[i], 6, .75f, 0); }
        if (left % 12 == 0) playSound(ModSounds.get("whoosh"), 2, 1.2f);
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
            Vec3 tp = t.position();
            if (action()==DIVE && actionTicks==69) { lock(t); warn(locked,2.6,25); }
            if (action()==BREATH && actionTicks==59) { lock(t); warn(locked,2.2,18); }
            goal = switch (action()) {
                case DIVE -> bitten ? tp.add(getDeltaMovement().multiply(1, 0, 1).normalize().scale(14)).add(0, 12, 0) : actionTicks>52 ? locked.add(0,10,0) : locked.add(0,1,0);
                case BREATH, STORM -> tp.add(Math.cos(a) * 10, 7, Math.sin(a) * 10);
                case SEALS -> Vec3.atCenterOf(home).add(0, 6, 0);
                case INTRO, FURY -> position().add(0, .4, 0);
                default -> tp.add(Math.cos(a) * 14, 10 + Math.sin(a * 2.3) * 2, Math.sin(a) * 14);
            };
            if (action() == DIVE && !bitten) {
                speed = 1.0;
                if (actionTicks<52 && (distanceToSqr(locked)<5 || actionTicks<24)) {
                    bitten=true;
                    wave(l,locked,2.6,9,.4,ParticleTypes.ELECTRIC_SPARK);
                } else if (actionTicks<52 && t.position().distanceTo(locked)<2.6 && getBoundingBox().inflate(0.8).intersects(t.getBoundingBox())) {
                    bitten = true;
                    if (doHurtTarget(t)) push(t, position(), 1.1, 0.5);
                }
            }
            if (action() == BREATH && actionTicks < 45 && actionTicks>0 && actionTicks % (enraged() ? 4 : 6) == 0) {
                Vec3 m = mouth(), d = locked.add(0,1,0).subtract(m);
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
            for (var p : marks) warn(Vec3.atBottomCenterOf(p),2.1,19);
        }
        for (BlockPos p : marks) l.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + .5, p.getY() + .2, p.getZ() + .5, 5, .6, .1, .6, .05);
        if (actionTicks % 22 == 1) {
            for (BlockPos p : marks) {
                LightningBolt b = EntityType.LIGHTNING_BOLT.create(l);
                if (b == null) continue;
                b.moveTo(Vec3.atBottomCenterOf(p));
                b.setVisualOnly(true); // sem fogo nas construções
                l.addFreshEntity(b);
                for (Player q : l.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(p).inflate(1.6, 3, 1.6))) if (q.position().subtract(Vec3.atBottomCenterOf(p)).horizontalDistance()<=2.1) q.hurt(damageSources().indirectMagic(this, this), 7);
            }
            marks.clear();
        }
    }

    public Vec3 mouth() { return position().add(0, 1, 0).add(getLookAngle().scale(2.4)); }

    @Override public void travel(Vec3 v) { move(MoverType.SELF, getDeltaMovement()); }
    @Override public boolean hurt(DamageSource s, float f) { return !s.is(net.minecraft.tags.DamageTypeTags.IS_LIGHTNING) && !s.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL) && super.hurt(s, f); }
    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override public boolean onClimbable() { return false; }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("dragon_idle"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get("dragon_hurt"); }
    @Override protected float getSoundVolume() { return 3; }
}
