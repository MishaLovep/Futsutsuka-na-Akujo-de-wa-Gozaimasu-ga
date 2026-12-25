package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import br.akujo.core.magic.SpiritBolt;
import br.akujo.core.net.Fx;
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
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Base dos chefes: entrada, golpes anunciados, fúria, lar fixo e corpo articulado que segue a cabeça. */
public abstract class Boss extends Monster implements br.akujo.core.mesh.Acting, br.akujo.duel.Poised {
    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(Boss.class, EntityDataSerializers.INT);
    public static final int INTRO = 99, FURY = 98;
    public static final int STAGGER = 97, EVADE = 96;
    protected BlockPos home;
    protected int actionTicks, cooldown = 30;
    private static final EntityDataAccessor<Boolean> WINDUP = SynchedEntityData.defineId(Boss.class,EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> POSTURE = SynchedEntityData.defineId(Boss.class,EntityDataSerializers.FLOAT);
    private float preparation, lastPreparation;
    public float preparation(float partial) { return Mth.lerp(partial,lastPreparation,preparation); }
    private int closing, lonely, recovery, windup, strikes, circling, side = 1, last, kept, calm;
    private float pressure;
    private LivingEntity striking;
    protected Vec3 locked = Vec3.ZERO;
    protected float heading;
    protected boolean committed() { return busy() || recovery>0 || windup>0; }
    /** Centro e raio do domínio, quando a luta acontece numa arena. */
    public Vec3 arena; public double arenaRadius = 30;

    /**
     * Um golpe do repertório. min e max: distância em que ele faz sentido; phase: 1 só depois da fúria;
     * gap: serve para encurtar distância e para punir quem se cura.
     */
    public record Move(int id, int ticks, double min, double max, int weight, int phase, boolean gap) {
        static Move of(int id, int ticks, double min, double max, int weight) { return new Move(id, ticks, min, max, weight, 0, false); }
        Move rage() { return new Move(id, ticks, min, max, weight, 1, gap); }
        Move chase() { return new Move(id, ticks, min, max, weight, phase, true); }
    }
    protected abstract List<Move> moves();
    /** Cor dos efeitos do chefe. */
    protected abstract int tone();
    public final int color() { return tone(); }
    /** Alcance em que gosta de rodear o adversário. */
    protected double prefer() { return 4.5 + getBbWidth() / 2; }
    protected boolean usable(ServerLevel l, LivingEntity t, Move m) { return true; }
    /** No começo de cada golpe do repertório. */
    protected void begin(ServerLevel l, LivingEntity t, int id) {}

    private double reach(LivingEntity target) {
        return 2.05+(getBbWidth()+target.getBbWidth())*.5;
    }

    // ---------- Decisões

    private static boolean healing(LivingEntity t) { return t.isUsingItem() && (t.getUseItem().is(br.akujo.duel.Duel.GOURD) || t.getUseItem().has(net.minecraft.core.component.DataComponents.FOOD) || t.getUseItem().is(net.minecraft.world.item.Items.POTION)); }

    private void think(ServerLevel l, LivingEntity t) {
        double d = distanceTo(t);
        getLookControl().setLookAt(t, 30, 30);
        kept = d > prefer() + 5 ? kept + 1 : 0;
        // Curar-se perto dele é um risco, e fugir demais também
        boolean chase = healing(t) && random.nextInt(4) == 0 || kept > 50;
        if (pressure > getMaxHealth() * .055f && d < prefer() + 1 && onGround() && random.nextInt(3) > 0) { pressure = 0; evade(t); return; }
        if (pressure > getMaxHealth() * .055f) pressure = 0;
        // De longe, solta um golpe e vem para cima: não fica atirando sem parar
        if (closing > 0) { closing--; if (d < prefer() + 2 || chase) closing = 0; else { roam(l, t, d); return; } }
        if ((cooldown <= 0 || chase) && hasLineOfSight(t)) {
            boolean close = d < reach(t) + 1.4;
            if (close && !chase && random.nextInt(10) < (enraged() ? 4 : 5) && melee()) { strikes = random.nextInt(enraged() ? 3 : 2) + (enraged() ? 1 : 0); strike(l, t); return; }
            Move m = pick(l, t, d, chase);
            if (m != null) { kept = 0; if (d > 9) closing = 55; last = m.id; setAction(m.id, m.ticks); getNavigation().stop(); begin(l, t, m.id); return; }
            if (close && melee()) { strikes = random.nextInt(2); strike(l, t); return; }
        }
        roam(l, t, d);
    }
    protected boolean melee() { return true; }
    /** Golpe que vem obrigatoriamente depois de outro. */
    protected Move after(int done) { return null; }

    private Move pick(ServerLevel l, LivingEntity t, double d, boolean chase) {
        List<Move> can = new java.util.ArrayList<>(); int sum = 0;
        for (Move m : moves()) {
            if (m.phase == 1 && !enraged() || d < m.min || d > m.max || chase && !m.gap || !usable(l, t, m)) continue;
            can.add(m); sum += weigh(m);
        }
        if (sum == 0) return null;
        int r = random.nextInt(sum);
        for (Move m : can) if ((r -= weigh(m)) < 0) return m;
        return null;
    }
    private int weigh(Move m) { return m.id == last ? Math.max(1, m.weight / 4) : m.weight * 2; }

    /** Entre um golpe e outro: aproxima, rodeia de frente para o alvo ou abre espaço. */
    protected void roam(ServerLevel l, LivingEntity t, double d) {
        double p = prefer();
        if (d > p + 2.5) { circling = 0; getNavigation().moveTo(t, d > 14 ? 1.75 : d > 9 ? 1.45 : 1.15); return; }
        if (circling-- <= 0) { circling = 25 + random.nextInt(40); side = random.nextBoolean() ? 1 : -1; }
        getNavigation().stop(); lookAt(t, 24, 24); yBodyRot = getYRot();
        // Rodear em volta: a velocidade vem da perpendicular ao alvo
        Vec3 to = t.position().subtract(position()).multiply(1, 0, 1).normalize(), v = to.yRot((float) Math.PI / 2 * side).scale(.8).add(to.scale(d < p - 1 ? -.7 : d > p + .8 ? .5 : 0));
        double s = getAttributeValue(Attributes.MOVEMENT_SPEED) * (enraged() ? .5 : .38);
        Vec3 next = position().add(v.scale(1.2));
        if (horizontalCollision || arena != null && next.subtract(arena).horizontalDistance() > arenaRadius - 2 || arena == null && onGround() && level().getBlockState(BlockPos.containing(next.x, getY() - .6, next.z)).isAir() && level().getBlockState(BlockPos.containing(next.x, getY() - 1.6, next.z)).isAir()) side = -side;
        else if (onGround() || isNoGravity()) { setDeltaMovement(v.x * s, getDeltaMovement().y, v.z * s); walkAnimation.setSpeed(.5f); }
    }

    /** Salta para trás quando apanha demais. */
    protected void evade(LivingEntity t) {
        Vec3 away = position().subtract(t.position()).multiply(1, 0, 1).normalize().yRot((random.nextFloat() - .5f) * .9f);
        if (arena != null && position().add(away.scale(7)).subtract(arena).horizontalDistance() > arenaRadius - 2) away = arena.subtract(position()).multiply(1, 0, 1).normalize();
        face(t); setAction(EVADE, 16); setDeltaMovement(away.scale(1.05).add(0, .42, 0)); hasImpulse = true; cooldown = 4;
        Fx.send(level(), Fx.PETALS, position(), tone(), 2.2, 20); playSound(ModSounds.get("whoosh"), 1.6f, .9f);
    }

    // ---------- Golpe simples em sequência

    private void strike(ServerLevel l, LivingEntity t) {
        face(t); striking = t; windup = (enraged() ? 9 : 12) + (random.nextInt(4) == 0 ? 7 : 0); // às vezes segura o golpe para enganar
        entityData.set(WINDUP, true); heading = getYRot(); getNavigation().stop();
        Signal.send(this, position(), reach(t) + .8, heading, 1.19f, windup - 1);
        if (distanceTo(t) > reach(t) - .6) { Vec3 f = Vec3.directionFromRotation(0, heading).scale(.34); setDeltaMovement(f.x, getDeltaMovement().y, f.z); hasImpulse = true; }
    }

    // ---------- Postura

    @Override public void posture(float p) { entityData.set(POSTURE, p); }
    public float posture() { return entityData.get(POSTURE); }
    @Override public float poise() { return 34 + getMaxHealth() * .16f; }
    @Override public void stagger(int ticks) {
        windup = strikes = recovery = 0; striking = null; hazards.removeIf(h -> h.owned()); setAction(STAGGER, ticks); getNavigation().stop(); setDeltaMovement(getDeltaMovement().multiply(.2, 1, .2)); playSound(roar(), 2.5f, .6f); staggered();
    }
    protected void staggered() {}

    // ---------- Perigos soltos no cenário

    protected final List<Hazard> hazards = new java.util.ArrayList<>();
    protected void add(Hazard h) { hazards.add(h); }
    /** Terremoto: o anel corre pelo chão e só pega quem está pisando nele. Pule ou esquive. */
    protected void quake(Vec3 c, double r, int ticks, float dmg) { add(Hazard.quake(this, c, r, ticks, dmg)); }
    /** Lua que avança: sai do caminho ou esquiva através. */
    protected void crescent(Vec3 from, Vec3 dir, double len, double width, int ticks, float dmg) { add(Hazard.crescent(this, from, dir, len, width, ticks, dmg)); }
    /** Fileira de espinhos, anunciada no chão. */
    protected void spikes(Vec3 from, Vec3 dir, double len, double width, int delay, float dmg) { add(Hazard.line(this, from, dir, len, width, delay, dmg, Fx.SPIKES)); }
    protected void cut(Vec3 from, Vec3 dir, double len, double width, int delay, float dmg) { add(Hazard.line(this, from, dir, len, width, delay, dmg, Fx.BEAM)); }
    /** Ponto marcado que explode: coluna, meteoro, raio ou espinhos. */
    protected void blast(Vec3 at, double r, int delay, float dmg, int kind) { add(Hazard.blast(this, at, r, delay, dmg, kind)); }

    /** Leva o ponto até o chão mais próximo. */
    public Vec3 floor(Vec3 p) {
        BlockPos.MutableBlockPos q = BlockPos.containing(p.x, p.y + 1.5, p.z).mutable();
        for (int i = 0; i < 14; i++, q.move(0, -1, 0)) { var s = level().getBlockState(q); if (!s.getCollisionShape(level(), q).isEmpty()) return new Vec3(p.x, q.getY() + s.getCollisionShape(level(), q).max(net.minecraft.core.Direction.Axis.Y), p.z); }
        return p;
    }
    protected Vec3 forward() { return Vec3.directionFromRotation(0, heading); }
    protected void slash(double size, int tilt) { Fx.send(level(), Fx.SLASH, position().add(0, getBbHeight() * .5, 0).add(forward().scale(getBbWidth() * .3)), forward(), tone(), size, 11, tilt); }
    protected void dash(Vec3 dir, double speed) { setDeltaMovement(dir.x * speed, Math.max(getDeltaMovement().y, 0), dir.z * speed); hasImpulse = true; }
    /** Mais gente na luta, mais vida para o chefe. */
    public void scale(int players) {
        var a = getAttribute(Attributes.MAX_HEALTH); if (a == null || players < 2) return;
        a.addOrReplacePermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(AkujoBestiary.id("party"), (players - 1) * .45, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE)); setHealth(getMaxHealth());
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

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(ACTION, 0); b.define(WINDUP,false); b.define(POSTURE,0f); }
    @Override public void onSyncedDataUpdated(EntityDataAccessor<?> d) { super.onSyncedDataUpdated(d); if (d.equals(ACTION)) actionAge = 0; }
    @Override public int actionAge() { return actionAge; }
    public int action() { return entityData.get(ACTION); }
    protected void setAction(int a, int ticks) { entityData.set(ACTION, a); actionTicks = ticks; }
    protected boolean busy() { return action() != 0; }
    /** Metade da vida ou menos: golpes mais rápidos e numerosos. */
    public boolean enraged() { return getHealth() < getMaxHealth() * .5f; }
    protected abstract SoundEvent roar();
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
        if (calm > 0) calm--;
        if (tickCount % 20 == 0) {
            pressure *= .6f;
            // Só descansa longe de qualquer pessoa, em qualquer modo de jogo, e muito depois do último golpe
            boolean near = l.players().stream().anyMatch(p -> !p.isSpectator() && p.distanceToSqr(this) < 80 * 80);
            lonely = near || calm > 0 ? 0 : lonely + 1;
            if (lonely > 30 && arena == null) { heal(getMaxHealth() / 40); setTarget(null); raged = raged && enraged(); if (lonely == 40 && distanceToSqr(Vec3.atCenterOf(home)) > 900) teleportTo(home.getX() + .5, home.getY() + 1, home.getZ() + .5); }
        }
        hazards.removeIf(h -> h.tick(l));
        footing(l);
        if (arena != null && getY() < arena.y - 8 && action() != EVADE && !submerged()) teleportTo(arena.x, arena.y + 1, arena.z);
        if (action() == INTRO && actionTicks == 34 || action() == FURY && actionTicks == 26) {
            boolean f = action() == FURY; playSound(roar(), 4, f ? .85f : 1); Fx.shake(l, position(), f ? 2.6 : 1.8, 1);
            Fx.send(l, Fx.RING, floor(position()), tone(), f ? 11 : 8, 22); if (f) { Fx.send(l, Fx.PILLAR, position(), tone(), 1.6 + getBbWidth() * .4, 34); Fx.send(l, Fx.CRACK, floor(position()), tone(), 6, 60); Fx.send(l, Fx.FLASH, position(), Vec3.ZERO, tone(), 2.6, 1); for (Player p : players(6)) push(p, position(), 1.1, .4); }
        }
        if (!raged && enraged() && !committed()) { raged = true; setAction(FURY, 40); getNavigation().stop(); }
        LivingEntity t = getTarget();
        if (cooldown > 0) cooldown--;
        if (recovery>0) { recovery--; getNavigation().stop(); }
        if (windup>0) {
            if (busy() || striking!=t || t==null || !t.isAlive()) { windup=0; striking=null; strikes=0; }
            else {
                getNavigation().stop();
                if (windup > 5) { face(t); heading = getYRot(); } // acompanha o alvo até quase o fim
                setYRot(heading);
                yBodyRot=yHeadRot=heading;
                if (--windup==0) {
                    swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                    slash(reach(t) + .7, new int[]{-24, 28, 72, -60}[random.nextInt(4)]); playSound(ModSounds.get("blade"), 1.1f, .75f + random.nextFloat() * .15f);
                    if (inArc(t,reach(t)+.6,.37)) doHurtTarget(t);
                    striking=null;
                    if (strikes-- > 0 && distanceTo(t) < reach(t) + 4) { recovery = 0; strike(l, t); windup = enraged() ? 7 : 9; }
                    else { strikes = 0; recovery=enraged()?9:14; cooldown = pace() / 2; }
                }
            }
        }
        if (windup==0 && entityData.get(WINDUP)) entityData.set(WINDUP,false);
        if (busy() && action() < EVADE && (t==null || !t.isAlive())) actionTicks=1;
        if (t != null && t.isAlive() && action() < EVADE) {
            if (!committed()) think(l, t);
            else if (action() != 0) act(l, t, action(), actionTicks);
        }
        if (action() == INTRO) { Player p = l.getNearestPlayer(this, 48); if (p != null) face(p); } // entra encarando quem chegou
        if (action() == INTRO || action() == FURY || action() == STAGGER) { getNavigation().stop(); if (t != null && action() != STAGGER) getLookControl().setLookAt(t); }
        if (actionTicks > 0 && --actionTicks == 0) {
            int done = action(); entityData.set(ACTION, 0);
            if (done == EVADE) { cooldown = 3; return; }
            if (done == STAGGER) { cooldown = 12; return; }
            Move next = after(done); if (next != null) { setAction(next.id, next.ticks); return; }
            // Às vezes emenda outro golpe; em fúria, quase sempre
            boolean chain = random.nextInt(10) < (enraged() ? 5 : 2);
            cooldown = chain ? 3 : pace(); recovery = chain ? 3 : enraged() ? 8 : 14;
        }
    }
    /** Intervalo entre golpes especiais, pela dificuldade do mundo. */
    private int pace() { int n = switch (level().getDifficulty()) { case HARD -> 22; case EASY, PEACEFUL -> 40; default -> 30; }; return (enraged() ? n * 2 / 3 : n) + random.nextInt(12); }
    // ---------- Nunca ficar preso

    private int mire;
    /** Vive na água de propósito. */
    protected boolean wet() { return false; }

    /** Não corre para a lava, a água ou o abismo; se cair, sai de lá com um salto até um lugar firme. */
    private void footing(ServerLevel l) {
        if (submerged() || isNoGravity() || noPhysics) { mire = 0; return; }
        Vec3 v = getDeltaMovement().multiply(1, 0, 1);
        if (!wet() && onGround() && v.lengthSqr() > .004 && !firm(l, position().add(v.normalize().scale(getBbWidth() * .5 + .6 + v.length() * 2)), 5)) { setDeltaMovement(0, getDeltaMovement().y, 0); if (committed() && action() < EVADE && actionTicks > 9) actionTicks = 9; }
        if (arena != null && position().subtract(arena).horizontalDistance() > arenaRadius) { Vec3 k = arena.add(position().subtract(arena).multiply(1, 0, 1).normalize().scale(arenaRadius - 1.5)); teleportTo(k.x, Math.max(getY(), arena.y), k.z); setDeltaMovement(Vec3.ZERO); }
        boolean bad = isInLava() || !wet() && isInWater() || isInWall();
        mire = bad ? mire + 1 : Math.max(0, mire - 2);
        if (mire > 24 || kept > 220 && getTarget() != null) { mire = 0; kept = 0; leap(l); }
    }
    /** Há chão seco sob o ponto, sem queda maior que o limite? */
    private boolean firm(ServerLevel l, Vec3 p, int drop) {
        BlockPos.MutableBlockPos q = BlockPos.containing(p.x, p.y + 1.2, p.z).mutable();
        for (int i = 0; i <= drop + 1; i++, q.move(0, -1, 0)) { var s = l.getBlockState(q); if (!s.getFluidState().isEmpty()) return false; if (!s.getCollisionShape(l, q).isEmpty()) return true; }
        return false;
    }
    private void leap(ServerLevel l) {
        LivingEntity t = getTarget(); List<Vec3> to = new java.util.ArrayList<>();
        if (t != null) for (int i = 0; i < 24; i++) { double a = random.nextDouble() * Math.PI * 2, r = 2.5 + getBbWidth() / 2 + random.nextDouble() * 5; to.add(t.position().add(Math.cos(a) * r, 0, Math.sin(a) * r)); }
        if (arena != null) to.add(arena); if (home != null) for (int i = 0; i < 12; i++) to.add(Vec3.atBottomCenterOf(home).add(random.nextInt(9) - 4, 0, random.nextInt(9) - 4));
        for (Vec3 p : to) for (int dy = 2; dy >= -3; dy--) {
            Vec3 f = new Vec3(p.x, Math.floor(p.y) + dy, p.z); if (!firm(l, f.add(0, -1.2, 0), 0) || !l.noCollision(this, getDimensions(getPose()).makeBoundingBox(f)) || l.containsAnyLiquid(getDimensions(getPose()).makeBoundingBox(f))) continue;
            Fx.send(l, Fx.PILLAR, position(), tone(), 1.4 + getBbWidth() * .3, 20); stopRiding(); setAction(0, 0); teleportTo(f.x, f.y, f.z); setDeltaMovement(Vec3.ZERO); fallDistance = 0; clearFire(); if (t != null) face(t);
            Fx.send(l, Fx.RING, f, tone(), 6, 16); Fx.shake(l, f, 1.2, 1); playSound(ModSounds.get("slam"), 2.5f, .9f); cooldown = 14; return;
        }
    }

    /** Está sob o chão de propósito. */
    protected boolean submerged() { return false; }

    @Override public boolean isInvulnerableTo(DamageSource s) { return super.isInvulnerableTo(s) || s.getEntity() == null && (s.is(DamageTypeTags.IS_FIRE) || s.is(DamageTypeTags.IS_FALL) || s.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL) || s.is(net.minecraft.world.damagesource.DamageTypes.CRAMMING)) || (action() == INTRO || submerged()) && !s.is(DamageTypeTags.BYPASSES_INVULNERABILITY); }

    @Override public boolean hurt(DamageSource s, float n) {
        // Nenhum golpe sozinho decide a luta
        boolean b = super.hurt(s, s.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? n : Math.min(n, getMaxHealth() * .085f));
        if (b && s.getEntity() instanceof LivingEntity) { pressure += n; calm = 20 * 60; }
        return b;
    }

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
        Fx.send(l, Fx.RING, c, tone(), r, 14); if (dmg > 0) { Fx.shake(l, c, Math.min(2, r * .3), 1); Fx.send(l, Fx.CRACK, floor(c), tone(), r * .8, 34); }
        for (int i = 0; i < r * 5; i++) { double a = Math.PI * 2 * i / (r * 5); l.sendParticles(p, c.x + Math.cos(a), c.y + .2, c.z + Math.sin(a), 0, Math.cos(a), .05, Math.sin(a), r * .09); }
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
