package br.akujo.seasons.mixin;

import br.akujo.seasons.client.SkyRender;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
abstract class LevelRendererMixin {
    @Shadow private int ticks;

    @Inject(method = "renderSnowAndRain", at = @At("HEAD"), cancellable = true)
    private void akujo$sky(LightTexture l, float dt, double x, double y, double z, CallbackInfo ci) { SkyRender.render(l, dt, x, y, z, ticks); ci.cancel(); }

    @Inject(method = "tickRain", at = @At("HEAD"), cancellable = true)
    private void akujo$splash(Camera c, CallbackInfo ci) { SkyRender.tick(c); ci.cancel(); }
}
