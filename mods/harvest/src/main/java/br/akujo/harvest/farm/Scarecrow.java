package br.akujo.harvest.farm;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Kakashi: afasta os corvos num raio de oito blocos. */
public class Scarecrow extends HorizontalDirectionalBlock {
    private static final VoxelShape SHAPE = box(5, 0, 5, 11, 26, 11);
    public Scarecrow(Properties p) { super(p); }
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(Scarecrow::new); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }
    static boolean near(Level l, BlockPos p) {
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-8, -2, -8), p.offset(8, 3, 8))) if (l.isLoaded(q) && l.getBlockState(q).is(Farm.SCARECROW)) return true;
        return false;
    }
}
