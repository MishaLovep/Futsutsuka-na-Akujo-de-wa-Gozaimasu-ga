package br.akujo.bonds;

import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

/** Entidade com quem se pode conversar. */
public interface Speaker {
    /** Identificador do corpo, por exemplo "reirin". */
    String personaId();

    /** Persona usada com este jogador; parentes tratam de modo diferente quem não é da família. */
    default String personaFor(ServerPlayer p) { return personaId(); }

    /** Quem realmente habita o corpo agora; difere do corpo durante a troca borboleta-rato. */
    default String soulId() { return personaId(); }

    /** Nome próprio, quando não é o da persona. */
    default String givenName() { return ""; }
    /** Clã, quando não é o da persona. */
    default String clanId() { return ""; }

    void startTalking(ServerPlayer p);
    void stopTalking();

    // Vida a dois

    /** Com quem se casou, ou null. */
    default UUID spouse() { return null; }
    default String spouseName() { return ""; }
    default void setSpouse(ServerPlayer p) { }
    /** Acompanha o jogador por um tempo; ticks negativos valem até segunda ordem e zero encerra. */
    default void follow(ServerPlayer p, int ticks) { }
    default boolean following() { return false; }
    /** Passa a morar onde está. */
    default void settle() { }
}
