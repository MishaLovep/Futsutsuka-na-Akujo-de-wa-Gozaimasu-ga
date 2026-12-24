package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import br.akujo.core.net.Fx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Jorōgumo, a aranha que se veste de dama: fios que prendem, bote e chuva de veneno. Guarda o selo de Kin. */
public class Jorogumo extends GroundBoss {
    public static final int WEB = 1, POUNCE = 2, RAIN = 3, BROOD = 4, LATTICE = 5, STAB = 6;
    private Vec3 mark = Vec3.ZERO;

    public Jorogumo(EntityType<? extends Jorogumo> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder attributes() { return base(300, 9, 6, .34); }
    @Override protected SoundEvent roar() { return ModSounds.get("spider_roar"); }

    @Override protected int tone() { return 0xFF3E72; }
    @Override public float poise() { return 95; }
    @Override protected List<Move> moves() { return List.of(Move.of(WEB, 40, 4, 19, 5).chase(), Move.of(POUNCE, 44, 5, 20, 5).chase(), Move.of(RAIN, 60, 3, 26, 3), Move.of(BROOD, 40, 0, 26, 2), Move.of(LATTICE, 70, 0, 24, 5), Move.of(STAB, 58, 0, 9, 6)); }
    @Override protected boolean usable(ServerLevel l, LivingEntity t, Move m) { return m.id() != BROOD || l.getEntitiesOfClass(KodokuLarva.class, getBoundingBox().inflate(24)).size() < 4; }
    @Override protected void begin(ServerLevel l, LivingEntity t, int id) {
        if (id == POUNCE) mark = t.position();
        if (id == LATTICE) { Fx.attach(this, Fx.GLYPH, Vec3.ZERO, tone(), 5, 60); playSound(ModSounds.get("spider_roar"), 2, 1.1f); }
        if (id == STAB) lock(t);
    }

    @Override protected void act(ServerLevel l, LivingEntity t, int a, int left) {
        getNavigation().stop();
        switch (a) {
            case WEB -> { // linha de seda: quem estiver no caminho fica preso e é puxado
                if (left==39) { lock(t); lane(1.2f,27); }
                Vec3 m = position().add(0, 1.8, 0), v = locked.add(0, 1, 0).subtract(m);
                if (left > 16) return;
                for (double k = 0; k < 1; k += .06) { Vec3 q = m.add(v.scale(k)); l.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.STRING)), q.x, q.y, q.z, 1, .03, .03, .03, 0); }
                if (left == 16) { playSound(ModSounds.get("whoosh"), 2, 1.4f); Fx.send(l, Fx.BEAM, m, v, 0xFFE8F0, .12, 14); }
                if (left == 12 && v.length() < 18 && t.position().distanceTo(locked)<=1.2 && hasLineOfSight(t)) { t.hurt(damageSources().mobAttack(this), 4); t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, enraged() ? 54 : 38, 1), this); push(t, position(), -Math.min(2.2, v.length() * .16), .35); }
            }
            case POUNCE -> {
                if (left==43) { face(t); warn(mark,4,37); }
                if (left == 24) { Vec3 v = mark.subtract(position()); setDeltaMovement(v.x * .1, .95, v.z * .1); hasImpulse = true; playSound(ModSounds.get("spider_roar"), 2, 1.3f); }
                if (left < 20 && onGround()) { playSound(ModSounds.get("slam"), 3, 1.1f); wave(l, mark, 4, 9, .55, ParticleTypes.WITCH); actionTicks = 1; }
            }
            case RAIN -> {
                if (left % (enraged() ? 5 : 8) == 0 && left > 10) {
                    BlockPos p = t.blockPosition().offset(random.nextInt(9) - 4, 0, random.nextInt(9) - 4);
                    Vec3 from = Vec3.atBottomCenterOf(p).add(0, 9, 0);
                    bolt(l, from, new Vec3(0, -1, 0), "curse", 5, .75f, 0);
                    warn(Vec3.atBottomCenterOf(p),1,11);
                    playSound(ModSounds.get("spider_idle"), 1, 1);
                }
            }
            case BROOD -> { if (left == 12) for (int i = 0; i < 3; i++) { KodokuLarva k = AkujoBestiary.KODOKU_LARVA.spawn(l, blockPosition().offset(random.nextInt(5) - 2, 1, random.nextInt(5) - 2), MobSpawnType.MOB_SUMMONED); if (k != null) k.setTarget(t); } }
            case LATTICE -> { // teia de fios que se retesam e cortam
                if (left == 68 || left == 44 || left == 24 && enraged()) { double o = random.nextDouble() * 3.14; for (int i = 0; i < 5; i++) { double q = o + i * Math.PI / 5; Vec3 d = new Vec3(Math.cos(q), 0, Math.sin(q)), n = new Vec3(-d.z, 0, d.x).scale((i - 2) * 1.3); cut(t.position().add(n).subtract(d.scale(12)), d, 24, .8, 22, 7); } playSound(ModSounds.get("koto"), 3, .7f); }
            }
            case STAB -> { // patas dianteiras fincam o chão em leque
                if (left == 56 || left == 36 || left == 18) { face(t); heading = getYRot(); for (int i = -1; i <= 1; i++) spikes(position().add(forward()), forward().yRot(i * .42f), 9, 1.5, left == 56 ? 16 : 11, 7); playSound(ModSounds.get("spider_idle"), 2, .7f); }
            }
            default -> { }
        }
    }

    @Override public boolean doHurtTarget(Entity e) { boolean b = super.doHurtTarget(e); if (b && e instanceof LivingEntity l) l.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0), this); return b; }
    @Override public boolean onClimbable() { return horizontalCollision; }
    @Override public void makeStuckInBlock(net.minecraft.world.level.block.state.BlockState s, Vec3 v) { if (!s.is(net.minecraft.world.level.block.Blocks.COBWEB)) super.makeStuckInBlock(s, v); }
    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("spider_idle"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get("spider_hurt"); }
}
