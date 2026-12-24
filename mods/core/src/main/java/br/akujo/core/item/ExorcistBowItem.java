package br.akujo.core.item;

import br.akujo.core.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Arco Exorcista: o som da corda afasta maldições e as flechas ferem mais as criaturas amaldiçoadas. */
public class ExorcistBowItem extends BowItem {
    public static final String ARROW_TAG = "akujo_exorcist";

    public ExorcistBowItem(Properties p) { super(p); }

    @Override protected Projectile createProjectile(Level l, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean crit) {
        Projectile a = super.createProjectile(l, shooter, weapon, ammo, crit);
        a.addTag(ARROW_TAG);
        if (l instanceof ServerLevel sl) {
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, shooter.getBoundingBox().inflate(8), ModEffects::isCursed)) {
                ModEffects.purify(e);
                sl.sendParticles(ParticleTypes.END_ROD, e.getX(), e.getY() + 1, e.getZ(), 20, 0.4, 0.6, 0.4, 0.05);
            }
            l.playSound(null, shooter.blockPosition(), SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.PLAYERS, 1.2f, 1.7f);
        }
        return a;
    }

    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.akujo.exorcist_bow").withColor(0xFFE9A8));
    }
}
