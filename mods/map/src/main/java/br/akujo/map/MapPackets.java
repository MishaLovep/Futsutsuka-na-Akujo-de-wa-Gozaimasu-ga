package br.akujo.map;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public final class MapPackets {
    /** key 0: este mundo não tem reino. */
    public record State(long key, byte[] cells, List<String> sites, String target, boolean open) implements CustomPacketPayload {
        public static final Type<State> TYPE = new Type<>(AkujoMap.id("state"));
        public static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_LONG, State::key, ByteBufCodecs.byteArray(4096), State::cells,
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), State::sites, ByteBufCodecs.STRING_UTF8, State::target, ByteBufCodecs.BOOL, State::open, State::new);
        @Override public Type<State> type() { return TYPE; }
    }

    /** Aviso na tela: entrada numa região ("region") ou lugar descoberto ("site"). */
    public record Notice(String kind, String name, String clan) implements CustomPacketPayload {
        public static final Type<Notice> TYPE = new Type<>(AkujoMap.id("notice"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Notice> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Notice::kind, ByteBufCodecs.STRING_UTF8, Notice::name, ByteBufCodecs.STRING_UTF8, Notice::clan, Notice::new);
        @Override public Type<Notice> type() { return TYPE; }
    }

    /** "open", "target" ou "travel". */
    public record Action(String action, String value) implements CustomPacketPayload {
        public static final Type<Action> TYPE = new Type<>(AkujoMap.id("action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Action> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(16), Action::action, ByteBufCodecs.stringUtf8(64), Action::value, Action::new);
        @Override public Type<Action> type() { return TYPE; }
    }

    static void init() {
        PayloadTypeRegistry.playS2C().register(State.TYPE, State.CODEC);
        PayloadTypeRegistry.playS2C().register(Notice.TYPE, Notice.CODEC);
        PayloadTypeRegistry.playC2S().register(Action.TYPE, Action.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Action.TYPE, (a, c) -> AkujoMap.act(c.player(), a.action(), a.value()));
    }
    private MapPackets() {}
}
