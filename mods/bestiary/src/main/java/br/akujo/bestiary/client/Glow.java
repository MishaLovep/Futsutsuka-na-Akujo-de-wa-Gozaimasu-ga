package br.akujo.bestiary.client;

import br.akujo.core.client.fx.FxRender;
import br.akujo.core.net.Fx;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Luz dos altares acesos; só existe no cliente. */
public final class Glow {
    public static void altar(BlockPos p, int color) { FxRender.add(new Fx(Fx.PILLAR, -1, Vec3.atBottomCenterOf(p).add(0, .9, 0), Vec3.ZERO, color, .22f, 46, p.hashCode())); }
    private Glow() {}
}
