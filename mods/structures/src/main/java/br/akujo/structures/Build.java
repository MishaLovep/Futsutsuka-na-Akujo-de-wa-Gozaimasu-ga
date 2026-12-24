package br.akujo.structures;

import br.akujo.bestiary.AkujoBestiary;
import br.akujo.characters.Cast;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;

import static br.akujo.structures.Canvas.*;
import static net.minecraft.core.Direction.*;

/** Vocabulário arquitetônico: telhados curvos, salões, muros, jardins, e os conjuntos feitos com eles. */
final class Build {
    private static final BlockState AIR = Blocks.AIR.defaultBlockState(), WATER = Blocks.WATER.defaultBlockState();
    private static BlockState b(Block x) { return x.defaultBlockState(); }

    // ---------- Telhados

    /** Um anel de telhas subindo para o centro, com as quinas na cor de contraste. */
    private static void ring(Canvas c, int cx, int y, int cz, int a, int b, String main, String trim) {
        for (int x = -a + 1; x < a; x++) { c.set(cx + x, y, cz + b, stairs(main, NORTH, StairsShape.STRAIGHT)); c.set(cx + x, y, cz - b, stairs(main, SOUTH, StairsShape.STRAIGHT)); }
        for (int z = -b + 1; z < b; z++) { c.set(cx - a, y, cz + z, stairs(main, EAST, StairsShape.STRAIGHT)); c.set(cx + a, y, cz + z, stairs(main, WEST, StairsShape.STRAIGHT)); }
        c.set(cx - a, y, cz + b, stairs(trim, NORTH, StairsShape.OUTER_RIGHT)); c.set(cx + a, y, cz + b, stairs(trim, NORTH, StairsShape.OUTER_LEFT));
        c.set(cx + a, y, cz - b, stairs(trim, SOUTH, StairsShape.OUTER_RIGHT)); c.set(cx - a, y, cz - b, stairs(trim, SOUTH, StairsShape.OUTER_LEFT));
    }

    /** Beiral raso com pontas viradas para cima e lanternas nas quinas. */
    private static void eave(Canvas c, int cx, int y, int cz, int a, int b, Pal p, boolean lamps) {
        for (int x = -a; x <= a; x++) for (int s : new int[]{-1, 1}) c.set(cx + x, y, cz + s * b, slab(Math.abs(x) % 4 == 2 ? p.trim() : p.roof(), SlabType.TOP));
        for (int z = -b; z <= b; z++) for (int s : new int[]{-1, 1}) c.set(cx + s * a, y, cz + z, slab(Math.abs(z) % 4 == 2 ? p.trim() : p.roof(), SlabType.TOP));
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) {
            c.set(cx + sx * a, y, cz + sz * b, d(p.trim()));
            c.set(cx + sx * (a + 1), y + 1, cz + sz * (b + 1), slab(p.trim(), SlabType.BOTTOM));
            c.set(cx + sx * a, y + 1, cz + sz * b, slab(p.trim(), SlabType.BOTTOM));
            if (lamps) c.set(cx + sx * a, y - 1, cz + sz * b, hanging("lantern_" + p.lantern()));
        }
    }

    /** Telhado completo de quatro águas com cumeeira e dragões nas pontas. Devolve a altura da cumeeira. */
    static int roof(Canvas c, int cx, int y, int cz, int a, int b, Pal p, boolean lamps) {
        eave(c, cx, y, cz, a, b, p, lamps);
        a--; b--;
        int k = y + 1;
        for (; Math.min(a, b) > 0; a--, b--, k++) {
            ring(c, cx, k, cz, a, b, p.roof(), p.trim());
            // Forro sob as telhas: evita ver o céu por dentro
            if (k == y + 1) for (int x = -a + 1; x < a; x++) for (int z = -b + 1; z < b; z++) c.set(cx + x, y, cz + z, d(p.lacquer() + "_planks"));
        }
        boolean alongX = a >= b;
        int len = Math.max(a, b);
        for (int i = -len; i <= len; i++) c.set(cx + (alongX ? i : 0), k, cz + (alongX ? 0 : i), d(p.trim()));
        for (int i = -len + 1; i < len; i++) c.set(cx + (alongX ? i : 0), k + 1, cz + (alongX ? 0 : i), slab(p.trim(), SlabType.BOTTOM));
        if (len > 0) for (int s : new int[]{-1, 1})
            c.set(cx + (alongX ? s * len : 0), k + 1, cz + (alongX ? 0 : s * len), facing("ridge_dragon", alongX ? s > 0 ? EAST : WEST : s > 0 ? SOUTH : NORTH));
        else c.set(cx, k + 1, cz, b(Blocks.LIGHTNING_ROD));
        return k + 1;
    }

    // ---------- Salões

    /** Corpo do prédio: plataforma de pedra, pilares laqueados, treliças e vigas pintadas. */
    static void shell(Canvas c, int cx, int cz, int hw, int hd, int h, Pal p, boolean wide) {
        for (int x = -hw - 2; x <= hw + 2; x++) for (int z = -hd - 2; z <= hd + 2; z++) {
            boolean in = Math.abs(x) <= hw && Math.abs(z) <= hd, rim = Math.abs(x) == hw + 2 || Math.abs(z) == hd + 2;
            BlockState f = rim ? d("carved_cloud_stone") : !in ? d("paving_stone")
                    : Math.abs(x) >= hw - 1 || Math.abs(z) >= hd - 1 ? d(p.lacquer() + "_planks") : d(p.floor());
            c.set(cx + x, 0, cz + z, f);
        }
        for (int x = -2; x <= 2; x++) c.set(cx + x, 0, cz + hd + 3, stairs(Blocks.STONE_BRICK_STAIRS, NORTH));
        for (int s : new int[]{-3, 3}) c.set(cx + s, 0, cz + hd + 3, facing("stone_lantern", SOUTH));
        for (int x = -hw; x <= hw; x++) for (int z = -hd; z <= hd; z++) {
            boolean ex = Math.abs(x) == hw, ez = Math.abs(z) == hd;
            if (!ex && !ez) { for (int y = 1; y <= h; y++) c.set(cx + x, y, cz + z, AIR); continue; }
            int run = ez ? x : z, span = ez ? hw : hd;
            boolean pillar = ex && ez || Math.floorMod(run + span, 4) == 0 && Math.abs(run) > 1;
            Direction.Axis ax = ez ? Direction.Axis.X : Direction.Axis.Z;
            for (int y = 1; y <= h; y++) {
                BlockState s;
                if (pillar) s = d(p.lacquer() + "_pillar");
                else if (y == h) s = axis(p.beam(), ax);
                else if (y == 1) s = d(Math.floorMod(run, 4) == 2 ? p.wall2() : p.wall());
                else if (y == h - 1 && h > 4) s = d(p.wall());
                else s = Math.floorMod(Math.abs(run) + 1, 4) == 0 && !ez ? d(p.wall()) : d(p.lattice());
                c.set(cx + x, y, cz + z, s);
            }
        }
        // Mísulas sob o beiral e balaustrada na plataforma
        for (int x = -hw; x <= hw; x++) if (Math.floorMod(x + hw, 4) == 0 && Math.abs(x) > 2) { c.set(cx + x, h, cz + hd + 1, facing(p.dougong(), SOUTH)); c.set(cx + x, h, cz - hd - 1, facing(p.dougong(), NORTH)); }
        for (int z = -hd; z <= hd; z++) if (Math.floorMod(z + hd, 4) == 0) { c.set(cx + hw + 1, h, cz + z, facing(p.dougong(), EAST)); c.set(cx - hw - 1, h, cz + z, facing(p.dougong(), WEST)); }
        String rail = p.lacquer() + "_fence";
        for (int x = -hw - 2; x <= hw + 2; x++) { if (Math.abs(x) > 3) c.set(cx + x, 1, cz + hd + 2, d(rail)); c.set(cx + x, 1, cz - hd - 2, d(rail)); }
        for (int z = -hd - 1; z <= hd + 1; z++) for (int s : new int[]{-1, 1}) c.set(cx + s * (hw + 2), 1, cz + z, d(rail));
        // Entrada
        if (wide) for (int x = -1; x <= 1; x++) for (int y = 1; y <= 3; y++) c.set(cx + x, y, cz + hd, y == 3 ? facing("noren_" + p.clan(), SOUTH) : AIR);
        else { c.set(cx, 3, cz + hd, d(p.lattice())); c.door(cx, 1, cz + hd, !p.lacquer().startsWith("lacquer") ? p.lacquer() + "_door" : p.lattice().equals("shoji_panel") ? "shoji_door" : "lacquer_door", NORTH); }
        for (int s : new int[]{-1, 1}) {
            c.set(cx + 2 * s, 1, cz + hd, d(p.lacquer() + "_pillar")); c.set(cx + 2 * s, 2, cz + hd, d(p.lacquer() + "_pillar")); c.set(cx + 2 * s, 3, cz + hd, d(p.lacquer() + "_pillar"));
            c.set(cx + 2 * s, 3, cz + hd + 1, facing("banner_" + p.clan(), SOUTH));
            c.set(cx + 2 * s, h, cz + hd + 1, hanging("lantern_" + p.lantern()));
        }
    }

    /** Salão; com dois beirais ganha um segundo andar de treliça sob o telhado principal. */
    static int hall(Canvas c, int cx, int cz, int hw, int hd, int h, Pal p, boolean grand, String room) {
        shell(c, cx, cz, hw, hd, h, p, grand);
        int top;
        if (grand) {
            eave(c, cx, h + 1, cz, hw + 3, hd + 3, p, true);
            for (int k = 0; k < 3; k++) ring(c, cx, h + 2 + k, cz, hw + 2 - k, hd + 2 - k, p.roof(), p.trim());
            for (int x = -hw + 1; x < hw; x++) for (int z = -hd + 1; z < hd; z++) {
                boolean edge = Math.abs(x) == hw - 1 || Math.abs(z) == hd - 1, post = Math.abs(x) == hw - 1 && Math.abs(z) == hd - 1;
                for (int y = h + 1; y <= h + 7; y++) c.set(cx + x, y, cz + z, !edge ? AIR : post || y < h + 5 ? d(p.lacquer() + (post ? "_pillar" : "_planks")) : y == h + 7 ? axis(p.beam(), Math.abs(z) == hd - 1 ? Direction.Axis.X : Direction.Axis.Z) : d(p.lattice()));
            }
            top = roof(c, cx, h + 8, cz, hw + 2, hd + 2, p, true);
            // Lustres de lanternas e quatro colunas centrais
            for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) { int x = cx + sx * (hw - 3), z = cz + sz * (hd - 2); for (int y = 1; y <= h + 7; y++) c.set(x, y, z, y % 6 == 5 ? d("golden_beam") : d(p.lacquer() + "_pillar")); }
            for (int x = -hw + 5; x <= hw - 5; x += 3) { c.set(cx + x, h + 7, cz, b(Blocks.CHAIN)); c.set(cx + x, h + 6, cz, b(Blocks.CHAIN)); c.set(cx + x, h + 5, cz, hanging("lantern_" + p.lantern())); }
        } else {
            top = roof(c, cx, h + 1, cz, hw + 2, hd + 2, p, true);
            for (int x = -hw + 3; x <= hw - 3; x += 4) c.set(cx + x, h, cz, hanging("lantern_" + p.lantern()));
        }
        furnish(c, cx, cz, hw, hd, p, room);
        return top;
    }

    private static void furnish(Canvas c, int cx, int cz, int hw, int hd, Pal p, String room) {
        int back = cz - hd + 1, L = cx - hw + 1, R = cx + hw - 1;
        switch (room) {
            case "throne" -> {
                for (int x = -3; x <= 3; x++) for (int z = 0; z < 3; z++) c.set(cx + x, 1, back + z, z == 2 ? stairs(p.lacquer(), NORTH, StairsShape.STRAIGHT) : d("golden_beam"));
                for (int x = -3; x <= 3; x++) c.set(cx + x, 2, back, facing("screen_" + p.clan(), SOUTH));
                c.set(cx, 2, back + 1, facing("dragon_throne", SOUTH));
                for (int s : new int[]{-2, 2}) c.set(cx + s, 2, back + 1, facing("bronze_crane", SOUTH));
                for (int s : new int[]{-1, 1}) { c.set(cx + 6 * s, 1, back + 2, facing("bronze_ding", SOUTH)); c.set(cx + 8 * s, 1, back, facing("weapon_rack", SOUTH)); }
                for (int z = 4; z < hd * 2 - 2; z++) for (int x = -1; x <= 1; x++) c.set(cx + x, 1, back + z, b(x == 0 ? Blocks.YELLOW_CARPET : Blocks.RED_CARPET));
                for (int z = 5; z < hd * 2 - 3; z += 3) for (int s : new int[]{-1, 1}) { c.set(cx + s * 4, 1, back + z, facing("tea_table", s > 0 ? WEST : EAST)); c.set(cx + s * 5, 1, back + z, facing("cushion_" + Pal.CLANS[(z + (s > 0 ? 1 : 3)) % 5].clan(), s > 0 ? WEST : EAST)); }
                c.set(L, 1, back, facing("gong", SOUTH)); c.set(R, 1, back, facing("porcelain_vase", SOUTH));
                c.chest(R, 1, back + 1, WEST, "court");
            }
            case "bedroom" -> {
                tatami(c, L + 1, back, cx - 1, cz + hd - 2);
                Block bed = switch (p.clan()) { case "shu" -> Blocks.RED_BED; case "kin" -> Blocks.WHITE_BED; case "ran" -> Blocks.BLUE_BED; case "gen" -> Blocks.BLACK_BED; default -> Blocks.YELLOW_BED; };
                c.set(L + 1, 1, back, b(bed).setValue(BedBlock.FACING, NORTH).setValue(BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD));
                c.set(L + 1, 1, back + 1, b(bed).setValue(BedBlock.FACING, NORTH).setValue(BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT));
                for (int z = 0; z < 3; z++) c.set(L + 3, 1, back + z, facing("screen_" + p.clan(), EAST));
                c.set(L, 1, back, facing("floor_lamp", SOUTH)); c.set(cx, 1, back, facing("writing_desk", SOUTH)); c.set(cx, 1, back + 1, facing("cushion_" + p.clan(), NORTH));
                c.set(cx, 3, back, facing("wall_scroll", SOUTH));
                for (int y = 1; y <= 2; y++) for (int x = 2; x <= 3; x++) c.set(cx + x, y, back, d("scroll_shelf"));
                tea(c, cx + hw - 3, cz + 1, p);
                c.set(R, 1, back, facing("porcelain_vase", SOUTH)); c.set(R, 1, cz + hd - 1, facing("bonsai", WEST)); c.set(R, 1, back + 3, facing("tansu", WEST)); c.set(R, 2, back + 3, facing("ikebana", WEST)); c.set(R, 1, back + 4, facing("tansu", WEST));
                c.chest(R, 1, back + 1, WEST, "residence");
            }
            case "study" -> {
                for (int z = back; z <= cz + hd - 1; z += 1) if ((z - back) % 3 != 2) for (int y = 1; y <= 3; y++) c.set(L, y, z, d("scroll_shelf"));
                c.set(cx, 1, back + 1, facing("writing_desk", SOUTH)); c.set(cx, 1, back, facing("cushion_" + p.clan(), SOUTH)); c.set(cx + 1, 1, back, facing("floor_lamp", SOUTH));
                c.set(R, 1, back, b(Blocks.LECTERN).setValue(BlockStateProperties.HORIZONTAL_FACING, SOUTH)); c.chest(R, 1, cz + hd - 1, NORTH, "residence");
            }
            case "tea" -> {
                tatami(c, L, back, R, cz + hd - 2);
                tea(c, cx - 2, cz - 1, p); if (hw > 4) tea(c, cx + 3, cz - 1, p);
                c.set(L, 1, back, facing("bonsai", SOUTH)); c.set(R, 1, back, facing("incense_burner", SOUTH)); c.set(cx, 3, back, facing("wall_scroll", SOUTH));
                c.set(R, 1, cz + hd - 1, facing("tansu", WEST)); c.set(R, 2, cz + hd - 1, facing("tea_set", WEST)); c.set(cx, 1, cz + 1, facing("irori", SOUTH)); c.chest(L, 1, cz + hd - 1, NORTH, "village");
            }
            case "kitchen" -> {
                c.set(L, 1, back, facing("kamado", SOUTH)); c.set(L, 1, back + 2, b(Blocks.SMOKER).setValue(BlockStateProperties.HORIZONTAL_FACING, EAST)); c.set(R - 1, 1, back, facing("rice_sack", SOUTH)); c.set(L + 1, 1, back, b(Blocks.WATER_CAULDRON).setValue(LayeredCauldronBlock.LEVEL, 3)); c.set(L + 2, 1, back, b(Blocks.CRAFTING_TABLE));
                c.set(R, 1, back, b(Blocks.HAY_BLOCK)); c.set(R, 1, back + 1, b(Blocks.BARREL)); tea(c, cx, cz, p); c.chest(R, 1, cz + hd - 1, WEST, "village");
            }
            default -> { }
        }
    }

    private static void tatami(Canvas c, int x0, int z0, int x1, int z1) { for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) c.set(x, 0, z, axis("tatami", (Math.floorDiv(x, 2) + z) % 2 == 0 ? Direction.Axis.X : Direction.Axis.Y)); }

    static void tea(Canvas c, int x, int z, Pal p) {
        c.set(x, 1, z, facing("tea_table", SOUTH));
        c.set(x - 1, 1, z, facing("cushion_" + p.clan(), EAST)); c.set(x + 1, 1, z, facing("cushion_" + p.clan(), WEST)); c.set(x, 1, z - 1, facing("cushion_" + p.clan(), SOUTH));
    }

    // ---------- Exteriores

    /** Muro caiado com capa de telhas e portão coberto na frente. */
    static void enclosure(Canvas c, int hx, int hz, Pal p) {
        c.columns(0, 0, hx, hz, (x, z) -> {
            boolean ex = Math.abs(x) == hx, ez = Math.abs(z) == hz;
            if (!ex && !ez || z == hz && Math.abs(x) <= 4) return;
            int run = ez ? x : z;
            boolean post = ex && ez || run % 6 == 0;
            c.set(x, 0, z, d("dark_paving"));
            for (int y = 1; y <= 3; y++) c.set(x, y, z, post ? d(p.lacquer() + "_pillar") : y == 2 && Math.floorMod(run, 6) == 3 ? d(p.lattice()) : d(Math.floorMod(run / 6, 2) == 0 ? p.wall() : p.wall2()));
            c.set(x, 4, z, post ? d(p.trim()) : d(p.roof()));
            c.set(x, 5, z, slab(post ? p.trim() : p.roof(), SlabType.BOTTOM));
        });
        for (int x = -hx; x <= hx; x++) if (Math.abs(x) > 5) { c.set(x, 4, hz + 1, stairs(p.roof(), NORTH, StairsShape.STRAIGHT)); c.set(x, 4, -hz - 1, stairs(p.roof(), SOUTH, StairsShape.STRAIGHT)); }
        for (int z = -hz; z <= hz; z++) { c.set(hx + 1, 4, z, stairs(p.roof(), WEST, StairsShape.STRAIGHT)); c.set(-hx - 1, 4, z, stairs(p.roof(), EAST, StairsShape.STRAIGHT)); }
        gate(c, 0, hz, p);
    }

    static void gate(Canvas c, int cx, int cz, Pal p) {
        for (int x = -4; x <= 4; x++) for (int z = -1; z <= 1; z++) {
            c.set(cx + x, -1, cz + z, d("carved_cloud_stone"));
            boolean col = Math.abs(x) == 4 || Math.abs(x) == 2 && z == 0;
            for (int y = 0; y <= 5; y++) c.set(cx + x, y, cz + z, col ? d(p.lacquer() + "_pillar") : y == 5 ? axis(p.beam(), Direction.Axis.X) : Math.abs(x) == 3 && z == 0 && y < 4 ? d(p.lattice()) : AIR);
        }
        roof(c, cx, 6, cz, 6, 3, p, true);
        c.set(cx, 4, cz + 1, facing("banner_" + p.clan(), SOUTH));
        for (int s : new int[]{-1, 1}) { c.set(cx + s, 4, cz, hanging("lantern_" + p.lantern())); c.set(cx + 3 * s, 0, cz + 3, facing("stone_lantern", SOUTH)); }
    }

    /** Árvore ornamental de copa em camadas. */
    static void tree(Canvas c, int x, int z, String leaves, int y0) {
        int h = 4 + c.r.nextInt(3), lean = c.r.nextInt(3) - 1;
        BlockState l = leaves.equals("cherry") ? b(Blocks.CHERRY_LEAVES).setValue(LeavesBlock.PERSISTENT, true) : leaves.equals("pine") ? d("black_pine_leaves").setValue(LeavesBlock.PERSISTENT, true) : d(leaves + "_leaves").setValue(LeavesBlock.PERSISTENT, true);
        BlockState log = leaves.equals("cherry") ? b(Blocks.CHERRY_LOG) : d((leaves.equals("pine") ? "black_pine" : leaves) + "_log");
        long seed = c.r.nextLong();
        var r = net.minecraft.util.RandomSource.create(seed);
        for (int[] q : new int[][]{{lean, h, 0, 3}, {lean + 2, h - 1, 1, 2}, {lean - 2, h - 1, -1, 2}, {lean, h + 1, 0, 2}})
            for (int dx = -q[3]; dx <= q[3]; dx++) for (int dy = -1; dy <= 1; dy++) for (int dz = -q[3]; dz <= q[3]; dz++) {
                double k = dx * dx + dz * dz + dy * dy * 3.2;
                boolean skip = r.nextInt(6) == 0;
                if (k <= q[3] * q[3] + .5 && !(k > q[3] * q[3] - 2 && skip) && c.get(x + q[0] + dx, y0 + q[1] + dy, z + q[2] + dz).isAir()) c.set(x + q[0] + dx, y0 + q[1] + dy, z + q[2] + dz, l);
            }
        for (int y = 0; y < h; y++) c.set(x + (y > h / 2 ? lean : 0), y0 + y, z, log);
        if (lean != 0) c.set(x + lean, y0 + h / 2, z, log);
    }

    static void pond(Canvas c, int cx, int cz, int a, int bb) {
        for (int x = -a - 1; x <= a + 1; x++) for (int z = -bb - 1; z <= bb + 1; z++) {
            double k = x * x / (a * a + .1) + z * z / (bb * bb + .1);
            if (k <= 1) {
                c.set(cx + x, -2, cz + z, b(c.noise(cx + x, cz + z, 3) == 0 ? Blocks.CLAY : Blocks.SAND)); c.set(cx + x, -1, cz + z, WATER); c.set(cx + x, 0, cz + z, AIR);
                int n = c.noise(cx + x + 7, cz + z, 9);
                if (n == 0) c.set(cx + x, 0, cz + z, b(Blocks.LILY_PAD)); else if (n == 1) c.set(cx + x, -1, cz + z, b(Blocks.SEA_PICKLE).setValue(SeaPickleBlock.WATERLOGGED, true));
            } else if (k <= 1.75) c.set(cx + x, -1, cz + z, b(switch (c.noise(cx + x, cz + z, 4)) { case 0 -> Blocks.MOSSY_COBBLESTONE; case 1 -> Blocks.ANDESITE; case 2 -> Blocks.MOSS_BLOCK; default -> Blocks.STONE; }));
        }
        // Ponte vermelha em arco
        for (int z = -bb - 2; z <= bb + 2; z++) {
            boolean end = Math.abs(z) == bb + 2;
            for (int x = -1; x <= 1; x++) c.set(cx + x, 0, cz + z, end ? stairs("lacquer_red", z > 0 ? NORTH : SOUTH, StairsShape.STRAIGHT) : slab("lacquer_red", SlabType.TOP));
            if (!end) for (int s : new int[]{-1, 1}) c.set(cx + s, 1, cz + z, d("lacquer_red_fence"));
        }
    }

    private static final Block[] FLOWERS = {Blocks.PINK_TULIP, Blocks.AZURE_BLUET, Blocks.OXEYE_DAISY, Blocks.ALLIUM, Blocks.CORNFLOWER, Blocks.LILY_OF_THE_VALLEY, Blocks.POPPY};

    /** Canteiro com flores, pedras e uma árvore do clã. */
    static void bed(Canvas c, int cx, int cz, int hx, int hz, Pal p) {
        for (int x = -hx; x <= hx; x++) for (int z = -hz; z <= hz; z++) {
            c.set(cx + x, -1, cz + z, b(c.noise(cx + x, cz + z, 4) == 0 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK));
            if (x == 0 && z == 0) continue;
            int n = c.noise(cx + x, cz + z + 91, 12);
            if (n < 5) c.set(cx + x, 0, cz + z, b(FLOWERS[c.noise(cx + x, cz + z + 13, FLOWERS.length)]));
            else if (n == 5) c.set(cx + x, 0, cz + z, b(Blocks.FLOWERING_AZALEA)); else if (n == 6) c.set(cx + x, 0, cz + z, b(Blocks.MOSSY_COBBLESTONE_SLAB));
        }
        tree(c, cx, cz, c.r.nextInt(4) == 0 ? "cherry" : p.leaves(), 0);
    }

    static void torii(Canvas c, int cx, int cz, int y0) {
        for (int s : new int[]{-1, 1}) { c.set(cx + 3 * s, y0, cz, d("lacquer_black_pillar")); for (int y = 1; y <= 6; y++) c.set(cx + 3 * s, y0 + y, cz, d("lacquer_red_pillar")); }
        for (int x = -4; x <= 4; x++) if (Math.abs(x) != 3) c.set(cx + x, y0 + 4, cz, axis("lacquer_red_pillar", Direction.Axis.X));
        for (int x = -5; x <= 5; x++) { c.set(cx + x, y0 + 6, cz, axis("lacquer_red_pillar", Direction.Axis.X)); c.set(cx + x, y0 + 7, cz, Math.abs(x) == 5 ? d("lacquer_black_planks") : slab("lacquer_black", SlabType.BOTTOM)); }
        c.set(cx, y0 + 5, cz, d("golden_beam"));
        for (int s : new int[]{-1, 1}) c.set(cx + s, y0 + 3, cz, hanging("lantern_white"));
    }

    static BlockState paving(Canvas c, int x, int z) { int n = c.noise(x, z, 14); return n == 0 ? b(Blocks.MOSSY_STONE_BRICKS) : n < 4 ? d("dark_paving") : d("paving_stone"); }
    static BlockState grass(Canvas c, int x, int z) { return b(c.noise(x, z, 9) == 0 ? Blocks.MOSS_BLOCK : Blocks.GRASS_BLOCK); }

    static void farm(Canvas c, int cx, int cz, int hx, int hz, String... crops) {
        for (int x = -hx; x <= hx; x++) for (int z = -hz; z <= hz; z++) {
            boolean rim = Math.abs(x) == hx || Math.abs(z) == hz;
            if (rim) { c.set(cx + x, -1, cz + z, b(Blocks.COARSE_DIRT)); continue; }
            if (x == 0) { c.set(cx + x, -1, cz + z, WATER); continue; }
            c.set(cx + x, -1, cz + z, b(Blocks.FARMLAND).setValue(FarmBlock.MOISTURE, 7));
            Block k = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("akujo_harvest:" + crops[Math.floorMod(z / 2 + (x > 0 ? 1 : 0), crops.length)] + "_crop"));
            CropBlock crop = (CropBlock) (k instanceof CropBlock ? k : Blocks.WHEAT);
            c.set(cx + x, 0, cz + z, crop.getStateForAge(3 + c.noise(cx + x, cz + z, 5)));
        }
    }

    // ---------- Conjuntos (um por tipo de peça)

    static void draw(Canvas c, String kind, String clan) {
        Pal p = Pal.of(clan);
        switch (kind) {
            case "court_grounds" -> courtGrounds(c);
            case "court_hall" -> courtHall(c);
            case "court_palace" -> courtPalace(c, p);
            case "residence" -> residence(c, p);
            case "storehouse" -> storehouse(c);
            case "tower" -> tower(c);
            case "village_center" -> villageCenter(c);
            case "village_hut" -> villageHut(c);
            case "village_farm" -> { c.ground(0, 0, 7, 7, 8, (x, z) -> null); farm(c, 0, 0, 6, 6, "rice", "rice", "radish", "ginger"); for (int s : new int[]{-1, 1}) c.set(7 * s, 0, 7, b(Blocks.HAY_BLOCK)); c.set(0, 0, 7, b(Blocks.COMPOSTER)); }
            case "arena" -> arena(c);
            case "cursed" -> cursed(c);
            case "dragon" -> dragon(c);
            case "wayside" -> wayside(c);
            case "rest" -> rest(c, p);
            case "clan_house" -> clanHouse(c, p);
            case "clan_market" -> market(c, p);
            case "plaza" -> plaza(c, p);
            case "stage" -> stage(c);
            case "library" -> library(c);
            case "farmstead" -> farmstead(c);
            case "teahouse" -> teahouse(c);
            case "lair" -> Lairs.lair(c, p.clan());
            case "watermill" -> Landmarks.watermill(c);
            case "ember_springs" -> Landmarks.springs(c);
            case "moon_pavilion" -> Landmarks.pavilion(c);
            case "wisteria_treehouse" -> Landmarks.treehouse(c);
            case "ice_lodge" -> Landmarks.lodge(c);
            default -> throw new IllegalStateException("Peça desconhecida: " + kind);
        }
        if (front(kind) > 0) ramp(c, front(kind), kind.equals("court_grounds") || kind.equals("residence") ? 3 : kind.endsWith("house") || kind.endsWith("hut") ? 1 : 2);
    }

    /** Degraus na frente de cada lugar, até encontrar o terreno. */
    private static void ramp(Canvas c, int z0, int half) {
        for (int k = 0; k < 9; k++) {
            int z = z0 + k, y = -1 - k;
            for (int x = -half; x <= half; x++) {
                if (c.get(x, y, z).isSolidRender(c.level, c.world(x, y, z)) && !c.get(x, y, z).is(net.minecraft.tags.BlockTags.LEAVES)) {
                    // Terreno na altura ou acima: abre passagem
                    for (int q = 0; q < 4; q++) if (k < 3 && !c.get(x, q, z).isAir()) c.set(x, q, z, AIR);
                    continue;
                }
                c.set(x, y, z, stairs(Blocks.STONE_BRICK_STAIRS, NORTH));
                for (int q = 1; q <= 5 && !c.get(x, y - q, z).isSolidRender(c.level, c.world(x, y - q, z)); q++) c.set(x, y - q, z, b(Blocks.STONE_BRICKS));
                for (int q = 1; q < 4; q++) if (!c.get(x, y + q, z).isAir()) c.set(x, y + q, z, AIR);
            }
        }
    }

    private static int front(String kind) {
        return switch (kind) { case "court_grounds" -> 52; case "residence", "stage", "arena" -> 25; case "rest" -> 17; case "library" -> 21; case "farmstead", "cursed", "dragon" -> 23; case "wayside" -> 12; case "lair", "watermill", "ember_springs", "moon_pavilion", "wisteria_treehouse", "ice_lodge" -> 18; case "teahouse", "tower" -> 14; case "storehouse" -> 13; case "clan_house", "clan_market", "village_hut" -> 9; default -> 0; };
    }

    private static void courtGrounds(Canvas c) {
        c.ground(0, 0, 51, 51, 26, (x, z) -> {
            if (Math.abs(x) <= 4 && z > 0) return Math.abs(x) == 4 ? d("carved_cloud_stone") : Math.abs(x) <= 1 && z % 6 == 0 ? d("jade_tile") : paving(c, x, z);
            if (Math.abs(x) <= 18 && Math.abs(z + 2) <= 14 || Math.abs(Math.abs(z - 14) - 14) <= 1 && Math.abs(x) < 34 || Math.abs(x) >= 48 || Math.abs(z) >= 48) return paving(c, x, z);
            return grass(c, x, z);
        });
        enclosure(c, 50, 50, Pal.IMPERIAL);
        for (int s : new int[]{-1, 1}) {
            boolean water = c.r.nextBoolean();
            if (water) pond(c, 17 * s, 36, 7, 5); else { bed(c, 13 * s, 36, 3, 4, Pal.CLANS[c.r.nextInt(5)]); bed(c, 22 * s, 36, 3, 4, Pal.CLANS[c.r.nextInt(5)]); }
            for (int z = 18; z <= 44; z += 6) c.set(6 * s, 0, z, facing("stone_lantern", SOUTH));
            for (int z = 21; z <= 45; z += 8) tree(c, 9 * s, z, c.r.nextInt(3) == 0 ? "cherry" : "plum", 0);
            for (int[] t : new int[][]{{44, 44}, {44, -44}, {30, 44}, {22, -44}, {45, 0}}) tree(c, t[0] * s, t[1], Pal.CLANS[c.r.nextInt(5)].leaves(), 0);
            c.npc(Cast.EAGLE_GUARD, 3 * s, 0, 47);
        }
        c.npc(Cast.SHINU, 0, 0, 40); c.npc(Cast.COURT_LADY, 6, 0, 24); c.npc(Cast.COURT_LADY, -7, 0, 30); c.npc(Cast.MERCHANT, 5, 0, 34);
        Block board = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("akujo_jobs:job_board"));
        if (board != Blocks.AIR) c.set(7, 0, 34, b(board).setValue(BlockStateProperties.HORIZONTAL_FACING, WEST));
    }

    private static void courtHall(Canvas c) {
        for (int x = -15; x <= 15; x++) for (int z = -12; z <= 12; z++) {
            boolean rim = Math.abs(x) == 15 || Math.abs(z) == 12;
            c.set(x, 0, z, rim ? d("carved_cloud_stone") : d("dark_paving"));
            if (rim && !(z == 12 && Math.abs(x) < 4)) c.set(x, 1, z, x % 4 == 0 ? facing("stone_lantern", SOUTH) : b(Blocks.STONE_BRICK_WALL));
        }
        for (int x = -3; x <= 3; x++) c.set(x, 0, 13, stairs(Blocks.STONE_BRICK_STAIRS, NORTH));
        Canvas up = c.raised(1); // o salão imperial fica sobre um terraço
        hall(up, 0, 0, 11, 8, 6, Pal.IMPERIAL, true, "throne");
        up.npc(Cast.GYOUMEI, 2, 1, -2); up.npc(Cast.KENSHUU, -1, 1, -4); up.npc(Cast.EAGLE_GUARD, 6, 1, 6); up.npc(Cast.EAGLE_GUARD, -6, 1, 6);
    }

    private static void courtPalace(Canvas c, Pal p) {
        hall(c, 0, -3, 7, 5, 5, p, true, "bedroom");
        for (int s : new int[]{-1, 1}) { bed(c, 7 * s, 8, 2, 2, p); c.set(3 * s, 0, 8, facing("stone_lantern", SOUTH)); }
        switch (p.clan()) {
            case "kou" -> { c.npc(Cast.REIRIN, 2, 1, 0); c.npc(Cast.TOUSETSU, 3, 1, -1); farm(c, 0, 12, 4, 2, "sweet_potato", "chrysanthemum"); }
            case "shu" -> { c.npc(Cast.KEIGETSU, 2, 1, 0); c.npc(Cast.LEELEE, 0, 1, 9); }
            case "kin" -> c.npc(Cast.SEIKA, 2, 1, 0);
            case "ran" -> c.npc(Cast.HOUSHUN, 2, 1, 0);
            default -> c.npc(Cast.KASUI, 2, 1, 0);
        }
        c.npc(Cast.COURT_LADY, -2, 0, 9);
    }

    private static void residence(Canvas c, Pal p) {
        c.ground(0, 0, 24, 24, 20, (x, z) -> Math.abs(x) <= 2 && z > -6 || Math.abs(z - 4) <= 1 && Math.abs(x) < 14 ? paving(c, x, z) : grass(c, x, z));
        enclosure(c, 23, 23, p);
        hall(c, 0, -11, 8, 6, 5, p, true, "bedroom");
        // Alas laterais: qual fica de cada lado muda a cada residência
        boolean flip = c.r.nextBoolean();
        wing(c, -16, p, flip ? "study" : "kitchen"); wing(c, 16, p, flip ? "tea" : "study");
        int g = c.r.nextInt(3);
        if (g == 0) pond(c, -12, 14, 5, 4); else bed(c, -11, 14, 5, 4, p);
        if (g == 1) pond(c, 12, 14, 5, 4); else if (g == 2) farm(c, 12, 14, 6, 4, "tea", "chrysanthemum"); else bed(c, 11, 14, 5, 4, p);
        for (int s : new int[]{-1, 1}) { tree(c, 19 * s, -18, p.leaves(), 0); tree(c, 19 * s, 19, "cherry", 0); for (int z = 0; z <= 18; z += 6) c.set(4 * s, 0, z, facing("stone_lantern", SOUTH)); c.npc(Cast.EAGLE_GUARD, 3 * s, 0, 20); }
        switch (p.clan()) {
            case "kou" -> { c.npc(Cast.KEIKOU, -3, 0, 8); c.npc(Cast.KEISHOU, 3, 1, -9); }
            case "shu" -> c.npc(Cast.GABI, 2, 1, -9);
            default -> { c.npc(Cast.CLAN_MAN, p.index(), 2, 1, -9); c.npc(Cast.CLAN_WOMAN, p.index(), -2, 1, -8); }
        }
        c.npc(Cast.COURT_LADY, 0, 0, 6); c.npc(Cast.COURT_LADY, -5, 0, 2);
        c.npc(Cast.SUITOR_MAN, p.index(), -8, 0, 4); c.npc(Cast.SUITOR_WOMAN, p.index(), 8, 0, 4);
        if (c.r.nextBoolean()) c.npc(Cast.MERCHANT, 5, 0, 16);
    }

    private static void wing(Canvas c, int cx, Pal p, String room) { hall(c, cx, -2, 5, 4, 4, p, false, room); }

    private static void storehouse(Canvas c) {
        c.ground(0, 0, 12, 12, 14, (x, z) -> c.noise(x, z, 5) == 0 ? b(Blocks.COARSE_DIRT) : c.noise(x, z, 7) == 0 ? b(Blocks.PODZOL) : grass(c, x, z));
        Pal old = new Pal("shu", "roof_black", "roof_red", "lacquer_brown", "plaster_cream", "plaster_slate", "lacquer_brown_pillar", "shoji_panel", "maple", "white", "lacquer_brown_planks");
        hall(c, 0, -3, 5, 4, 4, old, false, "none");
        // Marcas do abandono, sempre nos mesmos lugares para a mesma semente
        c.columns(0, -3, 8, 7, (x, z) -> {
            for (int y = 1; y <= 12; y++) {
                BlockState s = c.get(x, y, z);
                if (s.isAir()) continue;
                int n = c.noise(x * 3 + y, z * 5 - y, 100);
                if (y >= 5 && n < 16) c.set(x, y, z, AIR);
                else if (y < 5 && (Math.abs(x) == 5 || Math.abs(z + 3) == 4) && n < 14 && !(s.getBlock() instanceof DoorBlock) && x != 0) c.set(x, y, z, n < 6 ? b(Blocks.COBWEB) : n < 10 ? b(Blocks.MOSSY_COBBLESTONE) : AIR);
            }
        });
        for (int[] q : new int[][]{{-4, 4, -6}, {4, 4, 0}, {4, 3, -6}}) c.set(q[0], q[1], q[2], b(Blocks.COBWEB));
        c.set(-3, 1, -6, b(Blocks.HAY_BLOCK)); c.set(-4, 1, -6, b(Blocks.HAY_BLOCK)); c.set(3, 1, -6, b(Blocks.BARREL)); c.set(4, 1, -5, facing("tea_table", WEST));
        c.chest(-4, 1, 0, NORTH, "storehouse");
        farm(c, 0, 7, 6, 2, "sweet_potato", "ginger", "radish", "chrysanthemum");
        tree(c, 9, -8, "maple", 0); tree(c, -9, 3, "maple", 0);
        for (int x = -11; x <= 11; x++) if (c.noise(x, 11, 4) > 0 && Math.abs(x) > 1) c.set(x, 0, 11, d("lacquer_brown_fence"));
        c.mob(AkujoBestiary.SPIRIT_BUTTERFLY, 3, 2, 8); c.mob(AkujoBestiary.SPIRIT_BUTTERFLY, -4, 2, 6);
        c.npc(Cast.COURT_LADY, 2, 0, 5);
    }

    private static void tower(Canvas c) {
        Pal[] mix = {Pal.IMPERIAL, Pal.SHU, Pal.RAN, Pal.KIN, Pal.KOU};
        int off = c.r.nextInt(5);
        c.ground(0, 0, 13, 13, 46, (x, z) -> Math.max(Math.abs(x), Math.abs(z)) <= 10 ? paving(c, x, z) : grass(c, x, z));
        for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) if (Math.max(Math.abs(x), Math.abs(z)) == 10 && Math.abs(x) > 2) c.set(x, 0, z, (x + z) % 5 == 0 ? facing("stone_lantern", SOUTH) : d("lacquer_red_fence"));
        int y = 0;
        for (int f = 0; f < 5; f++) {
            Pal p = new Pal("kou", mix[(f + off) % 5].roof(), mix[(f + off) % 5].trim(), "lacquer_red", "plaster_white", "plaster_cream", f % 2 == 0 ? "painted_beam_blue" : "painted_beam_red", f % 2 == 0 ? "lattice_red" : "lattice_gold", "plum", new String[]{"red", "gold", "white", "violet", "blue"}[(f + off) % 5], "lacquer_brown_planks");
            int w = 6 - (f + 1) / 2;
            for (int x = -w - 1; x <= w + 1; x++) for (int z = -w - 1; z <= w + 1; z++) {
                boolean in = Math.abs(x) <= w && Math.abs(z) <= w, ex = Math.abs(x) == w, ez = Math.abs(z) == w;
                if (f == 0 || in) c.set(x, y, z, in ? d(p.floor()) : d("carved_cloud_stone"));
                if (!in) continue;
                for (int k = 1; k <= 5; k++) {
                    boolean mid = (ex ? Math.abs(z) : Math.abs(x)) <= 1, opening = (ex || ez) && !(ex && ez) && mid && k <= 3 && (f > 0 || z == w);
                    BlockState s = !(ex || ez) || opening ? AIR : ex && ez ? d("lacquer_red_pillar") : k == 5 ? axis(p.beam(), ez ? Direction.Axis.X : Direction.Axis.Z) : k == 1 ? d(p.wall()) : d(p.lattice());
                    if (opening && f > 0 && k == 1) s = d("lacquer_red_fence");
                    c.set(x, y + k, z, s);
                }
            }
            if (f < 4) {
                // Beiral intermediário
                eave(c, 0, y + 6, 0, w + 3, w + 3, p, true);
                ring(c, 0, y + 7, 0, w + 2, w + 2, p.roof(), p.trim()); ring(c, 0, y + 8, 0, w + 1, w + 1, p.roof(), p.trim());
                for (int x = -w; x <= w; x++) for (int z = -w; z <= w; z++) { c.set(x, y + 6, z, Math.max(Math.abs(x), Math.abs(z)) == w ? d("lacquer_red_planks") : AIR); c.set(x, y + 7, z, Math.max(Math.abs(x), Math.abs(z)) == w ? d("lacquer_red_planks") : AIR); }
            }
            c.set(1, y + 5, 1, hanging("lantern_" + p.lantern()));
            y += 8;
        }
        roof(c, 0, y - 2, 0, 7, 7, new Pal("kou", mix[(4 + off) % 5].roof(), "roof_yellow", "lacquer_red", "", "", "golden_beam", "", "", "gold", ""), true);
        // Escada em caracol encostada na parede interna
        int[][] path = {{-2, -2}, {-1, -2}, {0, -2}, {1, -2}, {2, -2}, {2, -1}, {2, 0}, {2, 1}, {2, 2}, {1, 2}, {0, 2}, {-1, 2}, {-2, 2}, {-2, 1}, {-2, 0}, {-2, -1}};
        for (int k = 0; k < 32; k++) {
            int[] a = path[k % 16];
            for (int q = 1; q <= 3; q++) c.set(a[0], k + 1 + q, a[1], AIR);
            Direction dir = k % 16 < 4 ? EAST : k % 16 < 8 ? SOUTH : k % 16 < 12 ? WEST : NORTH;
            c.set(a[0], k + 1, a[1], stairs("lacquer_brown", dir, StairsShape.STRAIGHT));
        }
        for (int f = 0; f < 4; f++) c.set(0, f * 8 + 1, 0, facing(f % 2 == 0 ? "porcelain_vase" : "incense_burner", SOUTH));
        c.chest(0, 33, -1, SOUTH, "tower"); c.set(0, 33, 1, facing("tea_table", NORTH)); c.set(1, 33, 0, facing("cushion_kou", WEST)); c.set(-1, 33, 0, facing("cushion_shu", EAST));
        tree(c, 11, 11, "plum", 0); tree(c, -11, 11, "cherry", 0); tree(c, 11, -11, "wisteria", 0); tree(c, -11, -11, "ginkgo", 0);
        c.npc(Cast.COURT_LADY, 3, 0, 8); c.npc(Cast.EAGLE_GUARD, -3, 0, 9);
    }

    private static void villageCenter(Canvas c) {
        c.ground(0, 0, 10, 10, 12, (x, z) -> x * x + z * z < 52 ? c.noise(x, z, 3) == 0 ? b(Blocks.COARSE_DIRT) : b(Blocks.DIRT_PATH) : grass(c, x, z));
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) { c.set(x, -1, z, x == 0 && z == 0 ? WATER : b(Blocks.COBBLESTONE)); if (x != 0 || z != 0) c.set(x, 0, z, b(Blocks.MOSSY_COBBLESTONE_WALL)); }
        for (int s : new int[]{-1, 1}) for (int y = 1; y <= 2; y++) c.set(s, y, 0, d("lacquer_brown_fence"));
        roof(c, 0, 3, 0, 2, 2, new Pal("shu", "roof_black", "roof_red", "lacquer_brown", "", "", "", "", "", "white", ""), false);
        Block board = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("akujo_jobs:job_board"));
        if (board != Blocks.AIR) c.set(5, 0, -2, b(board).setValue(BlockStateProperties.HORIZONTAL_FACING, SOUTH));
        c.set(-4, 0, 3, b(Blocks.CAMPFIRE)); for (int[] q : new int[][]{{-6, 3}, {-4, 5}, {-4, 1}}) c.set(q[0], 0, q[1], b(Blocks.STRIPPED_OAK_LOG).setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        for (int[] q : new int[][]{{7, 7}, {-7, 7}, {7, -7}, {-7, -7}}) { c.set(q[0], 0, q[1], d("lacquer_brown_fence")); c.set(q[0], 1, q[1], d("lacquer_brown_fence")); c.set(q[0], 2, q[1], d("lantern_white")); }
        c.npc(Cast.UNRAN, 3, 0, 3); for (int[] q : new int[][]{{-3, -4}, {4, -5}, {-6, 0}}) c.npc(Cast.SOUTHERN_VILLAGER, q[0], 0, q[1]); c.npc(Cast.MERCHANT, 6, 0, 1);
    }

    private static void villageHut(Canvas c) {
        c.ground(0, 0, 8, 8, 12, (x, z) -> Math.abs(x) <= 1 && z > 5 ? b(Blocks.DIRT_PATH) : grass(c, x, z));
        String[] roofs = {"roof_black", "roof_red", "roof_ivory"}, walls = {"plaster_cream", "plaster_rose", "plaster_white"};
        int i = c.r.nextInt(3), j = c.r.nextInt(3);
        Pal p = new Pal("shu", roofs[i], roofs[(i + 1) % 3], "lacquer_brown", walls[j], walls[(j + 1) % 3], "lacquer_brown_pillar", "shoji_panel", "maple", c.r.nextBoolean() ? "white" : "red", "lacquer_brown_planks");
        hall(c, 0, -1, 4 + c.r.nextInt(2), 3 + c.r.nextInt(2), 4, p, false, c.r.nextBoolean() ? "kitchen" : "tea");
        if (c.r.nextBoolean()) tree(c, 7, 7, c.r.nextBoolean() ? "maple" : "cherry", 0); else { c.set(6, 0, 7, b(Blocks.HAY_BLOCK)); c.set(7, 0, 7, b(Blocks.HAY_BLOCK)); c.set(6, 1, 7, b(Blocks.HAY_BLOCK)); }
        c.npc(Cast.SOUTHERN_VILLAGER, 1, 0, 7);
    }

    private static void arena(Canvas c) {
        c.ground(0, 0, 24, 24, 20, (x, z) -> { double k = Math.sqrt(x * x + z * z); return k < 13.5 ? b(c.noise(x, z, 4) == 0 ? Blocks.RED_SAND : c.noise(x, z, 9) == 1 ? Blocks.COARSE_DIRT : Blocks.SAND) : paving(c, x, z); });
        c.columns(0, 0, 23, 23, (x, z) -> {
            double k = Math.sqrt(x * x + z * z);
            boolean aisle = Math.abs(x) <= 1 && z > 0;
            if (k >= 13.5 && k < 15 && !aisle) { for (int y = 0; y <= 3; y++) c.set(x, y, z, y == 3 ? d("golden_beam") : d(c.noise(x, z, 5) == 0 ? "carved_cloud_stone" : "dark_paving")); for (int y = 4; y <= 6; y++) c.set(x, y, z, b(Blocks.IRON_BARS)); }
            else if (k >= 15 && k < 22 && !aisle) { int t = Math.min(3 + (int) (k - 15) / 2, 6); for (int y = 0; y < t; y++) c.set(x, y, z, d(y == t - 1 ? (int) k % 2 == 0 ? "lacquer_red_planks" : "lacquer_brown_planks" : "dark_paving")); }
            else if (k >= 22 && k < 23.2 && !aisle) { int an = (int) Math.round(Math.atan2(z, x) * 23 / 4); boolean post = Math.floorMod(an, 2) == 0; for (int y = 0; y <= 9; y++) c.set(x, y, z, post ? d("lacquer_black_pillar") : y < 7 ? d("plaster_rose") : d("lattice_red")); c.set(x, 10, z, d("roof_red")); c.set(x, 11, z, slab("roof_black", SlabType.BOTTOM)); }
            if (aisle && k >= 13 && k < 24) c.set(x, -1, z, d("carved_cloud_stone"));
        });
        for (int s : new int[]{-1, 1}) { for (int y = 0; y <= 5; y++) c.set(2 * s, y, 23, d("lacquer_red_pillar")); c.set(3 * s, 5, 24, facing("banner_shu", SOUTH)); }
        gate(c, 0, 24, Pal.SHU);
        // Tribuna dos juízes
        for (int x = -3; x <= 3; x++) for (int z = -21; z <= -17; z++) { for (int y = 0; y < 7; y++) c.set(x, y, z, d("dark_paving")); c.set(x, 7, z, d("lacquer_red_planks")); for (int y = 8; y <= 10; y++) c.set(x, y, z, Math.abs(x) == 3 && (z == -21 || z == -17) ? d("lacquer_red_pillar") : AIR); }
        roof(c, 0, 11, -19, 5, 4, Pal.IMPERIAL, true);
        c.set(0, 8, -20, facing("screen_shu", SOUTH)); c.set(0, 8, -19, facing("cushion_shu", SOUTH)); c.set(2, 8, -19, facing("gong", SOUTH)); c.chest(-2, 8, -20, SOUTH, "arena");
        for (int[] q : new int[][]{{9, 9}, {-9, 9}, {9, -9}, {-9, -9}}) { c.set(q[0], 0, q[1], b(Blocks.BONE_BLOCK)); c.set(q[0], 1, q[1], d("lantern_red")); }
        c.mob(AkujoBestiary.TRIAL_LION, 0, 1, -4);
        c.npc(Cast.EAGLE_GUARD, 4, 0, 27);
    }

    private static void cursed(Canvas c) {
        c.ground(0, 0, 22, 22, 20, (x, z) -> switch (c.noise(x, z, 7)) { case 0 -> b(Blocks.SOUL_SOIL); case 1 -> b(Blocks.MYCELIUM); case 2 -> b(Blocks.PODZOL); case 3 -> d("dark_paving"); default -> Math.max(Math.abs(x), Math.abs(z)) < 12 ? d("dark_paving") : b(Blocks.COARSE_DIRT); });
        Pal p = new Pal("gen", "roof_violet", "roof_black", "lacquer_black", "plaster_slate", "plaster_rose", "lacquer_black_pillar", "lattice_black", "wisteria", "violet", "lacquer_black_planks");
        hall(c, 0, -12, 7, 5, 5, p, true, "none");
        torii(c, 0, 20, 0); torii(c, 0, 15, 0);
        // Jarros de kodoku e teias
        for (int[] q : new int[][]{{-4, -16}, {-2, -16}, {2, -16}, {4, -16}, {-10, 3}, {10, 3}, {-9, 9}, {9, 9}}) { c.set(q[0], q[1] < -10 ? 1 : 0, q[1], b(Blocks.DECORATED_POT)); if (q[1] > 0) c.set(q[0] + 1, 0, q[1], b(Blocks.COBWEB)); }
        c.columns(0, 0, 20, 20, (x, z) -> { if (c.noise(x, z + 5, 40) == 0 && c.get(x, 0, z).isAir() && z > -5) c.set(x, 0, z, b(c.noise(z, x, 2) == 0 ? Blocks.COBWEB : Blocks.WITHER_ROSE)); });
        for (int[] q : new int[][]{{-12, 0}, {12, 0}, {-12, 12}, {12, 12}, {-5, -5}, {5, -5}}) { c.set(q[0], -1, q[1], b(Blocks.SOUL_SAND)); c.set(q[0], 0, q[1], d("lacquer_black_pillar")); c.set(q[0], 1, q[1], b(Blocks.SOUL_LANTERN)); }
        for (int[] q : new int[][]{{-16, -6}, {16, -4}, {-17, 10}, {16, 11}}) for (int y = 0; y < 5 + c.noise(q[0], q[1], 3); y++) { c.set(q[0], y, q[1], b(Blocks.DARK_OAK_LOG)); if (y > 2) c.set(q[0] + (y % 2 == 0 ? 1 : -1), y, q[1], b(Blocks.DARK_OAK_LOG).setValue(RotatedPillarBlock.AXIS, Direction.Axis.X)); }
        c.chest(0, 1, -16, SOUTH, "cursed");
        c.mob(AkujoBestiary.KODOKU_QUEEN, 0, 1, 2); for (int[] q : new int[][]{{-6, 6}, {6, 6}, {-7, -2}, {7, -2}}) c.mob(AkujoBestiary.KODOKU_LARVA, q[0], 1, q[1]);
        c.mob(AkujoBestiary.ONRYO, 0, 1, -11);
    }

    private static void dragon(Canvas c) {
        c.ground(0, 0, 22, 22, 34, (x, z) -> Math.max(Math.abs(x), Math.abs(z)) <= 20 ? paving(c, x, z) : b(Blocks.STONE));
        String[] tiers = {"dark_paving", "paving_stone", "jade_tile"};
        for (int t = 0; t < 3; t++) { int w = 18 - t * 4, tt = t; c.columns(0, 0, w, w, (x, z) -> { boolean rim = Math.max(Math.abs(x), Math.abs(z)) == w; c.set(x, tt, z, rim ? d("carved_cloud_stone") : d(tiers[tt])); if (rim && Math.min(Math.abs(x), Math.abs(z)) > 2) c.set(x, tt + 1, z, (x + z) % 6 == 0 ? facing("stone_lantern", SOUTH) : b(Blocks.STONE_BRICK_WALL)); }); }
        for (Direction dir : Direction.Plane.HORIZONTAL) for (int t = 0; t < 3; t++) { int w = 19 - t * 4; for (int s = -2; s <= 2; s++) c.set(dir.getStepX() * w + dir.getStepZ() * s, t, dir.getStepZ() * w + dir.getStepX() * s, stairs(Blocks.STONE_BRICK_STAIRS, dir.getOpposite())); }
        // Quatro obeliscos com dragões e o altar no centro
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) {
            int x = 8 * sx, z = 8 * sz;
            for (int y = 3; y <= 11; y++) c.set(x, y, z, y % 4 == 3 ? d("golden_beam") : d(sx == sz ? "lacquer_red_pillar" : "lacquer_green_pillar"));
            roof(c, x, 12, z, 2, 2, new Pal("ran", sx == sz ? "roof_blue" : "roof_jade", "roof_yellow", "lacquer_red", "", "", "", "", "", "blue", ""), true);
            c.set(x, 3, z - sz, facing("ridge_dragon", sz > 0 ? NORTH : SOUTH));
            tree(c, 20 * sx, 20 * sz, "pine", 0);
        }
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) c.set(x, 3, z, Math.abs(x) == 2 && Math.abs(z) == 2 ? d("golden_beam") : slab("roof_blue", SlabType.BOTTOM));
        c.set(0, 3, 0, d("golden_beam")); c.set(0, 4, 0, facing("incense_burner", SOUTH)); for (int s : new int[]{-1, 1}) { c.set(2 * s, 4, 2, d("lantern_blue")); c.set(2 * s, 4, -2, d("lantern_gold")); }
        c.set(0, 3, -9, br.akujo.bestiary.AkujoBestiary.ALTAR.defaultBlockState().setValue(br.akujo.bestiary.Altar.DOMAIN, br.akujo.bestiary.Domain.CELESTIAL_DRAGON)); c.chest(3, 3, -9, SOUTH, "dragon"); c.chest(-3, 3, -9, SOUTH, "dragon");
        // O dragão só desperta com o incenso feito dos cinco selos
    }

    private static void wayside(Canvas c) {
        c.ground(0, 0, 8, 11, 14, (x, z) -> Math.abs(x) <= 1 && z > -4 ? paving(c, x, z) : grass(c, x, z));
        torii(c, 0, 9, 0);
        for (int s : new int[]{-1, 1}) for (int z = 1; z <= 7; z += 3) c.set(3 * s, 0, z, facing("stone_lantern", SOUTH));
        for (int x = -3; x <= 3; x++) for (int z = -9; z <= -4; z++) {
            c.set(x, 0, z, d(Math.abs(x) == 3 || z == -9 || z == -4 ? "carved_cloud_stone" : "lacquer_brown_planks"));
            boolean post = Math.abs(x) == 2 && (z == -8 || z == -5), wall = z == -8 && Math.abs(x) < 2 || Math.abs(x) == 2 && z > -8 && z < -5;
            for (int y = 1; y <= 3; y++) c.set(x, y, z, post ? d("lacquer_red_pillar") : wall ? d(y == 2 ? "lattice_red" : "plaster_white") : AIR);
        }
        c.set(0, 0, -3, stairs(Blocks.STONE_BRICK_STAIRS, NORTH));
        Pal p = Pal.CLANS[c.r.nextInt(5)];
        roof(c, 0, 4, -6, 4, 4, p, true);
        c.set(0, 1, -7, facing("incense_burner", SOUTH)); c.set(-1, 1, -7, facing("porcelain_vase", SOUTH)); c.chest(1, 1, -7, SOUTH, "shrine");
        tree(c, 6, -2, "cherry", 0); tree(c, -6, 3, p.leaves(), 0);
        c.mob(AkujoBestiary.SPIRIT_BUTTERFLY, 2, 2, 2); c.mob(AkujoBestiary.SPIRIT_BUTTERFLY, -2, 2, 0);
    }

    // ---------- Vilas, pousadas e marcos do reino

    private static final Block[] WOOL = {Blocks.YELLOW_WOOL, Blocks.RED_WOOL, Blocks.WHITE_WOOL, Blocks.BLUE_WOOL, Blocks.GRAY_WOOL};
    private static final Block[] WOOL2 = {Blocks.ORANGE_WOOL, Blocks.WHITE_WOOL, Blocks.YELLOW_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.BLACK_WOOL};

    /** Casa de vila nas cores do clã, com um ofício sorteado no quintal. */
    private static void clanHouse(Canvas c, Pal p) {
        c.ground(0, 0, 8, 8, 13, (x, z) -> Math.abs(x) <= 1 && z > 5 ? paving(c, x, z) : null);
        boolean rustic = c.r.nextInt(3) == 0;
        Pal q = p.rustic(c.r.nextInt(6), rustic, c.r.nextInt(3) == 0 ? "moon_lattice" : c.r.nextBoolean() ? "shoji_panel" : p.lattice());
        String[] rooms = {"kitchen", "tea", "study"};
        hall(c, 0, -2, 4, 3, 4, q, false, rooms[c.r.nextInt(3)]);
        c.set(0, 3, 2, facing("noren_" + p.clan(), SOUTH));
        int job = c.r.nextInt(5);
        switch (job) {
            case 0 -> { c.set(5, 0, 5, b(Blocks.LOOM)); c.set(6, 0, 5, b(WOOL[p.index()])); c.set(6, 1, 5, b(WOOL2[p.index()])); }
            case 1 -> { c.set(5, 0, 5, b(Blocks.SMITHING_TABLE)); c.set(6, 0, 5, facing("weapon_rack", SOUTH)); c.set(6, 0, 6, b(Blocks.ANVIL)); }
            case 2 -> { for (int x = 4; x <= 7; x++) for (int z = 5; z <= 7; z++) { c.set(x, -1, z, x == 4 ? WATER : b(Blocks.FARMLAND).setValue(FarmBlock.MOISTURE, 7)); if (x > 4) c.set(x, 0, z, ((CropBlock) crop(z % 2 == 0 ? "radish" : "tea")).getStateForAge(4 + c.noise(x, z, 4))); } }
            case 3 -> { c.set(5, 0, 5, facing("kamado", SOUTH)); c.set(6, 0, 5, facing("rice_sack", SOUTH)); c.set(6, 0, 6, facing("rice_sack", EAST)); }
            default -> { c.set(5, 0, 6, facing("tea_table", SOUTH)); c.set(5, 0, 5, facing("cushion_" + p.clan(), SOUTH)); c.set(6, 0, 6, facing("paper_umbrella", SOUTH)); }
        }
        for (int x = -8; x <= 8; x++) if (Math.abs(x) > 1 && c.noise(x, 8, 5) > 0) c.set(x, 0, 8, d("bamboo_fence"));
        if (c.r.nextBoolean()) tree(c, -6, 6, p.leaves(), 0); else c.set(-6, 0, 6, facing("stone_lantern", SOUTH));
        c.npc(c.r.nextBoolean() ? Cast.CLAN_MAN : Cast.CLAN_WOMAN, p.index(), 1, 0, 7);
    }

    private static Block crop(String n) { Block k = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("akujo_harvest:" + n + "_crop")); return k instanceof CropBlock ? k : Blocks.WHEAT; }

    /** Barraca de feira com toldo listrado. */
    private static void stall(Canvas c, int cx, int cz, Pal p, int goods) {
        for (int sx : new int[]{-2, 2}) for (int sz : new int[]{-1, 1}) for (int y = 0; y <= 2; y++) c.set(cx + sx, y, cz + sz, d(p.lacquer() + "_fence"));
        for (int x = -3; x <= 3; x++) for (int z = -2; z <= 2; z++) c.set(cx + x, Math.abs(z) == 2 ? 3 : 4, cz + z, Math.floorMod(x, 2) == 0 ? b(WOOL[p.index()]) : b(WOOL2[p.index()]));
        for (int x = -1; x <= 1; x++) c.set(cx + x, 0, cz + 1, slab(p.lacquer(), SlabType.TOP));
        c.set(cx, 3, cz, hanging("lantern_" + p.lantern()));
        String[][] g = {{"porcelain_vase", "tea_set", "ikebana"}, {"bonsai", "ikebana", "porcelain_vase"}, {"tea_set", "incense_burner", "tea_set"}};
        for (int x = -1; x <= 1; x++) c.set(cx + x, 1, cz + 1, facing(g[goods % 3][x + 1], SOUTH));
        c.set(cx - 1, 0, cz - 1, facing("rice_sack", SOUTH)); c.set(cx + 1, 0, cz - 1, b(Blocks.BARREL));
    }

    private static void market(Canvas c, Pal p) {
        c.ground(0, 0, 8, 8, 10, (x, z) -> paving(c, x, z));
        stall(c, -4, -3, p, 0); stall(c, 4, -3, p, 1); stall(c, -4, 4, p, 2);
        c.set(4, 0, 4, facing("paper_umbrella", SOUTH)); c.set(4, 0, 5, facing("tea_table", SOUTH)); c.set(3, 0, 5, facing("cushion_" + p.clan(), EAST)); c.set(5, 0, 5, facing("cushion_" + p.clan(), WEST));
        for (int s : new int[]{-1, 1}) { c.set(7 * s, 0, 7, d(p.lacquer() + "_fence")); c.set(7 * s, 1, 7, d(p.lacquer() + "_fence")); c.set(7 * s, 2, 7, d("lantern_" + p.lantern())); }
        c.npc(Cast.MERCHANT, -4, 0, -4); c.npc(Cast.CLAN_WOMAN, p.index(), 2, 0, 1); c.npc(Cast.CLAN_MAN, p.index(), 6, 0, 1);
    }

    /** Praça da vila: mastros, árvores do clã e um marco de pedra nas quinas, deixando as estradas livres. */
    private static void plaza(Canvas c, Pal p) {
        c.ground(0, 0, 11, 11, 12, (x, z) -> { double k = Math.sqrt(x * x + z * z); return k > 11 ? null : (int) k % 4 == 3 ? d("carved_cloud_stone") : k < 3 ? d("jade_tile") : paving(c, x, z); });
        for (int sx : new int[]{-1, 1}) for (int sz : new int[]{-1, 1}) {
            tree(c, 9 * sx, 9 * sz, p.leaves(), 0);
            c.set(6 * sx, 0, 6 * sz, d("dark_paving")); for (int y = 1; y <= 5; y++) c.set(6 * sx, y, 6 * sz, d(p.lacquer() + "_pillar"));
            for (int y = 3; y <= 4; y++) c.set(6 * sx, y, 6 * sz + sz, facing("banner_" + p.clan(), sz > 0 ? SOUTH : NORTH));
            c.set(6 * sx, 6, 6 * sz, d("lantern_" + p.lantern())); c.set(6 * sx, 7, 6 * sz, d(p.trim()));
        }
        Block board = BuiltInRegistries.BLOCK.get(ResourceLocation.parse("akujo_jobs:job_board"));
        if (board != Blocks.AIR) c.set(8, 0, 5, b(board).setValue(BlockStateProperties.HORIZONTAL_FACING, WEST));
        c.npc(Cast.EAGLE_GUARD, 5, 0, 8); c.npc(Cast.CLAN_WOMAN, p.index(), -4, 0, 6);
    }

    /** Pousada: cama, comida quente, estábulo e gente para conversar. */
    private static void rest(Canvas c, Pal p) {
        c.ground(0, 0, 16, 16, 16, (x, z) -> Math.abs(x) <= 1 && z > 4 || Math.abs(x + 3) <= 1 && z > 0 && z < 6 || Math.abs(z - 6) <= 1 && Math.abs(x) < 12 ? paving(c, x, z) : null);
        Pal q = new Pal(p.clan(), p.roof(), p.trim(), p.lacquer(), "plaster_cream", p.wall(), "lacquer_brown_pillar", "shoji_panel", p.leaves(), p.lantern(), "lacquer_brown_planks");
        hall(c, -3, -7, 8, 5, 4, q, true, "none");
        // Balcão, lareira e quartos
        for (int x = -10; x <= -7; x++) c.set(x, 1, -5, slab("lacquer_brown", SlabType.TOP));
        c.set(-9, 2, -5, facing("tea_set", SOUTH)); c.set(-10, 1, -11, facing("kamado", SOUTH)); c.set(-9, 1, -11, facing("tansu", SOUTH)); c.set(-8, 1, -11, facing("rice_sack", SOUTH));
        c.set(-3, 1, -7, facing("irori", SOUTH)); for (int[] s : new int[][]{{-4, -7, 0}, {-2, -7, 1}}) c.set(s[0], 1, s[1], facing("cushion_" + p.clan(), s[2] == 0 ? EAST : WEST)); c.set(-3, 1, -8, facing("cushion_" + p.clan(), SOUTH));
        Block bed = new Block[]{Blocks.YELLOW_BED, Blocks.RED_BED, Blocks.WHITE_BED, Blocks.BLUE_BED, Blocks.BLACK_BED}[p.index()];
        for (int i = 0; i < 2; i++) {
            int x = 1 + i * 2;
            c.set(x, 1, -11, b(bed).setValue(BedBlock.FACING, NORTH).setValue(BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.HEAD)); c.set(x, 1, -10, b(bed).setValue(BedBlock.FACING, NORTH).setValue(BedBlock.PART, net.minecraft.world.level.block.state.properties.BedPart.FOOT));
            c.set(x + 1, 1, -11, facing("screen_" + p.clan(), EAST));
        }
        c.chest(0, 1, -11, SOUTH, "rest"); c.set(4, 1, -4, facing("floor_lamp", SOUTH));
        // Estábulo coberto de palha
        for (int sx : new int[]{8, 14}) for (int z : new int[]{-10, -6, -2}) for (int y = 0; y <= 3; y++) c.set(sx, y, z, d("lacquer_brown_pillar"));
        for (int x = 7; x <= 15; x++) for (int z = -11; z <= -1; z++) c.set(x, 4 + Math.min(2, Math.min(x - 7, 15 - x) / 2), z, d("thatch"));
        for (int z = -10; z <= -2; z++) { if (z != -6 && z != -10 && z != -2) c.set(14, 0, z, d("bamboo_fence")); c.set(11, -1, z, b(Blocks.COARSE_DIRT)); }
        for (int x = 9; x <= 13; x++) { c.set(x, 0, -10, d("bamboo_fence")); if (x < 11 || x > 12) c.set(x, 0, -2, d("bamboo_fence")); }
        c.set(13, 0, -9, b(Blocks.HAY_BLOCK)); c.set(12, 0, -9, b(Blocks.HAY_BLOCK)); c.set(13, 1, -9, b(Blocks.HAY_BLOCK)); c.set(13, 0, -4, b(Blocks.WATER_CAULDRON).setValue(LayeredCauldronBlock.LEVEL, 3));
        c.mob(net.minecraft.world.entity.EntityType.HORSE, 11, 0, -5);
        // Pátio
        c.set(8, 0, 9, b(Blocks.CAMPFIRE)); for (int[] s : new int[][]{{6, 9}, {10, 9}, {8, 11}}) c.set(s[0], 0, s[1], b(Blocks.STRIPPED_OAK_LOG).setValue(RotatedPillarBlock.AXIS, s[0] == 8 ? Direction.Axis.X : Direction.Axis.Z));
        for (int i = 0; i < 2; i++) { int z = 9 + i * 4; c.set(-8, 0, z, facing("tea_table", SOUTH)); c.set(-9, 0, z, facing("cushion_" + p.clan(), EAST)); c.set(-7, 0, z, facing("cushion_" + p.clan(), WEST)); }
        c.set(-8, 0, 11, facing("paper_umbrella", SOUTH));
        for (int s : new int[]{-1, 1}) { c.set(3 * s, 0, 14, facing("stone_lantern", SOUTH)); for (int y = 0; y <= 3; y++) c.set(5 * s, y, 15, d(p.lacquer() + "_pillar")); c.set(5 * s, 2, 16, facing("banner_" + p.clan(), SOUTH)); c.set(5 * s, 4, 15, d("lantern_" + p.lantern())); }
        tree(c, 13, 13, p.leaves(), 0); tree(c, -13, 5, p.leaves(), 0);
        c.npc(Cast.INNKEEPER, -8, 1, -7); c.npc(Cast.TRAVELER, 7, 0, 7); c.npc(Cast.TRAVELER, -6, 0, 11); if (c.r.nextBoolean()) c.npc(Cast.MERCHANT, 4, 0, 5);
    }

    /** Palco das Peônias, onde o Clã Kin apresenta suas danças. */
    private static void stage(Canvas c) {
        Pal p = Pal.KIN;
        c.ground(0, 0, 20, 24, 22, (x, z) -> Math.abs(x) <= 14 && z > -4 ? paving(c, x, z) : grass(c, x, z));
        for (int x = -10; x <= 10; x++) for (int z = -18; z <= -5; z++) { boolean rim = Math.abs(x) == 10 || z == -5 || z == -18; c.set(x, 0, z, d(rim ? "carved_cloud_stone" : "dark_paving")); c.set(x, 1, z, rim ? d("golden_beam") : d((x + z) % 2 == 0 ? "lacquer_red_planks" : "lacquer_brown_planks")); if (Math.abs(x) < 4 && z > -16 && z < -7 && x * x + (z + 11) * (z + 11) < 14) c.set(x, 1, z, d("jade_tile")); }
        for (int x = -2; x <= 2; x++) { c.set(x, 0, -4, stairs(Blocks.STONE_BRICK_STAIRS, NORTH)); }
        for (int sx : new int[]{-9, -4, 4, 9}) for (int z : new int[]{-17, -6}) for (int y = 2; y <= 8; y++) c.set(sx, y, z, d(y == 8 ? "golden_beam" : "lacquer_red_pillar"));
        for (int x = -9; x <= 9; x++) { for (int y = 2; y <= 7; y++) c.set(x, y, -18, d(y == 2 || y == 7 ? "golden_beam" : Math.abs(x) % 6 == 3 ? "moon_lattice" : "plaster_white")); for (int z : new int[]{-17, -6}) c.set(x, 8, z, axis("golden_beam", Direction.Axis.X)); if (Math.abs(x) % 3 == 0) c.set(x, 7, -6, hanging("lantern_white")); }
        for (int x = -6; x <= 6; x += 3) c.set(x, 2, -17, facing("screen_kin", SOUTH));
        roof(c, 0, 9, -11, 12, 9, p, true);
        c.set(-8, 2, -8, facing("gong", SOUTH)); c.set(8, 2, -8, facing("ikebana", SOUTH)); c.set(8, 2, -16, facing("bronze_crane", SOUTH)); c.chest(-8, 2, -16, SOUTH, "residence");
        for (int z = 2; z <= 14; z += 3) for (int x = -12; x <= 12; x += 2) if (Math.abs(x) > 2) c.set(x, 0, z, facing("cushion_" + Pal.CLANS[Math.floorMod(x / 2 + z, 5)].clan(), NORTH));
        for (int s : new int[]{-1, 1}) { bed(c, 17 * s, 4, 2, 6, p); bed(c, 17 * s, -14, 2, 4, p); for (int z = 0; z <= 21; z += 7) c.set(14 * s, 0, z, facing("bronze_crane", s > 0 ? WEST : EAST)); }
        c.npc(Cast.CLAN_WOMAN, 2, 0, 2, -10); c.npc(Cast.CLAN_WOMAN, 2, -4, 2, -9); c.npc(Cast.CLAN_MAN, 2, 4, 2, -9); c.npc(Cast.COURT_LADY, 3, 0, 8);
    }

    /** Grande Biblioteca do Clã Ran, com dois andares de pergaminhos. */
    private static void library(Canvas c) {
        Pal p = Pal.RAN;
        c.ground(0, 0, 18, 20, 26, (x, z) -> Math.abs(x) <= 2 && z > 6 ? paving(c, x, z) : grass(c, x, z));
        hall(c, 0, -4, 12, 8, 6, p, true, "none");
        for (int z = -11; z <= 2; z += 3) for (int s : new int[]{-1, 1}) for (int x = 5; x <= 9; x++) for (int y = 1; y <= 3; y++) c.set(x * s, y, z, d("scroll_shelf"));
        for (int x = -10; x <= 10; x++) for (int y = 1; y <= 4; y++) if (Math.abs(x) > 1) c.set(x, y, -11, Math.floorMod(x + y, 4) == 0 ? b(Blocks.BOOKSHELF) : d("scroll_shelf"));
        for (int z = -8; z <= 0; z += 4) { c.set(0, 1, z, facing("writing_desk", SOUTH)); c.set(0, 1, z - 1, facing("cushion_ran", SOUTH)); c.set(1, 1, z, facing("floor_lamp", SOUTH)); }
        c.set(0, 1, -11, facing("tansu", SOUTH)); c.set(0, 2, -11, facing("ikebana", SOUTH)); c.set(-1, 1, -11, b(Blocks.LECTERN).setValue(BlockStateProperties.HORIZONTAL_FACING, SOUTH)); c.chest(1, 1, -11, SOUTH, "library");
        pond(c, -10, 13, 5, 3); bed(c, 11, 13, 4, 4, p); tree(c, 16, -15, "wisteria", 0); tree(c, -16, -15, "wisteria", 0); tree(c, -16, 4, "wisteria", 0);
        c.npc(Cast.CLAN_MAN, 3, 3, 1, -4); c.npc(Cast.CLAN_WOMAN, 3, -3, 1, 1); c.npc(Cast.TRAVELER, 3, 0, 10);
    }

    /** Celeiros e lavouras que alimentam o reino. */
    private static void farmstead(Canvas c) {
        Pal p = Pal.KOU;
        c.ground(0, 0, 24, 22, 16, (x, z) -> Math.abs(x) <= 1 || Math.abs(z + 2) <= 1 ? b(Blocks.DIRT_PATH) : null);
        farm(c, -14, 10, 9, 8, "sweet_potato", "radish"); farm(c, 14, 10, 9, 8, "rice", "tea", "chrysanthemum");
        for (int s : new int[]{-1, 1}) {
            Pal q = new Pal("kou", "thatch", "thatch", "lacquer_brown", "plaster_cream", "plaster_white", "lacquer_brown_pillar", "shoji_panel", "ginkgo", "gold", "lacquer_brown_planks");
            hall(c, 14 * s, -13, 6, 4, 5, q, false, s > 0 ? "kitchen" : "none");
            if (s < 0) for (int x = -19; x <= -9; x += 2) for (int z = -16; z <= -11; z += 2) { c.set(x, 1, z, facing("rice_sack", SOUTH)); if (c.noise(x, z, 2) == 0) c.set(x, 2, z, facing("rice_sack", EAST)); }
        }
        c.chest(-9, 1, -10, WEST, "village"); c.set(-4, 0, -6, b(Blocks.COMPOSTER)); c.set(4, 0, -6, b(Blocks.HAY_BLOCK)); c.set(5, 0, -6, b(Blocks.HAY_BLOCK)); c.set(4, 1, -6, b(Blocks.HAY_BLOCK));
        // Moinho de água simples
        for (int y = 0; y <= 5; y++) for (int z = -1; z <= 1; z++) if (y == 0 || y == 5 || z != 0) c.set(23, y, z - 6, d("lacquer_brown_planks"));
        tree(c, 3, 18, "ginkgo", 0); tree(c, -3, -19, "ginkgo", 0); tree(c, 21, -19, "ginkgo", 0);
        c.npc(Cast.CLAN_MAN, 0, 2, 0, 4); c.npc(Cast.CLAN_WOMAN, 0, -2, 0, 8); c.npc(Cast.CLAN_MAN, 0, -3, 0, -7);
    }

    private static void teahouse(Canvas c) {
        c.ground(0, 0, 13, 13, 14, (x, z) -> Math.abs(x) <= 1 && z > 2 ? paving(c, x, z) : grass(c, x, z));
        Pal base = Pal.CLANS[c.r.nextInt(5)];
        hall(c, 0, -4, 6, 4, 4, new Pal(base.clan(), base.roof(), base.trim(), "lacquer_brown", "plaster_cream", "plaster_white", "lacquer_brown_pillar", "shoji_panel", base.leaves(), "white", "hinoki_planks"), false, "tea");
        pond(c, 8, 7, 3, 2); bed(c, -7, 7, 3, 2, base); tree(c, 11, -10, "cherry", 0); tree(c, -11, -9, base.leaves(), 0);
        for (int s : new int[]{-1, 1}) c.set(2 * s, 0, 8, facing("stone_lantern", SOUTH));
        c.npc(Cast.MERCHANT, 0, 0, 4); c.npc(Cast.COURT_LADY, 2, 1, -2);
    }

    private Build() {}
}
