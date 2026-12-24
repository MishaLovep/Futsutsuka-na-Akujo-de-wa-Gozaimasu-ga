package br.akujo.realm.mixin;

import br.akujo.realm.RealmBiomeSource;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** O reino usa uma fonte de biomas própria; sem isto o jogo avisaria "configurações experimentais" a cada mundo. */
@Mixin(WorldDimensions.class)
public class WorldDimensionsMixin {
    @Inject(method = "isStableOverworld", at = @At("HEAD"), cancellable = true)
    private static void akujo$stable(LevelStem s, CallbackInfoReturnable<Boolean> cir) {
        if (s.generator().getBiomeSource() instanceof RealmBiomeSource) cir.setReturnValue(true);
    }
}
