package br.akujo.jobs;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class JobPackets {
    public record State(List<String> active, Map<String, Integer> levels, Map<String, Integer> xp, boolean open) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(AkujoJobs.id("state"));
        private static final StreamCodec<io.netty.buffer.ByteBuf, Map<String, Integer>> MAP = ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT);
        public static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), State::active, MAP, State::levels, MAP, State::xp, ByteBufCodecs.BOOL, State::open, State::new);
        @Override public Type<State> type() { return TYPE; }
    }

    public record Toggle(String job) implements CustomPacketPayload {
        public static final Type<Toggle> TYPE = new Type<>(AkujoJobs.id("toggle"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Toggle> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(32), Toggle::job, Toggle::new);
        @Override public Type<Toggle> type() { return TYPE; }
    }

    static void init() {
        PayloadTypeRegistry.playS2C().register(State.TYPE, State.CODEC);
        PayloadTypeRegistry.playC2S().register(Toggle.TYPE, Toggle.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Toggle.TYPE, (t, c) -> JobData.of(c.player()).toggle(c.player(), t.job()));
    }
    private JobPackets() {}
}
