package br.akujo.wardrobe;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.LinkedHashMap;
import java.util.Map;

/** Roupas e adereços existentes; a lista vem de tools/gen_wardrobe.py. */
public final class Catalog {
    /** group: clã, "legend" ou "other"; how: o que é preciso para ganhar a peça. */
    public record Piece(String id, String group, String how) {}
    public static final Map<String, Piece> OUTFITS = new LinkedHashMap<>(), ACCESSORIES = new LinkedHashMap<>();
    static {
        try (var r = new BufferedReader(new InputStreamReader(Catalog.class.getResourceAsStream("/assets/akujo_wardrobe/catalog.txt")))) {
            for (String l; (l = r.readLine()) != null; ) { String[] q = l.split(" "); if (q[0].equals("outfit")) OUTFITS.put(q[1], new Piece(q[1], q[2], q[3])); else if (q[0].equals("acc")) ACCESSORIES.put(q[1], new Piece(q[1], "acc", q[2])); }
        } catch (IOException e) { throw new IllegalStateException(e); }
    }
    private Catalog() {}
}
