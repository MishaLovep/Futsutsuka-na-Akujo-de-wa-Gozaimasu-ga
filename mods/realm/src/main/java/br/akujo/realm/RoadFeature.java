package br.akujo.realm;

import br.akujo.core.Clan;
import br.akujo.decor.AkujoDecor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** Pinta as estradas do reino chunk a chunk: calçamento da cor de cada região, pontes sobre os rios, luzes e placas. */
public class RoadFeature extends Feature<NoneFeatureConfiguration> {
    public RoadFeature() { super(NoneFeatureConfiguration.CODEC); }

    private static BlockState d(String n) { return AkujoDecor.get(n).defaultBlockState(); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
        Realm r = Realm.active();
        if (r == null || !AkujoRealm.hasRealm(c.level().getLevel())) return false;
        WorldGenLevel l = c.level();
        ChunkPos cp = new ChunkPos(c.origin());
        if (r.radius(cp.getMiddleBlockX(), cp.getMiddleBlockZ()) > Realm.COAST + 60) return false;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = cp.getMinBlockX(); x <= cp.getMaxBlockX(); x++) for (int z = cp.getMinBlockZ(); z <= cp.getMaxBlockZ(); z++) {
            double dist = r.road(x + .5, z + .5);
            if (dist > 4.2 || r.keepOut(x, z, 0)) continue;
            column(l, r, p, x, z, dist);
        }
        for (Realm.Lamp a : r.lampsIn(cp.x, cp.z)) lamp(l, r, a);
        for (Realm.Post a : r.posts) if (a.x() >> 4 == cp.x && a.z() >> 4 == cp.z && !r.keepOut(a.x(), a.z(), 0)) post(l, r, a);
        return true;
    }

    /** Chão firme sob árvores, neve e plantas. */
    static int ground(WorldGenLevel l, int x, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z), z);
        while (p.getY() > l.getMinBuildHeight() + 1) {
            BlockState s = l.getBlockState(p);
            if (!s.isAir() && !s.is(BlockTags.LEAVES) && !s.is(BlockTags.LOGS) && (s.isSolidRender(l, p) || s.getFluidState().is(FluidTags.WATER) || s.is(Blocks.ICE) || s.getBlock() instanceof StairBlock)) break;
            p.move(Direction.DOWN);
        }
        return p.getY();
    }

    private static int noise(int x, int z, int n) {
        long h = x * 73428767L ^ z * 912931L;
        h = (h ^ h >>> 13) * 1274126177L;
        return (int) Math.floorMod(h ^ h >>> 16, (long) n);
    }

    private void column(WorldGenLevel l, Realm r, BlockPos.MutableBlockPos p, int x, int z, double dist) {
        int y = ground(l, x, z);
        BlockState top = l.getBlockState(p.set(x, y, z));
        if (top.getBlock() instanceof StairBlock) return; // rampa de um portão
        boolean water = top.getFluidState().is(FluidTags.WATER) || top.is(Blocks.ICE);
        Clan clan = r.clanAt(x, z);
        for (int k = 1; k <= 14; k++) {
            BlockState s = l.getBlockState(p.set(x, y + k, z));
            if (!s.isAir() && (k <= 4 || s.is(BlockTags.LOGS) || s.is(BlockTags.LEAVES))) l.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }
        if (water) {
            if (dist > 3.4) return;
            String wood = clan == Clan.GEN || clan == Clan.SHU ? "lacquer_black" : "lacquer_red";
            boolean rail = dist > 2.5;
            l.setBlock(p.set(x, y + 1, z), rail ? d(wood + "_planks") : d(wood + "_slab").setValue(SlabBlock.TYPE, SlabType.TOP), 2);
            if (rail) {
                l.setBlock(p.set(x, y + 2, z), d(wood + "_fence"), 2);
                l.getChunk(p).markPosForPostprocessing(p.immutable());
                if (noise(x, z, 5) == 0) for (int k = 0; k > -10 && !l.getBlockState(p.set(x, y + k, z)).isSolidRender(l, p); k--) l.setBlock(p, d(wood + "_pillar"), 2);
            }
            return;
        }
        BlockState s;
        int n = noise(x, z, 12);
        if (dist < 2.4) s = switch (clan) {
            case null -> d(n < 3 ? "carved_cloud_stone" : n < 5 ? "dark_paving" : "paving_stone");
            case KOU -> n < 5 ? d("paving_stone") : n < 9 ? Blocks.PACKED_MUD.defaultBlockState() : Blocks.SMOOTH_SANDSTONE.defaultBlockState();
            case SHU -> n < 5 ? Blocks.RED_SANDSTONE.defaultBlockState() : n < 9 ? Blocks.SMOOTH_RED_SANDSTONE.defaultBlockState() : Blocks.GRANITE.defaultBlockState();
            case KIN -> n < 6 ? Blocks.SMOOTH_SANDSTONE.defaultBlockState() : n < 10 ? d("paving_stone") : Blocks.CALCITE.defaultBlockState();
            case RAN -> n < 5 ? Blocks.MOSSY_STONE_BRICKS.defaultBlockState() : n < 9 ? Blocks.STONE_BRICKS.defaultBlockState() : Blocks.ANDESITE.defaultBlockState();
            case GEN -> n < 6 ? d("dark_paving") : n < 10 ? Blocks.DEEPSLATE_TILES.defaultBlockState() : Blocks.TUFF_BRICKS.defaultBlockState();
        };
        else if (dist < 3.4) s = n < 6 ? Blocks.COARSE_DIRT.defaultBlockState() : n < 9 ? Blocks.GRAVEL.defaultBlockState() : null;
        else s = n < 2 ? Blocks.COARSE_DIRT.defaultBlockState() : null;
        if (s != null) l.setBlock(p.set(x, y, z), s, 2);
        if (dist < 3.4 && l.getBlockState(p.set(x, y - 1, z)).isAir()) l.setBlock(p, Blocks.DIRT.defaultBlockState(), 2);
    }

    static String lantern(Clan c) { return c == null ? "red" : switch (c) { case KOU -> "gold"; case SHU -> "red"; case KIN -> "white"; case RAN -> "blue"; case GEN -> "violet"; }; }

    private void lamp(WorldGenLevel l, Realm r, Realm.Lamp a) {
        int y = ground(l, a.x(), a.z());
        BlockPos p = new BlockPos(a.x(), y + 1, a.z());
        if (l.getBlockState(p.below()).getFluidState().is(FluidTags.WATER)) return;
        Clan c = r.clanAt(a.x(), a.z());
        if (noise(a.x(), a.z(), 3) == 0) { l.setBlock(p, d("stone_lantern"), 2); return; }
        String wood = c == Clan.SHU || c == Clan.GEN ? "lacquer_black" : c == Clan.RAN ? "lacquer_green" : "lacquer_red";
        l.setBlock(p, d("dark_paving"), 2);
        for (int k = 1; k <= 2; k++) l.setBlock(p.above(k), d(wood + "_fence"), 2);
        l.setBlock(p.above(3), d("lantern_" + lantern(c)), 2);
        l.setBlock(p.above(4), d("roof_" + (c == null ? "yellow" : AkujoRealm.roof(c)) + "_slab"), 2);
    }

    private static final String[] COMPASS = {"leste", "sudeste", "sul", "sudoeste", "oeste", "noroeste", "norte", "nordeste"};

    /** Cada placa fala do que está adiante de quem a lê. */
    private void post(WorldGenLevel l, Realm r, Realm.Post a) {
        int y = ground(l, a.x(), a.z());
        BlockPos p = new BlockPos(a.x(), y + 1, a.z());
        if (l.getBlockState(p.below()).getFluidState().is(FluidTags.WATER)) return;
        l.setBlock(p.below(), d("dark_paving"), 2);
        for (int k = 0; k < 4; k++) l.setBlock(p.above(k), d(k == 3 ? "golden_beam" : "lacquer_red_pillar"), 2);
        l.setBlock(p.above(4), d("lantern_gold"), 2);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            Direction ahead = side.getOpposite();
            int row = 2;
            var near = r.sites.stream().filter(s -> !s.structure().equals("wayside_shrine")).filter(s -> {
                double dx = s.x() - a.x(), dz = s.z() - a.z(), dot = (dx * ahead.getStepX() + dz * ahead.getStepZ()) / Math.max(1, Math.hypot(dx, dz));
                return dot > 0.72 && Math.hypot(dx, dz) > 24;
            }).sorted(java.util.Comparator.comparingDouble(s -> Math.hypot(s.x() - a.x(), s.z() - a.z()) * (s.structure().startsWith("residence_") || s.structure().equals("maiden_court") ? 0.5 : 1))).limit(2).toList();
            for (Realm.Site s : near) {
                BlockPos q = p.above(row--).relative(side);
                l.setBlock(q, Blocks.CHERRY_WALL_SIGN.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, side), 2);
                double dx = s.x() - a.x(), dz = s.z() - a.z();
                if (l.getBlockEntity(q) instanceof SignBlockEntity e) {
                    String dir = COMPASS[Math.floorMod((int) Math.round(Math.atan2(dz, dx) / (Math.PI / 4)), 8)];
                    // Pela NBT, pois durante a geração a placa ainda não pertence a um mundo
                    Component[] lines = {Component.translatable("site.akujo." + s.structure() + ".short"), Component.empty(),
                            Component.translatable("sign.akujo.steps", (int) Math.hypot(dx, dz) / 10 * 10), Component.translatable("sign.akujo." + dir)};
                    ListTag msgs = new ListTag();
                    for (Component m : lines) msgs.add(StringTag.valueOf(Component.Serializer.toJson(m, l.registryAccess())));
                    CompoundTag text = new CompoundTag(), tag = new CompoundTag();
                    text.put("messages", msgs); text.putString("color", "brown"); text.putBoolean("has_glowing_text", true);
                    tag.put("front_text", text); tag.putBoolean("is_waxed", true);
                    e.loadWithComponents(tag, l.registryAccess());
                }
            }
        }
    }
}
