package br.akujo.gates.mixin;

import br.akujo.gates.client.Link;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O e4mc conta o endereço pelo chat; a nossa tela lê dali e mostra só o código. */
@Mixin(ChatComponent.class)
public class ChatMixin {
    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;)V", at = @At("HEAD"), cancellable = true)
    private void akujo$address(Component c, CallbackInfo ci) { if (Link.heard(c)) ci.cancel(); }
}
