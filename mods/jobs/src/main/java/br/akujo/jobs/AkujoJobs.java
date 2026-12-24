package br.akujo.jobs;

import br.akujo.core.AkujoEvents;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;
import java.util.Map;

public class AkujoJobs implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_jobs", p); }

    /** Quadro de Ofícios: abre a tela de empregos. */
    public static class Board extends HorizontalDirectionalBlock {
        public static final com.mojang.serialization.MapCodec<Board> CODEC = simpleCodec(Board::new);
        private static final VoxelShape NS = box(0, 0, 6, 16, 16, 10), EW = box(6, 0, 0, 10, 16, 16);
        public Board(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(FACING, net.minecraft.core.Direction.NORTH)); }
        @Override protected com.mojang.serialization.MapCodec<Board> codec() { return CODEC; }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return s.getValue(FACING).getAxis() == net.minecraft.core.Direction.Axis.Z ? NS : EW; }
        @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult h) {
            if (pl instanceof ServerPlayer sp) {
                JobData d = JobData.of(sp);
                ServerPlayNetworking.send(sp, new JobPackets.State(List.copyOf(d.active), Map.copyOf(d.levels), Map.copyOf(d.xp), true));
            }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
    }

    public static final Block BOARD = Registry.register(BuiltInRegistries.BLOCK, id("job_board"), new Board(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PLANKS).noOcclusion()));
    public static final Item BOARD_ITEM = Registry.register(BuiltInRegistries.ITEM, id("job_board"), new BlockItem(BOARD, new Item.Properties()));

    @Override public void onInitialize() {
        JobPackets.init();
        PlayerBlockBreakEvents.AFTER.register((l, p, pos, s, be) -> { if (p instanceof ServerPlayer sp) Work.broke(sp, l, pos, s); });
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((l, k, d) -> { if (k instanceof ServerPlayer p) Work.killed(p, d); });
        AkujoEvents.HARVEST.register((p, s) -> Work.harvested(p));
        ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTickCount() % 10 == 0) s.getPlayerList().getPlayers().forEach(Work::tickFishing); });
        ServerPlayConnectionEvents.JOIN.register((h, x, s) -> { JobData.of(h.player).apply(h.player); JobData.of(h.player).sync(h.player); });
        ServerPlayerEvents.AFTER_RESPAWN.register((o, n, a) -> { JobData.of(n).apply(n); JobData.of(n).sync(n); });
        ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("akujo_core", "main"))).register(e -> e.accept(BOARD_ITEM));
    }
}
