package br.akujo.core.mixin.client;

import br.akujo.core.client.fx.FxRender;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Golpes pesados sacodem a câmera; respeita a opção de efeitos de distorção. */
@Mixin(GameRenderer.class)
public class ShakeMixin {
    @Inject(method = "bobHurt", at = @At("HEAD")) private void akujo$shake(PoseStack ps, float dt, CallbackInfo ci) {
        float s = FxRender.shake(); if (s < .02f) return;
        double t = Util.getMillis() / 1000.;
        ps.mulPose(Axis.ZP.rotationDegrees((float) Math.sin(t * 47) * s * .9f)); ps.mulPose(Axis.XP.rotationDegrees((float) Math.sin(t * 61 + 1) * s * .7f)); ps.mulPose(Axis.YP.rotationDegrees((float) Math.sin(t * 53 + 2) * s * .6f));
    }
}
