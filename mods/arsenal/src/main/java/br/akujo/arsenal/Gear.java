package br.akujo.arsenal;

import br.akujo.core.Clan;

/** Tipos de peça. As duas armas de cada clã têm peso, ritmo e alcance diferentes. */
public enum Gear {
    WEAPON, SIDEARM, PICKAXE, AXE, SHOVEL, HOE;

    public String id(Clan c) {
        return switch (this) {
            case WEAPON -> switch (c) { case KOU -> "guandao"; case SHU -> "katana"; case KIN -> "jian"; case RAN -> "yari"; case GEN -> "naginata"; };
            case SIDEARM -> switch (c) { case KOU -> "kanabo"; case SHU -> "twin_blades"; case KIN -> "war_fan"; case RAN -> "bo_staff"; case GEN -> "kama"; };
            default -> name().toLowerCase(java.util.Locale.ROOT);
        };
    }

    /** Dano somado ao do grau. */
    int damage(Clan c) { return this == WEAPON ? switch (c) { case KOU -> 6; case GEN -> 5; case RAN -> 3; default -> 4; } : switch (c) { case KOU -> 7; case RAN -> 2; case KIN, SHU -> 1; case GEN -> 2; }; }
    float speed(Clan c) { return this == WEAPON ? switch (c) { case KOU -> -3.0f; case GEN -> -2.8f; case RAN -> -2.6f; case SHU -> -2.2f; case KIN -> -2.3f; } : switch (c) { case KOU -> -3.2f; case RAN -> -1.9f; case KIN -> -1.4f; case SHU -> -1.2f; case GEN -> -1.7f; }; }
    double reach(Clan c) { return this == WEAPON ? switch (c) { case RAN -> 1.5; case KOU, GEN -> 1; default -> 0; } : c == Clan.RAN ? .5 : 0; }
}
