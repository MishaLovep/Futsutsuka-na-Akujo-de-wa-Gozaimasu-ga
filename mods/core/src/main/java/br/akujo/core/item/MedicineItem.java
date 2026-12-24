package br.akujo.core.item;

import br.akujo.core.Cultivator;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

import java.util.List;

public class MedicineItem extends Item {
    private final int qi;

    public MedicineItem(Properties p, int qi) { super(p); this.qi = qi; }

    @Override public UseAnim getUseAnimation(ItemStack s) { return UseAnim.DRINK; }

    @Override public ItemStack finishUsingItem(ItemStack s, Level l, LivingEntity e) {
        if (e instanceof ServerPlayer p) {
            Cultivator c = Cultivator.of(p);
            c.qi = Math.min(Cultivator.maxQi(p), c.qi + qi);
            c.sync(p);
        }
        return super.finishUsingItem(s, l, e);
    }

    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.akujo.restores", qi).withColor(0x7FC8E8));
    }
}
