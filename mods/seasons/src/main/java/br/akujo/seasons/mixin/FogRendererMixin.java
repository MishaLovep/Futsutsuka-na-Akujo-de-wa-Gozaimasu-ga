package br.akujo.seasons.mixin;

import br.akujo.seasons.client.AkujoSeasonsClient;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
abstract class FogRendererMixin {
    /** Névoa das glicínias, cinzas e nevasca encurtam a vista. */
    @Inject(method = "setupFog", at = @At("TAIL"))
    private static void akujo$haze(Camera c, FogRenderer.FogMode m, float far, boolean thick, float dt, CallbackInfo ci) {
        float h = AkujoSeasonsClient.haze;
        if (net.minecraft.client.Minecraft.getInstance().level.dimension() != net.minecraft.world.level.Level.OVERWORLD || h < .02f || c.getFluidInCamera() != FogType.NONE || m != FogRenderer.FogMode.FOG_TERRAIN) return;
        float end = RenderSystem.getShaderFogEnd();
        RenderSystem.setShaderFogStart(RenderSystem.getShaderFogStart() * (1 - h) + 4 * h);
        RenderSystem.setShaderFogEnd(Math.min(end, end * (1 - h * .72f) + 30 * h * .72f));
    }
}
