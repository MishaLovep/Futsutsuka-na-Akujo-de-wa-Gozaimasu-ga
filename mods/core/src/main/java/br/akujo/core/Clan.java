package br.akujo.core;

import net.minecraft.network.chat.Component;

/** Os cinco clãs da corte, cada um ligado a um dos cinco elementos. */
public enum Clan {
    KOU("kou", 0xE8B23A, 0x8A5A12, "黄"),
    SHU("shu", 0xD8362F, 0x6E1018, "朱"),
    KIN("kin", 0xEDE6D0, 0xB08D3C, "金"),
    RAN("ran", 0x4C7BD0, 0x1E2F6B, "藍"),
    GEN("gen", 0x4A4F63, 0x14161F, "玄");

    public final String id;
    public final int color;
    public final int dark;
    public final String kanji;

    Clan(String id, int color, int dark, String kanji) {
        this.id = id; this.color = color; this.dark = dark; this.kanji = kanji;
    }

    /** Cor legível sobre fundo escuro. */
    public int text() { return this == GEN ? 0x9DB1D8 : color; }
    public Component display() { return Component.translatable("clan.akujo." + id).withColor(text()); }
    public Component element() { return Component.translatable("element.akujo." + id).withColor(text()); }

    public static Clan byId(String s) {
        for (Clan c : values()) if (c.id.equals(s)) return c;
        return null;
    }
}
