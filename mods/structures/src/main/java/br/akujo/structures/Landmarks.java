package br.akujo.structures;

import br.akujo.characters.Cast;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;

import static br.akujo.structures.Build.*;
import static br.akujo.structures.Canvas.*;
import static net.minecraft.core.Direction.*;

/** Um marco por região, feito com as madeiras e a paisagem do lugar. */
final class Landmarks {
    private static final BlockState AIR = Blocks.AIR.defaultBlockState(), WATER = Blocks.WATER.defaultBlockState();
    private static BlockState b(Block x) { return x.defaultBlockState(); }

    /** Moinho de Kou: roda d'água de sugi, canal e trigal. */
    static void watermill(Canvas c) {
        c.ground(0, 0, 17, 17, 20, (x, z) -> Math.abs(x) <= 1 && z > 2 ? paving(c, x, z) : x >= 9 && x <= 13 ? b(Blocks.COBBLESTONE) : grass(c, x, z));
        for (int z = -17; z <= 17; z++) for (int x = 10; x <= 12; x++) { c.set(x, -1, z, WATER); c.set(x, -2, z, b(Blocks.GRAVEL)); }
        for (int z = -17; z <= 17; z++) for (int x : new int[]{9, 13}) c.set(x, 0, z, c.noise(x, z, 4) == 0 ? b(Blocks.MOSSY_COBBLESTONE) : Math.abs(z) % 5 == 0 ? b(Blocks.COBBLESTONE_WALL) : slab("sugi", SlabType.BOTTOM));
        Pal p = Pal.KOU.rustic(1, true, "shoji_panel");
        hall(c, 1, -4, 6, 5, 6, p, false, "kitchen");
        // Roda
        int cy = 4, cz = -4, x0 = 11;
        for (int dy = -5; dy <= 5; dy++) for (int dz = -5; dz <= 5; dz++) {
            double k = Math.sqrt(dy * dy + dz * dz);
            boolean spoke = k < 4.6 && (dy == 0 || dz == 0 || Math.abs(dy) == Math.abs(dz));
            if (k > 5.4 || cy + dy < -1) continue;
            if (k >= 4.4) for (int x = x0 - 1; x <= x0 + 1; x++) c.set(x, cy + dy, cz + dz, x == x0 ? d("sugi_planks") : d("stripped_sugi_wood"));
            else if (spoke) c.set(x0, cy + dy, cz + dz, d("sugi_fence"));
        }
        for (int x = 8; x <= 12; x++) c.set(x, cy, cz, axis("stripped_sugi_log", Direction.Axis.X));
        farm(c, -11, 8, 5, 7, "rice", "sweet_potato"); farm(c, 5, 11, 3, 4, "tea", "chrysanthemum");
        for (int i = 0; i < 9; i++) { int x = -14 + c.noise(i, 3, 6), z = -13 + c.noise(i, 7, 7); c.set(x, 0, z, b(Blocks.HAY_BLOCK)); if (i % 3 == 0) c.set(x, 1, z, b(Blocks.HAY_BLOCK)); }
        c.set(-5, 0, 4, facing("rice_sack", SOUTH)); c.set(-6, 0, 4, facing("rice_sack", EAST)); c.set(7, 0, 4, b(Blocks.GRINDSTONE)); c.set(8, 0, 3, b(Blocks.BARREL));
        tree(c, -14, -4, "ginkgo", 0); tree(c, 15, 12, "ginkgo", 0);
        for (int s : new int[]{-1, 1}) c.set(3 * s, 0, 15, facing("stone_lantern", SOUTH));
        c.chest(-4, 1, -8, SOUTH, "village");
        c.npc(Cast.CLAN_MAN, 0, 3, 0, 5); c.npc(Cast.CLAN_WOMAN, 0, -5, 0, 7); c.npc(Cast.MERCHANT, -2, 0, 6);
    }

    /** Termas de Shu: águas quentes entre colunas de basalto e a forja aberta. */
    static void springs(Canvas c) {
        c.ground(0, 0, 17, 17, 22, (x, z) -> { int n = c.noise(x, z, 9); return Math.abs(x) <= 1 && z > 8 ? d("dark_paving") : n < 3 ? b(Blocks.SMOOTH_BASALT) : n < 5 ? b(Blocks.BLACKSTONE) : n == 5 ? b(Blocks.TUFF) : n == 6 ? b(Blocks.GRAVEL) : b(Blocks.POLISHED_BLACKSTONE_BRICKS); });
        // Três bacias em degraus
        int[][] pools = {{-7, 4, 5, 4, 0}, {-9, -6, 4, 4, 1}, {0, -11, 5, 3, 2}};
        for (int[] q : pools) for (int x = -q[2] - 1; x <= q[2] + 1; x++) for (int z = -q[3] - 1; z <= q[3] + 1; z++) {
            double k = x * x / (q[2] * q[2] + .1) + z * z / (q[3] * q[3] + .1);
            int X = q[0] + x, Z = q[1] + z, y = q[4] - 1;
            if (k <= 1) { for (int i = -1; i < y - 1; i++) c.set(X, i, Z, b(Blocks.TUFF)); c.set(X, y - 1, Z, b(c.noise(X, Z, 6) == 0 ? Blocks.MAGMA_BLOCK : Blocks.TUFF)); c.set(X, y, Z, WATER); }
            else if (k <= 1.9) for (int i = -1; i <= y; i++) c.set(X, i, Z, b(switch (c.noise(X, Z + i, 4)) { case 0 -> Blocks.BASALT; case 1 -> Blocks.BLACKSTONE; default -> Blocks.SMOOTH_BASALT; }));
        }
        for (int i = 0; i < 16; i++) { // colunas de basalto na borda
            double a = i * Math.PI * 2 / 16 + .2;
            int x = (int) Math.round(Math.cos(a) * 15), z = (int) Math.round(Math.sin(a) * 15), h = 2 + c.noise(x, z, 7);
            if (z > 9 && Math.abs(x) < 6) continue;
            for (int y = 0; y < h; y++) { c.set(x, y, z, b(Blocks.BASALT)); if (y < h - 2) { c.set(x + 1, y, z, b(Blocks.BASALT)); c.set(x, y, z - 1, b(Blocks.SMOOTH_BASALT)); } }
        }
        // Vapor
        for (int[] q : new int[][]{{-12, 5}, {-13, -7}, {5, -13}}) { c.set(q[0], -1, q[1], b(Blocks.HAY_BLOCK)); c.set(q[0], 0, q[1], b(Blocks.CAMPFIRE).setValue(CampfireBlock.SIGNAL_FIRE, true)); }
        // Pavilhão da forja
        int X = 9, Z = 1;
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) c.set(X + x, 0, Z + z, Math.max(Math.abs(x), Math.abs(z)) == 5 ? b(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB) : d("ember_planks"));
        for (int sx : new int[]{-4, 4}) for (int sz : new int[]{-4, 4}) for (int y = 1; y <= 5; y++) c.set(X + sx, y, Z + sz, d("ember_log"));
        for (int i = -3; i <= 3; i++) for (int s : new int[]{-4, 4}) { c.set(X + i, 5, Z + s, axis("ember_log", Direction.Axis.X)); c.set(X + s, 5, Z + i, axis("ember_log", Direction.Axis.Z)); }
        Pal p = new Pal("shu", "roof_red", "roof_black", "ember", "plaster_rose", "ember_slats", "painted_beam_red", "lattice_red", "maple", "red", "ember_planks");
        roof(c, X, 6, Z, 6, 6, p, true);
        c.set(X, 1, Z - 2, b(Blocks.LAVA_CAULDRON)); c.set(X - 1, 1, Z - 2, b(Blocks.BLAST_FURNACE)); c.set(X + 1, 1, Z - 2, b(Blocks.BLAST_FURNACE)); c.set(X, 1, Z + 1, b(Blocks.ANVIL)); c.set(X - 2, 1, Z + 1, b(Blocks.SMITHING_TABLE)); c.set(X + 2, 1, Z + 1, b(Blocks.GRINDSTONE));
        c.set(X - 3, 1, Z - 3, facing("weapon_rack", SOUTH)); c.set(X + 3, 1, Z - 3, facing("weapon_rack", SOUTH)); c.chest(X + 3, 1, Z + 2, WEST, "arena");
        for (int s : new int[]{-1, 1}) { c.set(3 * s, 0, 14, facing("stone_lantern", SOUTH)); c.set(-7 + 3 * s, 0, 10, facing("paper_umbrella", SOUTH)); c.set(-7 + 2 * s, 0, 11, facing("cushion_shu", NORTH)); }
        tree(c, -14, 12, "maple", 0); tree(c, 13, 12, "maple", 0);
        c.npc(Cast.CLAN_MAN, 1, X, 1, Z); c.npc(Cast.CLAN_WOMAN, 1, -4, 0, 10); c.npc(Cast.TRAVELER, -9, 0, 10);
    }

    /** Pavilhão da Lua de Kin: portal redondo, espelho d'água e um palco octogonal. */
    static void pavilion(Canvas c) {
        c.ground(0, 0, 17, 17, 24, (x, z) -> Math.hypot(x, z + 3) < 12.4 ? b(Blocks.SMOOTH_QUARTZ) : Math.abs(x) <= 1 && z > 8 ? d("jade_tile") : grass(c, x, z));
        for (int x = -11; x <= 11; x++) for (int z = -14; z <= 8; z++) {
            double k = Math.hypot(x, z + 3);
            if (k < 10.6 && k > 5.6 && !(Math.abs(x) <= 1 && z > 0)) { c.set(x, -2, z, b(c.noise(x, z, 5) == 0 ? Blocks.GOLD_BLOCK : Blocks.CALCITE)); c.set(x, -1, z, WATER); int n = c.noise(x, z, 13); if (n == 0) c.set(x, 0, z, b(Blocks.LILY_PAD)); else if (n == 1) c.set(x, 0, z, b(Blocks.PINK_PETALS).canSurvive(c.level, c.world(x, 0, z)) ? b(Blocks.PINK_PETALS) : AIR); }
        }
        // Portal da lua
        for (int x = -7; x <= 7; x++) for (int y = 0; y <= 9; y++) {
            double k = Math.hypot(x, y - 4.2);
            if (k < 3.7 && y >= 0) { if (y == 0 && k > 3.4) c.set(x, 0, 12, d("golden_beam")); continue; }
            if (y <= 8 || Math.abs(x) < 7) c.set(x, y, 12, k < 4.7 ? d("golden_beam") : y == 9 ? d("roof_ivory") : d(Math.abs(x) == 7 ? "stripped_hinoki_log" : "plaster_white"));
        }
        for (int x = -8; x <= 8; x++) { c.set(x, 9, 13, stairs("roof_ivory", NORTH, StairsShape.STRAIGHT)); c.set(x, 9, 11, stairs("roof_ivory", SOUTH, StairsShape.STRAIGHT)); c.set(x, 10, 12, slab("roof_yellow", SlabType.BOTTOM)); }
        for (int s : new int[]{-1, 1}) { c.set(5 * s, 5, 13, facing("banner_kin", SOUTH)); c.set(9 * s, 0, 13, facing("bronze_crane", SOUTH)); }
        // Pavilhão octogonal de dois telhados
        for (int x = -5; x <= 5; x++) for (int z = -5; z <= 5; z++) if (Math.abs(x) + Math.abs(z) <= 7) c.set(x, 0, z - 3, Math.abs(x) + Math.abs(z) == 7 || Math.max(Math.abs(x), Math.abs(z)) == 5 ? d("carved_cloud_stone") : d((x + z) % 2 == 0 ? "hinoki_planks" : "plum_planks"));
        for (int[] q : new int[][]{{4, 2}, {2, 4}, {-4, 2}, {-2, 4}, {4, -2}, {2, -4}, {-4, -2}, {-2, -4}}) { for (int y = 1; y <= 5; y++) c.set(q[0], y, q[1] - 3, d("stripped_plum_log")); c.set(q[0], 6, q[1] - 3, d("golden_beam")); }
        for (int i = -4; i <= 4; i++) for (int s : new int[]{-4, 4}) { if (Math.abs(i) <= 2) { c.set(i, 5, s - 3, d("lattice_gold")); c.set(s, 5, i - 3, d("lattice_gold")); if (s < 0 || Math.abs(i) > 1) c.set(i, 1, s - 3, d("hinoki_fence")); c.set(s, 1, i - 3, d("hinoki_fence")); } }
        int top = roof(c, 0, 7, -3, 6, 6, Pal.KIN, true);
        for (int y = 1; y <= 2; y++) c.set(0, top + y, -3, d("golden_beam"));
        c.set(0, 6, -3, b(Blocks.CHAIN)); c.set(0, 5, -3, hanging("lantern_gold")); c.set(0, 1, -5, facing("gong", SOUTH)); tea(c, 0, -2, Pal.KIN); c.set(3, 1, -5, facing("ikebana", SOUTH)); c.chest(-3, 1, -5, SOUTH, "tower");
        for (int z = 2; z <= 8; z++) for (int x = -1; x <= 1; x++) { c.set(x, -1, z, d("hinoki_planks")); if (x != 0 && z % 3 == 0) c.set(x * 2, 0, z, d("hinoki_fence")); }
        for (int s : new int[]{-1, 1}) { bed(c, 14 * s, 4, 2, 4, Pal.KIN); tree(c, 14 * s, -12, "plum", 0); }
        c.npc(Cast.CLAN_WOMAN, 2, 2, 1, -1); c.npc(Cast.COURT_LADY, -5, 0, 14); c.npc(Cast.CLAN_MAN, 2, 5, 0, 15);
    }

    /** Casa das Glicínias: plataformas em volta de uma cânfora gigante. */
    static void treehouse(Canvas c) {
        c.ground(0, 0, 17, 17, 6, (x, z) -> c.noise(x, z, 3) == 0 ? b(Blocks.MOSS_BLOCK) : c.noise(x, z, 5) == 0 ? b(Blocks.PODZOL) : b(Blocks.GRASS_BLOCK));
        for (int y = -2; y <= 23; y++) { double r = y < 2 ? 3.4 : y < 16 ? 2.4 : 1.6; for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) if (Math.hypot(x, z) <= r) c.set(x, y, z, d("camphor_log")); }
        for (int i = 0; i < 6; i++) { double a = i * Math.PI / 3 + .4; for (int k = 3; k < 7; k++) c.set((int) Math.round(Math.cos(a) * k), Math.max(-1, 2 - k / 2), (int) Math.round(Math.sin(a) * k), d("camphor_wood")); }
        // Copa com cachos pendentes
        BlockState camphor = d("camphor_leaves").setValue(LeavesBlock.PERSISTENT, true), wist = d("wisteria_leaves").setValue(LeavesBlock.PERSISTENT, true);
        int[][] puffs = {{0, 25, 0, 6}, {8, 21, 3, 5}, {-8, 21, -3, 5}, {3, 21, -9, 5}, {-4, 21, 9, 5}, {9, 20, -7, 4}, {-9, 20, 7, 4}};
        for (int[] q : puffs) {
            for (int k = 0; k <= 10; k++) { double t = k / 10.0; c.set((int) Math.round(q[0] * t), (int) Math.round(16 + (q[1] - 16) * t), (int) Math.round(q[2] * t), d("camphor_wood")); }
            c.columns(q[0], q[2], q[3], q[3], (x, z) -> { for (int y = -3; y <= 3; y++) { double k = Math.pow(x - q[0], 2) + Math.pow(z - q[2], 2) + y * y * 2.4; if (k <= q[3] * q[3] && c.get(x, q[1] + y, z).isAir()) c.set(x, q[1] + y, z, c.noise(x + y * 7, z, 5) < 2 ? wist : camphor); }
                if (Math.hypot(x - q[0], z - q[2]) < q[3] - 1 && c.noise(x, z, 4) == 0) for (int y = 1; y <= 2 + c.noise(z, x, 4); y++) if (c.get(x, q[1] - 2 - y, z).isAir()) c.set(x, q[1] - 2 - y, z, wist); });
        }
        // Dois andares e escada em espiral
        int[][] floors = {{6, 8}, {12, 7}};
        for (int[] f : floors) c.columns(0, 0, f[1], f[1], (x, z) -> {
            double k = Math.hypot(x, z);
            if (k > f[1] || k <= 2.4) return;
            c.set(x, f[0], z, d(k > f[1] - 1.1 ? "stripped_wisteria_log" : (x + z) % 5 == 0 ? "camphor_planks" : "wisteria_planks"));
            if (k > f[1] - 1.1) { c.set(x, f[0] + 1, z, d("wisteria_fence")); if (c.noise(x, z, 9) == 0) c.set(x, f[0] - 1, z, hanging("lantern_violet")); }
            for (int y = 1; y <= 3; y++) if (k <= f[1] - 1.1 && !c.get(x, f[0] + y, z).is(net.minecraft.tags.BlockTags.LOGS)) c.set(x, f[0] + y, z, AIR);
        });
        for (int i = 0; i < 24; i++) { // meio bloco por passo, do chão ao segundo andar
            double a = Math.PI / 2 + i * .42; int y = i / 2;
            for (double k = 3; k <= 4.6; k += .8) { int x = (int) Math.round(Math.cos(a) * k), z = (int) Math.round(Math.sin(a) * k); for (int q = 1; q <= 3; q++) if (!c.get(x, y + q, z).is(net.minecraft.tags.BlockTags.LOGS)) c.set(x, y + q, z, AIR); c.set(x, y, z, slab("camphor", i % 2 == 0 ? SlabType.BOTTOM : SlabType.TOP)); }
        }
        // Cabana de leitura no primeiro andar
        for (int x = -7; x <= -4; x++) for (int z = -2; z <= 2; z++) { boolean e = x == -7 || Math.abs(z) == 2; for (int y = 7; y <= 9; y++) c.set(x, y, z, e ? x == -7 && z != 0 ? d("scroll_shelf") : d("wisteria_slats") : AIR); c.set(x, 10, z, slab("roof_violet", SlabType.BOTTOM)); }
        c.set(-6, 7, 0, facing("writing_desk", EAST)); c.set(-5, 7, 0, facing("cushion_ran", WEST)); c.set(-6, 7, 1, facing("floor_lamp", EAST));
        c.chest(5, 13, 0, WEST, "library"); c.set(4, 13, 3, facing("tea_table", SOUTH)); c.set(5, 13, 3, facing("cushion_ran", WEST)); c.set(-4, 13, 3, facing("bonsai", SOUTH)); c.set(6, 7, 2, facing("ikebana", WEST));
        for (int i = 0; i < 26; i++) { int x = c.noise(i, 1, 33) - 16, z = c.noise(i, 2, 33) - 16; if (Math.hypot(x, z) > 7) { int n = c.noise(i, 5, 5); c.set(x, 0, z, b(n == 0 ? Blocks.FLOWERING_AZALEA : n == 1 ? Blocks.MOSS_CARPET : n == 2 ? Blocks.ALLIUM : n == 3 ? Blocks.FERN : Blocks.MOSSY_COBBLESTONE_SLAB)); } }
        for (int s : new int[]{-1, 1}) c.set(3 * s, 0, 14, facing("stone_lantern", SOUTH));
        for (int z = 6; z <= 17; z++) for (int x = -1; x <= 1; x++) if (c.noise(x, z, 4) > 0) c.set(x, -1, z, d("dark_paving"));
        c.npc(Cast.CLAN_MAN, 3, -5, 7, 1); c.npc(Cast.CLAN_WOMAN, 3, 5, 0, 9); c.npc(Cast.TRAVELER, 4, 13, 1);
    }

    /** Abrigo do Gelo de Gen: cabana de troncos, fogueira e pesca no lago congelado. */
    static void lodge(Canvas c) {
        c.ground(0, 0, 17, 17, 16, (x, z) -> Math.abs(x) <= 1 && z > 3 ? b(Blocks.DIRT_PATH) : b(c.noise(x, z, 6) == 0 ? Blocks.PACKED_ICE : Blocks.SNOW_BLOCK));
        int hw = 6, hd = 4, X = -6, Z = -7;
        for (int x = -hw; x <= hw; x++) for (int z = -hd; z <= hd; z++) {
            boolean ex = Math.abs(x) == hw, ez = Math.abs(z) == hd;
            c.set(X + x, 0, Z + z, d("black_pine_planks")); c.set(X + x, -1, Z + z, b(Blocks.COBBLED_DEEPSLATE));
            for (int y = 1; y <= 4; y++) c.set(X + x, y, Z + z, !ex && !ez ? AIR : ex && ez ? d("black_pine_log") : y == 2 && Math.floorMod(ez ? x : z, 4) == 2 ? d("shoji_panel") : ez ? axis("black_pine_log", Direction.Axis.X) : axis("black_pine_log", Direction.Axis.Z));
        }
        for (int k = 0; k <= hd + 1; k++) for (int x = -hw - 1; x <= hw + 1; x++) { // telhado íngreme de duas águas
            int y = 4 + k;
            c.set(X + x, y, Z + hd + 1 - k, stairs("thatch", NORTH, StairsShape.STRAIGHT)); c.set(X + x, y, Z - hd - 1 + k, stairs("thatch", SOUTH, StairsShape.STRAIGHT));
            c.set(X + x, y + 1, Z + hd + 1 - k, k > hd ? AIR : b(Blocks.SNOW).setValue(SnowLayerBlock.LAYERS, 1).canSurvive(c.level, c.world(X + x, y + 1, Z + hd + 1 - k)) ? b(Blocks.SNOW) : AIR);
            if (Math.abs(x) == hw) for (int z = -hd - 1 + k + 1; z < hd + 1 - k; z++) c.set(X + x, y, Z + z, d("frost_pine_slats"));
        }
        for (int x = -hw - 1; x <= hw + 1; x++) c.set(X + x, 4 + hd + 1, Z, d("black_pine_planks"));
        c.door(X + 1, 1, Z + hd, "black_pine_door", NORTH); c.set(X + 1, 0, Z + hd + 1, stairs("black_pine", NORTH, StairsShape.STRAIGHT));
        c.set(X, 1, Z, facing("irori", SOUTH)); c.set(X - 1, 1, Z, facing("cushion_gen", EAST)); c.set(X + 1, 1, Z, facing("cushion_gen", WEST)); c.set(X, 4, Z, hanging("lantern_blue"));
        c.set(X - 5, 1, Z - 3, b(Blocks.BLACK_BED).setValue(BedBlock.FACING, NORTH).setValue(BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD)); c.set(X - 5, 1, Z - 2, b(Blocks.BLACK_BED).setValue(BedBlock.FACING, NORTH).setValue(BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT));
        c.set(X + 5, 1, Z - 3, facing("weapon_rack", WEST)); c.set(X + 5, 1, Z - 2, facing("weapon_rack", WEST)); c.set(X + 3, 1, Z - 3, b(Blocks.SMOKER)); c.set(X + 2, 1, Z - 3, b(Blocks.BARREL)); c.chest(X + 5, 1, Z + 2, WEST, "rest");
        // Lago congelado
        for (int x = 2; x <= 16; x++) for (int z = -14; z <= 2; z++) { double k = Math.pow((x - 9) / 7.0, 2) + Math.pow((z + 6) / 8.0, 2); if (k <= 1) { c.set(x, -2, z, WATER); c.set(x, -3, z, b(Blocks.GRAVEL)); c.set(x, -1, z, b(c.noise(x, z, 5) == 0 ? Blocks.BLUE_ICE : Blocks.PACKED_ICE)); } }
        for (int[] q : new int[][]{{7, -8}, {11, -4}}) { c.set(q[0], -1, q[1], WATER); c.set(q[0] + 1, 0, q[1], d("frost_pine_fence")); c.set(q[0] - 1, 0, q[1], b(Blocks.BARREL)); }
        // Fogueira com bancos de tronco e varal de peixe
        c.set(5, 0, 9, b(Blocks.CAMPFIRE)); for (int[] q : new int[][]{{5, 6}, {5, 12}}) for (int x = -1; x <= 1; x++) c.set(q[0] + x, 0, q[1], axis("stripped_frost_pine_log", Direction.Axis.X));
        for (int z = 7; z <= 11; z++) { for (int y = 0; y <= 2; y++) if (z == 7 || z == 11) c.set(11, y, z, d("black_pine_log")); c.set(11, 3, z, axis("black_pine_log", Direction.Axis.Z)); if (z % 2 == 0) c.set(11, 2, z, b(Blocks.CHAIN)); }
        for (int i = 0; i < 5; i++) { int x = 14 - (i % 2) * 28 + c.noise(i, 1, 3), z = 14 - i * 5, h = 4 + c.noise(i, 9, 5); for (int y = 0; y < h; y++) { c.set(x, y, z, b(y > h / 2 ? Blocks.BLUE_ICE : Blocks.PACKED_ICE)); if (y < h / 2) { c.set(x + 1, y, z, b(Blocks.PACKED_ICE)); c.set(x, y, z + 1, b(Blocks.PACKED_ICE)); } } }
        tree(c, -14, 9, "pine", 0); tree(c, -9, 13, "pine", 0);
        for (int s : new int[]{-1, 1}) c.set(3 * s, 0, 15, facing("stone_lantern", SOUTH));
        c.npc(Cast.CLAN_MAN, 4, 7, 0, 8); c.npc(Cast.CLAN_WOMAN, 4, -4, 0, 1); c.npc(Cast.TRAVELER, 3, 0, 10);
    }
    private Landmarks() {}
}
