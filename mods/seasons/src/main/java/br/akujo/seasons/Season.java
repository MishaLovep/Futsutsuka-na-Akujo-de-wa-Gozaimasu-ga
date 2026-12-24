package br.akujo.seasons;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

/** Ano de 48 dias: quatro estações de 12. Sai direto do relógio do mundo, igual no servidor e no cliente. */
public enum Season {
    SPRING(0xF2A0C0), SUMMER(0x8AD060), AUTUMN(0xE8903A), WINTER(0xA8D0F0);

    public static final int DAYS = 12;
    public final int color;
    Season(int c) { color = c; }

    public static long day(Level l) { return l.getDayTime() / 24000; }
    public static Season of(Level l) { return ofDay(day(l)); }
    public static Season ofDay(long d) { return values()[(int) Math.floorMod(d / DAYS, 4L)]; }
    /** Dia dentro da estação, de 1 a 12. */
    public static int date(Level l) { return (int) Math.floorMod(day(l), (long) DAYS) + 1; }
    public static long year(Level l) { return day(l) / (DAYS * 4) + 1; }
    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    public Component display() { return Component.translatable("season.akujo." + id()).withColor(color); }
}
