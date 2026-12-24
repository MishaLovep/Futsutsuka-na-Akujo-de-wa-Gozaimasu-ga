package br.akujo.realm;

import br.akujo.woods.AkujoWoods;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;

/** Formações próprias de cada região: basalto, fontes quentes, rochas de mármore, musgo e cristais de gelo. */
public class OutcropFeature extends Feature<OutcropFeature.Kind> {
    public record Kind(String kind) implements FeatureConfiguration { static final Codec<Kind> CODEC = Codec.STRING.fieldOf("kind").xmap(Kind::new, Kind::kind).codec(); }
    public OutcropFeature() { super(Kind.CODEC); }

    private static boolean soil(BlockState s) { return s.is(net.minecraft.tags.BlockTags.DIRT) || s.is(net.minecraft.tags.BlockTags.BASE_STONE_OVERWORLD) || s.is(Blocks.SNOW_BLOCK) || s.is(net.minecraft.tags.BlockTags.SAND) || s.is(Blocks.GRAVEL); }

    @Override public boolean place(FeaturePlaceContext<Kind> c) {
        WorldGenLevel l = c.level();
        RandomSource r = c.random();
        BlockPos o = c.origin();
        Realm m = Realm.active();
        if (m != null && (!m.wild(o.getX(), o.getZ()) || m.road(o.getX(), o.getZ()) < 13 || m.river(o.getX(), o.getZ()) < 16)) return false;
        o = new BlockPos(o.getX(), RoadFeature.ground(l, o.getX(), o.getZ()), o.getZ());
        if (!soil(l.getBlockState(o)) || !l.getFluidState(o.above()).isEmpty()) return false;
        switch (c.config().kind) {
            case "basalt" -> {
                int n = 7 + r.nextInt(8);
                scorch(l, r, o, 5);
                for (int i = 0; i < n; i++) {
                    int dx = (int) Math.round(r.nextGaussian() * 2.4), dz = (int) Math.round(r.nextGaussian() * 2.4), h = Math.max(1, 6 - Math.abs(dx) - Math.abs(dz) + r.nextInt(3));
                    BlockPos g = at(l, o, dx, dz);
                    if (g == null) continue;
                    for (int y = -2; y < h; y++) set(l, g.above(y), y == h - 1 && r.nextInt(3) == 0 ? Blocks.SMOOTH_BASALT.defaultBlockState() : (r.nextInt(9) == 0 ? Blocks.BLACKSTONE : Blocks.BASALT).defaultBlockState());
                }
            }
            case "ember_field" -> scorch(l, r, o, 6 + r.nextInt(4));
            case "hot_spring" -> {
                int a = 3 + r.nextInt(2);
                for (int dx = -a - 1; dx <= a + 1; dx++) for (int dz = -a - 1; dz <= a + 1; dz++) {
                    double k = Math.sqrt(dx * dx + dz * dz) + r.nextDouble() * .5;
                    if (k > a + 1) continue;
                    BlockPos g = new BlockPos(o.getX() + dx, o.getY(), o.getZ() + dz);
                    for (int y = 1; y < 5; y++) if (!l.getBlockState(g.above(y)).isAir()) set(l, g.above(y), Blocks.AIR.defaultBlockState());
                    if (k > a) { set(l, g, (r.nextInt(3) == 0 ? Blocks.BLACKSTONE : r.nextBoolean() ? Blocks.TUFF : Blocks.SMOOTH_BASALT).defaultBlockState()); fillDown(l, g.below()); continue; }
                    set(l, g, Blocks.WATER.defaultBlockState()); set(l, g.below(), Blocks.WATER.defaultBlockState());
                    set(l, g.below(2), (r.nextInt(5) == 0 ? Blocks.MAGMA_BLOCK : Blocks.TUFF).defaultBlockState()); fillDown(l, g.below(3));
                }
            }
            case "marble" -> boulder(l, r, o, 2 + r.nextInt(2), Blocks.CALCITE, Blocks.DIORITE, Blocks.RAW_GOLD_BLOCK, 26);
            case "moss" -> {
                boulder(l, r, o, 2 + r.nextInt(2), Blocks.MOSSY_COBBLESTONE, Blocks.MOSS_BLOCK, Blocks.COBBLESTONE, 5);
                for (int i = 0; i < 26; i++) { BlockPos g = at(l, o, r.nextInt(11) - 5, r.nextInt(11) - 5); if (g == null) continue; set(l, g, Blocks.MOSS_BLOCK.defaultBlockState()); if (l.isEmptyBlock(g.above())) set(l, g.above(), (r.nextInt(4) == 0 ? Blocks.FLOWERING_AZALEA : r.nextInt(3) == 0 ? Blocks.FERN : Blocks.MOSS_CARPET).defaultBlockState()); }
            }
            case "ice" -> {
                for (int i = 0, n = 3 + r.nextInt(5); i < n; i++) {
                    int dx = r.nextInt(9) - 4, dz = r.nextInt(9) - 4, h = 3 + r.nextInt(7);
                    double lx = r.nextGaussian() * .22, lz = r.nextGaussian() * .22;
                    BlockPos g = at(l, o, dx, dz);
                    if (g == null) continue;
                    for (int y = -1; y < h; y++) {
                        BlockPos q = g.offset((int) Math.round(lx * y), y, (int) Math.round(lz * y));
                        BlockState b = (y > h * .6 ? Blocks.BLUE_ICE : Blocks.PACKED_ICE).defaultBlockState();
                        set(l, q, b);
                        if (y < h / 2) for (Direction d : Direction.Plane.HORIZONTAL) if (r.nextInt(3) > 0) set(l, q.relative(d), b);
                    }
                }
            }
            case "meadow" -> { // clareiras de trigo dourado e fardos
                for (int i = 0; i < 60; i++) { BlockPos g = at(l, o, (int) (r.nextGaussian() * 4), (int) (r.nextGaussian() * 4)); if (g != null && l.isEmptyBlock(g.above())) { set(l, g, Blocks.FARMLAND.defaultBlockState().setValue(net.minecraft.world.level.block.FarmBlock.MOISTURE, 7)); set(l, g.above(), Blocks.WHEAT.defaultBlockState().setValue(net.minecraft.world.level.block.CropBlock.AGE, 5 + r.nextInt(3))); } }
                BlockPos g = at(l, o, 5, r.nextInt(5) - 2); if (g != null) { set(l, g.above(), Blocks.HAY_BLOCK.defaultBlockState()); if (r.nextBoolean()) set(l, g.above(2), Blocks.HAY_BLOCK.defaultBlockState()); }
            }
            case "camp" -> { // fogueira de viajante
                set(l, o.above(), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true));
                String w = m == null || m.clanAt(o.getX(), o.getZ()) == null ? "sugi" : switch (m.clanAt(o.getX(), o.getZ())) { case KOU -> "ginkgo"; case SHU -> "ember"; case KIN -> "hinoki"; case RAN -> "camphor"; case GEN -> "black_pine"; };
                for (Direction d : Direction.Plane.HORIZONTAL) { BlockPos g = at(l, o, d.getStepX() * 2, d.getStepZ() * 2); if (g != null && r.nextInt(4) > 0) set(l, g.above(), AkujoWoods.get("stripped_" + w + "_log").defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, d.getClockWise().getAxis())); }
                BlockPos g = at(l, o, 3, 3); if (g != null) { set(l, g.above(), AkujoWoods.get(w + "_fence").defaultBlockState()); set(l, g.above(2), AkujoWoods.get(w + "_fence").defaultBlockState()); set(l, g.above(3), Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false)); }
            }
            default -> { return false; }
        }
        return true;
    }

    private void set(WorldGenLevel l, BlockPos p, BlockState s) { setBlock(l, p, s); }
    private void fillDown(WorldGenLevel l, BlockPos p) { for (int i = 0; i < 6 && !l.getBlockState(p.below(i)).isSolidRender(l, p.below(i)); i++) set(l, p.below(i), Blocks.STONE.defaultBlockState()); }

    /** Chão a uns passos da origem, se o desnível for pequeno. */
    private static BlockPos at(WorldGenLevel l, BlockPos o, int dx, int dz) {
        if (Math.abs(dx) > 7 || Math.abs(dz) > 7) return null;
        int y = RoadFeature.ground(l, o.getX() + dx, o.getZ() + dz);
        BlockPos g = new BlockPos(o.getX() + dx, y, o.getZ() + dz);
        return Math.abs(y - o.getY()) > 4 || !soil(l.getBlockState(g)) ? null : g;
    }

    /** Terra queimada: basalto, cascalho, brasas e plantas secas. */
    private void scorch(WorldGenLevel l, RandomSource r, BlockPos o, int a) {
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) {
            double k = Math.sqrt(dx * dx + dz * dz) / a;
            if (k > 1 || r.nextDouble() < k * k * .8) continue;
            BlockPos g = at(l, o, dx, dz);
            if (g == null) continue;
            int n = r.nextInt(20);
            set(l, g, (n < 7 ? Blocks.SMOOTH_BASALT : n < 11 ? Blocks.BLACKSTONE : n < 14 ? Blocks.COARSE_DIRT : n < 17 ? Blocks.TUFF : n < 19 ? Blocks.GRAVEL : Blocks.MAGMA_BLOCK).defaultBlockState());
            if (!l.getBlockState(g.above()).isAir() && l.getBlockState(g.above()).canBeReplaced()) set(l, g.above(), Blocks.AIR.defaultBlockState());
            if (n > 10 && n < 14 && r.nextInt(4) == 0) set(l, g.above(), Blocks.DEAD_BUSH.defaultBlockState());
        }
    }

    private void boulder(WorldGenLevel l, RandomSource r, BlockPos o, int a, Block m, Block s, Block rare, int odds) {
        for (int k = 0; k < 2 + r.nextInt(2); k++) {
            BlockPos q = o.offset(r.nextInt(5) - 2, k == 0 ? 0 : r.nextInt(2), r.nextInt(5) - 2);
            int w = Math.max(1, a - k);
            for (BlockPos p : BlockPos.betweenClosed(q.offset(-w, -w, -w), q.offset(w, w, w))) if (p.distSqr(q) <= w * w + .8) set(l, p.immutable(), (r.nextInt(odds) == 0 ? rare : r.nextInt(4) == 0 ? s : m).defaultBlockState());
        }
    }
}
