package br.akujo.characters;

/** Elenco. Os nomeados têm persona própria; os demais são figurantes da corte. */
public enum Cast {
    REIRIN(0xF2C14E, 0x2B1B22, .93f, Role.ARCHER), KEIGETSU(0xD8362F, 0x2B1B22, .97f, Role.NONE), GYOUMEI(0x2A2E4F, 0xE8B23A, 1.06f, Role.NONE),
    SHINU(0x26324F, 0x6FA3D8, 1.08f, Role.SWORD), LEELEE(0xC2502E, 0xF3D9B0, .92f, Role.NONE), TOUSETSU(0xE8B23A, 0x3A4668, .98f, Role.SWORD),
    SEIKA(0xF4ECD2, 0xC99B3B, .97f, Role.NONE), HOUSHUN(0x8FA9E0, 0xC9B4E8, .84f, Role.NONE), KASUI(0x2B2F3F, 0x9DB1C9, 1.0f, Role.NONE),
    KENSHUU(0xC98A1E, 0xFFF0C0, 1.0f, Role.NONE), GABI(0x9E1C2B, 0xF0B45A, .99f, Role.NONE), UNRAN(0x8A6A48, 0xB34A2C, 1.04f, Role.SWORD),
    KEIKOU(0xD79B2A, 0x5A3A1A, 1.12f, Role.SWORD), KEISHOU(0xE6C46A, 0x4A5F8F, 1.05f, Role.NONE),
    COURT_LADY(0xD9A8B4, 0x7FA39A, .94f, Role.NONE), EAGLE_GUARD(0x33415E, 0xB08D3C, 1.05f, Role.SWORD),
    SOUTHERN_VILLAGER(0x9C7A52, 0x6E8A5A, .98f, Role.NONE), MERCHANT(0x5E8A72, 0xE0B050, 1.0f, Role.NONE),
    INNKEEPER(0x8A4A2A, 0xF0D8A0, .96f, Role.NONE), TRAVELER(0x6A7A8A, 0xC8A868, 1.0f, Role.NONE),
    /** Moradores das vilas; a variação é o clã. */
    CLAN_MAN(0x8A6A3A, 0xE0C080, 1.02f, Role.NONE), CLAN_WOMAN(0xC88A9A, 0xF0E0C0, .95f, Role.NONE),
    /** Família do jogador; a variação é o clã. */
    FATHER(0x7A5A3A, 0xD0B080, 1.05f, Role.NONE), MOTHER(0xB87A8A, 0xF0D8C0, .97f, Role.NONE), BROTHER(0x5A6A8A, 0xD0C0A0, 1.0f, Role.NONE), SISTER(0xE0A0B0, 0xFFF0D0, .72f, Role.NONE), GRANDMOTHER(0x9A9AA0, 0xE0D0C0, .88f, Role.NONE),
    /** Adultos com quem se pode namorar e casar; a variação é o clã. */
    SUITOR_MAN(0x3A4A7A, 0xF0C060, 1.07f, Role.SWORD), SUITOR_WOMAN(0xC04A7A, 0xFFE0A0, .98f, Role.NONE);

    public enum Role { NONE, SWORD, ARCHER }

    public final int eggA, eggB;
    public final float scale;
    public final Role role;

    Cast(int a, int b, float scale, Role r) { eggA = a; eggB = b; this.scale = scale; role = r; }

    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    public int variants() { return ordinal() >= CLAN_MAN.ordinal() ? 5 : 3; }
    public boolean family() { return ordinal() >= FATHER.ordinal() && ordinal() <= GRANDMOTHER.ordinal(); }
    public boolean suitor() { return this == SUITOR_MAN || this == SUITOR_WOMAN; }
    public boolean named() { return ordinal() < COURT_LADY.ordinal(); }
}
