package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import br.akujo.core.net.Fx;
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

import java.util.List;

/**
 * Dragão Celestial, o chefe final. Circula no céu, mergulha, varre o chão com o sopro, chama raios e,
 * no próprio domínio, atravessa o espelho d'água para atacar por baixo. Cansado, desce: é a hora de bater.
 */
public class CelestialDragon extends Boss {
    public static final int DIVE = 1, BREATH = 2, STORM = 3, SEALS = 4, TIDE = 5, ABYSS = 6, REST = 7, COIL = 8;
    private boolean bitten;
    private Vec3 from = Vec3.ZERO;

    public CelestialDragon(EntityType<? extends CelestialDragon> t, Level l) { super(t, l, 20, 0.95); setNoGravity(true); noPhysics = true; }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 560).add(Attributes.ATTACK_DAMAGE, 13).add(Attributes.ARMOR, 8)
                .add(Attributes.FOLLOW_RANGE, 64).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override protected void registerGoals() {
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    private static final String[] FIVE = {"kou", "shu", "kin", "ran", "gen"};
    private static final int[] HUES = {0xFFC84A, 0xFF5A2A, 0xFFF0B0, 0x7CF08A, 0x5AB4FF};
    @Override protected SoundEvent roar() { return ModSounds.get("dragon_roar"); }
    /** Último terço da vida: os cinco selos se rompem. */
    public boolean unsealed() { return getHealth() < getMaxHealth() * .34f; }
    @Override protected int tone() { return unsealed() ? HUES[tickCount / 8 % 5] : enraged() ? 0x7AA8FF : 0x4AF0DC; }
    @Override public float poise() { return 120; }
    @Override protected boolean melee() { return false; }
    @Override protected boolean submerged() { return action() == ABYSS && actionTicks < 78 && actionTicks > 30; }

    @Override protected List<Move> moves() { return List.of(Move.of(DIVE, 70, 0, 80, 6).chase(), Move.of(BREATH, 84, 0, 80, 5), Move.of(STORM, 90, 0, 80, 4), Move.of(TIDE, 104, 0, 80, 5), Move.of(ABYSS, 112, 0, 80, 5).rage(), Move.of(COIL, 118, 0, 80, 4).rage(), Move.of(SEALS, 110, 0, 80, 9)); }
    @Override protected boolean usable(ServerLevel l, net.minecraft.world.entity.LivingEntity t, Move m) { return m.id() == SEALS ? unsealed() : m.id() != ABYSS || arena != null; }
    @Override protected void roam(ServerLevel l, net.minecraft.world.entity.LivingEntity t, double d) {}
    /** Depois do esforço, o descanso: a brecha para quem luta de perto. */
    @Override protected Move after(int done) { return done == ABYSS || done == TIDE || done == DIVE && random.nextInt(5) < 2 ? Move.of(REST, enraged() ? 62 : 80, 0, 99, 1) : null; }

    @Override protected void begin(ServerLevel l, net.minecraft.world.entity.LivingEntity t, int id) {
        lock(t); from = position();
        switch (id) {
            case STORM -> playSound(ModSounds.get("thunder"), 4, 1);
            case DIVE -> { bitten = false; playSound(roar(), 3, 1.3f); warn(locked, 3, 25); Fx.send(l, Fx.GLYPH, floor(locked), tone(), 3, 30); }
            case BREATH -> { Fx.attach(this, Fx.CHARGE, new Vec3(0, 1, 2.6), tone(), 1.1, 26); playSound(ModSounds.get("dragon_idle"), 4, 1.3f); }
            case SEALS, TIDE, ABYSS -> playSound(roar(), 5, id == SEALS ? 1.2f : .9f);
            default -> { }
        }
    }
    private Vec3 middle() { return arena != null ? arena : floor(Vec3.atCenterOf(home)); }

    @Override protected void act(ServerLevel l, net.minecraft.world.entity.LivingEntity t, int a, int left) {
        Vec3 c = position();
        switch (a) {
            case SEALS -> { // espiral com os cinco elementos, um círculo aceso para cada selo
                if (left == 104) for (int i = 0; i < 5; i++) { double q = i * Math.PI * 2 / 5; Fx.send(l, Fx.GLYPH, middle().add(Math.cos(q) * 13, 0, Math.sin(q) * 13), Vec3.ZERO, HUES[i], 4, 100); Fx.send(l, Fx.PILLAR, middle().add(Math.cos(q) * 13, 0, Math.sin(q) * 13), Vec3.ZERO, HUES[i], 1.2, 40); }
                if (left > 90) return;
                if (left % 4 == 0) for (int i = 0; i < 5; i++) { double q = left * .11 + i * Math.PI * 2 / 5; Vec3 p = c.add(Math.cos(q) * 2.5, 0, Math.sin(q) * 2.5), d = new Vec3(Math.cos(q), (t.getY() + 1 - c.y) / 14, Math.sin(q)); bolt(l, p, d, FIVE[i], 6, .75f, 0); }
                if (left % 12 == 0) playSound(ModSounds.get("whoosh"), 2, 1.2f);
                if (left % 22 == 0) blast(t.position(), 2.4, 20, 8, Fx.BOLT);
            }
            case BREATH -> { // risca o chão de um lado ao outro do alvo
                if (left == 60) { lock(t); from = t.position().subtract(position()).multiply(1, 0, 1).normalize(); from = new Vec3(-from.z, 0, from.x).scale(random.nextBoolean() ? 11 : -11); Vec3 o = locked.subtract(from); add(Hazard.line(this, o, from, 22, 2.6, 20, 0, -1)); }
                if (left <= 40 && left > 8) {
                    double k = (40 - left) / 31.; Vec3 p = floor(locked.subtract(from).add(from.scale(2 * k))), m = mouth();
                    if (left % 2 == 0) Fx.send(l, Fx.BEAM, m, p.subtract(m), tone(), .75, 4);
                    if (left % 4 == 0) { playSound(ModSounds.get("flame"), 3, .6f); Fx.send(l, Fx.PILLAR, p, tone(), .9, 26); Fx.shake(l, p, .7, 1); if (enraged()) blast(p, 2, 24, 7, Fx.PILLAR); }
                    for (Player q : players(40)) if (q.position().distanceTo(p) < 2 && q.hurt(damageSources().indirectMagic(this, this), 10)) push(q, p, .6, .4);
                }
            }
            case TIDE -> { if (left == 62 || left == 44 || left == 26 || left == 10 && enraged()) { quake(floor(c), 24, 26, 8); Fx.shake(l, c, 2, 1); playSound(ModSounds.get("water"), 4, .7f); if (left == 62) for (int i = 0; i < 8; i++) { double q = i * Math.PI / 4; crescent(floor(c).add(Math.cos(q) * 3, 0, Math.sin(q) * 3), new Vec3(Math.cos(q), 0, Math.sin(q)), 20, 2.4, 34, 7); } } }
            case ABYSS -> {
                if (left == 84) { Fx.send(l, Fx.RING, floor(c), tone(), 9, 20); Fx.send(l, Fx.BURST, floor(c), 0xC8F4FF, 4, 26); playSound(ModSounds.get("water"), 5, .8f); }
                if (left == 52) { lock(t); Vec3 v = t.position().subtract(t.xo, t.yo, t.zo).multiply(1, 0, 1); locked = floor(locked.add(v.scale(6))); warn(locked, 4.6, 22); Fx.send(l, Fx.GLYPH, locked, tone(), 4.8, 24); }
                if (left == 30) { wave(l, locked, 4.6, 14, 1.2, ParticleTypes.SPLASH); Fx.send(l, Fx.PILLAR, locked, tone(), 3, 30); Fx.send(l, Fx.BURST, locked, 0xC8F4FF, 5, 30); playSound(roar(), 5, 1.1f); quake(locked, 18, 26, 7); }
            }
            case COIL -> { // fecha o cerco com o próprio corpo e cruza feixes por dentro
                if (left == 100) Fx.send(l, Fx.RING, floor(t.position()), tone(), 10, 18);
                if (left < 92 && left % 18 == 0) { double q = random.nextDouble() * 3.14; for (int i = 0; i < 3; i++) { Vec3 d = new Vec3(Math.cos(q + i * 1.05), 0, Math.sin(q + i * 1.05)); cut(t.position().subtract(d.scale(12)), d, 24, 1.3, 22, 8); } }
            }
            default -> { }
        }
    }

    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel l = (ServerLevel) level();
        var t = getTarget();
        Vec3 goal, mid = middle();
        double speed = enraged() ? 0.62 : 0.48, turn = .09;
        double a = tickCount * (enraged() ? 0.035 : 0.026);
        if (action() == STAGGER) { goal = floor(position()).add(0, .1, 0); speed = .6; }
        else if (t == null || !t.isAlive()) goal = mid.add(Math.cos(a) * 13, 12 + Math.sin(a * 2) * 2, Math.sin(a) * 13);
        else {
            Vec3 tp = t.position();
            goal = switch (action()) {
                case DIVE -> bitten ? tp.add(getDeltaMovement().multiply(1, 0, 1).normalize().scale(14)).add(0, 12, 0) : actionTicks>52 ? locked.add(0,10,0) : locked.add(0,1,0);
                case BREATH -> locked.add(position().subtract(locked).multiply(1, 0, 1).normalize().scale(15)).add(0, 7, 0);
                case STORM -> tp.add(Math.cos(a) * 10, 7, Math.sin(a) * 10);
                case SEALS -> mid.add(0, 6, 0);
                case TIDE -> actionTicks > 70 ? mid.add(0, 9, 0) : mid.add(Math.cos(a * 4) * 1.5, 1.2 + (actionTicks % 18 > 9 ? 2.4 : 0), Math.sin(a * 4) * 1.5);
                case ABYSS -> actionTicks > 84 ? from.multiply(1, 0, 1).add(0, mid.y - 6, 0) : actionTicks > 52 ? new Vec3(tp.x + Math.cos(a * 5) * 7, mid.y - 7, tp.z + Math.sin(a * 5) * 7) : actionTicks > 34 ? locked.add(0, -9, 0) : locked.add(0, 13, 0);
                case REST -> floor(position().lerp(tp, .12)).add(0, .5, 0);
                case COIL -> tp.add(Math.cos(tickCount * .085) * 10.5, 2, Math.sin(tickCount * .085) * 10.5);
                case INTRO, FURY -> position().add(0, .4, 0);
                default -> tp.add(Math.cos(a) * 14, 9 + Math.sin(a * 2.3) * 2, Math.sin(a) * 14);
            };
            if (action() == ABYSS) { speed = actionTicks <= 34 ? 1.35 : .8; turn = actionTicks <= 34 ? .3 : .14; }
            if (action() == COIL) { speed = .95; turn = .2; for (Player p : players(3)) if (tickCount % 10 == 0 && p.getBoundingBox().inflate(.4).intersects(getBoundingBox()) && p.hurt(damageSources().mobAttack(this), 7)) push(p, position(), .8, .3); }
            if (action() == REST) speed = .3;
            if (action() == DIVE && !bitten) {
                speed = 1.1;
                if (actionTicks<52 && (distanceToSqr(locked)<5 || actionTicks<24)) {
                    bitten=true;
                    wave(l,locked,3,10,.5,ParticleTypes.ELECTRIC_SPARK); if (enraged()) for (int i = 0; i < 6; i++) spikes(locked, new Vec3(Math.cos(i * Math.PI / 3), 0, Math.sin(i * Math.PI / 3)), 8, 1.5, 9, 6);
                } else if (actionTicks<52 && t.position().distanceTo(locked)<2.6 && getBoundingBox().inflate(0.8).intersects(t.getBoundingBox())) {
                    bitten = true;
                    if (doHurtTarget(t)) push(t, position(), 1.1, 0.5);
                }
            }
            if (action() == STORM) storm(l, t.blockPosition());
        }
        Vec3 want = goal.subtract(position());
        double n = want.length();
        if (n > 0.1) setDeltaMovement(getDeltaMovement().lerp(want.scale(Math.min(speed, n * 0.25) / n), turn));
        Vec3 v = getDeltaMovement();
        Vec3 look = (action() == BREATH || action() == REST) && t != null ? t.position().add(0, 1, 0).subtract(position()) : v;
        if (look.horizontalDistanceSqr() > 1e-4) {
            float yaw = (float) (Mth.atan2(look.z, look.x) * Mth.RAD_TO_DEG) - 90;
            setYRot(Mth.approachDegrees(getYRot(), yaw, 9));
            setXRot(Mth.approachDegrees(getXRot(), action() == STAGGER ? 12 : (float) -(Mth.atan2(look.y, look.horizontalDistance()) * Mth.RAD_TO_DEG), 6));
            yBodyRot = yHeadRot = getYRot();
        }
    }

    /** Marca o chão e, um segundo depois, o raio cai: dá tempo de sair. */
    private void storm(ServerLevel l, BlockPos around) {
        if (actionTicks % 20 != 18 || actionTicks < 20) return;
        Vec3 c = Vec3.atBottomCenterOf(around); blast(c, 2.2, 19, 9, Fx.BOLT);
        for (int i = 0; i < (enraged() ? 7 : 4); i++) blast(c.add(random.nextInt(15) - 7, 0, random.nextInt(15) - 7), 2.2, 19 + random.nextInt(8), 9, Fx.BOLT);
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
