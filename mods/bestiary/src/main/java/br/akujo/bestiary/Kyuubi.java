package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Raposa de nove caudas: fogo-fátuo, bote e varrida de caudas. Guarda o selo de Kou, terra do arroz e de Inari. */
public class Kyuubi extends GroundBoss {
    public static final int FOXFIRE = 1, POUNCE = 2, TAILS = 3, MIRAGE = 4;

    public Kyuubi(EntityType<? extends Kyuubi> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder attributes() { return base(280, 8, 4, .35); }
    @Override protected SoundEvent roar() { return ModSounds.get("fox_howl"); }

    @Override protected void choose(ServerLevel l, LivingEntity t) {
        double d = distanceTo(t);
        int r = random.nextInt(10);
        if (d < 5 && r < 6) setAction(TAILS, 32);
        else if (d > 5 && d < 16 && r < 4 && onGround()) setAction(POUNCE, 36);
        else if (r < 8) { setAction(FOXFIRE, 60); playSound(ModSounds.get("fox_howl"), 2, 1.3f); }
        else setAction(MIRAGE, 40);
    }

    @Override protected void act(ServerLevel l, LivingEntity t, int a, int left) {
        switch (a) {
            case FOXFIRE -> {
                if (left==59) { lock(t); Signal.send(this,position(),Math.min(16,distanceTo(t)+2),heading,.52f,17); } // uma chama por cauda, soltas em sequência
                getNavigation().stop(); face(t);
                int n = enraged() ? 9 : 6, step = 4, i = (60 - 18 - left) / step;
                for (int k = Math.max(0, i); k < n; k++) { double q = Math.PI * (k + .5) / n; Vec3 p = tail(q); l.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, p.x, p.y, p.z, 1, .05, .05, .05, 0); }
                if (left <= 42 && (42 - left) % step == 0 && i < n) { Vec3 p = tail(Math.PI * (i + .5) / n); bolt(l, p, locked.add(0,1,0).subtract(p), "shu", 4, 1.1f, 3); playSound(ModSounds.get("flame"), 1, 1.4f); }
            }
            case POUNCE -> {
                if (left==35) { getNavigation().stop(); lock(t); lane(1.6f,11); }
                if (left == 24) { Vec3 v = locked.subtract(position()); setDeltaMovement(v.x * .16, .55, v.z * .16); hasImpulse = true; playSound(ModSounds.get("fox_yip"), 2, .8f); }
                if (left < 20 && left > 2 && getBoundingBox().inflate(.7).intersects(t.getBoundingBox())) { if (doHurtTarget(t)) push(t, position(), .9, .4); actionTicks = 2; }
                if (left > 24) { getNavigation().stop(); face(t); }
            }
            case TAILS -> {
                getNavigation().stop();
                if (left==31) warn(position(),5.6,21);
                if (left == 10) { playSound(ModSounds.get("whoosh"), 3, .7f); wave(l, position(), 5.6, 7, .55, ParticleTypes.FLAME); }
            }
            case MIRAGE -> {
                if (left == 32) { l.sendParticles(ParticleTypes.POOF, getX(), getY() + 1, getZ(), 60, .8, .8, .8, .06); double q = random.nextDouble() * 6.28; if (randomTeleport(t.getX() + Math.cos(q) * 6, t.getY(), t.getZ() + Math.sin(q) * 6, false)) face(t); }
                if (left == 14 && enraged()) for (int i = 0; i < 12; i++) bolt(l, position().add(0, 1.2, 0), new Vec3(Math.cos(i * .5236), .05, Math.sin(i * .5236)), "shu", 5, .8f, 0);
                if (left == 14) playSound(ModSounds.get("fox_yip"), 3, 1);
            }
            default -> { }
        }
    }

    private Vec3 tail(double q) { return position().add(new Vec3(Math.cos(q) * 2.6, 2.2 + Math.sin(q) * 1.9, -1.2).yRot(-getYRot() * (float) Math.PI / 180)); }
    @Override public boolean fireImmune() { return true; }
    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("fox_yip"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get("fox_hurt"); }
}
