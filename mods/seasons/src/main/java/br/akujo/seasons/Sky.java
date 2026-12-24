package br.akujo.seasons;

/** O que o céu faz agora em todo o mundo. Cada região dá a sua versão. */
public enum Sky {
    CLEAR, RAIN, STORM, SNOW,
    /** Fenômeno próprio da região: vento dourado, cinzas vivas, dança de pétalas, névoa ou aurora. */
    WONDER;

    public boolean wet() { return this == RAIN || this == STORM || this == SNOW; }
    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }

    /** Pesos por estação, na ordem dos valores. */
    static Sky roll(Season s, java.util.Random r) {
        int[] w = switch (s) { case SPRING -> new int[]{40, 34, 4, 0, 22}; case SUMMER -> new int[]{48, 16, 14, 0, 22}; case AUTUMN -> new int[]{42, 26, 8, 0, 24}; case WINTER -> new int[]{34, 0, 0, 44, 22}; };
        int n = r.nextInt(100);
        for (int i = 0; i < w.length; i++) { n -= w[i]; if (n < 0) return values()[i]; }
        return CLEAR;
    }
}
