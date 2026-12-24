package br.akujo.characters;

import br.akujo.bonds.Conversation;
import br.akujo.bonds.Speaker;
import br.akujo.core.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;

import java.util.EnumSet;

public class CourtNpc extends PathfinderMob implements Speaker, RangedAttackMob, Merchant {
    private static final EntityDataAccessor<Boolean> TALKING = SynchedEntityData.defineId(CourtNpc.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> VARIANT = SynchedEntityData.defineId(CourtNpc.class, EntityDataSerializers.INT);

    public final Cast cast;
    private BlockPos home;
    private Player partner, customer;
    private int talkTicks;
    private float previousGesture, gesture;

    public float speaking(float dt) {
        return net.minecraft.util.Mth.lerp(dt, previousGesture, gesture);
    }
    private CourtNpc chatWith;
    /** Dono da família, nome próprio, cônjuge e quem está sendo acompanhado. */
    private java.util.UUID owner, spouse, leader;
    private String given = "", spouseName = "";
    private int followTicks;
    private MerchantOffers offers;
    private long offersDay;

    public CourtNpc(EntityType<? extends CourtNpc> t, Level l, Cast cast) {
        super(t, l);
        this.cast = cast;
        setPersistenceRequired();
        ((GroundPathNavigation) getNavigation()).setCanOpenDoors(true);
        if (!l.isClientSide) {
            addRoleGoals();
            entityData.set(VARIANT, random.nextInt(cast.variants()));
        }
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, 0.27)
                .add(Attributes.ATTACK_DAMAGE, 7).add(Attributes.FOLLOW_RANGE, 20).add(Attributes.KNOCKBACK_RESISTANCE, 0.4);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(TALKING, false);
        b.define(VARIANT, 0);
    }

    public boolean isTalking() { return entityData.get(TALKING); }
    public void setVariant(int v) { entityData.set(VARIANT, v); }
    public int variant() { return entityData.get(VARIANT); }

    @Override protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new TalkGoal());
        goalSelector.addGoal(2, new FollowGoal());
        goalSelector.addGoal(5, new ChatGoal());
        goalSelector.addGoal(3, new OpenDoorGoal(this, true));
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.9));
        goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.62, 0.004f));
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 7));
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, CourtNpc.class, 5, 0.01f));
        goalSelector.addGoal(9, new RandomLookAroundGoal(this));
    }

    /** O papel só é conhecido depois do construtor da superclasse, por isso fica fora de registerGoals. */
    private void addRoleGoals() {
        if (cast.role == Cast.Role.NONE) { goalSelector.addGoal(2, new PanicGoal(this, 1.2)); return; }
        if (cast.role == Cast.Role.SWORD) goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
        else goalSelector.addGoal(2, new RangedAttackGoal(this, 0.9, 30, 16));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, Player.class, CourtNpc.class));
        targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
                e -> e instanceof Enemy && !(e instanceof Creeper) && e.getMaxHealth() < 150));
    }

    @Override public void aiStep() {
        updateSwingTime();
        super.aiStep();
        if (level().isClientSide) {
            previousGesture = gesture;
            gesture = net.minecraft.util.Mth.approach(gesture, isTalking() ? 1 : 0, .12f);
        }
        if (level().isClientSide) return;
        if (home == null) setHome(blockPosition());
        if (tickCount % 60 == 0 && partner == null && chatWith == null && random.nextInt(5) == 0 && level().getNearestPlayer(this, 8) instanceof ServerPlayer p && !p.isSpectator() && hasLineOfSight(p) && br.akujo.bonds.Bonds.of(p).with(personaFor(p)).affection >= 45) { getLookControl().setLookAt(p); br.akujo.core.net.Anims.play(this, "wave"); }
        if (talkTicks > 0 && (--talkTicks == 0 || partner == null || partner.isRemoved() || distanceToSqr(partner) > 100)) stopTalking();
        if (tickCount % 100 == 0 && getHealth() < getMaxHealth()) heal(2);
        // Longe demais de casa (empurrões, portais, água): volta para o posto.
        if (followTicks > 0 && --followTicks == 0) leader = null;
        if (leader == null && tickCount % 200 == 0 && getTarget() == null && !isLeashed() && home.distSqr(blockPosition()) > 64 * 64 && level().isLoaded(home))
            teleportTo(home.getX() + 0.5, home.getY(), home.getZ() + 0.5);
    }

    public void setHome(BlockPos p) { home = p; restrictTo(p, 14); }

    @Override public boolean removeWhenFarAway(double d) { return false; }

    // Família e casamento

    public java.util.UUID owner() { return owner; }
    public void setFamily(java.util.UUID o, String name) { owner = o; given = name; setCustomName(Component.literal(name)); }

    @Override public String givenName() { return given; }
    @Override public String clanId() { return cast.family() ? br.akujo.core.Clan.values()[Math.floorMod(variant(), 5)].id : ""; }
    @Override public java.util.UUID spouse() { return spouse; }
    @Override public String spouseName() { return spouseName; }
    @Override public void setSpouse(ServerPlayer p) { spouse = p == null ? null : p.getUUID(); spouseName = p == null ? "" : p.getGameProfile().getName(); }
    @Override public void follow(ServerPlayer p, int ticks) {
        leader = ticks == 0 ? null : p.getUUID(); followTicks = Math.max(0, ticks);
        if (leader == null) setHome(home == null || home.distSqr(blockPosition()) > 32 * 32 ? blockPosition() : home); else clearRestriction();
    }
    @Override public boolean following() { return leader != null; }
    @Override public void settle() { setHome(blockPosition()); }

    @Override public String personaFor(ServerPlayer p) { return cast.family() && !p.getUUID().equals(owner) ? "kin_guest" : personaId(); }

    private class FollowGoal extends Goal {
        private int recalc;
        FollowGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        private Player who() { return leader == null ? null : level().getPlayerByUUID(leader); }
        @Override public boolean canUse() { Player p = who(); return p != null && !p.isSpectator() && distanceToSqr(p) > 12; }
        @Override public boolean canContinueToUse() { Player p = who(); return p != null && distanceToSqr(p) > 6; }
        @Override public void stop() { getNavigation().stop(); }
        @Override public void tick() {
            Player p = who();
            if (p == null) return;
            getLookControl().setLookAt(p, 20, 30);
            if (--recalc > 0) return;
            recalc = 8;
            if (distanceToSqr(p) > 22 * 22 && p.onGround()) { teleportTo(p.getX(), p.getY(), p.getZ()); getNavigation().stop(); }
            else getNavigation().moveTo(p, distanceToSqr(p) > 64 ? 1.35 : 1.0);
        }
    }

    // Conversa

    @Override public String personaId() {
        if (cast.named() || cast.family()) return cast.id();
        return cast.id() + "_" + variant();
    }

    @Override public String soulId() {
        if (!Swap.active(level())) return personaId();
        return switch (cast) { case REIRIN -> "keigetsu"; case KEIGETSU -> "reirin"; default -> personaId(); };
    }

    @Override public void startTalking(ServerPlayer p) {
        partner = p; talkTicks = 20 * 120;
        entityData.set(TALKING, true);
        getNavigation().stop();
    }

    @Override public void stopTalking() { partner = null; talkTicks = 0; entityData.set(TALKING, false); }

    @Override protected InteractionResult mobInteract(Player p, InteractionHand h) {
        if (h != InteractionHand.MAIN_HAND || !isAlive()) return super.mobInteract(p, h);
        if (p.getItemInHand(h).is(Items.LEAD) || p.getItemInHand(h).is(Items.NAME_TAG)) return InteractionResult.PASS;
        if (p instanceof ServerPlayer sp) {
            if (cast == Cast.MERCHANT) {
                if (customer == null) { setTradingPlayer(p); openTradingScreen(p, Component.translatable("entity.akujo_characters.merchant"), 1); }
                return InteractionResult.CONSUME;
            }
            if (partner != null && partner != p) sp.displayClientMessage(Component.translatable("msg.akujo.busy"), true);
            else Conversation.open(sp, this, this);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** De vez em quando, procura um conhecido por perto, chega junto e conversa um pouco. */
    private class ChatGoal extends Goal {
        private CourtNpc other;
        private int left;
        ChatGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        private boolean free(CourtNpc n) { return n.partner == null && n.customer == null && n.chatWith == null && n.leader == null && n.getTarget() == null; }
        @Override public boolean canUse() {
            if (random.nextInt(260) > 0 || !free(CourtNpc.this)) return false;
            var l = level().getEntitiesOfClass(CourtNpc.class, getBoundingBox().inflate(9, 3, 9), n -> n != CourtNpc.this && free(n));
            other = l.isEmpty() ? null : l.get(random.nextInt(l.size()));
            return other != null;
        }
        @Override public void start() { left = 260; chatWith = other; other.chatWith = CourtNpc.this; getNavigation().moveTo(other, .62); }
        @Override public boolean canContinueToUse() { return left > 0 && other.isAlive() && partner == null && other.partner == null && getTarget() == null && leader == null; }
        @Override public void stop() { if (other != null) other.chatWith = null; chatWith = null; other = null; }
        @Override public void tick() {
            left--;
            getLookControl().setLookAt(other, 30, 30); other.getLookControl().setLookAt(CourtNpc.this, 30, 30);
            if (distanceToSqr(other) < 5) { getNavigation().stop(); other.getNavigation().stop(); if (left % 80 == 40) br.akujo.core.net.Anims.play(left % 160 == 40 ? CourtNpc.this : other, "chat"); }
            else if (left % 20 == 0) { if (left < 180) left = 0; getNavigation().moveTo(other, .62); }
        }
    }

    private class TalkGoal extends Goal {
        TalkGoal() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP)); }
        @Override public boolean canUse() { return partner != null || customer != null; }
        @Override public void tick() {
            getNavigation().stop();
            getLookControl().setLookAt(partner != null ? partner : customer, 30, 30);
        }
    }

    // Moradores nunca morrem: um golpe do jogador só custa afeto.

    @Override public boolean hurt(DamageSource s, float amount) {
        if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(s, amount);
        if (level().isClientSide) return false;
        if (s.getEntity() instanceof ServerPlayer p) {
            if (s.getDirectEntity() == p && invulnerableTime <= 10) {
                invulnerableTime = 20;
                String line = Conversation.struck(p, this);
                if (line != null) p.sendSystemMessage(Component.literal("<").append(getDisplayName()).append("> " + line));
                level().broadcastDamageEvent(this, s);
            }
            return false;
        }
        if (s.getEntity() == null) return false;
        return super.hurt(s, Math.min(amount, Math.max(0, getHealth() - 1)));
    }

    @Override public void performRangedAttack(LivingEntity t, float f) {
        ItemStack bow = new ItemStack(ModItems.EXORCIST_BOW);
        var a = ProjectileUtil.getMobArrow(this, new ItemStack(Items.ARROW), f, bow);
        a.addTag(br.akujo.core.item.ExorcistBowItem.ARROW_TAG);
        double dx = t.getX() - getX(), dy = t.getY(0.33) - a.getY(), dz = t.getZ() - getZ();
        a.shoot(dx, dy + Math.sqrt(dx * dx + dz * dz) * 0.2, dz, 1.7f, 2);
        a.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;
        swing(InteractionHand.MAIN_HAND);
        playSound(SoundEvents.ARROW_SHOOT, 1, 1.2f);
        level().addFreshEntity(a);
    }

    // Comércio (mercador da corte)

    @Override public void setTradingPlayer(Player p) { customer = p; }
    @Override public Player getTradingPlayer() { return customer; }
    @Override public MerchantOffers getOffers() {
        long day = level().getDayTime() / 24000;
        if (offers == null || day != offersDay) {
            offersDay = day;
            offers = MerchantStock.create(random);
            if (level() instanceof net.minecraft.server.level.ServerLevel l) br.akujo.core.AkujoEvents.MERCHANT.invoker().add(l, blockPosition(), offers);
        }
        return offers;
    }
    @Override public void overrideOffers(MerchantOffers o) { offers = o; }
    @Override public void notifyTrade(MerchantOffer o) { o.increaseUses(); }
    @Override public void notifyTradeUpdated(ItemStack s) { }
    @Override public boolean isClientSide() { return level().isClientSide; }
    @Override public int getVillagerXp() { return 0; }
    @Override public void overrideXp(int x) { }
    @Override public boolean showProgressBar() { return false; }
    @Override public net.minecraft.sounds.SoundEvent getNotifyTradeSound() { return SoundEvents.VILLAGER_YES; }

    @Override public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        t.putInt("Variant", variant());
        if (owner != null) t.putUUID("Owner", owner);
        if (spouse != null) { t.putUUID("Spouse", spouse); t.putString("SpouseName", spouseName); }
        if (leader != null && followTicks == 0) t.putUUID("Leader", leader);
        t.putString("Given", given);
        if (home != null) t.put("Home", NbtUtils.writeBlockPos(home));
    }

    @Override public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.contains("Variant")) entityData.set(VARIANT, t.getInt("Variant"));
        given = t.getString("Given");
        if (t.hasUUID("Owner")) owner = t.getUUID("Owner");
        if (t.hasUUID("Spouse")) { spouse = t.getUUID("Spouse"); spouseName = t.getString("SpouseName"); }
        NbtUtils.readBlockPos(t, "Home").ifPresent(this::setHome);
        if (t.hasUUID("Leader")) { leader = t.getUUID("Leader"); clearRestriction(); }
    }
}
