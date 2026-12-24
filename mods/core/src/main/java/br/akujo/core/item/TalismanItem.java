package br.akujo.core.item;

import br.akujo.core.magic.Spells;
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

/** Talismã de uso único: lança uma arte sem gastar qi e sem precisar conhecê-la. */
public class TalismanItem extends Item {
    private final String spell;

    public TalismanItem(Properties p, String spell) { super(p); this.spell = spell; }

    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h);
        if (p instanceof ServerPlayer sp && Spells.get(spell).action.cast(sp, 1f)) {
            s.consume(1, p);
            p.getCooldowns().addCooldown(this, 60);
        }
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }

    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Spells.get(spell).display());
        t.add(Spells.get(spell).description().copy().withColor(0xA89F90));
    }
}
