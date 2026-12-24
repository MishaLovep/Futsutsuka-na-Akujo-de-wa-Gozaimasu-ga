package br.akujo.wardrobe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** O armário: dois blocos de altura. Tocar nele abre a tela de roupas. */
public class Closet extends Block {
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    private static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape NS = box(0, 0, 1, 16, 16, 15), EW = box(1, 0, 0, 15, 16, 16);

    public Closet(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, HALF); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return s.getValue(FACING).getAxis() == Direction.Axis.Z ? NS : EW; }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { BlockPos p = c.getClickedPos(); return p.getY() < c.getLevel().getMaxBuildHeight() - 1 && c.getLevel().getBlockState(p.above()).canBeReplaced(c) ? defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()) : null; }
    @Override public void setPlacedBy(Level l, BlockPos p, BlockState s, LivingEntity e, ItemStack i) { l.setBlock(p.above(), s.setValue(HALF, DoubleBlockHalf.UPPER), 3); }
    @Override protected BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos q) {
        Direction other = s.getValue(HALF) == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN;
        return d == other && (!n.is(this) || n.getValue(HALF) == s.getValue(HALF)) ? Blocks.AIR.defaultBlockState() : super.updateShape(s, d, n, l, p, q);
    }
    @Override protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) { return s.getValue(HALF) == DoubleBlockHalf.LOWER || l.getBlockState(p.below()).is(this); }
    @Override public BlockState playerWillDestroy(Level l, BlockPos p, BlockState s, Player w) {
        // Quebrar a parte de cima no criativo não deixa a de baixo soltar o item
        if (!l.isClientSide && w.isCreative() && s.getValue(HALF) == DoubleBlockHalf.UPPER && l.getBlockState(p.below()).is(this)) l.setBlock(p.below(), Blocks.AIR.defaultBlockState(), 35);
        return super.playerWillDestroy(l, p, s, w);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player w, BlockHitResult r) {
        if (w instanceof ServerPlayer q) { Wardrobe.open(q); l.playSound(null, p, SoundEvents.BARREL_OPEN, SoundSource.BLOCKS, .7f, .8f); }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }
}
