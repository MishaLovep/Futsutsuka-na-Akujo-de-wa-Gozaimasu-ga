package br.akujo.jobs.mixin;

import br.akujo.jobs.Work;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public class BlockItemMixin {
    /** Blocos colocados por jogadores não rendem pagamento ao serem quebrados. */
    @Inject(method = "place", at = @At("RETURN"))
    private void akujo$placed(BlockPlaceContext c, CallbackInfoReturnable<InteractionResult> cir) {
        if (!c.getLevel().isClientSide && cir.getReturnValue().consumesAction()) Work.markPlaced(c.getLevel(), c.getClickedPos());
    }
}
