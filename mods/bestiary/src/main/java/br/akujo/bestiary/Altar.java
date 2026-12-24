package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import br.akujo.core.net.Fx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Altar do Véu: com a oferenda certa, abre a passagem para o domínio do guardião. Fica aberto até a vitória. */
public class Altar extends Block {
    public static final EnumProperty<Domain> DOMAIN = EnumProperty.create("domain", Domain.class);
    public static final BooleanProperty LIT = BooleanProperty.create("lit");
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 15, 15);
    static final int[] TONES = {0xFF9A3A, 0xFF4A22, 0xFF3E72, 0xB48CFF, 0x7CDCFF, 0x5AF0DC};

    public Altar(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(DOMAIN, Domain.KYUUBI).setValue(LIT, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(DOMAIN, LIT); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }

    public static String offering(Domain d) { return switch (d) { case KYUUBI -> "fox_offering"; case SHUTEN -> "sake_offering"; case JOROGUMO -> "silk_offering"; case TENGU -> "feather_offering"; case YUKI_ONNA -> "ice_offering"; case CELESTIAL_DRAGON -> "dragon_incense"; }; }

    public static void light(Level l, BlockPos p, Domain d) {
        l.setBlockAndUpdate(p, AkujoBestiary.ALTAR.defaultBlockState().setValue(DOMAIN, d).setValue(LIT, true)); Vec3 c = Vec3.atBottomCenterOf(p); int t = TONES[d.ordinal()];
        Fx.send(l, Fx.PILLAR, c, t, .9, 50); Fx.send(l, Fx.GLYPH, c, t, 4, 80); Fx.shake(l, c, 1, 1); l.playSound(null, p, ModSounds.get("boss_taiko"), SoundSource.BLOCKS, 2, .8f);
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack s, BlockState b, Level l, BlockPos p, Player who, InteractionHand h, BlockHitResult r) {
        if (b.getValue(LIT)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        for (Domain d : Domain.values()) if (s.is(BuiltInRegistries.ITEM.get(AkujoBestiary.id(offering(d))))) {
            if (!l.isClientSide) { s.consume(1, who); light(l, p, d); }
            return ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override protected InteractionResult useWithoutItem(BlockState b, Level l, BlockPos p, Player who, BlockHitResult r) {
        if (who instanceof ServerPlayer sp) {
            if (b.getValue(LIT)) b.getValue(DOMAIN).enter(sp, p);
            else { Domain d = b.getValue(DOMAIN); sp.displayClientMessage(Component.translatable("msg.akujo.altar", BuiltInRegistries.ITEM.get(AkujoBestiary.id(offering(d))).getDescription()).withColor(0xF0DCC0), true); }
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override public void animateTick(BlockState b, Level l, BlockPos p, RandomSource r) {
        if (!b.getValue(LIT)) return;
        for (int i = 0; i < 3; i++) l.addParticle(i == 0 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.ENCHANT, p.getX() + .5 + r.nextGaussian() * .3, p.getY() + 1.1 + r.nextDouble() * .5, p.getZ() + .5 + r.nextGaussian() * .3, r.nextGaussian() * .02, .04, r.nextGaussian() * .02);
        if (r.nextInt(18) == 0) br.akujo.bestiary.client.Glow.altar(p, TONES[b.getValue(DOMAIN).ordinal()]);
    }

    /** Portal de volta, que surge no centro depois da vitória. */
    public static class Gate extends Block {
        public Gate(Properties p) { super(p); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return Block.box(3, 0, 3, 13, 20, 13); }
        @Override protected InteractionResult useWithoutItem(BlockState b, Level l, BlockPos p, Player who, BlockHitResult r) { if (who instanceof ServerPlayer sp && Domain.of(l) != null) Domain.leave(sp, false); return InteractionResult.sidedSuccess(l.isClientSide); }
        @Override public void animateTick(BlockState b, Level l, BlockPos p, RandomSource r) { for (int i = 0; i < 2; i++) l.addParticle(ParticleTypes.END_ROD, p.getX() + .5 + r.nextGaussian() * .4, p.getY() + r.nextDouble() * 2, p.getZ() + .5 + r.nextGaussian() * .4, 0, .03, 0); if (r.nextInt(14) == 0) br.akujo.bestiary.client.Glow.altar(p.below(), 0xFFE8A8); }
    }
}
