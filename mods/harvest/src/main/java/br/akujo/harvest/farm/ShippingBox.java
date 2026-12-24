package br.akujo.harvest.farm;

import br.akujo.core.AkujoEvents;
import br.akujo.core.ModItems;
import br.akujo.seasons.Season;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.UUID;

/** Caixa de remessa: o que estiver dentro ao amanhecer vira moedas. */
public class ShippingBox extends BaseEntityBlock {
    public ShippingBox(Properties p) { super(p); }
    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return simpleCodec(ShippingBox::new); }
    @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new Entity(p, s); }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult h) {
        if (!l.isClientSide && l.getBlockEntity(p) instanceof Entity e) { e.owner = pl.getUUID(); e.setChanged(); pl.openMenu(e); }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState n, boolean moved) { Containers.dropContentsOnDestroy(s, n, l, p); super.onRemove(s, l, p, n, moved); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return l.isClientSide ? null : (lv, p, st, be) -> { if ((lv.getGameTime() + p.asLong()) % 40 == 0 && be instanceof Entity e) e.sell((ServerLevel) lv); };
    }

    public static class Entity extends BaseContainerBlockEntity {
        private NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
        private UUID owner;
        private long last = -1;
        /** Centésimos de moeda que sobraram da última venda. */
        private int change;

        public Entity(BlockPos p, BlockState s) { super(Farm.BOX_ENTITY, p, s); }

        void sell(ServerLevel l) {
            long day = Season.day(l);
            if (last < 0 || last > day) { last = day; return; }
            if (last == day) return;
            last = day;
            int sum = change, n = 0;
            for (int i = 0; i < items.size(); i++) { ItemStack s = items.get(i); int v = Farm.price(s); if (v > 0) { sum += v * s.getCount(); n += s.getCount(); items.set(i, ItemStack.EMPTY); } }
            if (n == 0) return;
            int coins = sum / 100;
            change = sum % 100;
            for (int left = coins, i = 0; left > 0 && i < items.size(); i++) if (items.get(i).isEmpty() || items.get(i).is(ModItems.COIN)) {
                int had = items.get(i).is(ModItems.COIN) ? items.get(i).getCount() : 0, add = Math.min(left, ModItems.COIN.getDefaultMaxStackSize() - had);
                if (add > 0) { items.set(i, new ItemStack(ModItems.COIN, had + add)); left -= add; }
            }
            setChanged();
            l.playSound(null, worldPosition, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1, 1.4f);
            if (owner != null && l.getServer().getPlayerList().getPlayer(owner) instanceof ServerPlayer p) {
                p.sendSystemMessage(Component.translatable("msg.akujo.sold", n, coins).withColor(0xE8B23A));
                AkujoEvents.EXPERIENCE.invoker().gain(p, Math.min(120, coins / 4 + 1)); AkujoEvents.RENOWN.invoker().gain(p, Math.min(4, coins / 60));
            }
        }

        @Override protected Component getDefaultName() { return Component.translatable("block.akujo_harvest.shipping_box"); }
        @Override protected NonNullList<ItemStack> getItems() { return items; }
        @Override protected void setItems(NonNullList<ItemStack> i) { items = i; }
        @Override protected AbstractContainerMenu createMenu(int id, Inventory inv) { return ChestMenu.threeRows(id, inv, this); }
        @Override public int getContainerSize() { return 27; }
        @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); ContainerHelper.saveAllItems(t, items, r); t.putLong("Last", last); t.putInt("Change", change); if (owner != null) t.putUUID("Owner", owner); }
        @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); items = NonNullList.withSize(27, ItemStack.EMPTY); ContainerHelper.loadAllItems(t, items, r); last = t.contains("Last") ? t.getLong("Last") : -1; change = t.getInt("Change"); if (t.hasUUID("Owner")) owner = t.getUUID("Owner"); }
    }
}
