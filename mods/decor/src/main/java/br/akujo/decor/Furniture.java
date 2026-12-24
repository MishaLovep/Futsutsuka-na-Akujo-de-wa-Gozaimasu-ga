package br.akujo.decor;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Móvel com direção e forma própria. A forma é dada para FACING = norte e girada para as demais. */
public class Furniture extends HorizontalDirectionalBlock {
    private final VoxelShape[] shapes = new VoxelShape[4];
    private final boolean solid;

    public Furniture(Properties p, double x0, double y0, double z0, double x1, double y1, double z1, boolean solid) {
        super(p);
        this.solid = solid;
        for (Direction d : Direction.Plane.HORIZONTAL) shapes[d.get2DDataValue()] = switch (d) {
            case SOUTH -> box(16 - x1, y0, 16 - z1, 16 - x0, y1, 16 - z0);
            case EAST -> box(16 - z1, y0, x0, 16 - z0, y1, x1);
            case WEST -> box(z0, y0, 16 - x1, z1, y1, 16 - x0);
            default -> box(x0, y0, z0, x1, y1, z1);
        };
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(p -> new Furniture(p, 0, 0, 0, 16, 16, 16, true)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return shapes[s.getValue(FACING).get2DDataValue()]; }
    @Override protected VoxelShape getCollisionShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return solid ? getShape(s, g, p, c) : Shapes.empty(); }
    @Override protected boolean isPathfindable(BlockState s, PathComputationType t) { return !solid; }
}
