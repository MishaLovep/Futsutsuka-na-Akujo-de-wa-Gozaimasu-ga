package br.akujo.origins;

/** Posição de nascimento. O renome conquistado permite subir. */
public enum Rank {
    COMMON(50, 0, 0), COURT(28, 120, 40), NOBLE(16, 350, 120), HEIR(6, 900, 250);

    public final int weight, renown, coins;
    Rank(int w, int r, int c) { weight = w; renown = r; coins = c; }
    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    public Rank next() { return this == HEIR ? null : values()[ordinal() + 1]; }
    static Rank byId(String s) { for (Rank r : values()) if (r.id().equals(s)) return r; return COMMON; }
    static Rank roll(java.util.Random r) { int n = r.nextInt(100); for (Rank k : values()) { n -= k.weight; if (n < 0) return k; } return COMMON; }
}
