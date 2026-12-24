package br.akujo.rpg;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public final class RpgPackets {
    public record State(int level, int xp, int points, List<String> nodes) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(AkujoRpg.id("state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, State::level, ByteBufCodecs.VAR_INT, State::xp,
                ByteBufCodecs.VAR_INT, State::points, ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), State::nodes, State::new);
        @Override public Type<State> type() { return TYPE; }
    }

    public record Unlock(String node) implements CustomPacketPayload {
        public static final Type<Unlock> TYPE = new Type<>(AkujoRpg.id("unlock"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Unlock> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(64), Unlock::node, Unlock::new);
        @Override public Type<Unlock> type() { return TYPE; }
    }

    static void init() {
        PayloadTypeRegistry.playS2C().register(State.TYPE, State.CODEC);
        PayloadTypeRegistry.playC2S().register(Unlock.TYPE, Unlock.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Unlock.TYPE, (u, c) -> RpgData.of(c.player()).unlock(c.player(), u.node()));
    }
    private RpgPackets() {}
}
