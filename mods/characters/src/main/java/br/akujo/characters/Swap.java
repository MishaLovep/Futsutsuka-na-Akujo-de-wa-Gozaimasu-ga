package br.akujo.characters;

import net.minecraft.world.level.Level;

/** Troca borboleta-rato: em alguns dias, Reirin e Keigetsu acordam uma no corpo da outra. */
public final class Swap {
    public static boolean active(Level l) { return l.getDayTime() / 24000 % 6 >= 4; }
    private Swap() {}
}
