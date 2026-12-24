package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import br.akujo.core.magic.SpiritBolt;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Base dos chefes: entrada, golpes anunciados, fúria, lar fixo e corpo articulado que segue a cabeça. */
public abstract class Boss extends Monster implements br.akujo.core.mesh.Acting {
    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(Boss.class, EntityDataSerializers.INT);
    public static final int INTRO = 99, FURY = 98;
    protected BlockPos home;
    protected int actionTicks, cooldown = 40;
    private static final EntityDataAccessor<Boolean> WINDUP = SynchedEntityData.defineId(Boss.class,EntityDataSerializers.BOOLEAN);
    private float preparation, lastPreparation;
    public float preparation(float partial) { return Mth.lerp(partial,lastPreparation,preparation); }
    private int lonely, recovery, windup;
    private LivingEntity striking;
    protected Vec3 locked = Vec3.ZERO;
    protected float heading;
    protected boolean committed() { return busy() || recovery>0 || windup>0; }

    // Ataque básico com antecipação e janela curta para desviar ou defender.
    protected final void meleeGoal() {
        goalSelector.addGoal(2,new net.minecraft.world.entity.ai.goal.MeleeAttackGoal(this,1.1,true) {
            @Override public boolean canUse() { return !committed() && super.canUse(); }
            @Override public boolean canContinueToUse() { return !committed() && super.canContinueToUse(); }
            @Override protected void checkAndPerformAttack(LivingEntity t) {
                if (!committed() && cooldown>0 && canPerformAttack(t)) {
                    face(t);
                    striking=t;
                    windup=enraged()?10:13;
                    entityData.set(WINDUP,true);
                    heading=getYRot();
                    Signal.send(Boss.this,position(),reach(t),heading,1.19f,windup-1);
                    getNavigation().stop();
                    resetAttackCooldown();
                }
            }
        });
    }

    private double reach(LivingEntity target) {
        return 2.05+(getBbWidth()+target.getBbWidth())*.5;
    }

    protected void lock(LivingEntity target) {
        face(target);
        locked=target.position();
        heading=getYRot();
    }
    protected void warn(Vec3 center,double r,int ticks) {
        Signal.send(this,center,r,0,0,ticks);
    }
    protected void lane(float width,int ticks) {
        Signal.send(this,position(),Math.max(2,locked.subtract(position()).horizontalDistance()),heading,-width,ticks);
    }
    protected boolean inArc(LivingEntity target,double range,double dot) {
        Vec3 d=target.position().subtract(position());
        return Math.abs(d.y)<3 && d.horizontalDistance()<=range && hasLineOfSight(target) &&
                (d.horizontalDistance()<.35 || d.multiply(1,0,1).normalize().dot(Vec3.directionFromRotation(0,heading))>=dot);
    }

    private boolean raged;

    /** No cliente: há quantos ticks a ação atual começou. */
    public int actionAge;
    /** Pontos do corpo, usados só no cliente. */
    public Vec3[] chain, chainO;
    private final double link;

    protected Boss(EntityType<? extends Boss> t, Level l, int links, double link) {
        super(t, l);
        this.link = link;
        chain = new Vec3[links];
        chainO = new Vec3[links];
        setPersistenceRequired();
        xpReward = 200;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(ACTION, 0); b.define(WINDUP,false); }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> d) { super.onSyncedDataUpdated(d); if (d.equals(ACTION)) actionAge = 0; }
    @Override public int actionAge() { return actionAge; }
    public int action() { return entityData.get(ACTION); }
    protected void setAction(int a, int ticks) { entityData.set(ACTION, a); actionTicks = ticks; }
    protected boolean busy() { return action() != 0; }
    /** Metade da vida ou menos: golpes mais rápidos e numerosos. */
    public boolean enraged() { return getHealth() < getMaxHealth() * .5f; }
    protected abstract SoundEvent roar();
    /** Escolhe o próximo golpe; só é chamado com alvo vivo e sem golpe em curso. */
    protected abstract void choose(ServerLevel l, LivingEntity t);
    /** Executa o golpe em curso. */
    protected abstract void act(ServerLevel l, LivingEntity t, int action, int left);

    @Override public SpawnGroupData finalizeSpawn(ServerLevelAccessor l, DifficultyInstance d, MobSpawnType t, SpawnGroupData g) {
        if (t != MobSpawnType.STRUCTURE && t != MobSpawnType.CHUNK_GENERATION) intro();
        return super.finalizeSpawn(l, d, t, g);
    }

    protected void intro() { setAction(INTRO, 60); level().playSound(null, blockPosition(), ModSounds.get("boss_taiko"), SoundSource.HOSTILE, 4, 1); }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) {
            lastPreparation=preparation;
            preparation=Mth.approach(preparation,entityData.get(WINDUP)?1:0,entityData.get(WINDUP)?.13f:.34f);
            actionAge++; if (chain.length > 0) updateChain(); }
    }

    private void updateChain() {
        Vec3 p = position();
        if (chain[0] == null || chain[0].distanceToSqr(p) > 400) {
            Vec3 back = Vec3.directionFromRotation(0, getYRot()).scale(-link);
            for (int i = 0; i < chain.length; i++) chain[i] = chainO[i] = p.add(back.scale(i));
        }
        System.arraycopy(chain, 0, chainO, 0, chain.length);
        chain[0] = p;
        for (int i = 1; i < chain.length; i++) {
            Vec3 d = chain[i].subtract(chain[i - 1]);
            double n = d.length();
            chain[i] = chain[i - 1].add(n < 1e-4 ? new Vec3(0, 0, -link) : d.scale(link / n));
        }
    }

    /** O corpo vai muito além da caixa de colisão; sem isto, mods de otimização o esconderiam. */
    @Override public net.minecraft.world.phys.AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(2 + chain.length * link * .8); }

    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel l = (ServerLevel) level();
        if (home == null) home = blockPosition();
        if (tickCount % 20 == 0) {
            boolean near = !players(48).isEmpty();
            lonely = near ? 0 : lonely + 1;
            // Sem ninguém por perto, o chefe volta ao lar e se recupera
            if (lonely > 15) { heal(getMaxHealth() / 20); setTarget(null); raged = raged && enraged(); if (lonely == 40 && distanceToSqr(Vec3.atCenterOf(home)) > 900) teleportTo(home.getX() + .5, home.getY() + 1, home.getZ() + .5); }
        }
        if (action() == INTRO && actionTicks == 34 || action() == FURY && actionTicks == 26) { playSound(roar(), 4, action() == FURY ? .85f : 1); wave(l, position(), 6, 0, .5, ParticleTypes.CLOUD); }
        if (!raged && enraged() && !committed()) { raged = true; setAction(FURY, 40); getNavigation().stop(); }
        LivingEntity t = getTarget();
        if (cooldown > 0) cooldown--;
        if (recovery>0) { recovery--; getNavigation().stop(); }
        if (windup>0) {
            if (busy() || striking!=t || t==null || !t.isAlive()) { windup=0; striking=null; }
            else {
                getNavigation().stop();
                setYRot(heading);
                yBodyRot=yHeadRot=heading;
                if (--windup==0) {
                    swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                    Signal.send(this,position(),reach(t),heading,1.19f,-8);
                    if (inArc(t,reach(t),.37)) doHurtTarget(t);
                    else if (this instanceof GroundBoss && onGround()) {
                        // Só reposiciona após errar. Quem esquivou ainda tem tempo para atacar.
                        Vec3 step=Vec3.directionFromRotation(0,heading+(random.nextBoolean()?110:-110));
                        var floor=BlockPos.containing(position().add(step)).below();
                        if (l.getBlockState(floor).isFaceSturdy(l,floor,net.minecraft.core.Direction.UP)
                                && l.noCollision(this,getBoundingBox().move(step))) {
                            setDeltaMovement(step.scale(.31));
                            hasImpulse=true;
                        }
                    }
                    striking=null;
                    recovery=enraged()?12:17;
                }
            }
        }
        if (windup==0 && entityData.get(WINDUP)) entityData.set(WINDUP,false);
        if (busy() && action()!=INTRO && action()!=FURY && (t==null || !t.isAlive())) {
            actionTicks=1;
        }
        if (t != null && t.isAlive() && action() != INTRO && action() != FURY) {
            if (!committed() && cooldown == 0 && hasLineOfSight(t)) choose(l, t);
            else if (action() != 0) act(l, t, action(), actionTicks);
        }
        if (action() == INTRO || action() == FURY) { getNavigation().stop(); if (t != null) getLookControl().setLookAt(t); }
        if (actionTicks > 0 && --actionTicks == 0) { entityData.set(ACTION, 0);
            cooldown=enraged()?33:48;
            recovery=enraged()?10:16; }
    }

    @Override public boolean isInvulnerableTo(DamageSource s) { return super.isInvulnerableTo(s) || action() == INTRO && !s.is(DamageTypeTags.BYPASSES_INVULNERABILITY); }

    // ---------- Ferramentas dos golpes

    protected List<Player> players(double r) { return level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(r), p -> p.isAlive() && !p.isCreative() && !p.isSpectator()); }

    protected static void push(LivingEntity e, Vec3 from, double h, double v) {
        Vec3 d = e.position().subtract(from).multiply(1, 0, 1).normalize();
        e.push(d.x * h, v, d.z * h);
        e.hurtMarked = true;
    }

    /** Aviso no chão: quem estiver no círculo quando o golpe cair leva o dano. */
    protected static void circle(ServerLevel l, Vec3 c, double r, ParticleOptions p) { int n = (int) (r * 7); for (int i = 0; i < n; i++) { double a = Math.PI * 2 * i / n; l.sendParticles(p, c.x + Math.cos(a) * r, c.y + .15, c.z + Math.sin(a) * r, 1, 0, 0, 0, 0); } }

    /** Onda que varre em volta, ferindo e arremessando. */
    protected void wave(ServerLevel l, Vec3 c, double r, float dmg, double lift, ParticleOptions p) {
        Signal.send(this,c,r,0,0,-12);
        for (int i = 0; i < r * 10; i++) { double a = Math.PI * 2 * i / (r * 10); l.sendParticles(p, c.x + Math.cos(a), c.y + .2, c.z + Math.sin(a), 0, Math.cos(a), .05, Math.sin(a), r * .09); }
        for (Player q : l.getEntitiesOfClass(Player.class, new net.minecraft.world.phys.AABB(c, c).inflate(r, 3, r), q -> !q.isSpectator() && !q.isCreative())) if (q.position().subtract(c).horizontalDistance() <= r && hasLineOfSight(q)) {
            if (dmg > 0 && q.hurt(damageSources().mobAttack(this), dmg)) push(q,c,.78,lift);
        }
    }

    protected void bolt(ServerLevel l, Vec3 from, Vec3 dir, String style, float dmg, float speed, float spread) {
        SpiritBolt b = new SpiritBolt(l, this, style, dmg);
        b.setPos(from);
        b.shoot(dir.x, dir.y, dir.z, speed, spread);
        l.addFreshEntity(b);
    }
    protected Vec3 aim(LivingEntity t, Vec3 from) { return t.getEyePosition().subtract(from); }

    protected void face(LivingEntity t) {
        Vec3 d = t.position().subtract(position());
        setYRot((float) (Mth.atan2(d.z, d.x) * Mth.RAD_TO_DEG) - 90);
        yBodyRot = yHeadRot = getYRot();
    }

    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override protected boolean shouldDespawnInPeaceful() { return false; }
    @Override public boolean canUsePortal(boolean b) { return false; }
    @Override protected boolean canRide(net.minecraft.world.entity.Entity e) { return false; }
    @Override protected SoundEvent getDeathSound() { return roar(); }
    @Override protected float getSoundVolume() { return 2; }

    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); if (home != null) t.put("Home", NbtUtils.writeBlockPos(home)); t.putBoolean("Raged", raged); }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); NbtUtils.readBlockPos(t, "Home").ifPresent(h -> home = h); raged = t.getBoolean("Raged"); }
}
