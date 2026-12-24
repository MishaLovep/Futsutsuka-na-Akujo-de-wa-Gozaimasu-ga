package br.akujo.core.net;

import br.akujo.core.AkujoCore;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Efeito visual de um golpe, desenhado por br.akujo.core.client.fx.FxRender. Não causa dano: quem causa é o servidor.
 * Com source, a posição é relativa à entidade e acompanha o corpo dela.
 */
public record Fx(int kind, int source, Vec3 at, Vec3 dir, int color, float size, int life, int seed) implements CustomPacketPayload {
    /** Lua crescente de um corte; seed é a inclinação em graus. */
    public static final int SLASH = 0;
    /** Onda de choque que se abre no chão. */
    public static final int RING = 1;
    /** Coluna de luz. */
    public static final int PILLAR = 2;
    /** Espinhos que brotam: em círculo, ou em fila se dir tiver comprimento. */
    public static final int SPIKES = 3;
    /** Raio quebrado entre at e at + dir. */
    public static final int BOLT = 4;
    /** Rachaduras acesas no chão. */
    public static final int CRACK = 5;
    /** Estilhaços em cubos. */
    public static final int BURST = 6;
    /** Selo giratório no chão. */
    public static final int GLYPH = 7;
    /** Feixe contínuo de at até at + dir. */
    public static final int BEAM = 8;
    /** Parede em lua que avança por dir. */
    public static final int WAVE = 9;
    /** Tornado de fitas. */
    public static final int TORNADO = 10;
    /** Clarão na tela e tremor; size é a força. */
    public static final int FLASH = 11;
    /** Estrela de impacto virada para a câmera. */
    public static final int IMPACT = 12;
    /** Energia que se junta num ponto. */
    public static final int CHARGE = 13;
    /** Corpo celeste que cai de at + dir até at. */
    public static final int METEOR = 14;
    /** Pétalas, folhas ou penas em redemoinho. */
    public static final int PETALS = 15;

    public static final Type<Fx> TYPE = new Type<>(AkujoCore.id("fx"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Fx> CODEC = StreamCodec.of((b, f) -> {
        b.writeByte(f.kind); b.writeVarInt(f.source + 1); b.writeVec3(f.at); b.writeVec3(f.dir); b.writeInt(f.color); b.writeFloat(f.size); b.writeVarInt(f.life); b.writeInt(f.seed);
    }, b -> new Fx(b.readByte(), b.readVarInt() - 1, b.readVec3(), b.readVec3(), b.readInt(), b.readFloat(), b.readVarInt(), b.readInt()));
    @Override public Type<Fx> type() { return TYPE; }

    static void init() { PayloadTypeRegistry.playS2C().register(TYPE, CODEC); }

    public static void send(Level l, int kind, Vec3 at, Vec3 dir, int color, double size, int life, int seed) { cast(l, new Fx(kind, -1, at, dir, color, (float) size, life, seed), at); }
    public static void send(Level l, int kind, Vec3 at, Vec3 dir, int color, double size, int life) { send(l, kind, at, dir, color, size, life, l.random.nextInt()); }
    public static void send(Level l, int kind, Vec3 at, int color, double size, int life) { send(l, kind, at, Vec3.ZERO, color, size, life); }
    /** Preso à entidade, com deslocamento. */
    public static void attach(Entity e, int kind, Vec3 off, int color, double size, int life) { cast(e.level(), new Fx(kind, e.getId(), off, Vec3.ZERO, color, (float) size, life, e.level().random.nextInt()), e.position()); }
    public static void shake(Level l, Vec3 at, double force, int life) { send(l, FLASH, at, 0, force, life); }

    private static void cast(Level l, Fx f, Vec3 at) {
        if (l instanceof ServerLevel s) for (var p : s.players()) if (p.distanceToSqr(at) < 110 * 110 && ServerPlayNetworking.canSend(p, TYPE)) ServerPlayNetworking.send(p, f);
    }
}
