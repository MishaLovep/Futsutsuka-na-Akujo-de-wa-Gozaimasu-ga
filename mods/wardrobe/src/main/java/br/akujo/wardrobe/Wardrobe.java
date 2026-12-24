package br.akujo.wardrobe;

import br.akujo.bestiary.Boss;
import br.akujo.bonds.Bonds;
import br.akujo.core.Clan;
import br.akujo.origins.Origin;
import br.akujo.rpg.RpgData;
import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.*;

/** Armário: roupas do reino por cima da skin, só visuais. */
public final class Wardrobe implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_wardrobe", p); }

    public record Wear(Look look) implements CustomPacketPayload {
        public static final Type<Wear> TYPE = new Type<>(id("wear"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Wear> CODEC = Look.STREAM.map(Wear::new, Wear::look);
        @Override public Type<Wear> type() { return TYPE; }
    }
    public record Seen(UUID who, Look look) implements CustomPacketPayload {
        public static final Type<Seen> TYPE = new Type<>(id("seen"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Seen> CODEC = StreamCodec.composite(net.minecraft.core.UUIDUtil.STREAM_CODEC, Seen::who, Look.STREAM, Seen::look, Seen::new);
        @Override public Type<Seen> type() { return TYPE; }
    }
    /** Abre a tela com as peças que a pessoa já tem. */
    public record Open(List<String> owned) implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(id("open"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Open> CODEC = ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).<RegistryFriendlyByteBuf>cast().map(Open::new, Open::owned);
        @Override public Type<Open> type() { return TYPE; }
    }

    private static final AttachmentType<Look> LOOK = AttachmentRegistry.<Look>builder().persistent(Look.CODEC).copyOnDeath().initializer(() -> Look.NONE).buildAndRegister(id("look"));
    /** Peças ganhas, chefes vencidos ("won:x") e "gift", depois que o armário foi entregue. Nada disso se perde. */
    private static final AttachmentType<List<String>> OWNED = AttachmentRegistry.<List<String>>builder().persistent(Codec.STRING.listOf()).copyOnDeath().initializer(List::of).buildAndRegister(id("owned"));

    public static final Closet CLOSET = Registry.register(BuiltInRegistries.BLOCK, id("closet"), new Closet(BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.WOOD).noOcclusion().ignitedByLava()));
    public static final Item CLOSET_ITEM = Registry.register(BuiltInRegistries.ITEM, id("closet"), new net.minecraft.world.item.DoubleHighBlockItem(CLOSET, new Item.Properties()));

    public static Look of(ServerPlayer p) { return p.getAttachedOrCreate(LOOK); }

    @Override public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(Wear.TYPE, Wear.CODEC); PayloadTypeRegistry.playS2C().register(Seen.TYPE, Seen.CODEC); PayloadTypeRegistry.playS2C().register(Open.TYPE, Open.CODEC);
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(e -> e.accept(CLOSET_ITEM));
        ServerPlayNetworking.registerGlobalReceiver(Wear.TYPE, (w, c) -> wear(c.player(), w.look()));
        ServerPlayConnectionEvents.JOIN.register((h, s, srv) -> {
            for (ServerPlayer q : srv.getPlayerList().getPlayers()) if (q != h.player) send(h.player, q);
            srv.execute(() -> tell(h.player));
        });
        ServerLivingEntityEvents.AFTER_DEATH.register((e, src) -> { // vale para o grupo todo
            if (!(e instanceof Boss)) return; String k = "won:" + BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
            for (var p : ((net.minecraft.server.level.ServerLevel) e.level()).players()) if (p.distanceToSqr(e) < 96 * 96) add(p, List.of(k));
        });
        ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTickCount() % 60 == 0) for (ServerPlayer p : s.getPlayerList().getPlayers()) refresh(p); });
    }

    private static void send(ServerPlayer to, ServerPlayer who) { if (ServerPlayNetworking.canSend(to, Seen.TYPE)) ServerPlayNetworking.send(to, new Seen(who.getUUID(), of(who))); }
    private static void tell(ServerPlayer p) { for (ServerPlayer q : p.server.getPlayerList().getPlayers()) send(q, p); }

    public static void open(ServerPlayer p) { refresh(p); ServerPlayNetworking.send(p, new Open(p.isCreative() ? all() : p.getAttachedOrCreate(OWNED))); }
    private static List<String> all() { List<String> l = new ArrayList<>(Catalog.OUTFITS.keySet()); Catalog.ACCESSORIES.keySet().forEach(a -> l.add("acc:" + a)); return l; }

    private static void wear(ServerPlayer p, Look w) {
        List<String> own = p.getAttachedOrCreate(OWNED); Look now = of(p);
        // Só veste o que é seu; o resto da escolha continua valendo
        String o = !w.dressed() || Catalog.OUTFITS.containsKey(w.outfit()) && (p.isCreative() || own.contains(w.outfit())) ? w.outfit() : now.outfit();
        String a = w.accessory().isEmpty() || Catalog.ACCESSORIES.containsKey(w.accessory()) && (p.isCreative() || own.contains("acc:" + w.accessory())) ? w.accessory() : now.accessory();
        p.setAttached(LOOK, new Look(o, Math.clamp(w.tone(), 0, 2), a, Math.clamp(w.body(), 0, 2), w.armor())); tell(p);
    }

    // ---------- Como se ganha cada peça

    private static void add(ServerPlayer p, Collection<String> more) { Set<String> s = new LinkedHashSet<>(p.getAttachedOrCreate(OWNED)); if (s.addAll(more)) p.setAttached(OWNED, List.copyOf(s)); }

    private static void refresh(ServerPlayer p) {
        List<String> own = p.getAttachedOrCreate(OWNED), fresh = new ArrayList<>(); Origin o = Origin.of(p); Bonds b = Bonds.of(p); int lv = RpgData.of(p).level;
        for (var c : Catalog.OUTFITS.values()) if (!own.contains(c.id()) && earned(p, c, own, o, b, lv)) fresh.add(c.id());
        for (var c : Catalog.ACCESSORIES.values()) if (!own.contains("acc:" + c.id()) && earned(p, c, own, o, b, lv)) fresh.add("acc:" + c.id());
        if (!own.contains("gift")) { // primeira vez: entrega o armário sem anunciar peça por peça
            if (br.akujo.origins.AkujoOrigins.enabled && !o.awake) return;
            fresh.add("gift"); add(p, fresh); ItemStack s = new ItemStack(CLOSET_ITEM); if (!p.getInventory().add(s)) p.drop(s, false);
            p.sendSystemMessage(Component.translatable("msg.akujo.closet_gift").withColor(0xFFD9A0)); return;
        }
        if (fresh.isEmpty()) return;
        add(p, fresh); p.playNotifySound(net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER.value(), net.minecraft.sounds.SoundSource.PLAYERS, 1, 1.2f);
        for (String f : fresh) p.sendSystemMessage(Component.translatable("msg.akujo.new_piece", name(f)).withColor(0xFFD9A0));
    }
    public static Component name(String key) { return key.startsWith("acc:") ? Component.translatable("accessory.akujo." + key.substring(4)) : Component.translatable("outfit.akujo." + key); }

    /** Donzela, chefe de clã e guardião de cada casa. */
    public static String maiden(String clan) { return switch (clan) { case "kou" -> "reirin"; case "shu" -> "keigetsu"; case "kin" -> "seika"; case "ran" -> "houshun"; default -> "kasui"; }; }
    public static String champion(String clan) { return switch (clan) { case "kou" -> "namazu"; case "shu" -> "ibaraki"; case "kin" -> "musha"; case "ran" -> "jubokko"; default -> "umibozu"; }; }
    public static String guardian(String clan) { return switch (clan) { case "kou" -> "kyuubi"; case "shu" -> "shuten"; case "kin" -> "jorogumo"; case "ran" -> "tengu"; default -> "yuki_onna"; }; }

    private static boolean won(ServerPlayer p, List<String> own, String boss) { return own.contains("won:" + boss) || p.getStats().getValue(Stats.ENTITY_KILLED.get(BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("akujo_bestiary", boss)))) > 0; }

    private static boolean earned(ServerPlayer p, Catalog.Piece c, List<String> own, Origin o, Bonds b, int lv) {
        String g = c.group(); boolean clan = Clan.byId(g) != null, mine = clan && (o.clan.equals(g) || g.equals(br.akujo.core.Cultivator.of(p).clan)); int love = clan && b.bonds.containsKey(maiden(g)) ? b.with(maiden(g)).affection : -99;
        boolean noble = o.birth.equals("noble") || o.birth.equals("heir");
        return switch (c.how()) {
            case "free" -> true;
            case "simple" -> mine || love >= 25;
            case "court" -> mine && (noble || o.birth.equals("court") || lv >= 6) || love >= 50;
            case "duel" -> won(p, own, champion(g));
            case "rite" -> mine && (o.birth.equals("heir") || won(p, own, guardian(g))) || love >= 80;
            case "wed" -> b.bonds.values().stream().anyMatch(x -> x.stage.equals("married") || x.stage.equals("spouse"));
            case "noble" -> noble || lv >= 15;
            default -> c.how().startsWith("boss:") ? won(p, own, c.how().substring(5)) : c.how().startsWith("level:") && lv >= Integer.parseInt(c.how().substring(6));
        };
    }

    /** Explicação do que falta, para a tela. */
    public static Component need(Catalog.Piece c) {
        String g = c.group(); Component clan = Clan.byId(g) == null ? Component.empty() : Clan.byId(g).display(), maiden = Component.translatable("entity.akujo_characters." + maiden(g));
        java.util.function.Function<String, Component> boss = x -> Component.translatable("entity.akujo_bestiary." + x);
        return switch (c.how()) {
            case "simple", "court" -> Component.translatable("need.akujo." + c.how(), clan, maiden);
            case "duel" -> Component.translatable("need.akujo.boss", boss.apply(champion(g)));
            case "rite" -> Component.translatable("need.akujo.rite", clan, boss.apply(guardian(g)), maiden);
            case "wed", "noble", "free" -> Component.translatable("need.akujo." + c.how());
            default -> c.how().startsWith("boss:") ? Component.translatable("need.akujo.boss", boss.apply(c.how().substring(5))) : Component.translatable("need.akujo.level", c.how().substring(6));
        };
    }
}
