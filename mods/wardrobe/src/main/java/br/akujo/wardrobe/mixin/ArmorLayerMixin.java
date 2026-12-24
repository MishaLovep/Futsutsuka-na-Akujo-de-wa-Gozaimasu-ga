package br.akujo.wardrobe.mixin;

import br.akujo.wardrobe.client.Looks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A armadura protege do mesmo jeito; aqui só se decide se ela aparece. */
@Mixin(HumanoidArmorLayer.class)
abstract class ArmorLayerMixin {
    @Inject(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V", at = @At("HEAD"), cancellable = true)
    private void akujo$armor(PoseStack ps, MultiBufferSource b, int light, LivingEntity e, float f, float g, float h, float i, float j, float k, CallbackInfo ci) { if (e instanceof AbstractClientPlayer p && !Looks.of(p).armor()) ci.cancel(); }
}
