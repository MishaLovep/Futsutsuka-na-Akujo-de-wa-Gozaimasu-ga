package br.akujo.duel;

/** Criatura com barra de postura própria. Quando a postura quebra, ela fica aberta a um golpe crítico. */
public interface Poised {
    /** De 0 a 1, para mostrar na tela. */
    void posture(float part);
    /** A postura quebrou: parar tudo por esse tempo. */
    void stagger(int ticks);
    /** Quanto golpe aguenta antes de quebrar. */
    float poise();
}
