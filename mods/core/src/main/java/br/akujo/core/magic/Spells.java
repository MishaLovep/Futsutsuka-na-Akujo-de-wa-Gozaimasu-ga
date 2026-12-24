package br.akujo.core.magic;

import br.akujo.core.AkujoCore;
import br.akujo.core.Clan;
import br.akujo.core.Cultivator;
import br.akujo.core.ModAttributes;
import br.akujo.core.ModEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** As artes taoístas, agrupadas por clã/elemento. */
public final class Spells {
    private static final Map<String, Spell> ALL = new LinkedHashMap<>();

    static {
        // Fogo: clã Shu
        add("crimson_flame", Clan.SHU, 10, 12, (p, pow) -> { bolt(p, "shu", 0, pow * 6); sound(p, SoundEvents.BLAZE_SHOOT, 1.3f); return true; });
        add("phoenix_burst", Clan.SHU, 30, 160, Spells::phoenix);
        add("messenger_flame", Clan.SHU, 15, 200, Spells::messenger);
        // Terra: clã Kou
        add("earth_guard", Clan.KOU, 22, 400, (p, pow) -> {
            p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 400, Math.min(4, Math.round(pow))));
            p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0));
            ring(p, Clan.KOU, 1.6); sound(p, SoundEvents.STONE_PLACE, 0.6f); return true;
        });
        add("seismic_pulse", Clan.KOU, 24, 140, (p, pow) -> {
            for (LivingEntity e : foes(p, 6)) {
                e.hurt(p.damageSources().indirectMagic(p, p), 5 * pow);
                Vec3 d = e.position().subtract(p.position()).normalize();
                e.push(d.x * 0.7, 0.65, d.z * 0.7); e.hurtMarked = true;
            }
            for (int r = 2; r <= 6; r += 2) ring(p, Clan.KOU, r);
            sound(p, SoundEvents.GENERIC_EXPLODE.value(), 0.6f); return true;
        });
        // Metal: clã Kin
        add("golden_blades", Clan.KIN, 18, 50, (p, pow) -> {
            for (int i = -2; i <= 2; i++) bolt(p, "kin", i * 7, pow * 4);
            sound(p, SoundEvents.TRIDENT_THROW.value(), 1.5f); return true;
        });
        add("resonance", Clan.KIN, 25, 500, (p, pow) -> {
            for (LivingEntity e : allies(p, 8)) {
                e.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 300, 0));
                e.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 300, 1));
            }
            ring(p, Clan.KIN, 3); sound(p, SoundEvents.BELL_RESONATE, 1.2f); return true;
        });
        // Madeira: clã Ran
        add("spring_breeze", Clan.RAN, 25, 200, Spells::spring);
        add("binding_roots", Clan.RAN, 18, 140, (p, pow) -> {
            List<LivingEntity> t = foes(p, 7);
            for (LivingEntity e : t) {
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 90, 5), p);
                e.hurt(p.damageSources().indirectMagic(p, p), 2 * pow);
                burst(p.serverLevel(), dust(Clan.RAN, 1.2f), e.position().add(0, 0.3, 0), 20, 0.4);
            }
            sound(p, SoundEvents.ROOTS_PLACE, 0.7f); return !t.isEmpty();
        });
        // Água: clã Gen
        add("water_step", Clan.GEN, 12, 40, (p, pow) -> {
            Vec3 v = p.getLookAngle();
            p.setDeltaMovement(v.x * 1.7, Math.max(0.25, v.y * 0.9), v.z * 1.7);
            p.hurtMarked = true; p.fallDistance = 0;
            p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, false, false));
            burst(p.serverLevel(), ParticleTypes.SPLASH, p.position(), 40, 0.4);
            sound(p, SoundEvents.PLAYER_SPLASH, 1.4f); return true;
        });
        add("ice_mirror", Clan.GEN, 24, 180, (p, pow) -> {
            for (LivingEntity e : foes(p, 7)) {
                e.setTicksFrozen(e.getTicksRequiredToFreeze() + 160);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 2), p);
                e.hurt(p.damageSources().indirectMagic(p, p), 4 * pow);
                burst(p.serverLevel(), ParticleTypes.SNOWFLAKE, e.position().add(0, 1, 0), 25, 0.4);
            }
            ring(p, Clan.GEN, 4); sound(p, SoundEvents.GLASS_BREAK, 0.8f); return true;
        });
        // Artes sem clã
        add("purification", null, 20, 200, (p, pow) -> {
            for (LivingEntity e : allies(p, 6)) {
                ModEffects.purify(e);
                e.addEffect(new MobEffectInstance(ModEffects.PURITY, 100, 0));
                burst(p.serverLevel(), ParticleTypes.END_ROD, e.position().add(0, 1, 0), 15, 0.4);
            }
            sound(p, SoundEvents.AMETHYST_BLOCK_CHIME, 0.9f); return true;
        });
        add("butterfly_rat_swap", null, 45, 600, Spells::swap);
    }

    private static void add(String id, Clan c, int cost, int cd, Spell.Action a) { ALL.put(id, new Spell(id, c, cost, cd, a)); }

    public static Spell get(String id) { return ALL.get(id); }
    public static Collection<Spell> all() { return ALL.values(); }

    /** Lança uma arte já aprendida, cobrando qi e recarga. */
    public static void tryCast(ServerPlayer p, String id) {
        Spell s = get(id);
        Cultivator c = Cultivator.of(p);
        if (s == null || !c.spells.contains(id) || p.isSpectator() || !p.isAlive()) return;
        long now = p.level().getGameTime();
        long ready = c.cooldowns.getOrDefault(id, 0L);
        if (now < ready) {
            p.displayClientMessage(Component.translatable("msg.akujo.cooldown", String.format("%.1f", (ready - now) / 20f)), true);
            return;
        }
        float cost = c.costOf(s);
        if (!p.isCreative() && c.qi < cost) {
            p.displayClientMessage(Component.translatable("msg.akujo.no_qi"), true);
            return;
        }
        if (!s.action.cast(p, (float) p.getAttributeValue(ModAttributes.SPELL_POWER))) {
            p.displayClientMessage(Component.translatable("msg.akujo.no_target"), true);
            return;
        }
        br.akujo.core.net.Anims.play(p, "cast");
        if (!p.isCreative()) c.qi -= cost;
        c.cooldowns.put(id, now + s.cooldown);
        c.sync(p);
    }

    private static boolean phoenix(ServerPlayer p, float pow) {
        for (LivingEntity e : foes(p, 6)) {
            e.hurt(p.damageSources().indirectMagic(p, p), 8 * pow);
            e.igniteForSeconds(5);
        }
        ServerLevel l = p.serverLevel();
        for (int i = 0; i < 120; i++) {
            double a = i * 0.35, r = i / 20.0;
            l.sendParticles(ParticleTypes.FLAME, p.getX() + Math.cos(a) * r, p.getY() + 0.3 + i / 70.0, p.getZ() + Math.sin(a) * r, 1, 0, 0.02, 0, 0.01);
        }
        ring(p, Clan.SHU, 4);
        sound(p, SoundEvents.FIRECHARGE_USE, 0.7f);
        return true;
    }

    /** Chama mensageira: na obra o fogo leva vozes; aqui ela revela seres vivos próximos. */
    private static boolean messenger(ServerPlayer p, float pow) {
        List<LivingEntity> near = p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(48), e -> e != p);
        near.forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 240, 0, false, false)));
        burst(p.serverLevel(), ParticleTypes.SOUL_FIRE_FLAME, p.getEyePosition().add(p.getLookAngle()), 25, 0.15);
        p.displayClientMessage(Component.translatable("msg.akujo.messenger", near.size()), true);
        sound(p, SoundEvents.FIRE_AMBIENT, 1.2f);
        return true;
    }

    private static boolean spring(ServerPlayer p, float pow) {
        for (LivingEntity e : allies(p, 6)) {
            e.heal(5 * pow);
            burst(p.serverLevel(), ParticleTypes.HAPPY_VILLAGER, e.position().add(0, 1, 0), 10, 0.4);
        }
        ServerLevel l = p.serverLevel();
        for (BlockPos b : BlockPos.betweenClosed(p.blockPosition().offset(-4, -1, -4), p.blockPosition().offset(4, 1, 4))) {
            var st = l.getBlockState(b);
            if (st.getBlock() instanceof CropBlock crop && ((BonemealableBlock) crop).isValidBonemealTarget(l, b, st)) crop.growCrops(l, b.immutable(), st);
        }
        ring(p, Clan.RAN, 3);
        burst(l, ParticleTypes.CHERRY_LEAVES, p.position().add(0, 2.5, 0), 40, 2);
        sound(p, SoundEvents.FLOWERING_AZALEA_PLACE, 1f);
        return true;
    }

    /** Troca Borboleta-Rato: troca posição, olhar e proporção de vida com o alvo. */
    private static boolean swap(ServerPlayer p, float pow) {
        LivingEntity t = target(p, 24);
        if (t == null || t instanceof Player pl && (!p.canHarmPlayer(pl))
                || t.getType().is(AkujoCore.SWAP_IMMUNE)) return false;
        Vec3 a = p.position(), b = t.position();
        float ay = p.getYRot(), ap = p.getXRot(), by = t.getYRot(), bp = t.getXRot();
        float ha = p.getHealth() / p.getMaxHealth(), hb = t.getHealth() / t.getMaxHealth();
        ServerLevel l = p.serverLevel();
        for (Vec3 v : List.of(a, b)) {
            burst(l, dust(0xFF9AD5, 0xC79BFF, 1.4f), v.add(0, 1, 0), 45, 0.6);
            burst(l, ParticleTypes.CHERRY_LEAVES, v.add(0, 1.6, 0), 20, 0.7);
        }
        if (p.isPassenger()) p.stopRiding();
        if (t.isPassenger()) t.stopRiding();
        t.teleportTo(a.x, a.y, a.z);
        t.setYRot(ay); t.setXRot(ap);
        p.connection.teleport(b.x, b.y, b.z, by, bp);
        p.setHealth(Math.max(1, hb * p.getMaxHealth()));
        t.setHealth(Math.max(1, ha * t.getMaxHealth()));
        sound(p, SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.2f);
        return true;
    }

    // Utilidades

    public static LivingEntity target(ServerPlayer p, double range) {
        Vec3 from = p.getEyePosition(), dir = p.getLookAngle().scale(range), to = from.add(dir);
        double block = p.pick(range, 1, false).getLocation().distanceToSqr(from);
        EntityHitResult h = ProjectileUtil.getEntityHitResult(p, from, to, p.getBoundingBox().expandTowards(dir).inflate(1),
                e -> e instanceof LivingEntity && e.isPickable() && !e.isSpectator(), Math.min(range * range, block + 1));
        return h == null ? null : (LivingEntity) h.getEntity();
    }

    /** Alvos hostis ou que já estão brigando com o jogador; nunca atinge aliados, animais mansos ou moradores. */
    public static List<LivingEntity> foes(ServerPlayer p, double r) {
        return p.level().getEntitiesOfClass(LivingEntity.class, new AABB(p.blockPosition()).inflate(r), e -> isFoe(p, e) && e.distanceTo(p) <= r + 1);
    }

    public static boolean isFoe(ServerPlayer p, LivingEntity e) {
        if (e == p || !e.isAlive() || e.isAlliedTo(p)) return false;
        if (e instanceof TamableAnimal t && t.isOwnedBy(p)) return false;
        return e instanceof net.minecraft.world.entity.monster.Enemy
                || e == p.getLastHurtMob() || e == p.getLastHurtByMob()
                || e instanceof net.minecraft.world.entity.Mob m && m.getTarget() == p;
    }

    private static List<LivingEntity> allies(ServerPlayer p, double r) {
        return p.level().getEntitiesOfClass(LivingEntity.class, new AABB(p.blockPosition()).inflate(r),
                e -> e == p || e instanceof Player || e instanceof TamableAnimal t && t.isOwnedBy(p) || e.getType().is(AkujoCore.COURT));
    }

    private static void bolt(ServerPlayer p, String kind, float yaw, float damage) {
        SpiritBolt b = new SpiritBolt(p.level(), p, kind, damage);
        b.shootFromRotation(p, p.getXRot(), p.getYRot() + yaw, 0, 1.9f, 0.3f);
        p.level().addFreshEntity(b);
    }

    public static ParticleOptions dust(Clan c, float size) { return dust(c.color, c.dark, size); }

    public static ParticleOptions dust(int from, int to, float size) { return new DustColorTransitionOptions(vec(from), vec(to), size); }

    private static Vector3f vec(int c) { return new Vector3f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f); }

    public static void burst(ServerLevel l, ParticleOptions o, Vec3 v, int n, double spread) {
        l.sendParticles(o, v.x, v.y, v.z, n, spread, spread, spread, 0.03);
    }

    private static void ring(ServerPlayer p, Clan c, double r) {
        int n = (int) (r * 14);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            p.serverLevel().sendParticles(dust(c, 1.5f), p.getX() + Math.cos(a) * r, p.getY() + 0.2, p.getZ() + Math.sin(a) * r, 1, 0, 0.05, 0, 0);
        }
    }

    private static void sound(ServerPlayer p, SoundEvent s, float pitch) {
        p.level().playSound(null, p.blockPosition(), s, SoundSource.PLAYERS, 0.9f, pitch);
    }

    private Spells() {}
}
