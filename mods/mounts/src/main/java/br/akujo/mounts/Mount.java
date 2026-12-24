package br.akujo.mounts;

import br.akujo.core.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/** Montaria lendária: doma-se como um cavalo, com a comida preferida, e cada uma ajuda quem a monta de um jeito. */
public class Mount extends AbstractHorse {
    public enum Kind {
        UNICORN("unicorn", 30, .3, .75, MobEffects.REGENERATION, ParticleTypes.END_ROD), KIRIN("kirin", 36, .31, .8, MobEffects.LUCK, ParticleTypes.WAX_ON), EMBER_STEED("ember_steed", 32, .33, .7, MobEffects.FIRE_RESISTANCE, ParticleTypes.FLAME),
        SNOW_WOLF("wolf_howl", 34, .34, .85, MobEffects.DAMAGE_BOOST, ParticleTypes.SNOWFLAKE), MOSS_STAG("stag", 28, .32, 1.05, MobEffects.JUMP, ParticleTypes.CHERRY_LEAVES), CELESTIAL_CRANE("crane", 26, .24, .5, MobEffects.SLOW_FALLING, ParticleTypes.CLOUD);

        final String voice;
        final double health, speed, jump;
        final net.minecraft.core.Holder<MobEffect> gift;
        final ParticleOptions trail;
        Kind(String v, double h, double s, double j, net.minecraft.core.Holder<MobEffect> g, ParticleOptions t) { voice = v; health = h; speed = s; jump = j; gift = g; trail = t; }
        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
        public boolean flies() { return this == CELESTIAL_CRANE; }
    }

    public final Kind kind;
    private float previousFlight, flight;

    public float flight(float dt) {
        return net.minecraft.util.Mth.lerp(dt, previousFlight, flight);
    }

    public Mount(EntityType<? extends Mount> t, Level l, Kind k) { super(t, l); kind = k; if (k == Kind.EMBER_STEED) { setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.LAVA, 0); } }

    public static AttributeSupplier.Builder attributes(Kind k) {
        return createBaseHorseAttributes().add(Attributes.MAX_HEALTH, k.health).add(Attributes.MOVEMENT_SPEED, k.speed).add(Attributes.JUMP_STRENGTH, k.jump).add(Attributes.STEP_HEIGHT, k == Kind.MOSS_STAG ? 2.1 : 1.1).add(Attributes.SAFE_FALL_DISTANCE, 12).add(Attributes.FALL_DAMAGE_MULTIPLIER, .3);
    }

    @Override protected void randomizeAttributes(RandomSource r) {
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(kind.health + r.nextInt(9) - 4);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(kind.speed * (.93 + r.nextDouble() * .16));
        getAttribute(Attributes.JUMP_STRENGTH).setBaseValue(kind.jump * (.94 + r.nextDouble() * .14));
    }

    @Override public boolean isFood(ItemStack s) { return s.is(AkujoMounts.food(kind)); }

    @Override protected boolean handleEating(Player p, ItemStack s) {
        if (!isFood(s)) return false;
        boolean did = getHealth() < getMaxHealth();
        heal(6);
        if (isBaby()) { ageUp(120); did = true; }
        if (!isTamed()) { modifyTemper(14); did = true; }
        else if (getAge() == 0 && !isInLove()) { setInLove(p); did = true; }
        if (level().isClientSide) level().addParticle(ParticleTypes.HAPPY_VILLAGER, getRandomX(1), getRandomY() + .5, getRandomZ(1), 0, 0, 0);
        else if (did) playSound(net.minecraft.sounds.SoundEvents.HORSE_EAT, 1, 1);
        return did;
    }

    @Override public InteractionResult mobInteract(Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h);
        if (!isVehicle() && !(isTamed() && p.isSecondaryUseActive()) && !s.isEmpty()) {
            if (isFood(s)) return fedFood(p, s);
            if (!isTamed()) { makeMad(); return InteractionResult.sidedSuccess(level().isClientSide); }
        }
        return super.mobInteract(p, h);
    }

    @Override public boolean canMate(net.minecraft.world.entity.animal.Animal o) { return o != this && o instanceof Mount m && m.kind == kind && canParent() && m.canParent(); }
    @Override public AgeableMob getBreedOffspring(ServerLevel l, AgeableMob o) { return (AgeableMob) getType().create(l); }

    @Override public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            previousFlight = flight;
            flight = net.minecraft.util.Mth.approach(flight, airborne() ? 1 : 0, .14f);
            if (getDeltaMovement().horizontalDistanceSqr() > .01 && random.nextInt(2) == 0 || random.nextInt(24) == 0) level().addParticle(kind.trail, getRandomX(.8), getY() + (kind == Kind.EMBER_STEED ? random.nextDouble() * .4 : random.nextDouble() * 1.4), getRandomZ(.8), 0, .01, 0);
        } else if (tickCount % 40 == 0 && getFirstPassenger() instanceof Player p && isTamed()) {
            p.addEffect(new MobEffectInstance(kind.gift, kind.gift == MobEffects.REGENERATION ? 60 : 100, 0, true, false, true));
            if (kind == Kind.SNOW_WOLF) p.setTicksFrozen(0);
        }
        if (kind.flies()) {
            fallDistance = 0;
            if (!onGround() && getDeltaMovement().y < 0 && getControllingPassenger() == null) setDeltaMovement(getDeltaMovement().multiply(1, .6, 1));
        }
    }

    // ---------- Voo: a montaria segue o olhar; olhar para cima levanta voo, para baixo pousa

    public boolean airborne() { return kind.flies() && !onGround() && !isInWater(); }

    @Override protected Vec3 getRiddenInput(Player p, Vec3 v) {
        if (!kind.flies()) return super.getRiddenInput(p, v);
        float f = p.zza;
        if (onGround() && !(f > 0 && p.getXRot() < -12)) return super.getRiddenInput(p, v);
        double up = f > 0 ? -Math.sin(Math.toRadians(p.getXRot())) : 0;
        return new Vec3(p.xxa * .4, f > 0 ? up * 1.25 : 0, f <= 0 ? f * .25 : f * Math.max(.35, Math.cos(Math.toRadians(p.getXRot()))));
    }

    @Override public void travel(Vec3 v) {
        if (kind.flies() && getControllingPassenger() instanceof Player && (!onGround() || v.y > .05) && !isInWater()) {
            if (isControlledByLocalInstance()) {
                moveRelative(.085f, v);
                if (v.y != 0) setDeltaMovement(getDeltaMovement().add(0, v.y * .035, 0));
                move(MoverType.SELF, getDeltaMovement());
                setDeltaMovement(getDeltaMovement().scale(.9).add(0, v.lengthSqr() < .01 ? -.012 : 0, 0));
            }
            calculateEntityAnimation(false);
            return;
        }
        super.travel(v);
    }

    @Override public boolean canJump() { return !kind.flies() && super.canJump(); }
    @Override protected void checkFallDamage(double y, boolean g, net.minecraft.world.level.block.state.BlockState s, BlockPos p) { if (!kind.flies()) super.checkFallDamage(y, g, s, p); }
    @Override public boolean canStandOnFluid(FluidState f) { return kind == Kind.EMBER_STEED && f.is(FluidTags.LAVA); }
    @Override public boolean fireImmune() { return kind == Kind.EMBER_STEED || super.fireImmune(); }
    @Override public boolean canFreeze() { return kind != Kind.SNOW_WOLF && super.canFreeze(); }

    @Override protected SoundEvent getAmbientSound() { return ModSounds.get(kind == Kind.SNOW_WOLF && random.nextInt(3) > 0 ? "wolf_growl" : kind.voice); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get(kind.voice); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.get(kind.voice); }
    @Override protected SoundEvent getAngrySound() { return ModSounds.get(kind.voice); }
    @Override public int getAmbientSoundInterval() { return 700; }
    @Override public float getVoicePitch() { return isBaby() ? 1.5f : .94f + random.nextFloat() * .14f; }
}
