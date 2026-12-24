package br.akujo.harvest.farm;

import br.akujo.core.AkujoEvents;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class FarmCropBlock extends BushBlock implements EntityBlock {
    public static final IntegerProperty STAGE = IntegerProperty.create("stage", 0, 4);
    public static final BooleanProperty WATERED = BooleanProperty.create("watered");
    private static final VoxelShape[] SHAPES = {box(2, 0, 2, 14, 4, 14), box(2, 0, 2, 14, 7, 14), box(1, 0, 1, 15, 10, 15), box(1, 0, 1, 15, 13, 15), box(1, 0, 1, 15, 15, 15)};
    public final Crop crop;

    public FarmCropBlock(Crop c, Properties p) { super(p); crop = c; registerDefaultState(defaultBlockState().setValue(STAGE, 0).setValue(WATERED, false)); }

    @Override protected MapCodec<? extends BushBlock> codec() { return simpleCodec(p -> new FarmCropBlock(crop, p)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(STAGE, WATERED); }
    @Override protected boolean mayPlaceOn(BlockState s, BlockGetter g, BlockPos p) { return s.is(Blocks.FARMLAND); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPES[s.getValue(STAGE)]; }
    @Override public ItemStack getCloneItemStack(LevelReader l, BlockPos p, BlockState s) { return new ItemStack(Farm.item(crop.id() + "_seeds")); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new FarmCropEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return l.isClientSide ? null : (lv, p, st, be) -> { if ((lv.getGameTime() + p.asLong()) % 40 == 0 && be instanceof FarmCropEntity f) f.pass((ServerLevel) lv, p, st); };
    }

    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult h) {
        if (s.getValue(STAGE) < 4) return InteractionResult.PASS;
        if (pl instanceof ServerPlayer sp && l instanceof ServerLevel sl) reap(sp, sl, p, s);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    /** Colhe; quem tiver uma semente à mão já replanta. */
    void reap(ServerPlayer p, ServerLevel l, BlockPos pos, BlockState s) {
        FarmCropEntity e = l.getBlockEntity(pos) instanceof FarmCropEntity f ? f : null;
        double luck = p.getAttributeValue(Attributes.LUCK) * .03 + (e == null ? 0 : e.compost * .16), roll = l.random.nextDouble();
        int q = roll < .02 + luck * .25 ? 3 : roll < .1 + luck * .7 ? 2 : roll < .3 + luck ? 1 : 0;
        popResource(l, pos, Farm.produce(crop, 1 + (crop.regrow() > 0 || l.random.nextInt(3) == 0 ? l.random.nextInt(2) : 0), q));
        if (e != null && crop.regrow() > 0) { e.growth = crop.days() - crop.regrow(); e.setChanged(); l.setBlock(pos, s.setValue(STAGE, stage(e.growth)), 3); }
        else {
            ItemStack seed = ItemStack.EMPTY;
            for (ItemStack i : p.getInventory().items) if (i.is(Farm.item(crop.id() + "_seeds"))) { seed = i; break; }
            l.removeBlock(pos, false);
            if (!seed.isEmpty() && crop.seasons().contains(br.akujo.seasons.Season.of(l))) { seed.consume(1, p); l.setBlock(pos, defaultBlockState(), 3); }
        }
        l.playSound(null, pos, SoundEvents.CROP_BREAK, SoundSource.BLOCKS, .9f, 1.1f);
        if (q > 1) l.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1, q == 3 ? 1.5f : 1.1f);
        p.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
        AkujoEvents.HARVEST.invoker().harvest(p, s);
        AkujoEvents.EXPERIENCE.invoker().gain(p, 2 + q * 2);
    }

    int stage(int growth) { return Math.clamp(growth * 4 / crop.days(), 0, 4); }

    @Override public BlockState playerWillDestroy(Level l, BlockPos p, BlockState s, Player pl) {
        if (l instanceof ServerLevel sl && !pl.isCreative()) popResource(sl, p, s.getValue(STAGE) == 4 ? Farm.produce(crop, 1, 0) : s.getValue(STAGE) == 0 ? new ItemStack(Farm.item(crop.id() + "_seeds")) : ItemStack.EMPTY);
        return super.playerWillDestroy(l, p, s, pl);
    }
}
