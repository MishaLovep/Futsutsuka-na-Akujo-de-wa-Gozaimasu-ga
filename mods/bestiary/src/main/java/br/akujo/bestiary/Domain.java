package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import br.akujo.core.net.Fx;
import br.akujo.duel.Duel;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.*;
import java.util.function.Supplier;

/** Os domínios: cada chefe principal luta num mundo só dele, aberto por um altar. */
public enum Domain implements StringRepresentable {
    KYUUBI("kyuubi", () -> AkujoBestiary.KYUUBI, 27), SHUTEN("shuten", () -> AkujoBestiary.SHUTEN, 26), JOROGUMO("jorogumo", () -> AkujoBestiary.JOROGUMO, 25),
    TENGU("tengu", () -> AkujoBestiary.TENGU, 26), YUKI_ONNA("yuki_onna", () -> AkujoBestiary.YUKI_ONNA, 28), CELESTIAL_DRAGON("celestial_dragon", () -> AkujoBestiary.CELESTIAL_DRAGON, 40);

    public final String id; public final ResourceKey<Level> level; public final double radius; private final Supplier<EntityType<? extends Boss>> boss;
    Domain(String id, Supplier<EntityType<? extends Boss>> b, double r) { this.id = id; boss = b; radius = r; level = ResourceKey.create(Registries.DIMENSION, AkujoBestiary.id(id)); }
    @Override public String getSerializedName() { return id; }
    public static Domain of(Level l) { return of(l.dimension().location()); }
    public static Domain of(ResourceLocation r) { if (!r.getNamespace().equals("akujo_bestiary")) return null; for (Domain d : values()) if (d.id.equals(r.getPath())) return d; return null; }
    public EntityType<? extends Boss> boss() { return boss.get(); }
    /** Chão da arena; o topo dele fica em Y = 64. */
    public static final Vec3 CENTER = new Vec3(.5, 64, .5);

    /** Escurece a tela e, do outro lado, volta a clarear. phase: 0 fecha, 1 abre, 2 derrota, 3 vitória. */
    public record Veil(int phase, String domain) implements CustomPacketPayload {
        public static final Type<Veil> TYPE = new Type<>(AkujoBestiary.id("veil"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Veil> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Veil::phase, ByteBufCodecs.STRING_UTF8, Veil::domain, Veil::new);
        @Override public Type<Veil> type() { return TYPE; }
    }

    /** De onde o jogador veio, para poder voltar mesmo se o jogo fechar no meio. */
    private record Back(ResourceLocation level, double x, double y, double z, float yaw) {
        static final Codec<Back> CODEC = RecordCodecBuilder.create(i -> i.group(ResourceLocation.CODEC.fieldOf("level").forGetter(Back::level), Codec.DOUBLE.fieldOf("x").forGetter(Back::x), Codec.DOUBLE.fieldOf("y").forGetter(Back::y), Codec.DOUBLE.fieldOf("z").forGetter(Back::z), Codec.FLOAT.fieldOf("yaw").forGetter(Back::yaw)).apply(i, Back::new));
    }
    private static final AttachmentType<Back> BACK = AttachmentRegistry.<Back>builder().persistent(Back.CODEC).copyOnDeath().buildAndRegister(AkujoBestiary.id("back"));

    private static final class Fight { Boss boss; int spawn = 70, won = -1; }
    private static final Map<Domain, Fight> FIGHTS = new EnumMap<>(Domain.class);
    /** Quem está atravessando: quando chega e para onde. */
    private record Crossing(UUID who, Domain to, int at) {}
    private static final List<Crossing> CROSSING = new ArrayList<>();
    /** Quem caiu neste ciclo: sai do domínio só depois que todos os golpes terminarem de contar. */
    private static final Set<UUID> FALLEN = new HashSet<>();
    /** Altares por onde entraram na luta atual; apagam-se com a vitória. */
    private static final Map<Domain, Set<net.minecraft.core.GlobalPos>> DOORS = new EnumMap<>(Domain.class);
    private static int now;

    static void init() {
        PayloadTypeRegistry.playS2C().register(Veil.TYPE, Veil.CODEC);
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> { FIGHTS.clear(); CROSSING.clear(); FALLEN.clear(); DOORS.clear(); });
        ServerTickEvents.END_SERVER_TICK.register(Domain::tick);
        PlayerBlockBreakEvents.BEFORE.register((l, p, pos, s, e) -> of(l) == null || p.isCreative());
        UseBlockCallback.EVENT.register((p, l, h, r) -> of(l) != null && !p.isCreative() && p.getItemInHand(h).getItem() instanceof BlockItem ? InteractionResult.FAIL : InteractionResult.PASS);
        // Cair no domínio não custa os itens: a pessoa volta ao altar, ferida, e pode tentar de novo
        ServerLivingEntityEvents.ALLOW_DEATH.register((e, src, n) -> {
            if (!(e instanceof ServerPlayer p) || of(p.level()) == null) return true;
            p.setHealth(1); p.removeAllEffects(); p.clearFire(); p.setTicksFrozen(0); p.invulnerableTime = 100; if (!FALLEN.contains(p.getUUID())) { send(p, 2, of(p.level())); FALLEN.add(p.getUUID()); } return false;
        });
        // Quem saiu do jogo no meio da luta acorda no altar
        ServerPlayConnectionEvents.JOIN.register((h, s, srv) -> srv.execute(() -> { Domain d = of(h.player.level()); if (d != null && !FIGHTS.containsKey(d)) leave(h.player, false); }));
    }

    private static void send(ServerPlayer p, int phase, Domain d) { if (ServerPlayNetworking.canSend(p, Veil.TYPE)) ServerPlayNetworking.send(p, new Veil(phase, d == null ? "" : d.id)); }

    /** O altar foi tocado: o mundo escurece e, dois segundos depois, é outro. */
    public void enter(ServerPlayer p, BlockPos altar) {
        if (of(p.level()) != null || CROSSING.stream().anyMatch(c -> c.who.equals(p.getUUID()))) return;
        if (p.serverLevel().getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) { p.displayClientMessage(Component.translatable("msg.akujo.peaceful").withColor(0xFFB0A0), true); return; }
        send(p, 0, this); p.level().playSound(null, p.blockPosition(), ModSounds.get("veil"), SoundSource.PLAYERS, 2, 1); p.invulnerableTime = 60;
        DOORS.computeIfAbsent(this, k -> new HashSet<>()).add(net.minecraft.core.GlobalPos.of(p.level().dimension(), altar));
        CROSSING.add(new Crossing(p.getUUID(), this, now + 44));
    }

    private void arrive(ServerPlayer p) {
        ServerLevel l = p.server.getLevel(level);
        if (l == null) { p.sendSystemMessage(Component.translatable("msg.akujo.no_domain")); send(p, 1, this); return; }
        p.setAttached(BACK, new Back(p.level().dimension().location(), p.getX(), p.getY(), p.getZ(), p.getYRot()));
        Stage.build(l, this);
        Fight f = FIGHTS.computeIfAbsent(this, k -> { clear(l); return new Fight(); });
        long here = l.players().size(); if (p.isPassenger()) p.stopRiding();
        p.teleportTo(l, CENTER.x + (here % 5 - 2) * 1.5, CENTER.y, CENTER.z + radius * .55, 180, 0); p.fallDistance = 0; Duel.rest(p); send(p, 1, this);
        if (f.boss != null && f.boss.isAlive()) f.boss.scale((int) here + 1);
    }
    private static void clear(ServerLevel l) { for (var e : listed(l)) if (!(e instanceof ServerPlayer)) e.discard(); }
    private static List<net.minecraft.world.entity.Entity> listed(ServerLevel l) { List<net.minecraft.world.entity.Entity> r = new ArrayList<>(); l.getAllEntities().forEach(r::add); return r; }

    public static void leave(ServerPlayer p, boolean fell) {
        Back b = p.getAttached(BACK); ServerLevel to = b == null ? null : p.server.getLevel(ResourceKey.create(Registries.DIMENSION, b.level));
        if (to == null) { to = p.server.overworld(); BlockPos s = to.getSharedSpawnPos(); b = new Back(to.dimension().location(), s.getX() + .5, s.getY(), s.getZ() + .5, 0); }
        p.removeAttached(BACK); if (p.isPassenger()) p.stopRiding();
        p.teleportTo(to, b.x, b.y, b.z, b.yaw, 0); p.fallDistance = 0; p.setHealth(fell ? p.getMaxHealth() * .4f : p.getMaxHealth()); if (!fell) send(p, 1, null);
    }

    private static void tick(MinecraftServer s) {
        now = s.getTickCount();
        for (UUID u : FALLEN) { ServerPlayer p = s.getPlayerList().getPlayer(u); if (p != null && of(p.level()) != null) leave(p, true); }
        FALLEN.clear();
        for (var it = CROSSING.listIterator(); it.hasNext(); ) { Crossing c = it.next(); if (now >= c.at) { it.remove(); ServerPlayer p = s.getPlayerList().getPlayer(c.who); if (p != null && p.isAlive()) c.to.arrive(p); } }
        FIGHTS.entrySet().removeIf(e -> e.getKey().step(s.getLevel(e.getKey().level), e.getValue()));
        if (now % 40 == 0) for (Domain d : values()) { ServerLevel l = s.getLevel(d.level); if (l != null && !FIGHTS.containsKey(d)) for (ServerPlayer p : List.copyOf(l.players())) if (!p.isSpectator() && !p.isCreative()) leave(p, false); }
    }

    /** Conduz a luta. Verdadeiro quando ela terminou. */
    private boolean step(ServerLevel l, Fight f) {
        if (l == null) return true;
        List<ServerPlayer> all = List.copyOf(l.players());
        if (all.isEmpty()) { clear(l); return true; }
        for (ServerPlayer p : all) { // ninguém sai pela borda
            Vec3 v = p.position().subtract(CENTER);
            if (p.isSpectator()) continue;
            if (p.getY() < CENTER.y - 6) { p.teleportTo(CENTER.x, CENTER.y, CENTER.z + 6); p.fallDistance = 0; if (!p.isCreative()) p.hurt(p.damageSources().magic(), 4); }
            else if (v.horizontalDistance() > radius + .5) { Vec3 k = CENTER.add(v.multiply(1, 0, 1).normalize().scale(radius)); p.teleportTo(k.x, p.getY(), k.z); if (now % 10 == 0) Fx.send(l, Fx.GLYPH, k, 0xFFE8B0, 1.6, 14); }
        }
        if (f.spawn > 0 && --f.spawn == 0) {
            Boss b = boss().create(l); if (b == null) return true;
            boolean sky = this == CELESTIAL_DRAGON; b.moveTo(CENTER.x, CENTER.y + (sky ? 16 : 0), CENTER.z - radius * .3, 0, 0); b.home = BlockPos.containing(CENTER); b.arena = CENTER; b.arenaRadius = radius; b.scale(all.size());
            b.finalizeSpawn(l, l.getCurrentDifficultyAt(b.blockPosition()), MobSpawnType.TRIGGERED, null); l.addFreshEntity(b); f.boss = b;
            Fx.send(l, Fx.PILLAR, b.position(), b.tone(), 3, 40); Fx.shake(l, CENTER, 2.4, 1);
            for (ServerPlayer p : all) if (!p.isCreative()) b.setTarget(p);
        }
        if (f.boss == null) return false;
        if (f.won < 0 && (f.boss.isDeadOrDying() || f.boss.isRemoved())) {
            if (!f.boss.isDeadOrDying()) { all.forEach(p -> leave(p, false)); return true; }
            f.won = 400; Set<net.minecraft.core.GlobalPos> doors = DOORS.remove(this); if (doors != null) for (var g : doors) { ServerLevel o = l.getServer().getLevel(g.dimension()); if (o != null && o.getBlockState(g.pos()).is(AkujoBestiary.ALTAR)) o.setBlockAndUpdate(g.pos(), o.getBlockState(g.pos()).setValue(Altar.LIT, false)); }
            Fx.shake(l, CENTER, 3, 1); for (ServerPlayer p : all) { send(p, 3, this); Duel.rest(p); p.heal(p.getMaxHealth()); }
            for (var e : listed(l)) if (e instanceof net.minecraft.world.entity.monster.Monster m && m != f.boss) m.discard();
            l.setBlockAndUpdate(BlockPos.containing(CENTER), AkujoBestiary.GATE.defaultBlockState());
        }
        if (f.won > 0) {
            if (f.won == 200 || f.won == 100) for (ServerPlayer p : all) p.displayClientMessage(Component.translatable("msg.akujo.closing", f.won / 20).withColor(0xF0E0C0), true);
            if (--f.won == 0) { // o que ficou no chão vai junto com quem ganhou
                for (var e : listed(l)) if (e instanceof net.minecraft.world.entity.item.ItemEntity i) all.getFirst().getInventory().placeItemBackInInventory(i.getItem().copy());
                all.forEach(p -> leave(p, false)); clear(l); return true;
            }
        }
        return false;
    }
}
