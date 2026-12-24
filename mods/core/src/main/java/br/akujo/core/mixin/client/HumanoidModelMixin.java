package br.akujo.core.mixin.client;

import br.akujo.core.client.anim.PlayerAnim;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
abstract class HumanoidModelMixin<T extends LivingEntity> {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void akujo$moves(T e, float walk, float speed, float age, float yaw, float pitch, CallbackInfo ci) {
        HumanoidModel<?> m = (HumanoidModel<?>) (Object) this;
        m.body.zRot = 0; m.head.zRot = 0; m.body.z = 0; m.head.z = 0; m.rightLeg.zRot = e.isPassenger() ? m.rightLeg.zRot : .005f; m.leftLeg.zRot = e.isPassenger() ? m.leftLeg.zRot : -.005f;
        if (e instanceof Player p) { PlayerAnim.apply(m, p, walk, speed, age); m.hat.copyFrom(m.head); }
    }
}
