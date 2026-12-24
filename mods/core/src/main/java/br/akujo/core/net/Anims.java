package br.akujo.core.net;

import br.akujo.core.AkujoCore;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Avisa quem está vendo a entidade para tocar um movimento: colher, plantar, regar, curvar-se, rolar... */
public final class Anims {
    public record Play(int entity, String name) implements CustomPacketPayload {
        public static final Type<Play> TYPE = new Type<>(AkujoCore.id("anim"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Play> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Play::entity, ByteBufCodecs.STRING_UTF8, Play::name, Play::new);
        @Override public Type<Play> type() { return TYPE; }
    }

    static void init() { PayloadTypeRegistry.playS2C().register(Play.TYPE, Play.CODEC); }

    public static void play(LivingEntity e, String name) {
        if (e.level().isClientSide) return;
        Play p = new Play(e.getId(), name);
        for (ServerPlayer q : PlayerLookup.tracking(e)) if (q != e) ServerPlayNetworking.send(q, p);
        if (e instanceof ServerPlayer s) ServerPlayNetworking.send(s, p);
    }
    private Anims() {}
}
