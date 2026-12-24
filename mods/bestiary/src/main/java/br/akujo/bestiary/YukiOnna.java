package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import br.akujo.core.net.Fx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Yuki-onna, a Dama da Neve: lascas de gelo, nevasca em volta e passos que somem no branco. Guarda o selo de Gen. */
public class YukiOnna extends GroundBoss {
    public static final int SHARDS = 1, BLIZZARD = 2, VANISH = 3, GARDEN = 4, LANCE = 5, MOON = 6;
    private Vec3 mark;

    public YukiOnna(EntityType<? extends YukiOnna> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder attributes() { return base(260, 8, 4, .3); }
    @Override protected SoundEvent roar() { return ModSounds.get("yuki_roar"); }

    @Override protected int tone() { return 0x7CDCFF; }
    @Override protected double prefer() { return 6.5; }
    @Override protected List<Move> moves() { return List.of(Move.of(SHARDS, 44, 4, 26, 5).chase(), Move.of(BLIZZARD, 70, 0, 6, 4), Move.of(VANISH, 46, 3, 30, 4).chase(), Move.of(GARDEN, 62, 0, 14, 5), Move.of(LANCE, 58, 3, 22, 3), Move.of(MOON, 96, 0, 22, 5).rage()); }
    @Override protected void begin(ServerLevel l, LivingEntity t, int id) {
        if (id == BLIZZARD || id == VANISH || id == MOON) playSound(ModSounds.get("yuki_laugh"), 2, id == MOON ? .8f : 1.05f);
        if (id == GARDEN || id == LANCE) lock(t);
        if (id == MOON) mark = arena != null ? arena : t.position();
        if (id == BLIZZARD) { Fx.attach(this, Fx.TORNADO, Vec3.ZERO, tone(), 5.5, 66); Fx.attach(this, Fx.GLYPH, Vec3.ZERO, tone(), 7, 66); }
        else Fx.attach(this, Fx.CHARGE, new Vec3(0, 2, 1.2), tone(), .5, 16);
    }

    @Override protected void act(ServerLevel l, LivingEntity t, int a, int left) {
        getNavigation().stop();
        switch (a) {
            case SHARDS -> {
                getLookControl().setLookAt(t);
                if (left==43) { lock(t); Signal.send(this,position(),Math.min(16,distanceTo(t)+2),heading,.27f,18); }
                if (left <= 26 && left % (enraged() ? 5 : 8) == 0) { Vec3 m = position().add(0, 2, 0); for (int i = -1; i <= 1; i++) bolt(l, m.add(locked.add(0,1,0).subtract(m).normalize().yRot(1.5f * i)), locked.add(0,1,0).subtract(m).yRot(.13f * i), "gen", 4, 1.14f, 2); playSound(ModSounds.get("ice"), 1.5f, 1.1f); }
            }
            case BLIZZARD -> {
                double r = 7 * Math.min(1, (70 - left) / 24.0);
                if (left==69) warn(position(),7,21);
                l.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 1.5, getZ(), 12, r / 2, 1.2, r / 2, .08);
                if (left % 12 == 0 && left < 50) for (Player p : players(8)) if (distanceTo(p) < 7 && hasLineOfSight(p)) {
                    p.hurt(damageSources().indirectMagic(this, this), 2.5f);
                    p.setTicksFrozen(Math.min(p.getTicksRequiredToFreeze() + 60, p.getTicksFrozen() + 60));
                    p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 0), this);
                }
            }
            case VANISH -> {
                if (left == 40) { l.sendParticles(ParticleTypes.CLOUD, getX(), getY() + 1.4, getZ(), 50, .5, 1, .5, .05); Vec3 b = t.position().subtract(Vec3.directionFromRotation(0, t.getYRot()).scale(3)); if (randomTeleport(b.x, b.y, b.z, false)) face(t); mark = t.position(); playSound(ModSounds.get("ice"), 2, .8f); }
                if (left==40) { warn(mark,3.4,28); Fx.send(l, Fx.GLYPH, floor(mark), tone(), 3.4, 28); }
                if (mark != null && left == 12) { l.sendParticles(ParticleTypes.ITEM_SNOWBALL, mark.x, mark.y + 1, mark.z, 90, 1.4, 1, 1.4, .2); playSound(ModSounds.get("ice"), 3, .6f); wave(l, mark, 3.4, 8, .6, ParticleTypes.SNOWFLAKE); Fx.send(l, Fx.SPIKES, floor(mark), tone(), 3.2, 34); mark = null; }
            }
            case GARDEN -> { // jardim de gelo: seis fileiras, depois outras seis nos vãos
                if (left == 60 || left == 34 || left == 14 && enraged()) { double o = left == 34 ? Math.PI / 6 : left == 14 ? Math.PI / 12 : 0; playSound(ModSounds.get("ice"), 2, .7f); for (int i = 0; i < 6; i++) { double q = Math.toRadians(heading) + o + i * Math.PI / 3; spikes(position(), new Vec3(-Math.sin(q), 0, Math.cos(q)), 14, 1.7, 18, 8); } }
            }
            case LANCE -> { // feixe que varre: abaixa o ritmo, esquive através dele
                if (left == 57) Signal.send(this, position(), 18, heading, 1.0f, 24);
                float swing = (32 - left) * 3.4f;
                if (left == 32) playSound(ModSounds.get("ice"), 3, .5f);
                if (left <= 32 && left > 4) {
                    float yaw = heading - 48 + swing; setYRot(yaw); yBodyRot = yHeadRot = yaw; Vec3 d = Vec3.directionFromRotation(0, yaw), m = position().add(0, 1.3, 0).add(d.scale(.8));
                    Fx.send(l, Fx.BEAM, m, d.scale(18), tone(), .42, 4); if (left % 4 == 0) Fx.send(l, Fx.SPIKES, floor(position().add(d.scale(6 + random.nextInt(9)))), tone(), .8, 30);
                    for (Player p : players(19)) { Vec3 q = p.position().subtract(position()); double f = q.dot(d), s = Math.abs(q.x * -d.z + q.z * d.x); if (f > 0 && f < 18.5 && s < .75 && Math.abs(q.y) < 1.6) p.hurt(damageSources().indirectMagic(this, this), 7); }
                }
            }
            case MOON -> { // lua congelada: cai em círculos que se fecham; o centro é o último
                if (left == 94) { Fx.send(l, Fx.GLYPH, floor(mark), tone(), 13, 92); playSound(roar(), 3, 1.2f); }
                if (left % 16 == 12 && left > 12) { int ring = (92 - left) / 16; double r = 12 - ring * 2.7; int n = Math.max(1, (int) (r * 1.15)); for (int i = 0; i < n; i++) { double q = i * Math.PI * 2 / n + ring; blast(mark.add(Math.cos(q) * r, 0, Math.sin(q) * r), 1.9, 20, 8, i % 3 == 0 ? Fx.METEOR : Fx.SPIKES); } }
            }
            default -> { }
        }
    }

    @Override public boolean canFreeze() { return false; }
    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override public void aiStep() {
        super.aiStep();
        if (level().isClientSide) level().addParticle(ParticleTypes.SNOWFLAKE, getRandomX(1.2), getY() + random.nextDouble() * 2.4, getRandomZ(1.2), 0, -.02, 0);
        else if (!onGround() && getDeltaMovement().y < 0) setDeltaMovement(getDeltaMovement().multiply(1, .6, 1)); // plana
    }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("yuki_idle"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get("yuki_hurt"); }
}
