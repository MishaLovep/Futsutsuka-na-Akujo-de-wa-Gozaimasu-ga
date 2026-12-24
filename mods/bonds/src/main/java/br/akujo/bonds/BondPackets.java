package br.akujo.bonds;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;

public final class BondPackets {
    /** Uma fala na tela. header = nome|título|clã. Sem opções, a tela fecha. */
    public record Talk(int entity, String header, int affection, String text, List<String> options) implements CustomPacketPayload {
        public static final Type<Talk> TYPE = new Type<>(AkujoBonds.id("talk"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Talk> CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Talk::entity, ByteBufCodecs.STRING_UTF8, Talk::header, ByteBufCodecs.INT, Talk::affection,
                ByteBufCodecs.STRING_UTF8, Talk::text, ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), Talk::options, Talk::new);
        @Override public Type<Talk> type() { return TYPE; }
    }

    /** Resposta do jogador: índice da opção, -1 ao fechar, -2 para pedir o diário; quest abandona uma missão. */
    public record Choose(int option, String quest) implements CustomPacketPayload {
        public static final Type<Choose> TYPE = new Type<>(AkujoBonds.id("choose"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Choose> CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, Choose::option, ByteBufCodecs.stringUtf8(128), Choose::quest, Choose::new);
        @Override public Type<Choose> type() { return TYPE; }
    }

    public record Relation(String name, String title, String clan, int affection) {
        static final StreamCodec<RegistryFriendlyByteBuf, Relation> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Relation::name, ByteBufCodecs.STRING_UTF8, Relation::title,
                ByteBufCodecs.STRING_UTF8, Relation::clan, ByteBufCodecs.INT, Relation::affection, Relation::new);
    }

    public record Entry(String id, String giver, String title, String desc, int progress, int count) {
        static final StreamCodec<RegistryFriendlyByteBuf, Entry> CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Entry::id, ByteBufCodecs.STRING_UTF8, Entry::giver, ByteBufCodecs.STRING_UTF8, Entry::title,
                ByteBufCodecs.STRING_UTF8, Entry::desc, ByteBufCodecs.INT, Entry::progress, ByteBufCodecs.INT, Entry::count, Entry::new);
    }

    public record Journal(List<Entry> quests, List<Relation> relations, int done) implements CustomPacketPayload {
        public static final Type<Journal> TYPE = new Type<>(AkujoBonds.id("journal"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Journal> CODEC = StreamCodec.composite(
                Entry.CODEC.apply(ByteBufCodecs.list()), Journal::quests, Relation.CODEC.apply(ByteBufCodecs.list()), Journal::relations,
                ByteBufCodecs.VAR_INT, Journal::done, Journal::new);
        @Override public Type<Journal> type() { return TYPE; }
    }

    static void init() {
        PayloadTypeRegistry.playS2C().register(Talk.TYPE, Talk.CODEC);
        PayloadTypeRegistry.playS2C().register(Journal.TYPE, Journal.CODEC);
        PayloadTypeRegistry.playC2S().register(Choose.TYPE, Choose.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Choose.TYPE, (c, ctx) -> {
            if (!c.quest().isEmpty()) { Quests.abandon(ctx.player(), c.quest()); Quests.sendJournal(ctx.player()); }
            else if (c.option() == -2) Quests.sendJournal(ctx.player());
            else Conversation.choose(ctx.player(), c.option());
        });
    }

    private BondPackets() {}
}
