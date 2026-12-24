package br.akujo.duel.mixin;

import br.akujo.duel.Duel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
abstract class HurtMixin {
    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true)
    private float akujo$duel(float n, DamageSource s) { return Duel.adjust((LivingEntity) (Object) this, s, n); }
}
