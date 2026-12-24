package br.akujo.bestiary;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Base dos chefes: barra de vida, fase de fúria, lar fixo e corpo articulado que segue a cabeça. */
public abstract class Boss extends Monster {
    private static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.defineId(Boss.class, EntityDataSerializers.INT);
    private final ServerBossEvent bar;
    protected BlockPos home;
    protected int actionTicks, cooldown = 60;
    private int lonely;

    /** Pontos do corpo, usados só no cliente. */
    public Vec3[] chain, chainO;
    private final double link;

    protected Boss(EntityType<? extends Boss> t, Level l, BossEvent.BossBarColor c, int links, double link) {
        super(t, l);
        this.link = link;
        bar = new ServerBossEvent(getDisplayName(), c, BossEvent.BossBarOverlay.NOTCHED_10);
        chain = new Vec3[links];
        chainO = new Vec3[links];
        setPersistenceRequired();
        xpReward = 200;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(ACTION, 0); }
    public int action() { return entityData.get(ACTION); }
    protected void setAction(int a, int ticks) { entityData.set(ACTION, a); actionTicks = ticks; }
    public boolean enraged() { return getHealth() < getMaxHealth() * 0.5f; }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide && chain.length > 0) updateChain();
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
    @Override public net.minecraft.world.phys.AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(1 + chain.length * link * 0.8); }

    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        bar.setProgress(getHealth() / getMaxHealth());
        if (home == null) home = blockPosition();
        if (tickCount % 20 == 0) {
            boolean near = !players(48).isEmpty();
            lonely = near ? 0 : lonely + 1;
            // Sem ninguém por perto, o chefe volta ao lar e se recupera
            if (lonely > 15) { heal(getMaxHealth() / 20); setTarget(null); if (lonely == 40 && distanceToSqr(Vec3.atCenterOf(home)) > 900) teleportTo(home.getX() + .5, home.getY() + 1, home.getZ() + .5); }
        }
        if (cooldown > 0) cooldown--;
        if (actionTicks > 0 && --actionTicks == 0) { entityData.set(ACTION, 0); cooldown = enraged() ? 35 : 60; }
    }

    protected List<Player> players(double r) {
        return level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(r), p -> p.isAlive() && !p.isCreative() && !p.isSpectator());
    }

    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bar.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bar.removePlayer(p); }
    @Override public void setCustomName(Component c) { super.setCustomName(c); bar.setName(getDisplayName()); }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override protected boolean shouldDespawnInPeaceful() { return false; }
    @Override public boolean canUsePortal(boolean b) { return false; }
    @Override protected boolean canRide(net.minecraft.world.entity.Entity e) { return false; }

    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); if (home != null) t.put("Home", NbtUtils.writeBlockPos(home)); }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); NbtUtils.readBlockPos(t, "Home").ifPresent(h -> home = h); }

    protected static void push(LivingEntity e, Vec3 from, double h, double v) {
        Vec3 d = e.position().subtract(from).multiply(1, 0, 1).normalize();
        e.push(d.x * h, v, d.z * h);
        e.hurtMarked = true;
    }
}
