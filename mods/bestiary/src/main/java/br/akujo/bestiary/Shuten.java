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
                if (left==39) {
                    lock(t);
                    locked=position().add(Vec3.directionFromRotation(0,heading).scale(2.6));
                    warn(locked,4.8,25);
                }
                if (left==14) {
                    slam(l,locked,4.8,11);
                    if (enraged()) warn(position(),6.3,12);
                }
                if (left==2 && enraged()) slam(l,position(),6.3,6);
            }
            case CHARGE -> {
                if (left==51) { lock(t); dir=Vec3.directionFromRotation(0,heading);
                    Signal.send(this,position(),20,heading,-1.9f,17); }
                if (left > 34) { l.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, getX(), getY() + .2, getZ(), 2, .4, 0, .4, .01); }
                else if (left > 8) {
                    setDeltaMovement(dir.x * .78, getDeltaMovement().y, dir.z * .78); hasImpulse = true;
                    if (left % 5 == 0) { playSound(ModSounds.get("slam"), 1, 1.5f); l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MAGMA_BLOCK.defaultBlockState()), getX(), getY() + .2, getZ(), 14, .8, .1, .8, .1); }
                    for (Player p : players(1)) { p.hurt(damageSources().mobAttack(this), 11); push(p, position().subtract(dir), 1.5, .6); actionTicks = 8; }
                    if (horizontalCollision) actionTicks = 8;
                }
            }
            case SAKE -> {
                if (left==59) { lock(t); Signal.send(this,position(),8.5,heading,.723f,19); }
                setYRot(heading);
                yBodyRot=yHeadRot=heading;
                if (left <= 40 && left >= 10 && left % 10 == 0) {
                    playSound(ModSounds.get("flame"), 2, .8f);
                    for (Player p : players(9)) {
                        if (inArc(p,8.5,.75) && p.hurt(damageSources().indirectMagic(this,this), 2.5f))
                            p.igniteForSeconds(1.5f);
                    }
                }
            }
            case CALL -> {
                if (left == 30) playSound(ModSounds.get("oni_roar"), 4, .8f);
                if (left == 12) for (int i = 0; i < 2; i++) { Oni o = AkujoBestiary.ONI.spawn(l, blockPosition().offset(i * 6 - 3, 1, 2), MobSpawnType.MOB_SUMMONED); if (o != null) { o.setTarget(t); l.sendParticles(ParticleTypes.LAVA, o.getX(), o.getY() + 1, o.getZ(), 20, .4, .8, .4, 0); } }
            }
            default -> { }
        }
    }

    @Override public void aiStep() {
        super.aiStep();
        if (!level().isClientSide || action()!=SAKE || actionAge<15 || actionAge>50) return;
        // Línguas de fogo do centro para a borda do cone. A faísca antecipa o primeiro pulso.
        Vec3 mouth = position().add(0,2.75,0);
        double spread = Math.min(1,(actionAge-14)/5.0);
        for (int i=-4;i<=4;i++) {
            Vec3 dir = Vec3.directionFromRotation(16+random.nextFloat()*4, getYRot()+i*10.3f);
            Vec3 p = mouth.add(dir.scale(.9));
            level().addParticle(ParticleTypes.FLAME,p.x,p.y,p.z,dir.x*.49*spread,dir.y*.49*spread,dir.z*.49*spread);
            if ((actionAge+i)%3==0) {
                Vec3 tip = mouth.add(dir.scale((2+random.nextFloat()*6.5)*spread));
                level().addParticle(ParticleTypes.SMALL_FLAME,tip.x,tip.y,tip.z,dir.x*.06,.045,dir.z*.06);
            }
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
