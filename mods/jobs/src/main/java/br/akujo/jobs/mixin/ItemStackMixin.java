package br.akujo.jobs.mixin;

import br.akujo.jobs.Work;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemStack.class)
public class ItemStackMixin {
    /** Chamado tanto pela bancada quanto pela fornalha. */
    @Inject(method = "onCraftedBy", at = @At("HEAD"))
    private void akujo$crafted(Level l, Player p, int n, CallbackInfo ci) {
        if (p instanceof ServerPlayer sp && n > 0) Work.crafted(sp, (ItemStack) (Object) this, n);
    }
}
