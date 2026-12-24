package br.akujo.structures;

/** Paleta de um clã: nenhuma residência repete as cores da outra. */
record Pal(String clan, String roof, String trim, String lacquer, String wall, String wall2, String beam, String lattice, String leaves, String lantern, String floor) {
    static final Pal KOU = new Pal("kou", "roof_yellow", "roof_jade", "lacquer_red", "plaster_cream", "plaster_white", "painted_beam_blue", "lattice_gold", "ginkgo", "gold", "ginkgo_planks");
    static final Pal SHU = new Pal("shu", "roof_red", "roof_black", "lacquer_black", "plaster_rose", "plaster_cream", "painted_beam_red", "lattice_red", "maple", "red", "maple_planks");
    static final Pal KIN = new Pal("kin", "roof_ivory", "roof_yellow", "lacquer_brown", "plaster_white", "plaster_rose", "golden_beam", "lattice_gold", "plum", "white", "hinoki_planks");
    static final Pal RAN = new Pal("ran", "roof_blue", "roof_violet", "lacquer_green", "plaster_white", "plaster_slate", "painted_beam_blue", "shoji_panel", "wisteria", "blue", "wisteria_planks");
    static final Pal GEN = new Pal("gen", "roof_black", "roof_blue", "lacquer_black", "plaster_slate", "plaster_white", "painted_beam_blue", "lattice_black", "plum", "violet", "black_pine_planks");
    /** Salão imperial: telhado amarelo com cumeeira vermelha. */
    static final Pal IMPERIAL = new Pal("kou", "roof_yellow", "roof_red", "lacquer_red", "plaster_white", "plaster_cream", "golden_beam", "lattice_red", "ginkgo", "red", "lacquer_brown_planks");
    static final Pal[] CLANS = {KOU, SHU, KIN, RAN, GEN};

    int index() { return java.util.List.of("kou", "shu", "kin", "ran", "gen").indexOf(clan); }
    String dougong() { return lacquer.contains("green") || lacquer.contains("black") ? "dougong_green" : "dougong_red"; }

    private static final String[][] WOODS = {{"ginkgo", "sugi"}, {"maple", "ember"}, {"plum", "hinoki"}, {"wisteria", "camphor"}, {"frost_pine", "black_pine"}};
    /** Uma das duas madeiras da região. */
    String wood(int i) { return WOODS[Math.max(0, index())][i & 1]; }
    /** Versão camponesa: madeira da região à vista, ripado e reboco. */
    Pal rustic(int i, boolean thatch, String lattice) {
        String w = wood(i), v = wood(i + 1);
        return new Pal(clan, thatch ? "thatch" : roof, thatch ? "thatch" : trim, w, i % 3 == 0 ? wall : v + "_slats", wall2, "stripped_" + v + "_log", lattice, leaves, lantern, v + "_planks");
    }

    static Pal of(String c) { for (Pal p : CLANS) if (p.clan.equals(c)) return p; return IMPERIAL; }
}
