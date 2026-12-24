package br.akujo.rpg;

import br.akujo.core.AkujoCore;
import br.akujo.core.Cultivator;
import br.akujo.core.ModAttributes;
import br.akujo.core.ModEffects;
import br.akujo.core.magic.Spells;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Esquiva e técnicas de vocação. */
final class Technique {
    static final int DODGE_COST = 6, DODGE_COOLDOWN = 22;
    private static final Map<UUID, Long> SAFE = new HashMap<>(), NEXT_DODGE = new HashMap<>(), NEXT_ART = new HashMap<>();

    static void init() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, src, n) -> !(e instanceof ServerPlayer p) || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || SAFE.getOrDefault(p.getUUID(), 0L) < p.level().getGameTime());
    }

    private static boolean pay(ServerPlayer p, int qi) {
        Cultivator c = Cultivator.of(p);
        if (p.isCreative()) return true;
        if (c.qi < qi) { p.displayClientMessage(Component.translatable("msg.akujo.no_qi").withColor(0x7FC8E8), true); return false; }
        c.qi -= qi; c.sync(p);
        return true;
    }

    /** Passo rápido na direção em que se anda; por um instante nada acerta o jogador. */
    static void dodge(ServerPlayer p, float side, float front) {
        long now = p.level().getGameTime();
        if (p.isSpectator() || p.isPassenger() || p.isSleeping() || now < NEXT_DODGE.getOrDefault(p.getUUID(), 0L) || !p.onGround() && !p.isInWater() || !pay(p, DODGE_COST)) return;
        NEXT_DODGE.put(p.getUUID(), now + DODGE_COOLDOWN);
        SAFE.put(p.getUUID(), now + 9);
        if (!Float.isFinite(side) || !Float.isFinite(front) || Math.abs(side) + Math.abs(front) < .1f) { side = 0; front = -1; }
        Vec3 d = new Vec3(side, 0, front).normalize().yRot(-p.getYRot() * (float) Math.PI / 180);
        push(p, d.scale(.95).add(0, .22, 0));
        br.akujo.core.net.Anims.play(p, "roll");
        ServerLevel l = p.serverLevel();
        l.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY() + .1, p.getZ(), 8, .25, .05, .25, .02);
        l.playSound(null, p.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, .4f, 1.7f);
    }

    private static void push(ServerPlayer p, Vec3 v) { p.setDeltaMovement(v); p.hurtMarked = true; p.fallDistance = 0; }

    static void use(ServerPlayer p) {
        RpgData d = RpgData.of(p);
        Vocation v = Vocation.byId(d.vocation);
        if (v == null || p.isSpectator()) return;
        long now = p.level().getGameTime(), next = NEXT_ART.getOrDefault(p.getUUID(), 0L);
        if (now < next && !p.isCreative()) { p.displayClientMessage(Component.translatable("msg.akujo.wait", (next - now + 19) / 20).withColor(0xC8B8A8), true); return; }
        if (!pay(p, v.cost)) return;
        NEXT_ART.put(p.getUUID(), now + v.cooldown);
        ServerLevel l = p.serverLevel();
        float power = (float) p.getAttributeValue(ModAttributes.SPELL_POWER);
        switch (v) {
            case BLADE -> { // corte relâmpago: avança e fere tudo no caminho
                Vec3 look = p.getLookAngle().multiply(1, 0, 1).normalize(), a = p.position().add(0, 1, 0);
                float dmg = (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.8f;
                SAFE.put(p.getUUID(), now + 8);
                for (LivingEntity e : foes(p, 7)) {
                    Vec3 to = e.position().add(0, e.getBbHeight() / 2, 0).subtract(a);
                    double along = to.dot(look);
                    if (along > -1 && along < 7 && to.subtract(look.scale(along)).horizontalDistance() < 1.6 + e.getBbWidth() / 2) { e.invulnerableTime = 0; e.hurt(p.damageSources().playerAttack(p), dmg); }
                }
                push(p, look.scale(1.75).add(0, .12, 0));
                for (int i = 0; i < 7; i++) { Vec3 q = a.add(look.scale(i)); l.sendParticles(ParticleTypes.SWEEP_ATTACK, q.x, q.y, q.z, 1, .1, .1, .1, 0); }
                sound(p, SoundEvents.PLAYER_ATTACK_SWEEP, .7f);
            }
            case ONMYOJI -> { // círculo de talismãs
                ring(l, p, 5, ParticleTypes.ENCHANT, 90); ring(l, p, 3, ParticleTypes.END_ROD, 24);
                for (LivingEntity e : foes(p, 5.5)) { e.hurt(p.damageSources().indirectMagic(p, p), (e.getType().is(AkujoCore.CURSED) ? 14 : 9) * power); e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2), p); e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80), p); }
                sound(p, SoundEvents.ILLUSIONER_CAST_SPELL, 1.2f);
            }
            case SHADOW -> { // passo de fumaça
                l.sendParticles(ParticleTypes.LARGE_SMOKE, p.getX(), p.getY() + 1, p.getZ(), 40, .5, .8, .5, .02);
                p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100, 0, false, false));
                p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 2, false, false));
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, 1, false, false));
                l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(20), m -> m.getTarget() == p).forEach(m -> m.setTarget(null));
                push(p, p.getLookAngle().multiply(1, 0, 1).normalize().scale(1.4).add(0, .2, 0));
                SAFE.put(p.getUUID(), now + 10);
                sound(p, SoundEvents.FIRE_EXTINGUISH, .7f);
            }
            case HEALER -> {
                ring(l, p, 6, ParticleTypes.HAPPY_VILLAGER, 60);
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(7), e -> e == p || !Spells.isFoe(p, e) && !(e instanceof net.minecraft.world.entity.monster.Enemy))) {
                    e.heal(7 * power); e.removeEffect(ModEffects.KODOKU); e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 0), p);
                    l.sendParticles(ParticleTypes.HEART, e.getX(), e.getY() + e.getBbHeight(), e.getZ(), 3, .3, .2, .3, 0);
                }
                sound(p, SoundEvents.AMETHYST_BLOCK_CHIME, .8f);
            }
            case GUARDIAN -> {
                p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 1)); p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 200, 1));
                for (LivingEntity e : foes(p, 5)) { Vec3 q = e.position().subtract(p.position()).multiply(1, 0, 1).normalize(); e.push(q.x * .9, .4, q.z * .9); e.hurtMarked = true; e.hurt(p.damageSources().playerAttack(p), 4 * power); if (e instanceof net.minecraft.world.entity.Mob m) m.setTarget(p); }
                ring(l, p, 4, ParticleTypes.CLOUD, 50);
                sound(p, SoundEvents.ANVIL_LAND, .6f);
            }
        }
        br.akujo.core.net.Anims.play(p, v.id());
        RpgPackets.cooldown(p, p.isCreative() ? 0 : v.cooldown);
    }

    private static List<LivingEntity> foes(ServerPlayer p, double r) { return p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(r), e -> e != p && Spells.isFoe(p, e)); }
    private static void ring(ServerLevel l, ServerPlayer p, double r, ParticleOptions o, int n) { for (int i = 0; i < n; i++) { double a = Math.PI * 2 * i / n; l.sendParticles(o, p.getX() + Math.cos(a) * r, p.getY() + .2, p.getZ() + Math.sin(a) * r, 1, 0, .1, 0, 0); } }
    private static void sound(ServerPlayer p, net.minecraft.sounds.SoundEvent s, float pitch) { p.level().playSound(null, p.blockPosition(), s, SoundSource.PLAYERS, 1, pitch); }
    private Technique() {}
}
