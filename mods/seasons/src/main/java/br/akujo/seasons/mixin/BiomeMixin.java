package br.akujo.seasons.mixin;

import br.akujo.seasons.client.AkujoSeasonsClient;
import net.minecraft.world.level.biome.Biome;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Biome.class)
abstract class BiomeMixin {
    @Inject(method = "getGrassColor", at = @At("RETURN"), cancellable = true)
    private void akujo$grass(double x, double z, CallbackInfoReturnable<Integer> r) { r.setReturnValue(AkujoSeasonsClient.season(r.getReturnValueI(), false)); }
    @Inject(method = "getFoliageColor", at = @At("RETURN"), cancellable = true)
    private void akujo$leaves(CallbackInfoReturnable<Integer> r) { r.setReturnValue(AkujoSeasonsClient.season(r.getReturnValueI(), true)); }
}
