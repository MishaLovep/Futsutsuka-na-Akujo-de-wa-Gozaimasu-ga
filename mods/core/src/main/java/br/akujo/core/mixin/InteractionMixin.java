package br.akujo.core.mixin;

import br.akujo.core.net.Anims;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;

/** Observa a resposta do servidor, sem substituir a interação ou consumir o item. */
@Mixin(Player.class)
abstract class InteractionMixin {
    @WrapMethod(method = "interactOn")
    private InteractionResult akujo$react(Entity target, InteractionHand hand, Operation<InteractionResult> original) {
        Player player = (Player)(Object)this;
        if (player.level().isClientSide || player.isSpectator() || !(target instanceof Mob mob))
            return original.call(target, hand);
        var stack = player.getItemInHand(hand);
        boolean food = mob instanceof Animal animal && animal.isFood(stack);
        int count = stack.getCount();
        InteractionResult result = original.call(target, hand);
        if (result.consumesAction() && mob.isAlive()) {
            boolean ate = food && (count > stack.getCount() || player.getAbilities().instabuild);
            // Os moradores usam a coreografia própria dos diálogos.
            if (mob instanceof Animal || mob.getType().builtInRegistryHolder().key().location().getNamespace().equals("minecraft"))
                Anims.play(mob, ate ? "eat" : "respond");
        }
        return result;
    }
}
