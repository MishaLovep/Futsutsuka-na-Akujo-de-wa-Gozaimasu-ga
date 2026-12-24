package br.akujo.wardrobe.mixin;

import br.akujo.wardrobe.client.Looks;
import br.akujo.wardrobe.client.OutfitLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Vestida a roupa, o corpo da skin some; só a cabeça fica. */
@Mixin(PlayerRenderer.class)
abstract class PlayerRendererMixin extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private PlayerRendererMixin(EntityRendererProvider.Context c, PlayerModel<AbstractClientPlayer> m, float f) { super(c, m, f); }

    @Inject(method = "setModelProperties", at = @At("TAIL"))
    private void akujo$undress(AbstractClientPlayer p, CallbackInfo ci) {
        if (p.isSpectator() || p.isInvisible() || !Looks.of(p).dressed()) return;
        PlayerModel<AbstractClientPlayer> m = getModel();
        m.body.visible = m.rightArm.visible = m.leftArm.visible = m.rightLeg.visible = m.leftLeg.visible = m.jacket.visible = m.rightSleeve.visible = m.leftSleeve.visible = m.rightPants.visible = m.leftPants.visible = false;
    }

    @Inject(method = "renderHand", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/geom/ModelPart;render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;II)V", ordinal = 0), cancellable = true)
    private void akujo$sleeve(PoseStack ps, MultiBufferSource b, int light, AbstractClientPlayer p, ModelPart arm, ModelPart sleeve, CallbackInfo ci) {
        if (!Looks.of(p).dressed()) return;
        OutfitLayer.hand(ps, b, light, p, arm, arm == getModel().rightArm); ci.cancel();
    }
}
