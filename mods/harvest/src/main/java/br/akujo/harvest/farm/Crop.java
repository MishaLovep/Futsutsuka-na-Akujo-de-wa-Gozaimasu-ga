package br.akujo.harvest.farm;

import br.akujo.core.Clan;
import br.akujo.seasons.Season;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Plantas contadas em dias. clan nulo cresce em qualquer região; regrow 0 colhe uma vez só. */
public record Crop(String id, Clan clan, Set<Season> seasons, int days, int regrow, int price, int food) {
    public static final Map<String, Crop> ALL = new LinkedHashMap<>();

    private static void c(String id, Clan k, String s, int days, int regrow, int price, int food) {
        Set<Season> e = EnumSet.noneOf(Season.class);
        for (char x : s.toCharArray()) e.add(switch (x) { case 'p' -> Season.SPRING; case 'v' -> Season.SUMMER; case 'o' -> Season.AUTUMN; default -> Season.WINTER; });
        ALL.put(id, new Crop(id, k, e, days, regrow, price, food));
    }

    static {
        // p primavera, v verão, o outono, i inverno
        c("strawberry", null, "p", 6, 3, 5, 3); c("corn", null, "vo", 8, 4, 6, 4); c("eggplant", null, "vo", 6, 4, 6, 3); c("leek", null, "ip", 5, 0, 5, 3);
        c("daikon", Clan.KOU, "po", 4, 0, 5, 3); c("millet", Clan.KOU, "vo", 5, 0, 6, 2); c("taro", Clan.KOU, "v", 6, 0, 8, 4); c("kabocha", Clan.KOU, "o", 8, 0, 14, 5);
        c("blood_tomato", Clan.SHU, "pv", 7, 3, 7, 3); c("fire_pepper", Clan.SHU, "v", 6, 3, 6, 2); c("ember_lily", Clan.SHU, "o", 7, 0, 16, 1); c("ash_root", Clan.SHU, "oi", 6, 0, 9, 3);
        c("pearl_rice", Clan.KIN, "p", 5, 0, 8, 2); c("saffron", Clan.KIN, "po", 6, 0, 15, 1); c("jade_melon", Clan.KIN, "v", 9, 0, 20, 6); c("amber_grape", Clan.KIN, "vo", 8, 3, 9, 3);
        c("moon_bean", Clan.RAN, "p", 6, 2, 6, 3); c("indigo_berry", Clan.RAN, "v", 7, 3, 6, 3); c("lotus_root", Clan.RAN, "vo", 6, 0, 11, 4); c("lantern_mushroom", Clan.RAN, "oi", 5, 0, 10, 3);
        c("cold_barley", Clan.GEN, "pv", 4, 0, 6, 2); c("blue_ginseng", Clan.GEN, "oi", 8, 0, 22, 2); c("snow_cabbage", Clan.GEN, "ip", 5, 0, 9, 4); c("frost_berry", Clan.GEN, "i", 7, 3, 10, 3);
    }
}
