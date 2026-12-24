package br.akujo.bestiary;

import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

/** Uma marca no mundo. Abertura zero indica disco, negativa indica a meia largura da faixa. */
public record Signal(int source, Vec3 center, float radius, float yaw, float angle, int ticks) implements CustomPacketPayload {
    public static final Type<Signal> TYPE = new Type<>(AkujoBestiary.id("signal"));
    public static final StreamCodec<RegistryFriendlyByteBuf,Signal> CODEC = StreamCodec.of((b,s) -> {
        b.writeVarInt(s.source); b.writeVec3(s.center); b.writeFloat(s.radius);
        b.writeFloat(s.yaw); b.writeFloat(s.angle); b.writeVarInt(s.ticks);
    }, b -> new Signal(b.readVarInt(),b.readVec3(),b.readFloat(),b.readFloat(),b.readFloat(),b.readVarInt()));
    @Override public Type<Signal> type() { return TYPE; }
    static void send(Boss boss, Vec3 c, double r, float yaw, float angle, int duration) {
        Signal packet=new Signal(boss.getId(),c,(float)r,yaw,angle,duration);
        for (var player : PlayerLookup.tracking(boss))
            if (ServerPlayNetworking.canSend(player,TYPE)) ServerPlayNetworking.send(player,packet);
    }
}
