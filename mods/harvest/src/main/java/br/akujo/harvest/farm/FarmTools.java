package br.akujo.harvest.farm;

import br.akujo.seasons.Season;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;

import java.util.List;

public final class FarmTools {
    /** Aberto pelo cliente ao usar o almanaque. */
    public static Runnable openAlmanac = () -> { };

    public static Component seasons(Crop c) {
        MutableComponent t = Component.empty();
        for (Season s : c.seasons()) { if (!t.getSiblings().isEmpty()) t.append(", "); t.append(s.display()); }
        return t;
    }

    public static class Seeds extends Item {
        public final Crop crop;
        public Seeds(Crop c) { super(new Properties()); crop = c; }

        @Override public InteractionResult useOn(UseOnContext u) {
            Level l = u.getLevel();
            BlockPos at = u.getClickedPos().above();
            Player p = u.getPlayer();
            if (!(l.getBlockState(u.getClickedPos()).getBlock() instanceof FarmBlock) || !l.getBlockState(at).canBeReplaced() || p != null && !p.mayUseItemAt(at, u.getClickedFace(), u.getItemInHand())) return InteractionResult.PASS;
            if (!(l instanceof ServerLevel sl)) return InteractionResult.SUCCESS;
            Component no = !Farm.fits(crop, l, at) ? Component.translatable("msg.akujo.wrong_region", crop.clan().display()) : !crop.seasons().contains(Season.of(l)) && !Farm.greenhouse(l, at) ? Component.translatable("msg.akujo.wrong_season", seasons(crop)) : null;
            if (no != null) { if (p != null) p.displayClientMessage(no, true); return InteractionResult.FAIL; }
            sl.setBlock(at, Farm.CROPS.get(crop.id()).defaultBlockState(), 3);
            l.playSound(null, at, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1, 1);
            u.getItemInHand().consume(1, p);
            if (p != null) br.akujo.core.net.Anims.play(p, "plant");
            return InteractionResult.CONSUME;
        }

        @Override public void appendHoverText(ItemStack s, TooltipContext x, List<Component> t, TooltipFlag f) {
            t.add(crop.clan() == null ? Component.translatable("tooltip.akujo.anywhere").withColor(0xB8C8A0) : Component.translatable("tooltip.akujo.only", crop.clan().display()).withColor(0xB8C8A0));
            t.add(seasons(crop));
            t.add(Component.translatable(crop.regrow() > 0 ? "tooltip.akujo.days_regrow" : "tooltip.akujo.days", crop.days(), crop.regrow()).withColor(0xC8B8A0));
        }
    }

    public static class WateringCan extends Item {
        private final int radius;
        public WateringCan(int water, int radius) { super(new Properties().durability(water).rarity(radius > 0 ? Rarity.RARE : Rarity.COMMON)); this.radius = radius; }

        @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
            ItemStack s = p.getItemInHand(h);
            var hit = getPlayerPOVHitResult(l, p, ClipContext.Fluid.SOURCE_ONLY);
            if (hit.getType() == HitResult.Type.BLOCK && l.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) {
                s.setDamageValue(0);
                l.playSound(p, p.blockPosition(), SoundEvents.BUCKET_FILL, SoundSource.PLAYERS, 1, 1.1f);
                return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
            }
            return InteractionResultHolder.pass(s);
        }

        @Override public InteractionResult useOn(UseOnContext u) {
            Level l = u.getLevel();
            Player p = u.getPlayer();
            ItemStack s = u.getItemInHand();
            BlockPos c = u.getClickedPos();
            if (p != null && p.isShiftKeyDown() || l.getBlockState(c).getBlock() instanceof FarmBlock || l.getBlockState(c).getBlock() instanceof FarmCropBlock) {
                if (s.getDamageValue() >= s.getMaxDamage() - 1) { if (p != null) p.displayClientMessage(Component.translatable("msg.akujo.empty_can"), true); return InteractionResult.FAIL; }
                if (l.getBlockState(c).getBlock() instanceof FarmBlock) c = c.above();
                if (l instanceof ServerLevel sl) for (BlockPos q : BlockPos.betweenClosed(c.offset(-radius, 0, -radius), c.offset(radius, 0, radius))) {
                    BlockState b = l.getBlockState(q), d = l.getBlockState(q.below());
                    if (b.getBlock() instanceof FarmCropBlock && !b.getValue(FarmCropBlock.WATERED)) l.setBlock(q, b.setValue(FarmCropBlock.WATERED, true), 3);
                    if (d.getBlock() instanceof FarmBlock && d.getValue(FarmBlock.MOISTURE) < 6) l.setBlock(q.below(), d.setValue(FarmBlock.MOISTURE, 6), 2);
                    sl.sendParticles(ParticleTypes.SPLASH, q.getX() + .5, q.getY() + .4, q.getZ() + .5, 8, .3, .1, .3, .02);
                }
                if (p != null) br.akujo.core.net.Anims.play(p, "water");
                l.playSound(p, c, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS, .7f, 1.7f);
                if (p == null || !p.isCreative()) s.setDamageValue(s.getDamageValue() + 1);
                return InteractionResult.sidedSuccess(l.isClientSide);
            }
            return InteractionResult.PASS;
        }

        @Override public int getBarColor(ItemStack s) { return 0x4AA0E8; }
        @Override public boolean isEnchantable(ItemStack s) { return false; }
    }

    public static class Compost extends Item {
        private final int level;
        public Compost(int l) { super(new Properties().rarity(l > 1 ? Rarity.UNCOMMON : Rarity.COMMON)); level = l; }
        @Override public InteractionResult useOn(UseOnContext u) {
            if (!(u.getLevel().getBlockState(u.getClickedPos()).getBlock() instanceof FarmCropBlock)) return InteractionResult.PASS;
            if (u.getLevel() instanceof ServerLevel l && l.getBlockEntity(u.getClickedPos()) instanceof FarmCropEntity e) {
                if (!e.feed(level)) return InteractionResult.FAIL;
                u.getItemInHand().consume(1, u.getPlayer());
                BlockPos p = u.getClickedPos();
                l.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX() + .5, p.getY() + .5, p.getZ() + .5, 8, .3, .3, .3, 0);
                l.playSound(null, p, SoundEvents.BONE_MEAL_USE, SoundSource.BLOCKS, 1, 1);
            }
            return InteractionResult.sidedSuccess(u.getLevel().isClientSide);
        }
        @Override public void appendHoverText(ItemStack s, TooltipContext x, List<Component> t, TooltipFlag f) { t.add(Component.translatable("tooltip.akujo.compost_" + level).withColor(0xB8C8A0)); }
    }

    public static class Almanac extends Item {
        public Almanac() { super(new Properties().stacksTo(1)); }
        @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) { if (l.isClientSide) openAlmanac.run(); return InteractionResultHolder.sidedSuccess(p.getItemInHand(h), l.isClientSide); }
    }
    private FarmTools() {}
}
