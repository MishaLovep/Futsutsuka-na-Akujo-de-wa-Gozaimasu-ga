package br.akujo.seasons;

import br.akujo.core.Clan;
import br.akujo.core.Cultivator;
import br.akujo.realm.AkujoRealm;
import br.akujo.realm.Realm;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;

public class AkujoSeasons implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_seasons", p); }

    /** Estado do céu e chave do reino, para o cliente saber em que região está. */
    public record State(int sky, long realm) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(id("sky"));
        public static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, State::sky, ByteBufCodecs.VAR_LONG, State::realm, State::new);
        @Override public Type<State> type() { return TYPE; }
    }

    /** Partículas de ambiente. */
    public static final String[] DRIFT = {"ginkgo_leaf", "maple_leaf", "plum_petal", "wisteria_petal", "ember", "ash", "firefly", "frost", "gold_mote", "book_page"};
    public static final Map<String, SimpleParticleType> PARTICLES = new LinkedHashMap<>();
    /** Neve de fogo das terras de Shu: cinza morna com brasas. */
    public static final Block EMBER_SNOW = Registry.register(BuiltInRegistries.BLOCK, id("ember_snow"), new SnowLayerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.SNOW).lightLevel(s -> 4)) {
        @Override protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) { }
    });

    private static Sky sky = Sky.CLEAR;
    private static long slot = -1;
    private static boolean lastRain, lastThunder;
    public static Sky sky() { return sky; }

    @Override public void onInitialize() {
        for (String n : DRIFT) PARTICLES.put(n, Registry.register(BuiltInRegistries.PARTICLE_TYPE, id(n), FabricParticleTypes.simple()));
        Registry.register(BuiltInRegistries.ITEM, id("ember_snow"), new BlockItem(EMBER_SNOW, new Item.Properties()));
        PayloadTypeRegistry.playS2C().register(State.TYPE, State.CODEC);
        ServerLifecycleEvents.SERVER_STARTED.register(s -> { slot = -1; s.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, s); });
        ServerPlayConnectionEvents.JOIN.register((h, s, server) -> sync(h.player));
        ServerTickEvents.END_WORLD_TICK.register(l -> { if (l.dimension() == ServerLevel.OVERWORLD) tick(l); });
        CommandRegistrationCallback.EVENT.register((d, reg, env) -> {
            d.register(Commands.literal("akujo_ceu").requires(s -> s.hasPermission(2)).then(Commands.argument("tempo", StringArgumentType.word())
                    .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Sky.values()).map(Sky::id), b)).executes(c -> {
                        for (Sky k : Sky.values()) if (k.id().equals(StringArgumentType.getString(c, "tempo"))) { set(c.getSource().getServer().overworld(), k); return 1; }
                        return 0;
                    })));
            d.register(Commands.literal("akujo_estacao").requires(s -> s.hasPermission(2)).then(Commands.argument("estacao", StringArgumentType.word())
                    .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Season.values()).map(Season::id), b))
                    .then(Commands.argument("dia", IntegerArgumentType.integer(1, Season.DAYS)).executes(c -> {
                        ServerLevel l = c.getSource().getServer().overworld();
                        for (Season s : Season.values()) if (s.id().equals(StringArgumentType.getString(c, "estacao"))) {
                            long now = Season.day(l), year = now / (Season.DAYS * 4), t = year * Season.DAYS * 4 + s.ordinal() * Season.DAYS + IntegerArgumentType.getInteger(c, "dia") - 1;
                            if (t < now) t += Season.DAYS * 4;
                            l.setDayTime(t * 24000 + l.getDayTime() % 24000);
                            return 1;
                        }
                        return 0;
                    }))));
        });
    }

    private static void sync(ServerPlayer p) { ServerPlayNetworking.send(p, new State(sky.ordinal(), Realm.active() == null ? 0 : Realm.active().key)); }

    private static void set(ServerLevel l, Sky s) {
        sky = s;
        slot = l.getDayTime() / 12000;
        l.setWeatherParameters(s.wet() ? 0 : 24000 * 10, s.wet() ? 24000 * 10 : 0, s.wet(), s == Sky.STORM);
        lastRain = s.wet(); lastThunder = s == Sky.STORM;
        l.players().forEach(AkujoSeasons::sync);
    }

    private static void tick(ServerLevel l) {
        long now = l.getDayTime() / 12000;
        if (now != slot) set(l, Sky.roll(Season.of(l), new Random(l.getSeed() ^ now * 0x9E3779B97F4A7C15L)));
        else if (l.getGameTime() % 20 == 0 && (l.getLevelData().isRaining() != lastRain || l.getLevelData().isThundering() != lastThunder)) { // alguém usou /weather
            boolean r = l.getLevelData().isRaining();
            set(l, !r ? Sky.CLEAR : l.getLevelData().isThundering() ? Sky.STORM : Season.of(l) == Season.WINTER ? Sky.SNOW : Sky.RAIN);
        }
        for (ServerPlayer p : l.players()) {
            for (int i = 0; i < 24; i++) cover(l, p.blockPosition().offset(l.random.nextInt(97) - 48, 0, l.random.nextInt(97) - 48));
            if ((p.tickCount + p.getId()) % 80 == 0) bless(l, p);
        }
    }

    public static Clan region(ServerLevel l, BlockPos p) { Realm r = Realm.active(); return r == null || !AkujoRealm.hasRealm(l) ? null : r.clanAt(p.getX(), p.getZ()); }

    /** Neve se acumula no inverno e some depois; em Shu cai neve de fogo. */
    private static void cover(ServerLevel l, BlockPos at) {
        if (!l.isLoaded(at)) return;
        BlockPos p = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, at);
        BlockState s = l.getBlockState(p);
        boolean cold = l.getBiome(p).value().coldEnoughToSnow(p), layer = s.getBlock() instanceof SnowLayerBlock;
        Season now = Season.of(l);
        if (sky == Sky.SNOW) {
            Block k = region(l, p) == Clan.SHU ? EMBER_SNOW : Blocks.SNOW;
            if (cold && k == Blocks.SNOW || l.getBrightness(LightLayer.BLOCK, p) > 9) return;
            if (s.isAir() && k.defaultBlockState().canSurvive(l, p)) l.setBlockAndUpdate(p, k.defaultBlockState());
            else if (s.is(k) && s.getValue(SnowLayerBlock.LAYERS) < 2 && l.random.nextInt(12) == 0) l.setBlockAndUpdate(p, s.setValue(SnowLayerBlock.LAYERS, 2));
        } else if (layer && !cold && now != Season.WINTER) {
            int n = s.getValue(SnowLayerBlock.LAYERS);
            if (n <= 2) l.setBlockAndUpdate(p, n > 1 ? s.setValue(SnowLayerBlock.LAYERS, n - 1) : Blocks.AIR.defaultBlockState());
        }
    }

    /** Efeitos do céu sobre quem está ao ar livre. */
    private static void bless(ServerLevel l, ServerPlayer p) {
        if (p.isSpectator() || !l.canSeeSky(p.blockPosition().above())) return;
        Clan c = region(l, p.blockPosition());
        if (c == null) return;
        if (sky == Sky.WONDER) switch (c) {
            case KOU -> p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 0, true, false, true));
            case SHU -> { p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, true, false, true)); p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 120, 0, true, false, true)); }
            case KIN -> p.addEffect(new MobEffectInstance(MobEffects.LUCK, 120, 0, true, false, true));
            case RAN -> { Cultivator q = Cultivator.of(p); q.qi = Math.min(Cultivator.maxQi(p), q.qi + 6); }
            case GEN -> { if (l.isNight()) { p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 320, 0, true, false, true)); p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 120, 0, true, false, true)); } }
        }
        else if (sky == Sky.SNOW && c == Clan.GEN && !warm(p)) p.setTicksFrozen(Math.min(p.getTicksRequiredToFreeze() - 10, p.getTicksFrozen() + 60)); // nevasca: atrasa, mas não mata
    }

    private static boolean warm(ServerPlayer p) {
        if (p.isCreative() || Clan.GEN == Cultivator.of(p).clan() || p.level().getBrightness(LightLayer.BLOCK, p.blockPosition()) > 9) return true;
        for (var s : p.getArmorSlots()) if (s.is(net.minecraft.tags.ItemTags.FREEZE_IMMUNE_WEARABLES)) return true;
        return false;
    }

    /** Nome do céu numa região: "chuva de brasas", "neve dourada"... */
    public static Component name(Sky s, Clan c) { return Component.translatable("sky.akujo." + (c == null ? "" : c.id + ".") + s.id()); }
}
