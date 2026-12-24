package br.akujo.rpg;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public final class RpgPackets {
    public record State(int level, int xp, int points, List<String> nodes, List<Integer> sheet, String vocation) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(AkujoRpg.id("state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, State::level, ByteBufCodecs.VAR_INT, State::xp,
                ByteBufCodecs.VAR_INT, State::points, ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), State::nodes,
                ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), State::sheet, ByteBufCodecs.STRING_UTF8, State::vocation, State::new);
        @Override public Type<State> type() { return TYPE; }
        /** sheet guarda os cinco atributos e, por último, os pontos livres. */
        public int stat(Stat s) { return s.ordinal() < sheet.size() ? sheet.get(s.ordinal()) : 0; }
        public int free() { return sheet.isEmpty() ? 0 : sheet.getLast(); }
    }

    public record Cooldown(int ticks) implements CustomPacketPayload {
        public static final Type<Cooldown> TYPE = new Type<>(AkujoRpg.id("cooldown"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Cooldown> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Cooldown::ticks, Cooldown::new);
        @Override public Type<Cooldown> type() { return TYPE; }
    }

    /** kind: "node", "stat", "vocation", "technique" ou "dodge". */
    public record Act(String kind, String value, float side, float front) implements CustomPacketPayload {
        public static final Type<Act> TYPE = new Type<>(AkujoRpg.id("act"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Act> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(16), Act::kind, ByteBufCodecs.stringUtf8(64), Act::value,
                ByteBufCodecs.FLOAT, Act::side, ByteBufCodecs.FLOAT, Act::front, Act::new);
        public Act(String kind, String value) { this(kind, value, 0, 0); }
        @Override public Type<Act> type() { return TYPE; }
    }

    static void cooldown(ServerPlayer p, int t) { ServerPlayNetworking.send(p, new Cooldown(t)); }

    static void init() {
        PayloadTypeRegistry.playS2C().register(State.TYPE, State.CODEC);
        PayloadTypeRegistry.playS2C().register(Cooldown.TYPE, Cooldown.CODEC);
        PayloadTypeRegistry.playC2S().register(Act.TYPE, Act.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Act.TYPE, (u, c) -> {
            ServerPlayer p = c.player();
            switch (u.kind()) {
                case "node" -> RpgData.of(p).unlock(p, u.value());
                case "stat" -> RpgData.of(p).raise(p, u.value());
                case "vocation" -> RpgData.of(p).follow(p, u.value());
                case "technique" -> Technique.use(p);
                case "dodge" -> Technique.dodge(p, u.side(), u.front());
                default -> { }
            }
        });
    }
    private RpgPackets() {}
}
