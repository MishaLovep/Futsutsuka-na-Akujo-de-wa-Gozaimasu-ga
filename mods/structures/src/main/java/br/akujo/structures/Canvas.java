package br.akujo.structures;

import br.akujo.characters.AkujoCharacters;
import br.akujo.characters.Cast;
import br.akujo.characters.CourtNpc;
import br.akujo.decor.AkujoDecor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.RandomizableContainer;

/**
 * Superfície de desenho em coordenadas locais: x para a direita, z para a frente do prédio, y = 0 no piso.
 * Só escreve dentro do recorte do chunk atual, por isso a construção pode ser redesenhada para cada chunk.
 */
final class Canvas {
    interface Column { void at(int x, int z); }

    final WorldGenLevel level;
    final RandomSource r;
    private final BoundingBox clip;
    private final BlockPos origin;
    private final Rotation rot, inverse;

    Canvas(WorldGenLevel l, BoundingBox clip, BlockPos origin, Rotation rot, long seed) {
        level = l; this.clip = clip; this.origin = origin; this.rot = rot;
        inverse = switch (rot) { case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90; case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90; default -> rot; };
        r = RandomSource.create(seed);
    }

    /** Mesma tela com o piso deslocado para cima. */
    Canvas raised(int dy) { return new Canvas(level, clip, origin.above(dy), rot, r.nextLong()); }

    BlockPos world(int x, int y, int z) { return origin.offset(new BlockPos(x, y, z).rotate(rot)); }

    static BlockState d(String n) {
        String w = wood(n);
        return w == null ? AkujoDecor.get(n).defaultBlockState() : br.akujo.woods.AkujoWoods.get(w).defaultBlockState();
    }

    /** Traduz nomes de peças de laca para as madeiras: o pilar de uma madeira é o tronco descascado. */
    private static String wood(String n) {
        for (var k : br.akujo.woods.AkujoWoods.Wood.values()) if (n.startsWith(k.id() + "_") || n.startsWith("stripped_" + k.id())) {
            if (n.equals(k.id() + "_leaves") && k.oldLeaves) return null;
            return n.endsWith("_pillar") ? "stripped_" + n.replace("_pillar", "_log") : n;
        }
        return null;
    }

    void set(int x, int y, int z, BlockState s) {
        BlockPos p = world(x, y, z);
        if (!clip.isInside(p)) return;
        s = s.rotate(rot);
        level.setBlock(p, s, 2);
        Block b = s.getBlock();
        // Vidraças, cercas e muros só se conectam depois que o chunk vizinho existe
        if (b instanceof IronBarsBlock || b instanceof FenceBlock || b instanceof WallBlock) level.getChunk(p).markPosForPostprocessing(p);
    }

    BlockState get(int x, int y, int z) {
        BlockPos p = world(x, y, z);
        return clip.isInside(p) ? level.getBlockState(p) : Blocks.STONE.defaultBlockState();
    }

    void fill(int x0, int y0, int z0, int x1, int y1, int z1, BlockState s) {
        for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) for (int y = y0; y <= y1; y++) for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) set(x, y, z, s);
    }

    /** Percorre só as colunas do recorte que caem no retângulo local. */
    void columns(int cx, int cz, int hx, int hz, Column c) {
        for (int wx = clip.minX(); wx <= clip.maxX(); wx++) for (int wz = clip.minZ(); wz <= clip.maxZ(); wz++) {
            BlockPos l = new BlockPos(wx - origin.getX(), 0, wz - origin.getZ()).rotate(inverse);
            if (Math.abs(l.getX() - cx) <= hx && Math.abs(l.getZ() - cz) <= hz) c.at(l.getX(), l.getZ());
        }
    }

    /** Ruído estável por posição, independente da ordem em que os chunks são gerados. */
    int noise(int x, int z, int n) {
        BlockPos p = world(x, 0, z);
        return RandomSource.create(p.asLong() * 341873128712L).nextInt(n);
    }

    /** Limpa o ar acima e firma o terreno abaixo do piso. */
    void ground(int cx, int cz, int hx, int hz, int up, java.util.function.BiFunction<Integer, Integer, BlockState> top) {
        columns(cx, cz, hx, hz, (x, z) -> {
            for (int y = 0; y <= up; y++) if (!get(x, y, z).isAir()) set(x, y, z, Blocks.AIR.defaultBlockState());
            BlockState t = top.apply(x, z);
            if (t != null) set(x, -1, z, t);
            else if (!get(x, -1, z).isSolidRender(level, world(x, -1, z)) || get(x, -1, z).is(net.minecraft.tags.BlockTags.LEAVES)) set(x, -1, z, Blocks.GRASS_BLOCK.defaultBlockState());
            for (int y = -2; y > -28; y--) {
                BlockState s = get(x, y, z);
                if (s.isSolidRender(level, world(x, y, z)) && !s.is(net.minecraft.tags.BlockTags.LEAVES) && !s.is(net.minecraft.tags.BlockTags.LOGS)) break;
                set(x, y, z, y < -4 ? Blocks.STONE.defaultBlockState() : Blocks.DIRT.defaultBlockState());
            }
        });
    }

    static BlockState stairs(String n, Direction ascend, StairsShape sh) { return d(n + "_stairs").setValue(StairBlock.FACING, ascend).setValue(StairBlock.SHAPE, sh); }
    static BlockState stairs(Block b, Direction ascend) { return b.defaultBlockState().setValue(StairBlock.FACING, ascend); }
    static BlockState invStairs(String n, Direction f) { return stairs(n, f, StairsShape.STRAIGHT).setValue(StairBlock.HALF, Half.TOP); }
    static BlockState slab(String n, SlabType t) { return d(n + "_slab").setValue(SlabBlock.TYPE, t); }
    static BlockState facing(String n, Direction f) { return d(n).setValue(BlockStateProperties.HORIZONTAL_FACING, f); }
    static BlockState axis(String n, Direction.Axis a) { return d(n).setValue(RotatedPillarBlock.AXIS, a); }
    static BlockState hanging(String n) { return d(n).setValue(LanternBlock.HANGING, true); }

    void door(int x, int y, int z, String n, Direction f) {
        BlockState s = d(n).setValue(DoorBlock.FACING, f);
        set(x, y, z, s.setValue(DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER));
        set(x, y + 1, z, s.setValue(DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER));
    }

    void chest(int x, int y, int z, Direction f, String loot) {
        BlockPos p = world(x, y, z);
        if (!clip.isInside(p) || level.getBlockState(p).is(Blocks.CHEST)) return;
        set(x, y, z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, f));
        RandomizableContainer.setBlockEntityLootTable(level, RandomSource.create(p.asLong()), p, ResourceKey.create(Registries.LOOT_TABLE, AkujoStructures.id("chests/" + loot)));
    }

    void npc(Cast c, int x, int y, int z) { npc(c, -1, x, y, z); }

    void npc(Cast c, int variant, int x, int y, int z) {
        BlockPos p = world(x, y, z);
        if (!clip.isInside(p)) return;
        CourtNpc e = AkujoCharacters.TYPES.get(c).create(level.getLevel());
        if (e == null) return;
        e.moveTo(p.getX() + .5, p.getY(), p.getZ() + .5, noise(x, z, 360), 0);
        e.setHome(p);
        if (variant >= 0) e.setVariant(variant);
        level.addFreshEntityWithPassengers(e);
    }

    void mob(EntityType<? extends Mob> t, int x, int y, int z) {
        BlockPos p = world(x, y, z);
        if (!clip.isInside(p)) return;
        Mob e = t.create(level.getLevel());
        if (e == null) return;
        e.moveTo(p.getX() + .5, p.getY(), p.getZ() + .5, 0, 0);
        e.setPersistenceRequired();
        level.addFreshEntityWithPassengers(e);
    }
}
