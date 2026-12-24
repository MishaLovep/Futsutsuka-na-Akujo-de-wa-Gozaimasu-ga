package br.akujo.core.client;

import br.akujo.core.AkujoCore;
import br.akujo.core.Clan;
import net.minecraft.resources.ResourceLocation;

/** Aparência das telas: uma para cada clã e uma para quem ainda não escolheu. */
public enum Theme {
    KOU(0xF8E8C4, 0xFFD86A, 0xC0A070, 0xF0B84A, false), SHU(0xFFE4D0, 0xFFB060, 0xC89080, 0xF0543A, false), KIN(0x4A3418, 0x8A5A14, 0x8A7450, 0xC08A2A, true),
    RAN(0xE0ECFF, 0xC0E088, 0x90A4D0, 0x7AA4F0, false), GEN(0xE4EEFC, 0xD4E4F8, 0x8C9CB8, 0x9AB4DC, false), COURT(0xFFE8F4, 0xFFD0EC, 0xC098B4, 0xE08AC8, false);

    public final int text, title, muted, accent;
    /** Fundo claro: o texto é escuro e sem sombra. */
    public final boolean light;

    Theme(int text, int title, int muted, int accent, boolean light) { this.text = 0xFF000000 | text; this.title = 0xFF000000 | title; this.muted = 0xFF000000 | muted; this.accent = accent; this.light = light; }

    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    public static Theme of(Clan c) { return c == null ? COURT : valueOf(c.name()); }
    /** Tema do clã do jogador. */
    public static Theme mine() { return of(AkujoCoreClient.clan); }
    ResourceLocation sprite(String n) { return AkujoCore.id(id() + "/" + n); }
    public ResourceLocation scene() { return AkujoCore.id("textures/gui/scene/" + id() + ".png"); }
    public ResourceLocation crest() { return AkujoCore.id("textures/gui/crest/" + id() + ".png"); }
    public ResourceLocation petal() { return AkujoCore.id("textures/gui/petal/" + id() + ".png"); }
}
