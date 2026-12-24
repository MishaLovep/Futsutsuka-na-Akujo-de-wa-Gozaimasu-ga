package br.akujo.bestiary.mixin;

import com.mojang.serialization.Lifecycle;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.stream.Stream;

/** Os domínios vêm com o pacote e não mudam: sem o aviso de "ajustes experimentais" a cada vez que o mundo abre. */
@Mixin(WorldDimensions.class)
abstract class StableDomainsMixin {
    @Inject(method = "checkStability", at = @At("HEAD"), cancellable = true)
    private static void akujo$domains(ResourceKey<LevelStem> k, LevelStem s, CallbackInfoReturnable<Lifecycle> c) { if (k.location().getNamespace().equals("akujo_bestiary")) c.setReturnValue(Lifecycle.stable()); }

    /** O jogo só chama de estável um mundo com exatamente três dimensões; as nossas não contam contra ele, as de outros mods sim. */
    @Redirect(method = "bake", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Lifecycle;experimental()Lcom/mojang/serialization/Lifecycle;", remap = false))
    private Lifecycle akujo$count(Registry<LevelStem> r) {
        var keys = Stream.concat(r.registryKeySet().stream(), ((WorldDimensions) (Object) this).dimensions().keySet().stream());
        return keys.allMatch(k -> k.equals(LevelStem.OVERWORLD) || k.equals(LevelStem.NETHER) || k.equals(LevelStem.END) || k.location().getNamespace().equals("akujo_bestiary")) ? Lifecycle.stable() : Lifecycle.experimental();
    }
}
