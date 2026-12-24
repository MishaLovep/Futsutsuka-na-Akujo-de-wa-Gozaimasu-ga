package br.akujo.core.item;

import br.akujo.core.Cultivator;
import br.akujo.core.magic.Spell;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

public class ScrollItem extends Item {
    private final Spell spell;

    public ScrollItem(Properties p, Spell s) { super(p); spell = s; }

    @Override public Component getName(ItemStack s) { return Component.translatable("item.akujo_core.scroll", spell.display()); }

    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h);
        if (p instanceof ServerPlayer sp) {
            if (Cultivator.learn(sp, spell.id)) {
                s.consume(1, p);
                l.playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6f, 1.4f);
                sp.displayClientMessage(Component.translatable("msg.akujo.learned", spell.display()), false);
            } else sp.displayClientMessage(Component.translatable("msg.akujo.already_known"), true);
        }
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }

    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(spell.description().copy().withColor(0xA89F90));
        t.add(Component.translatable("tooltip.akujo.cost", spell.cost).withColor(0x7FC8E8));
    }
}
