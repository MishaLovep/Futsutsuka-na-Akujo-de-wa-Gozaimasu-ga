package br.akujo.core.item;

import br.akujo.core.Cultivator;
import br.akujo.core.net.CorePackets;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Convite da corte: abre a escolha de clã. */
public class InvitationItem extends Item {
    public InvitationItem(Properties p) { super(p); }

    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        if (p instanceof ServerPlayer sp) {
            Cultivator c = Cultivator.of(sp);
            if (c.clan() == null) ServerPlayNetworking.send(sp, new CorePackets.OpenClans());
            else sp.displayClientMessage(Component.translatable("msg.akujo.already_clan", c.clan().display()), true);
        }
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(h), l.isClientSide);
    }

    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.akujo.invitation").withColor(0xB8A888));
    }
}
