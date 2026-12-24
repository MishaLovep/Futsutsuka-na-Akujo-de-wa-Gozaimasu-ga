package br.akujo.duel;

import br.akujo.core.AkujoCore;
import br.akujo.core.ModSounds;
import br.akujo.core.magic.SpiritBolt;
import br.akujo.core.net.Anims;
import br.akujo.core.net.Fx;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** Arte do duelo: vigor, esquiva, guarda, golpe carregado, postura e golpe crítico. Tudo decidido no servidor. */
public final class Duel implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_duel", p); }
    public static final float MAX = 100;
    /** Ticks de guarda em que o golpe é aparado por inteiro, e ticks da esquiva em que nada acerta. */
    public static final int PARRY = 7, SAFE = 9;

    /** O que o cliente precisa mostrar. */
    public record Status(float vigor, boolean guard, int cue) implements CustomPacketPayload {
        public static final Type<Status> TYPE = new Type<>(id("status"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Status> CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, Status::vigor, ByteBufCodecs.BOOL, Status::guard, ByteBufCodecs.VAR_INT, Status::cue, Status::new);
        @Override public Type<Status> type() { return TYPE; }
    }
    /** O que o jogador quer fazer: "guard", "open", "charge", "release" ou "drop". */
    public record Intent(String kind) implements CustomPacketPayload {
        public static final Type<Intent> TYPE = new Type<>(id("intent"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Intent> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(16), Intent::kind, Intent::new);
        @Override public Type<Intent> type() { return TYPE; }
    }

    private static final class Fighter { float vigor = MAX, sent = -1; int rest, guard = -1, charge = -1; long safe, dodge, riposte, dodged; boolean weak, heavy, sentGuard; int cue; }
    private static final class Stance { float v; long hit, open; }
    private static final Map<UUID, Fighter> FIGHTERS = new HashMap<>();
    private static final Map<LivingEntity, Stance> STANCES = new WeakHashMap<>();
    private static Fighter of(Player p) { return FIGHTERS.computeIfAbsent(p.getUUID(), k -> new Fighter()); }

    public static final Item GOURD = Registry.register(BuiltInRegistries.ITEM, id("spirit_gourd"), new GourdItem(new Item.Properties().durability(5).fireResistant().rarity(Rarity.RARE)));

    /** Cabaça de orvalho: cinco goles, que voltam ao dormir, ao vencer um chefe e ao entrar no domínio de um guardião. */
    public static class GourdItem extends Item {
        GourdItem(Properties p) { super(p); }
        @Override public int getUseDuration(ItemStack s, LivingEntity e) { return 26; }
        @Override public UseAnim getUseAnimation(ItemStack s) { return UseAnim.DRINK; }
        @Override public net.minecraft.world.InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level l, Player p, net.minecraft.world.InteractionHand h) {
            ItemStack s = p.getItemInHand(h);
            if (s.getDamageValue() >= s.getMaxDamage()) { p.displayClientMessage(Component.translatable("msg.akujo.gourd_empty").withColor(0xC8B8A8), true); return net.minecraft.world.InteractionResultHolder.fail(s); }
            return ItemUtils.startUsingInstantly(l, p, h);
        }
        @Override public ItemStack finishUsingItem(ItemStack s, net.minecraft.world.level.Level l, LivingEntity e) {
            if (!l.isClientSide) {
                if (!(e instanceof Player p && p.hasInfiniteMaterials())) s.setDamageValue(Math.min(s.getMaxDamage(), s.getDamageValue() + 1));
                e.heal(10); if (e instanceof Player p) { Fighter f = of(p); f.vigor = Math.min(MAX, f.vigor + 40); }
                Fx.attach(e, Fx.PILLAR, Vec3.ZERO, 0x7CF0B8, .5, 18); l.playSound(null, e.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1, 1.4f);
            }
            return s;
        }
        @Override public boolean isEnchantable(ItemStack s) { return false; }
        @Override public boolean isValidRepairItem(ItemStack s, ItemStack r) { return false; }
        @Override public int getBarColor(ItemStack s) { return 0x6FE8B4; }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, java.util.List<Component> t, TooltipFlag f) {
            t.add(Component.translatable("tooltip.akujo.gourd", s.getMaxDamage() - s.getDamageValue(), s.getMaxDamage()).withColor(0x8FE8C0)); t.add(Component.translatable("tooltip.akujo.gourd2").withColor(0xA89AA8));
        }
    }

    /** Enche as cabaças, o vigor e limpa o fogo do corpo. */
    public static void rest(ServerPlayer p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) { ItemStack s = p.getInventory().getItem(i); if (s.is(GOURD)) s.setDamageValue(0); }
        of(p).vigor = MAX;
    }

    @Override public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(Status.TYPE, Status.CODEC); PayloadTypeRegistry.playC2S().register(Intent.TYPE, Intent.CODEC);
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT).register(e -> e.accept(GOURD));
        ServerPlayNetworking.registerGlobalReceiver(Intent.TYPE, (i, c) -> intent(c.player(), i.kind()));
        ServerPlayConnectionEvents.DISCONNECT.register((h, s) -> FIGHTERS.remove(h.player.getUUID()));
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> { FIGHTERS.clear(); STANCES.clear(); });
        ServerTickEvents.END_SERVER_TICK.register(s -> { for (ServerPlayer p : s.getPlayerList().getPlayers()) tick(p); if (s.getTickCount() % 2 == 0) stances(); });
        EntitySleepEvents.STOP_SLEEPING.register((e, pos) -> { if (e instanceof ServerPlayer p && p.level().isDay()) rest(p); });
        AttackEntityCallback.EVENT.register((p, l, h, e, r) -> {
            if (l.isClientSide || p.isSpectator() || !(e instanceof LivingEntity)) return InteractionResult.PASS;
            Fighter f = of(p); f.weak = f.vigor <= 0 && !p.isCreative(); stopGuard(p, f);
            spend(p, f, cost(p.getMainHandItem()));
            return InteractionResult.PASS;
        });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, src, n) -> !(e instanceof ServerPlayer p) || src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || !avoids(p, src, n));
    }

    private static float cost(ItemStack s) { return s.getItem() instanceof AxeItem || s.getItem() instanceof MaceItem ? 17 : s.getItem() instanceof SwordItem || s.getItem() instanceof TridentItem ? 11 : 7; }
    private static void spend(Player p, Fighter f, float n) { if (p.isCreative()) return; f.vigor = Math.max(-12, f.vigor - n); f.rest = 17; }
    private static void sound(Entity e, SoundEvent s, float v, float pitch) { e.level().playSound(null, e.getX(), e.getY(), e.getZ(), s, SoundSource.PLAYERS, v, pitch); }

    private static final ResourceLocation SLOW = id("stance");
    private static void slow(Player p, double k) {
        var a = p.getAttribute(Attributes.MOVEMENT_SPEED); if (a == null) return;
        a.removeModifier(SLOW); if (k != 0) a.addTransientModifier(new AttributeModifier(SLOW, k, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    private static void stopGuard(Player p, Fighter f) { if (f.guard >= 0) { f.guard = -1; slow(p, 0); Anims.play(p, "none"); } }

    private static void intent(ServerPlayer p, String k) {
        Fighter f = of(p); if (p.isSpectator() || !p.isAlive()) return;
        switch (k) {
            case "guard" -> { if (f.guard < 0 && f.vigor > 0 && f.charge < 0 && !p.isUsingItem() && !p.isPassenger()) { f.guard = 0; slow(p, -.45); Anims.play(p, "guard"); } }
            case "open" -> stopGuard(p, f);
            case "charge" -> { if (f.charge < 0 && f.vigor > 0 && !p.isUsingItem() && !p.isPassenger()) { stopGuard(p, f); f.charge = 0; slow(p, -.5); Anims.play(p, "charge"); sound(p, SoundEvents.TRIDENT_RETURN, .5f, .6f); } }
            case "drop" -> { if (f.charge >= 0) { f.charge = -1; slow(p, 0); Anims.play(p, "none"); } }
            case "release" -> { if (f.charge >= 0) { int c = f.charge; f.charge = -1; slow(p, 0); if (c < 7) Anims.play(p, "none"); else heavy(p, f, c); } }
            default -> { }
        }
    }

    /** Golpe carregado: avança um passo e corta tudo à frente. Pesa muito na postura. */
    private static void heavy(ServerPlayer p, Fighter f, int charge) {
        boolean full = charge >= 18; Vec3 look = Vec3.directionFromRotation(p.getXRot() * .5f, p.getYRot()), flat = look.multiply(1, 0, 1).normalize();
        boolean weak = f.vigor <= 0 && !p.isCreative(); spend(p, f, full ? 30 : 24);
        p.setDeltaMovement(flat.scale(p.onGround() ? .75 : .3).add(0, p.getDeltaMovement().y, 0)); p.hurtMarked = true;
        Anims.play(p, "heavy"); sound(p, ModSounds.get("whoosh"), 1.2f, full ? .7f : .95f);
        int color = br.akujo.core.Clan.byId(br.akujo.core.Cultivator.of(p).clan) instanceof br.akujo.core.Clan c ? c.color : 0xFFE0A8;
        Vec3 at = p.position().add(0, 1.1, 0).add(flat.scale(.6));
        Fx.send(p.level(), Fx.SLASH, at, look, color, full ? 4.2 : 3.4, 13, -35 + p.getRandom().nextInt(20)); if (full) Fx.send(p.level(), Fx.SLASH, at, look, 0xFFFFFF, 3.4, 11, 30);
        float dmg = (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE) * (full ? 2.3f : 1.7f) * (weak ? .5f : 1); boolean hit = false; f.weak = false; f.heavy = true;
        for (LivingEntity e : p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(4.6), x -> x != p && x.isAlive() && x.isAttackable() && !x.isAlliedTo(p) && !x.getType().is(AkujoCore.COURT) && !(x instanceof net.minecraft.world.entity.TamableAnimal t && t.isTame()) && !(x instanceof net.minecraft.world.entity.animal.horse.AbstractHorse h && h.isTamed()))) {
            if (e instanceof Player o && !p.canHarmPlayer(o)) continue;
            Vec3 d = e.position().subtract(p.position()); double reach = 3.9 + e.getBbWidth() / 2;
            if (d.horizontalDistance() > reach || Math.abs(d.y) > 3.2 + e.getBbHeight() || d.horizontalDistance() > e.getBbWidth() / 2 + .6 && d.multiply(1, 0, 1).normalize().dot(flat) < .25 || !p.hasLineOfSight(e)) continue;
            e.invulnerableTime = 0;
            if (e.hurt(p.damageSources().playerAttack(p), dmg)) { hit = true; p.setLastHurtMob(e); e.knockback(.5, -flat.x, -flat.z); p.getMainHandItem().hurtAndBreak(1, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND); }
        }
        f.heavy = false;
        if (hit) { sound(p, SoundEvents.PLAYER_ATTACK_CRIT, 1, .7f); Fx.shake(p.level(), p.position(), full ? 1.1 : .6, 1); }
    }

    /** Esquiva na direção em que se anda. Quem desvia no último instante ganha fôlego e um contra-ataque mais forte. */
    public static void dodge(ServerPlayer p, float side, float front) {
        long now = p.level().getGameTime(); Fighter f = of(p);
        if (p.isSpectator() || p.isPassenger() || p.isSleeping() || now < f.dodge || !p.onGround() && !p.isInWater() || f.vigor <= 0 && !p.isCreative()) return;
        stopGuard(p, f); if (f.charge >= 0) { f.charge = -1; slow(p, 0); }
        if (p.isUsingItem()) p.stopUsingItem();
        spend(p, f, 21); f.dodge = now + 15; f.safe = now + SAFE; f.dodged = now;
        if (!Float.isFinite(side) || !Float.isFinite(front) || Math.abs(side) + Math.abs(front) < .1f) { side = 0; front = -1; }
        Vec3 d = new Vec3(side, 0, front).normalize().yRot(-p.getYRot() * (float) Math.PI / 180);
        p.setDeltaMovement(d.scale(.98).add(0, .2, 0)); p.hurtMarked = true; p.fallDistance = 0;
        Anims.play(p, "roll"); ((ServerLevel) p.level()).sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, p.getX(), p.getY() + .1, p.getZ(), 8, .25, .05, .25, .02);
        sound(p, SoundEvents.PLAYER_ATTACK_SWEEP, .4f, 1.7f);
    }

    private static boolean facing(Player p, DamageSource s) {
        Vec3 o = s.getSourcePosition(); if (o == null) return false;
        Vec3 d = o.subtract(p.position()).multiply(1, 0, 1); return d.lengthSqr() < .3 || d.normalize().dot(Vec3.directionFromRotation(0, p.getYRot())) > .1;
    }

    /** O golpe nem encosta: esquivado ou aparado. */
    private static boolean avoids(ServerPlayer p, DamageSource s, float n) {
        Fighter f = of(p); long now = p.level().getGameTime();
        if (now < f.safe && s.getEntity() != null) {
            if (now - f.dodged <= 6 && f.riposte < now) { f.riposte = now + 45; f.vigor = Math.min(MAX, f.vigor + 16); f.cue = 2; Fx.attach(p, Fx.PETALS, Vec3.ZERO, 0xFFA8D0, 1.6, 18); sound(p, ModSounds.get("koto"), 1, 1.5f); }
            return true;
        }
        if (f.guard < 0 || f.guard > PARRY || !facing(p, s) || s.getEntity() == null) return false;
        Vec3 at = p.position().add(0, 1.2, 0).add(Vec3.directionFromRotation(0, p.getYRot()).scale(.8));
        Fx.send(p.level(), Fx.IMPACT, at, 0xFFE27A, 1.5, 12); Fx.shake(p.level(), at, .7, 1); sound(p, ModSounds.get("parry"), 1.3f, .95f + p.getRandom().nextFloat() * .1f);
        Anims.play(p, "parry"); f.vigor = Math.min(MAX, f.vigor + 18); f.rest = 0; f.riposte = now + 45; f.guard = 0; f.cue = 1;
        if (s.getDirectEntity() instanceof Projectile q) { // devolve ao dono
            if (q instanceof SpiritBolt b) { SpiritBolt r = new SpiritBolt(p.level(), p, b.kind(), n * 1.8f); r.setPos(at); Vec3 d = s.getEntity() instanceof LivingEntity o ? o.getBoundingBox().getCenter().subtract(at) : p.getLookAngle(); r.shoot(d.x, d.y, d.z, 1.9f, 0); p.level().addFreshEntity(r); }
        } else if (s.getEntity() instanceof LivingEntity a && a.distanceTo(p) < 9 + a.getBbWidth()) press(a, a instanceof Poised q ? q.poise() * .3f : 1000, p);
        return true;
    }

    /** Ajusta o dano que vai entrar. Chamado no início de LivingEntity.hurt. */
    public static float adjust(LivingEntity e, DamageSource s, float n) {
        if (e.level().isClientSide || n <= 0 || s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return n;
        long now = e.level().getGameTime();
        if (e instanceof ServerPlayer p) {
            Fighter f = of(p);
            if (f.guard > PARRY && facing(p, s) && s.getEntity() != null) {
                f.vigor -= 7 + n * 2.1f; f.rest = 22; sound(p, SoundEvents.SHIELD_BLOCK, 1, .8f); Fx.send(p.level(), Fx.IMPACT, p.position().add(0, 1.2, 0).add(Vec3.directionFromRotation(0, p.getYRot()).scale(.7)), 0xB8C8E0, .7, 8);
                if (f.vigor <= 0) { stopGuard(p, f); f.cue = 3; Anims.play(p, "broken"); p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 26, 3, false, false)); sound(p, SoundEvents.SHIELD_BREAK, 1, .8f); Fx.shake(p.level(), p.position(), 1, 1); return n * .7f; }
                return n * .28f;
            }
            if (f.charge >= 0) return n * .8f; // quem carrega o golpe aguenta firme
            return n;
        }
        if (!(s.getEntity() instanceof Player p)) return n;
        Fighter f = of(p); boolean melee = s.getDirectEntity() == p;
        if (melee && f.weak) n *= .5f;
        if (melee && now < f.riposte) { n *= 1.35f; f.riposte = 0; }
        Stance st = STANCES.get(e);
        if (melee && st != null && now < st.open) {
            st.open = 0; n = n * 2.1f + 5; f.cue = 4; Vec3 at = e.getBoundingBox().getCenter().lerp(p.getEyePosition(), .35);
            Fx.send(e.level(), Fx.IMPACT, at, 0xFF4A3A, 3, 18); Fx.send(e.level(), Fx.BURST, at, 0xD82838, 1.8, 22); Fx.send(e.level(), Fx.FLASH, at, Vec3.ZERO, 0xFFF0E0, 2, 1); sound(p, ModSounds.get("critical"), 1.6f, 1);
            return n;
        }
        if (e.invulnerableTime <= 10) press(e, n * (f.heavy ? 2.4f : melee ? 1.15f : .5f), p);
        return n;
    }

    /** Soma pressão à postura. Ao encher, a criatura perde o equilíbrio. */
    public static void press(LivingEntity e, float n, LivingEntity by) {
        if (e instanceof Player || !(e instanceof Mob m) || !e.isAlive()) return;
        long now = e.level().getGameTime(); Stance st = STANCES.computeIfAbsent(e, k -> new Stance());
        if (now < st.open) return;
        float max = e instanceof Poised q ? q.poise() : 10 + e.getMaxHealth() * .55f;
        st.v += n; st.hit = now;
        if (st.v < max) { if (e instanceof Poised q) q.posture(st.v / max); return; }
        int ticks = e instanceof Poised ? 76 : 50; st.v = 0; st.open = now + ticks;
        Vec3 at = e.getBoundingBox().getCenter(); Fx.send(e.level(), Fx.IMPACT, at, 0xFFD24A, 1.6 + e.getBbWidth(), 20); Fx.shake(e.level(), at, 1.2, 1); e.level().playSound(null, e.blockPosition(), ModSounds.get("stagger"), SoundSource.PLAYERS, 2, 1);
        if (e instanceof Poised q) { q.posture(0); q.stagger(ticks); }
        else { m.getNavigation().stop(); m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 6, false, false)); m.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 9, false, false)); Anims.play(e, "broken"); }
    }
    public static boolean open(LivingEntity e) { Stance s = STANCES.get(e); return s != null && e.level().getGameTime() < s.open; }
    public static void calm(LivingEntity e) { STANCES.remove(e); if (e instanceof Poised q) q.posture(0); }

    private static void stances() {
        STANCES.entrySet().removeIf(x -> x.getKey().isRemoved());
        STANCES.forEach((e, s) -> { if (s.v > 0 && e.level().getGameTime() - s.hit > 90) { float max = e instanceof Poised q ? q.poise() : 20; s.v = Math.max(0, s.v - max * .012f); if (e instanceof Poised q) q.posture(s.v / max); } });
    }

    private static void tick(ServerPlayer p) {
        Fighter f = of(p);
        if (f.guard >= 0) { f.guard++; if (p.isUsingItem() || p.isPassenger() || !p.isAlive()) stopGuard(p, f); }
        if (f.charge >= 0) { f.charge++; if (f.charge == 18) { Fx.attach(p, Fx.IMPACT, new Vec3(-.4, 1.7, .4), 0xFFF0B0, .7, 9); sound(p, SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.8f); } if (p.isUsingItem() || !p.isAlive() || f.charge > 200) { f.charge = -1; slow(p, 0); Anims.play(p, "none"); } }
        if (f.rest > 0) f.rest--; else if (f.vigor < MAX) f.vigor = Math.min(MAX, f.vigor + (f.guard >= 0 ? .8f : f.charge >= 0 ? .4f : 2.3f));
        if (f.cue != 0 || Math.abs(f.vigor - f.sent) > .4f || f.sentGuard != f.guard >= 0) { f.sent = f.vigor; f.sentGuard = f.guard >= 0; if (ServerPlayNetworking.canSend(p, Status.TYPE)) ServerPlayNetworking.send(p, new Status(f.vigor, f.guard >= 0, f.cue)); f.cue = 0; }
    }
}
