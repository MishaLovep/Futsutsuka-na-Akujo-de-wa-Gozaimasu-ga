package br.akujo.core.mixin.client;

import br.akujo.core.client.anim.Moves;
import net.minecraft.client.model.QuadrupedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(QuadrupedModel.class)
abstract class QuadrupedModelMixin {
    @Shadow @Final protected ModelPart head;
    @Shadow @Final protected ModelPart leftFrontLeg;
    @Shadow @Final protected ModelPart leftHindLeg;

    @Inject(method = "setupAnim", at = @At("TAIL"))
    private void akujo$gait(Entity e, float walk, float speed, float age, float yaw, float pitch, CallbackInfo ci) {
        float p = Moves.progress(e, age - e.tickCount);
        if (p >= 0) {
            float k = Moves.hold(p, .2f, .8f);
            if ("eat".equals(Moves.name(e)))
                head.xRot = Mth.lerp(k, head.xRot, .55f + Mth.sin(p * 28) * .13f);
            else if ("respond".equals(Moves.name(e)))
                head.yRot += k * .22f * Mth.sin(p * Mth.TWO_PI);
        }
        // No galope cada par de patas pousa com um pequeno atraso.
        float run = Moves.ease((speed - .58f) / .42f);
        if (run > 0 && e.onGround() && !e.isPassenger()) {
            float phase = walk * .6662f + (Mth.PI - .82f)*run;
            float beat = Mth.cos(phase) * (1.4f - .15f*run) * speed;
            leftFrontLeg.xRot = beat;
            leftHindLeg.xRot = -beat;
        }
    }
}
