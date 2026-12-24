package br.akujo.gates.mixin;

import net.minecraft.client.multiplayer.ClientHandshakePacketListenerImpl;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.Consumer;

@Mixin(ClientHandshakePacketListenerImpl.class)
public interface StatusAccessor {
    @Accessor("updateStatus") Consumer<Component> akujo$status();
}
