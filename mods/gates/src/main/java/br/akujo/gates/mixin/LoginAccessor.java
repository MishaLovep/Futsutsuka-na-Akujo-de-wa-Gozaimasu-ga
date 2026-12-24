package br.akujo.gates.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.network.Connection;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerLoginPacketListenerImpl.class)
public interface LoginAccessor {
    @Accessor("connection") Connection akujo$connection();
    @Accessor("authenticatedProfile") GameProfile akujo$profile();
    /** O jogo desiste de um login depois de 30 segundos; quem espera na porta zera essa conta. */
    @Accessor("tick") void akujo$tick(int t);
}
