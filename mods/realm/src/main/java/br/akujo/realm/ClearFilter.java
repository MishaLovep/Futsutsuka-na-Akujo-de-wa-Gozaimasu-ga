package br.akujo.realm;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

/** Impede que árvores nasçam sobre estradas, vilas e construções do reino. */
public class ClearFilter extends PlacementFilter {
    public static final ClearFilter INSTANCE = new ClearFilter();
    public static final MapCodec<ClearFilter> CODEC = MapCodec.unit(INSTANCE);
    @Override protected boolean shouldPlace(PlacementContext c, RandomSource r, BlockPos p) { Realm m = Realm.active(); return m == null || m.wild(p.getX(), p.getZ()); }
    @Override public PlacementModifierType<?> type() { return AkujoRealm.CLEAR; }
}
