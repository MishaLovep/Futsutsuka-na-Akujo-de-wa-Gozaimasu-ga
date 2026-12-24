package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Shuten-dōji, rei dos oni: clava que racha o chão, investida e bafo de saquê em chamas. Guarda o selo de Shu. */
public class Shuten extends GroundBoss {
    public static final int SMASH = 1, CHARGE = 2, SAKE = 3, CALL = 4;
    private Vec3 dir = Vec3.ZERO;
    private boolean called;

    public Shuten(EntityType<? extends Shuten> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder attributes() { return base(360, 12, 8, .29); }
    @Override protected SoundEvent roar() { return ModSounds.get("oni_roar"); }

    @Override protected void choose(ServerLevel l, LivingEntity t) {
        double d = distanceTo(t);
        if (enraged() && !called) { called = true; setAction(CALL, 40); return; }
        int r = random.nextInt(10);
        if (d < 6 && r < 6) setAction(SMASH, 40);
        else if (d > 6 && r < 5) { setAction(CHARGE, 52); playSound(ModSounds.get("oni_roar"), 3, 1.2f); }
        else setAction(SAKE, 60);
    }

    @Override protected void act(ServerLevel l, LivingEntity t, int a, int left) {
        getNavigation().stop();
        switch (a) {
            case SMASH -> {
                Vec3 c = position().add(Vec3.directionFromRotation(0, getYRot()).scale(2.6));
                if (left > 22) face(t); else if (left > 14) circle(l, c, 4.6, ParticleTypes.LAVA);
                if (left == 14) { slam(l, c, 4.8, 14); if (enraged()) actionTicks = 13; }
                if (left == 5 && enraged()) slam(l, position(), 7.5, 8);
            }
            case CHARGE -> {
                if (left > 34) { face(t); dir = Vec3.directionFromRotation(0, getYRot()); l.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + .2, getZ(), 2, .4, 0, .4, .01); }
                else if (left > 8) {
                    setDeltaMovement(dir.x * .78, getDeltaMovement().y, dir.z * .78); hasImpulse = true;
                    if (left % 5 == 0) { playSound(ModSounds.get("slam"), 1, 1.5f); l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MAGMA_BLOCK.defaultBlockState()), getX(), getY() + .2, getZ(), 14, .8, .1, .8, .1); }
                    for (Player p : players(1)) { p.hurt(damageSources().mobAttack(this), 11); push(p, position().subtract(dir), 1.5, .6); actionTicks = 8; }
                    if (horizontalCollision) actionTicks = 8;
                }
            }
            case SAKE -> {
                if (left > 40) face(t);
                if (left <= 40 && left > 6 && left % 2 == 0) {
                    Vec3 m = position().add(0, 2.9, 0), look = Vec3.directionFromRotation(18, getYRot());
                    setYRot(getYRot() + (float) Math.clamp(net.minecraft.util.Mth.wrapDegrees((Math.toDegrees(Math.atan2(t.getZ() - getZ(), t.getX() - getX())) - 90) - getYRot()), -3, 3)); yBodyRot = yHeadRot = getYRot();
                    for (int i = 0; i < 10; i++) { double s = .3 + random.nextDouble() * .35; l.sendParticles(ParticleTypes.FLAME, m.x + look.x, m.y, m.z + look.z, 0, look.x + random.nextGaussian() * .16, look.y + random.nextGaussian() * .1, look.z + random.nextGaussian() * .16, s); }
                    if (left % 10 == 0) { playSound(ModSounds.get("flame"), 2, .8f); for (Player p : players(9)) { Vec3 d = p.position().subtract(position()); if (d.length() < 8.5 && d.normalize().dot(Vec3.directionFromRotation(0, getYRot())) > .75) { p.hurt(damageSources().indirectMagic(this, this), 5); p.igniteForSeconds(3); } } }
                }
            }
            case CALL -> {
                if (left == 30) playSound(ModSounds.get("oni_roar"), 4, .8f);
                if (left == 12) for (int i = 0; i < 2; i++) { Oni o = AkujoBestiary.ONI.spawn(l, blockPosition().offset(i * 6 - 3, 1, 2), MobSpawnType.MOB_SUMMONED); if (o != null) { o.setTarget(t); l.sendParticles(ParticleTypes.LAVA, o.getX(), o.getY() + 1, o.getZ(), 20, .4, .8, .4, 0); } }
            }
            default -> { }
        }
    }

    private void slam(ServerLevel l, Vec3 c, double r, float dmg) {
        playSound(ModSounds.get("slam"), 4, .8f);
        l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLACKSTONE.defaultBlockState()), c.x, c.y + .3, c.z, 120, r / 2, .3, r / 2, .3);
        l.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y + .4, c.z, 3, 1, 0, 1, 0);
        wave(l, c, r, dmg, .65, ParticleTypes.FLAME);
    }

    @Override public boolean fireImmune() { return true; }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("oni_idle"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get("oni_hurt"); }
}
