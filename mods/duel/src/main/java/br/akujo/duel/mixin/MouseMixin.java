package br.akujo.duel.mixin;

import br.akujo.duel.client.LockOn;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Com a mira presa, o mouse troca de alvo em vez de girar a câmera. */
@Mixin(MouseHandler.class)
abstract class MouseMixin {
    @Shadow private double accumulatedDX;
    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void akujo$lock(double t, CallbackInfo ci) { if (LockOn.active()) { LockOn.frame(accumulatedDX, t); ci.cancel(); } }
}
