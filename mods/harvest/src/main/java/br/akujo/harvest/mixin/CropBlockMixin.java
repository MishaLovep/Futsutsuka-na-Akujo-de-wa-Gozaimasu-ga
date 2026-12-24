package br.akujo.harvest.mixin;

import br.akujo.seasons.Season;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** As plantações comuns dormem no inverno quando estão a céu aberto. */
@Mixin(CropBlock.class)
abstract class CropBlockMixin {
    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void akujo$winter(BlockState s, ServerLevel l, BlockPos p, RandomSource r, CallbackInfo ci) { if (l.dimension() == ServerLevel.OVERWORLD && Season.of(l) == Season.WINTER && l.canSeeSky(p)) ci.cancel(); }
}
