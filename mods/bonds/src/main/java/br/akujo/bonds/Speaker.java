package br.akujo.bonds;

import net.minecraft.server.level.ServerPlayer;

/** Entidade com quem se pode conversar. */
public interface Speaker {
    /** Identificador do corpo, por exemplo "reirin". */
    String personaId();

    /** Quem realmente habita o corpo agora; difere do corpo durante a troca borboleta-rato. */
    default String soulId() { return personaId(); }

    void startTalking(ServerPlayer p);

    void stopTalking();
}
