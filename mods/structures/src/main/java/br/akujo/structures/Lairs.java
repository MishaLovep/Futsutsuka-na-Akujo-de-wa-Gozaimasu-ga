package br.akujo.structures;

import br.akujo.bestiary.AkujoBestiary;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

import static br.akujo.structures.Build.*;
import static br.akujo.structures.Canvas.*;
import static net.minecraft.core.Direction.*;

/** Covis dos cinco guardiões: uma arena aberta por região, com torii na entrada e a oferenda ao fundo. */
final class Lairs {
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static BlockState b(Block x) { return x.defaultBlockState(); }

    static void lair(Canvas c, String clan) {
        BlockState[] floor = switch (clan) {
            case "kou" -> new BlockState[]{b(Blocks.GRASS_BLOCK), d("paving_stone"), b(Blocks.MOSSY_COBBLESTONE), b(Blocks.COARSE_DIRT)};
            case "shu" -> new BlockState[]{b(Blocks.BLACKSTONE), b(Blocks.POLISHED_BLACKSTONE_BRICKS), b(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS), b(Blocks.MAGMA_BLOCK)};
            case "kin" -> new BlockState[]{b(Blocks.CALCITE), d("jade_tile"), b(Blocks.SMOOTH_QUARTZ), b(Blocks.PURPLE_TERRACOTTA)};
            case "ran" -> new BlockState[]{b(Blocks.MOSS_BLOCK), d("dark_paving"), b(Blocks.PODZOL), b(Blocks.MOSSY_STONE_BRICKS)};
            default -> new BlockState[]{b(Blocks.SNOW_BLOCK), b(Blocks.PACKED_ICE), b(Blocks.BLUE_ICE), b(Blocks.SNOW_BLOCK)};
        };
        c.ground(0, 0, 17, 17, 18, (x, z) -> {
            double k = Math.hypot(x, z);
            if (Math.abs(x) <= 1 && z > 12) return d("dark_paving");
            if (k > 16.4) return null;
            if (k > 14.2) return d("dark_paving");
            if (Math.abs(k - 7) < .7) return d("carved_cloud_stone");
            int n = c.noise(x, z, 12);
            return floor[n < 6 ? 0 : n < 9 ? 1 : n < 11 ? 2 : 3];
        });
        for (int i = 0; i < 12; i++) { // colunas em volta, com a cor da região
            double a = i * Math.PI / 6 + Math.PI / 12;
            int x = (int) Math.round(Math.cos(a) * 15.2), z = (int) Math.round(Math.sin(a) * 15.2), h = 4 + c.noise(x, z, 4);
            if (z > 12 && Math.abs(x) < 6) continue;
            switch (clan) {
                case "kou" -> { for (int y = 0; y < 3; y++) c.set(x, y, z, d("lacquer_red_pillar")); c.set(x, 3, z, facing("stone_lantern", SOUTH)); }
                case "shu" -> { for (int y = 0; y < h; y++) c.set(x, y, z, b(y == h - 1 ? Blocks.MAGMA_BLOCK : Blocks.BASALT)); if (i % 2 == 0) c.set(x, h, z, b(Blocks.FIRE)); }
                case "kin" -> { for (int y = 0; y < h + 2; y++) c.set(x, y, z, d("stripped_plum_log")); for (int y = 1; y < h + 2; y += 2) for (Direction q : Direction.Plane.HORIZONTAL) if (c.noise(x + y, z + q.ordinal(), 3) > 0 && c.get(x + q.getStepX(), y, z + q.getStepZ()).isAir()) c.set(x + q.getStepX(), y, z + q.getStepZ(), b(Blocks.COBWEB)); }
                case "ran" -> { for (int y = 0; y < h + 5; y++) c.set(x, y, z, d("camphor_log")); for (Direction q : Direction.Plane.HORIZONTAL) for (int y = h + 3; y < h + 6; y++) c.set(x + q.getStepX(), y, z + q.getStepZ(), d("camphor_leaves").setValue(LeavesBlock.PERSISTENT, true)); c.set(x, h + 5, z, d("camphor_leaves").setValue(LeavesBlock.PERSISTENT, true)); }
                default -> { for (int y = 0; y < h + 2; y++) { c.set(x, y, z, b(y > h / 2 ? Blocks.BLUE_ICE : Blocks.PACKED_ICE)); if (y < h / 2) { c.set(x + 1, y, z, b(Blocks.PACKED_ICE)); c.set(x, y, z + 1, b(Blocks.PACKED_ICE)); } } }
            }
        }
        // Altar da oferenda, ao fundo
        for (int x = -3; x <= 3; x++) for (int z = -13; z <= -10; z++) c.set(x, 0, z, Math.abs(x) == 3 || z == -10 ? slab(clan.equals("shu") ? "lacquer_black" : "lacquer_red", SlabType.BOTTOM) : d("carved_cloud_stone"));
        c.set(0, 1, -12, AkujoBestiary.ALTAR.defaultBlockState().setValue(br.akujo.bestiary.Altar.DOMAIN, switch (clan) { case "kou" -> br.akujo.bestiary.Domain.KYUUBI; case "shu" -> br.akujo.bestiary.Domain.SHUTEN; case "kin" -> br.akujo.bestiary.Domain.JOROGUMO; case "ran" -> br.akujo.bestiary.Domain.TENGU; default -> br.akujo.bestiary.Domain.YUKI_ONNA; })); c.chest(-2, 1, -12, SOUTH, "lair"); c.set(2, 1, -12, facing("bronze_ding", SOUTH)); c.set(0, 1, -13, facing("screen_" + clan, SOUTH));
        for (int s : new int[]{-1, 1}) { c.set(4 * s, 0, -11, facing("stone_lantern", SOUTH)); c.set(5 * s, 0, 15, facing("stone_lantern", SOUTH)); }
        torii(c, 0, 15, 0);
        switch (clan) {
            case "kou" -> { for (int z = 11; z >= -8; z -= 19) torii(c, 0, z, 0); for (int s : new int[]{-1, 1}) { for (int y = 0; y < 2; y++) c.set(6 * s, y, -11, b(Blocks.CHISELED_STONE_BRICKS)); c.set(6 * s, 2, -11, b(Blocks.SMOOTH_QUARTZ)); c.set(6 * s, 3, -11, b(Blocks.QUARTZ_SLAB)); tree(c, 11 * s, -9, "ginkgo", 0); } }
            case "shu" -> { for (int i = 0; i < 8; i++) { double a = i * Math.PI / 4; c.set((int) Math.round(Math.cos(a) * 10), -1, (int) Math.round(Math.sin(a) * 10), b(Blocks.LAVA)); } for (int s : new int[]{-1, 1}) { c.set(6 * s, 0, -11, b(Blocks.BONE_BLOCK)); c.set(6 * s, 1, -11, b(Blocks.SKELETON_SKULL)); c.set(8 * s, 0, -9, b(Blocks.BARREL)); c.set(9 * s, 0, -8, b(Blocks.BARREL)); } }
            case "kin" -> { for (int s : new int[]{-1, 1}) for (int y = 1; y < 6; y++) c.set(8 * s, y, -11, b(Blocks.RED_WOOL)); for (int x = -8; x <= 8; x++) c.set(x, 6, -11, b(x % 3 == 0 ? Blocks.RED_WOOL : Blocks.COBWEB)); }
            case "ran" -> { for (int s : new int[]{-1, 1}) { for (int y = 0; y < 9; y++) c.set(7 * s, y, -11, d("stripped_camphor_log")); c.set(7 * s, 8, -10, facing("banner_ran", SOUTH)); c.set(7 * s, 9, -11, hanging("lantern_violet").setValue(LanternBlock.HANGING, false)); } }
            default -> { for (int s : new int[]{-1, 1}) { for (int y = 0; y < 5; y++) c.set(6 * s, y, -11, b(Blocks.BLUE_ICE)); c.set(6 * s, 5, -11, b(Blocks.SOUL_LANTERN)); tree(c, 11 * s, -9, "pine", 0); } }
        }
        c.mob(switch (clan) { case "kou" -> AkujoBestiary.NAMAZU; case "shu" -> AkujoBestiary.IBARAKI; case "kin" -> AkujoBestiary.MUSHA; case "ran" -> AkujoBestiary.JUBOKKO; default -> AkujoBestiary.UMIBOZU; }, 0, 0, -4);
    }
    private Lairs() {}
}
