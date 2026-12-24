package br.akujo.core.item;

import br.akujo.core.magic.SpiritBolt;
import net.minecraft.network.chat.Component;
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

/** Jarro de kodoku: arremessa a maldição, com o risco de ela voltar para quem a lançou. */
public class KodokuJarItem extends Item {
    public KodokuJarItem(Properties p) { super(p); }

    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h);
        if (!l.isClientSide) {
            SpiritBolt b = new SpiritBolt(l, p, "curse", 5);
            b.shootFromRotation(p, p.getXRot(), p.getYRot(), 0, 1.3f, 1f);
            l.addFreshEntity(b);
            l.playSound(null, p.blockPosition(), SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 0.7f, 0.6f);
            if (l.random.nextInt(8) == 0) {
                p.addEffect(new net.minecraft.world.effect.MobEffectInstance(br.akujo.core.ModEffects.KODOKU, 120));
                p.displayClientMessage(Component.translatable("msg.akujo.backlash"), true);
            }
        }
        s.consume(1, p);
        p.getCooldowns().addCooldown(this, 20);
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }

    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.akujo.kodoku").withColor(0x9A6BB0));
    }
}
