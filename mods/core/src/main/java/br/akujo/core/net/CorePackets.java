package br.akujo.core.net;

import br.akujo.core.AkujoCore;
import br.akujo.core.Clan;
import br.akujo.core.Cultivator;
import br.akujo.core.magic.Spells;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public final class CorePackets {
    public record Sync(float qi, String clan, List<String> spells, String selected) implements CustomPacketPayload {
        public static final Type<Sync> TYPE = new Type<>(AkujoCore.id("sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Sync> CODEC = StreamCodec.composite(
                ByteBufCodecs.FLOAT, Sync::qi, ByteBufCodecs.STRING_UTF8, Sync::clan,
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), Sync::spells, ByteBufCodecs.STRING_UTF8, Sync::selected, Sync::new);
        @Override public Type<Sync> type() { return TYPE; }
    }

    public record OpenClans() implements CustomPacketPayload {
        public static final Type<OpenClans> TYPE = new Type<>(AkujoCore.id("open_clans"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenClans> CODEC = StreamCodec.unit(new OpenClans());
        @Override public Type<OpenClans> type() { return TYPE; }
    }

    /** action: "cast", "select" ou "clan". */
    public record Action(String action, String value) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(AkujoCore.id("action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Action> CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(32), Action::action, ByteBufCodecs.stringUtf8(64), Action::value, Action::new);
        @Override public Type<Action> type() { return TYPE; }
    }

    /** Arte ensinada a quem entra no clã. */
    public static String firstArt(Clan c) {
        return switch (c) { case KOU -> "earth_guard"; case SHU -> "crimson_flame"; case KIN -> "golden_blades"; case RAN -> "spring_breeze"; case GEN -> "water_step"; };
    }

    public static void joinClan(net.minecraft.server.level.ServerPlayer p, Clan clan) {
        Cultivator c = Cultivator.of(p);
        c.clan = clan.id;
        String first = firstArt(clan);
        Cultivator.learn(p, first);
        c.sync(p);
        p.sendSystemMessage(Component.translatable("msg.akujo.joined", clan.display(), Spells.get(first).display()));
    }

    public static void init() {
        Anims.init(); Fx.init();
        PayloadTypeRegistry.playS2C().register(Sync.TYPE, Sync.CODEC);
        PayloadTypeRegistry.playS2C().register(OpenClans.TYPE, OpenClans.CODEC);
        PayloadTypeRegistry.playC2S().register(Action.TYPE, Action.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Action.TYPE, (a, ctx) -> {
            var p = ctx.player();
            Cultivator c = Cultivator.of(p);
            switch (a.action()) {
                case "cast" -> Spells.tryCast(p, c.selected);
                case "select" -> { if (c.spells.contains(a.value())) { c.selected = a.value(); c.sync(p); } }
                case "clan" -> {
                    Clan clan = Clan.byId(a.value());
                    if (clan == null || !c.clan.isEmpty()) return; // a escolha é única
                    joinClan(p, clan);
                }
                default -> { }
            }
        });
    }

    private CorePackets() {}
}
