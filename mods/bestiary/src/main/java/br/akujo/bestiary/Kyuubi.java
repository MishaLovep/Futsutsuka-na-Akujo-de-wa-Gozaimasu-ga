package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import br.akujo.core.net.Fx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Raposa de nove caudas: fogo-fátuo, bote e varrida de caudas. Guarda o selo de Kou, terra do arroz e de Inari. */
public class Kyuubi extends GroundBoss {
    public static final int FOXFIRE = 1, POUNCE = 2, TAILS = 3, MIRAGE = 4, RUSH = 5, FALL = 6;
    private int hops; private Vec3 trail = Vec3.ZERO;

    public Kyuubi(EntityType<? extends Kyuubi> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder attributes() { return base(370, 8, 5, .35); }
    @Override protected SoundEvent roar() { return ModSounds.get("fox_howl"); }

    @Override protected int tone() { return enraged() ? 0x5CB8FF : 0xFF8A2E; }
    @Override protected double prefer() { return 6; }
    @Override protected List<Move> moves() { return List.of(Move.of(FOXFIRE, 60, 4, 26, 4), Move.of(POUNCE, 36, 4, 17, 5).chase(), Move.of(TAILS, 32, 0, 6, 6), Move.of(MIRAGE, 62, 0, 30, 4), Move.of(RUSH, 74, 5, 26, 5).chase(), Move.of(FALL, 88, 0, 26, 6).rage()); }
    @Override protected void begin(ServerLevel l, LivingEntity t, int id) {
        if (id == FOXFIRE || id == FALL) { playSound(ModSounds.get("fox_howl"), 2, id == FALL ? .8f : 1.3f); Fx.attach(this, Fx.GLYPH, Vec3.ZERO, tone(), id == FALL ? 6 : 3.4, id == FALL ? 84 : 40); }
        if (id == POUNCE) hops = enraged() ? 2 : 1;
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
                if (left < 18 && left > 2 && onGround()) { wave(l, position(), 3.2, 5, .4, ParticleTypes.FLAME); if (--hops > 0) actionTicks = 36; else actionTicks = 2; }
                if (left > 24) { getNavigation().stop(); face(t); }
            }
            case TAILS -> {
                getNavigation().stop();
                if (left==31) warn(position(),5.6,21);
                if (left == 10) { playSound(ModSounds.get("whoosh"), 3, .7f); wave(l, position(), 5.6, 7, .55, ParticleTypes.FLAME); Fx.send(l, Fx.TORNADO, position(), tone(), 4, 16); if (enraged()) quake(position(), 13, 22, 6); }
            }
            case MIRAGE -> {
                if (left == 24 || enraged() && left == 12) { double o = random.nextDouble() * 6.28; for (int i = 0; i < 5; i++) { double q = o + i * Math.PI * 2 / 5; Vec3 c = t.position().add(Math.cos(q) * 8, 0, Math.sin(q) * 8); Fx.send(l, Fx.PILLAR, floor(c), tone(), .7, 22); cut(c, t.position().subtract(c), 16, 1.3, 20, 7); } }
                if (left == 54) { l.sendParticles(ParticleTypes.POOF, getX(), getY() + 1, getZ(), 60, .8, .8, .8, .06); double q = random.nextDouble() * 6.28; if (randomTeleport(t.getX() + Math.cos(q) * 6, t.getY(), t.getZ() + Math.sin(q) * 6, false)) face(t); }
                if (left == 40 && enraged()) for (int i = 0; i < 12; i++) bolt(l, position().add(0, 1.2, 0), new Vec3(Math.cos(i * .5236), .05, Math.sin(i * .5236)), "shu", 5, .8f, 0);
                if (left == 40) playSound(ModSounds.get("fox_yip"), 3, 1);
            }
            case RUSH -> { // três travessias, cada uma deixando um rastro de fogo
                getNavigation().stop(); int k = left % 24;
                if (left < 72 && left > 0) {
                    if (k == 23) { lock(t); Signal.send(this, position(), 15, heading, -1.3f, 11); playSound(ModSounds.get("fox_yip"), 2, 1.1f); Fx.attach(this, Fx.CHARGE, new Vec3(0, 1.4, 1.4), tone(), .6, 10); }
                    if (k == 11) { trail = position(); playSound(ModSounds.get("whoosh"), 3, 1); }
                    if (k <= 11 && k > 3) { dash(forward(), 1.75); for (Player p : players(.9)) if (p.hurt(damageSources().mobAttack(this), 7)) push(p, position().subtract(forward()), .8, .4); }
                    if (k == 3) { setDeltaMovement(Vec3.ZERO); Vec3 d = position().subtract(trail); if (d.horizontalDistance() > 2) add(Hazard.line(this, trail, d, d.horizontalDistance(), 1.8, 7, 5, Fx.PILLAR)); for (int i = 1; i < 6; i++) Fx.send(l, Fx.PILLAR, floor(trail.add(d.scale(i / 6.))), tone(), .5, 24); }
                }
            }
            case FALL -> { // estrelas de fogo-fátuo procuram quem fica parado
                getNavigation().stop();
                if (left > 16 && left % 5 == 0) { Vec3 v = t.position().subtract(t.xo, t.yo, t.zo).multiply(1, 0, 1); blast(t.position().add(v.scale(left % 10 == 0 ? 8 : 0)), 1.9, 20, 7, Fx.METEOR); if (left % 10 == 0) blast(t.position().add(random.nextGaussian() * 6, 0, random.nextGaussian() * 6), 2, 22, 7, Fx.METEOR); }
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
