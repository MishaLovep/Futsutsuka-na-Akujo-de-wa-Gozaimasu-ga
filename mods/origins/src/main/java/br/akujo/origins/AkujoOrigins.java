package br.akujo.origins;

import br.akujo.bonds.Bonds;
import br.akujo.characters.AkujoCharacters;
import br.akujo.characters.Cast;
import br.akujo.characters.CourtNpc;
import br.akujo.core.*;
import br.akujo.core.net.CorePackets;
import br.akujo.realm.Realm;
import br.akujo.rpg.RpgData;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;
import java.util.Random;

public class AkujoOrigins implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_origins", p); }

    /** Conta a história do renascimento; replay só mostra a tela, sem efeitos. */
    public record Story(String clan, String rank, List<String> kin) implements CustomPacketPayload {
        public static final Type<Story> TYPE = new Type<>(id("story"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Story> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Story::clan, ByteBufCodecs.STRING_UTF8, Story::rank,
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), Story::kin, Story::new);
        @Override public Type<Story> type() { return TYPE; }
    }

    public record Standing(String clan, String birth, String rank, int renown) implements CustomPacketPayload {
        public static final Type<Standing> TYPE = new Type<>(id("standing"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Standing> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Standing::clan, ByteBufCodecs.STRING_UTF8, Standing::birth,
                ByteBufCodecs.STRING_UTF8, Standing::rank, ByteBufCodecs.VAR_INT, Standing::renown, Standing::new);
        @Override public Type<Standing> type() { return TYPE; }
    }

    public record Epilogue(String clan) implements CustomPacketPayload {
        public static final Type<Epilogue> TYPE = new Type<>(id("epilogue"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Epilogue> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Epilogue::clan, Epilogue::new);
        @Override public Type<Epilogue> type() { return TYPE; }
    }

    public record Awake() implements CustomPacketPayload {
        public static final Type<Awake> TYPE = new Type<>(id("awake"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Awake> CODEC = StreamCodec.unit(new Awake());
        @Override public Type<Awake> type() { return TYPE; }
    }

    @Override public void onInitialize() {
        PayloadTypeRegistry.playS2C().register(Story.TYPE, Story.CODEC);
        PayloadTypeRegistry.playS2C().register(Standing.TYPE, Standing.CODEC);
        PayloadTypeRegistry.playS2C().register(Epilogue.TYPE, Epilogue.CODEC);
        // O fim da história: quem estava na luta vê a passagem entre os mundos se abrir
        net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register((e, src) -> {
            if (!BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().equals("akujo_bestiary:celestial_dragon")) return;
            for (ServerPlayer p : ((ServerLevel) e.level()).players()) if (p.distanceToSqr(e) < 96 * 96 && !Origin.of(p).clan.isEmpty()) { p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 60, 4, false, false)); ServerPlayNetworking.send(p, new Epilogue(Origin.of(p).clan)); }
        });
        PayloadTypeRegistry.playC2S().register(Awake.TYPE, Awake.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Awake.TYPE, (a, c) -> awaken(c.player()));
        ServerPlayConnectionEvents.JOIN.register((h, s, server) -> server.execute(() -> join(h.player)));
        ServerPlayerEvents.AFTER_RESPAWN.register((o, n, alive) -> { perks(n); standing(n); });
        AkujoEvents.RENOWN.register(AkujoOrigins::renown);
        // A família espera o pedaço do mundo estar pronto
        ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTickCount() % 20 == 0) for (ServerPlayer p : s.getPlayerList().getPlayers()) { Origin o = Origin.of(p); if (!o.clan.isEmpty() && !o.settled) settle(p, o); } });
        CommandRegistrationCallback.EVENT.register((d, reg, env) -> d.register(Commands.literal("akujo_renascer").requires(s -> s.hasPermission(2))
                .executes(c -> { rebirth(c.getSource().getPlayerOrException(), null, null); return 1; })
                .then(Commands.argument("cla", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("kou", "shu", "kin", "ran", "gen"), b))
                        .then(Commands.argument("posicao", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("common", "court", "noble", "heir"), b))
                                .executes(c -> { rebirth(c.getSource().getPlayerOrException(), Clan.byId(StringArgumentType.getString(c, "cla")), Rank.byId(StringArgumentType.getString(c, "posicao"))); return 1; })))));
    }

    /** Desligado só nos testes automáticos, para começar sem a história. */
    public static boolean enabled = true;

    private static void join(ServerPlayer p) {
        if (p.hasDisconnected() || !enabled) return;
        Origin o = Origin.of(p);
        if (o.clan.isEmpty()) begin(p, o, Cultivator.of(p).clan(), null, Cultivator.of(p).clan() == null);
        else if (!o.awake) story(p, o);
        perks(p); standing(p);
    }

    private static void rebirth(ServerPlayer p, Clan c, Rank r) {
        Origin o = Origin.of(p);
        for (CourtNpc e : p.serverLevel().getEntitiesOfClass(CourtNpc.class, p.getBoundingBox().inflate(64), e -> p.getUUID().equals(e.owner()))) e.discard();
        o.clan = ""; o.awake = o.settled = false; o.renown = 0;
        Cultivator.of(p).clan = "";
        begin(p, o, c, r, true);
        perks(p); standing(p);
    }

    /** Sorteia o nascimento. Quem já tinha clã (mundos da 0.2) o conserva e continua onde está. */
    private static void begin(ServerPlayer p, Origin o, Clan forced, Rank rank, boolean move) {
        o.roll(new Random(p.getRandom().nextLong()), forced);
        if (rank != null) o.birth = rank.id();
        Cultivator c = Cultivator.of(p);
        c.rank = o.birth;
        CorePackets.joinClan(p, Clan.byId(o.clan));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 20 * 90, 4, false, false));
        story(p, o);
        BlockPos home = homeOf(p, o);
        if (home != null) {
            o.home = home;
            if (move) {
                ServerLevel l = p.server.overworld();
                p.teleportTo(l, home.getX() + .5, home.getY(), home.getZ() + .5, 0, 0);
                p.setRespawnPosition(l.dimension(), home, 0, true, false);
            }
        } else o.home = p.blockPosition();
    }

    /** Casa conforme a posição: vila do clã, Corte ou a sede do clã. */
    private static BlockPos homeOf(ServerPlayer p, Origin o) {
        Realm r = Realm.active();
        if (r == null) return null;
        ServerLevel l = p.server.overworld();
        Clan c = Clan.byId(o.clan);
        double[] f;
        switch (Rank.byId(o.birth)) {
            case COMMON -> {
                List<Realm.House> hs = r.houses.get(c).stream().filter(h -> !h.market()).toList();
                if (hs.isEmpty()) f = seat(r, c).local(0, 30);
                else { Realm.House h = hs.get(Math.floorMod(p.getUUID().hashCode(), hs.size())); f = Realm.at(h.x(), h.z(), h.rot(), 0, 6); }
            }
            case COURT -> f = r.sites.getFirst().local(-10, 24);
            default -> f = seat(r, c).local(0, 11);
        }
        int x = (int) Math.floor(f[0]), z = (int) Math.floor(f[1]);
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) l.getChunk((x >> 4) + dx, (z >> 4) + dz);
        BlockPos b = free(l, new BlockPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z), 0);
        return b != null ? b : new BlockPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
    }

    private static Realm.Site seat(Realm r, Clan c) { return r.sites.stream().filter(s -> s.structure().equals("residence_" + c.id)).findFirst().orElseThrow(); }

    /** Lugar livre perto de p, com chão firme e altura para uma pessoa. */
    private static BlockPos free(ServerLevel l, BlockPos p, int from) {
        for (int r = from; r <= from + 6; r++) for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) {
            if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
            for (int dy = 2; dy >= -3; dy--) {
                BlockPos q = p.offset(dx, dy, dz);
                if (l.getBlockState(q.below()).isFaceSturdy(l, q.below(), net.minecraft.core.Direction.UP) && l.getBlockState(q).getCollisionShape(l, q).isEmpty() && l.getFluidState(q).isEmpty() && l.getBlockState(q.above()).getCollisionShape(l, q.above()).isEmpty()) return q;
            }
        }
        return null;
    }

    private static void settle(ServerPlayer p, Origin o) {
        ServerLevel l = p.server.overworld();
        if (!l.isLoaded(o.home) || p.level() != l || p.distanceToSqr(o.home.getCenter()) > 80 * 80) return;
        o.settled = true;
        int k = 2;
        for (Origin.Kin kin : o.kin) {
            CourtNpc e = AkujoCharacters.TYPES.get(Cast.valueOf(kin.role().toUpperCase(java.util.Locale.ROOT))).create(l);
            BlockPos q = free(l, o.home, k);
            if (e == null || q == null) continue;
            k = k == 4 ? 2 : k + 1;
            while (!l.getEntitiesOfClass(CourtNpc.class, new net.minecraft.world.phys.AABB(q)).isEmpty() && k < 9) { BlockPos n = free(l, o.home, ++k); if (n != null) q = n; }
            e.moveTo(q.getX() + .5, q.getY(), q.getZ() + .5, l.random.nextInt(360), 0);
            e.setHome(o.home);
            e.setVariant(Clan.byId(o.clan).ordinal());
            e.setFamily(p.getUUID(), kin.name());
            l.addFreshEntity(e);
            Bonds.Bond b = Bonds.of(p).with(kin.role());
            b.met = true; b.alias = kin.name() + "|" + o.clan;
            b.affection = Math.max(b.affection, 50);
        }
    }

    private static void story(ServerPlayer p, Origin o) { ServerPlayNetworking.send(p, new Story(o.clan, o.birth, o.kin.stream().map(k -> k.role() + ":" + k.name()).toList())); }

    /** Fim da história: herança, roupa do corpo e as primeiras palavras. */
    private static void awaken(ServerPlayer p) {
        Origin o = Origin.of(p);
        if (o.awake || o.clan.isEmpty()) return;
        o.awake = true;
        Rank r = Rank.byId(o.birth);
        String g = "akujo_arsenal:" + o.clan + "_";
        String blade = switch (o.clan) { case "kou" -> "guandao"; case "shu" -> "katana"; case "kin" -> "jian"; case "ran" -> "yari"; default -> "naginata"; };
        switch (r) {
            case COMMON -> { give(p, g + "apprentice_hoe", 1); give(p, g + "apprentice_axe", 1); give(p, "akujo_harvest:strawberry_seeds", 9); give(p, "akujo_harvest:watering_can", 1); give(p, "akujo_harvest:onigiri", 6); }
            case COURT -> { give(p, g + "apprentice_pickaxe", 1); give(p, "akujo_core:medicinal_tea", 4); give(p, "akujo_harvest:mantou", 6); }
            case NOBLE -> { give(p, g + "apprentice_" + blade, 1); give(p, "akujo_core:qi_elixir", 3); give(p, "akujo_harvest:dango", 6); }
            case HEIR -> { give(p, g + "master_" + blade, 1); give(p, "akujo_core:qi_elixir", 5); give(p, "akujo_core:essence_" + o.clan, 8); give(p, "akujo_harvest:dango", 8); }
        }
        if (r.coins > 0) give(p, "akujo_core:imperial_coin", Math.min(r.coins, 250));
        else give(p, "akujo_core:imperial_coin", 8);
        p.removeEffect(MobEffects.DAMAGE_RESISTANCE);
        p.level().playSound(null, p.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, 1, 1.3f);
        p.sendSystemMessage(Component.translatable("msg.akujo.awake").withColor(0xE8B23A));
    }

    private static void give(ServerPlayer p, String item, int n) {
        var i = BuiltInRegistries.ITEM.get(ResourceLocation.parse(item));
        while (n > 0 && i != Items.AIR) { ItemStack s = new ItemStack(i, Math.min(n, i.getDefaultMaxStackSize())); n -= s.getCount(); if (!p.getInventory().add(s)) p.drop(s, false); }
    }

    // ---------- Renome

    public static Rank rank(ServerPlayer p) { return Rank.byId(Cultivator.of(p).rank); }

    private static void renown(ServerPlayer p, int n) {
        Origin o = Origin.of(p);
        if (o.clan.isEmpty() || n <= 0) return;
        o.renown += n;
        Rank r = rank(p), up = r.next();
        if (up != null && o.renown >= up.renown) {
            Cultivator.of(p).rank = up.id();
            give(p, "akujo_core:imperial_coin", up.coins / 2);
            perks(p);
            p.level().playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1, .8f);
            Component t = Component.translatable("rank.akujo." + up.id());
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(t.copy().withColor(0xFFD86A)));
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(Component.translatable("msg.akujo.promoted")));
            p.sendSystemMessage(Component.translatable("msg.akujo.promoted_long", t).withColor(0xFFD86A));
        }
        standing(p);
    }

    private static void perks(ServerPlayer p) {
        if (Origin.of(p).clan.isEmpty()) return;
        Rank birth = Rank.byId(Origin.of(p).birth), now = rank(p);
        set(p, Attributes.MAX_HEALTH, "birth_body", birth == Rank.COMMON ? 4 : 0);
        set(p, ModAttributes.QI_REGEN, "rank_calm", now.ordinal() >= 1 ? .5 : 0);
        set(p, ModAttributes.MAX_QI, "rank_depth", now == Rank.HEIR ? 40 : now == Rank.NOBLE ? 20 : 0);
        set(p, ModAttributes.SPELL_POWER, "rank_power", now == Rank.HEIR ? .1 : 0);
    }

    private static void set(ServerPlayer p, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> a, String k, double v) {
        var i = p.getAttribute(a);
        if (i == null) return;
        i.removeModifier(id(k));
        if (v != 0) i.addPermanentModifier(new AttributeModifier(id(k), v, AttributeModifier.Operation.ADD_VALUE));
    }

    private static void standing(ServerPlayer p) { Origin o = Origin.of(p); ServerPlayNetworking.send(p, new Standing(o.clan, o.birth, Cultivator.of(p).rank, o.renown)); }
}
