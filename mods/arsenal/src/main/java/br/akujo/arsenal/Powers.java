package br.akujo.arsenal;

import br.akujo.core.Clan;
import br.akujo.core.ModItems;
import br.akujo.core.magic.Spells;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/** Efeitos das peças. Cada grau mantém os anteriores e soma o seu. */
final class Powers {
    private static boolean busy;

    static void init() {
        ServerLivingEntityEvents.AFTER_DAMAGE.register((t, src, base, taken, blocked) -> {
            if (busy || blocked || !(src.getDirectEntity() instanceof LivingEntity a) || src.getDirectEntity() != src.getEntity()) return;
            AkujoArsenal.Piece p = AkujoArsenal.PIECES.get(a.getMainHandItem().getItem());
            if (p == null) return;
            busy = true;
            try { strike(p, t, a, taken); } finally { busy = false; }
        });
        PlayerBlockBreakEvents.BEFORE.register((l, pl, pos, s, be) -> !(pl instanceof ServerPlayer sp) || busy || sp.isCreative() || !smelts(sp, (ServerLevel) l, pos, s));
        PlayerBlockBreakEvents.AFTER.register((l, pl, pos, s, be) -> { if (pl instanceof ServerPlayer sp && !busy && !sp.isCreative()) { busy = true; try { mined(sp, (ServerLevel) l, pos, s); } finally { busy = false; } } });
        ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTickCount() % 80 == 0) s.getPlayerList().getPlayers().forEach(Powers::mend); });
    }

    private static void strike(AkujoArsenal.Piece p, LivingEntity t, LivingEntity a, float dealt) {
        RandomSource r = a.getRandom();
        int g = p.grade().ordinal();
        boolean weapon = p.gear() == Gear.WEAPON || p.gear() == Gear.SIDEARM;
        if (!weapon && r.nextInt(3) > 0) return;
        ServerLevel l = (ServerLevel) a.level();
        switch (p.clan()) {
            case KOU -> { // peso da terra
                t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, g), a);
                if (g >= 1 && r.nextInt(4) == 0) a.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 120, g - 1));
                if (g == 2 && r.nextInt(4) == 0) for (LivingEntity e : near(l, t, 3, a)) { e.hurt(a.damageSources().mobAttack(a), dealt * .4f); e.push(0, .35, 0); e.hurtMarked = true; }
            }
            case SHU -> {
                t.igniteForSeconds(2 + g * 2);
                if (g == 2 && r.nextInt(5) == 0) { for (LivingEntity e : near(l, t, 3.5, a)) { e.igniteForSeconds(4); e.hurt(a.damageSources().indirectMagic(a, a), 4); } l.sendParticles(ParticleTypes.FLAME, t.getX(), t.getY() + 1, t.getZ(), 40, .8, .8, .8, .08); }
            }
            case KIN -> { // corte limpo
                if (r.nextFloat() < .12f + g * .08f) { t.invulnerableTime = 0; t.hurt(a.damageSources().indirectMagic(a, a), 2 + g * 2); l.sendParticles(ParticleTypes.CRIT, t.getX(), t.getY() + 1, t.getZ(), 14, .3, .5, .3, .2); }
                if (g >= 1 && t.isDeadOrDying() && r.nextInt(3) == 0) Block.popResource(l, t.blockPosition(), new ItemStack(ModItems.COIN, 1 + r.nextInt(1 + g)));
            }
            case RAN -> {
                t.addEffect(new MobEffectInstance(MobEffects.POISON, 40 + g * 20, g == 2 ? 1 : 0), a);
                if (g >= 1) a.heal(dealt * (g == 2 ? .16f : .08f));
            }
            case GEN -> {
                t.setTicksFrozen(Math.min(t.getTicksRequiredToFreeze() + 100, t.getTicksFrozen() + 70 + g * 40));
                t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1), a);
                if (g == 2 && r.nextInt(5) == 0) { t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 6), a); l.sendParticles(ParticleTypes.SNOWFLAKE, t.getX(), t.getY() + 1, t.getZ(), 40, .4, .8, .4, .02); }
            }
        }
        l.sendParticles(Spells.dust(p.clan(), 1), t.getX(), t.getY() + t.getBbHeight() * .6, t.getZ(), 5, .25, .3, .25, 0);
    }

    private static java.util.List<LivingEntity> near(ServerLevel l, LivingEntity t, double r, LivingEntity a) {
        return l.getEntitiesOfClass(LivingEntity.class, t.getBoundingBox().inflate(r), e -> e != a && e != t && (a instanceof ServerPlayer p ? Spells.isFoe(p, e) : e instanceof net.minecraft.world.entity.monster.Enemy));
    }

    /** Ferramentas de Shu, do grau Mestre em diante, entregam o bloco já fundido. */
    private static boolean smelts(ServerPlayer p, ServerLevel l, BlockPos pos, BlockState s) {
        ItemStack tool = p.getMainHandItem();
        AkujoArsenal.Piece k = AkujoArsenal.PIECES.get(tool.getItem());
        if (k == null || k.clan() != Clan.SHU || k.grade() == Grade.APPRENTICE || k.gear() != Gear.PICKAXE && k.gear() != Gear.SHOVEL || !tool.isCorrectToolForDrops(s) && s.requiresCorrectToolForDrops()) return false;
        var drops = Block.getDrops(s, l, pos, null, p, tool);
        boolean any = false;
        java.util.List<ItemStack> out = new java.util.ArrayList<>();
        for (ItemStack d : drops) {
            var rec = l.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(d), l);
            if (rec.isPresent()) { ItemStack o = rec.get().value().assemble(new SingleRecipeInput(d), l.registryAccess()); o.setCount(d.getCount() * o.getCount()); out.add(o); any = true; } else out.add(d);
        }
        if (!any) return false;
        PlayerBlockBreakEvents.AFTER.invoker().afterBlockBreak(l, p, pos, s, null);
        l.destroyBlock(pos, false, p);
        out.forEach(o -> Block.popResource(l, pos, o));
        l.sendParticles(ParticleTypes.FLAME, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, 8, .3, .3, .3, .01);
        tool.hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
        return true;
    }

    private static void mined(ServerPlayer p, ServerLevel l, BlockPos pos, BlockState s) {
        ItemStack tool = p.getMainHandItem();
        AkujoArsenal.Piece k = AkujoArsenal.PIECES.get(tool.getItem());
        if (k == null) return;
        int g = k.grade().ordinal();
        switch (k.clan()) {
            case KOU -> { // o golpe se espalha pela pedra
                if (g < 1 || p.isShiftKeyDown() || k.gear() != Gear.PICKAXE && k.gear() != Gear.SHOVEL || !(p.pick(6, 1, false) instanceof BlockHitResult h)) return;
                Direction.Axis a = h.getDirection().getAxis();
                float hard = s.getDestroySpeed(l, pos);
                int r = 1;
                for (BlockPos q : BlockPos.betweenClosed(pos.offset(-r, -r, -r), pos.offset(r, r, r))) {
                    BlockState b = l.getBlockState(q);
                    if (q.equals(pos) || a.choose(q.getX() - pos.getX(), q.getY() - pos.getY(), q.getZ() - pos.getZ()) != 0 || g < 2 && q.distManhattan(pos) > 1) continue;
                    float d = b.getDestroySpeed(l, q);
                    if (d >= 0 && d <= hard + .5f && tool.isCorrectToolForDrops(b) && l.mayInteract(p, q)) p.gameMode.destroyBlock(q.immutable());
                }
            }
            case KIN -> { if (s.is(ConventionalBlockTags.ORES) && p.getRandom().nextFloat() < .15f + g * .15f) { Block.popResource(l, pos, new ItemStack(ModItems.COIN, 1 + g)); if (g == 2) Block.dropResources(s, l, pos, null, p, tool); } }
            case RAN -> { if (k.gear() == Gear.AXE && g >= 1 && s.is(BlockTags.LOGS) && !p.isShiftKeyDown()) fell(p, l, pos, tool, g == 2 ? 96 : 32); }
            case GEN -> { for (Direction d : Direction.values()) { BlockPos q = pos.relative(d); if (l.getBlockState(q).is(Blocks.LAVA)) l.setBlockAndUpdate(q, l.getFluidState(q).isSource() ? Blocks.OBSIDIAN.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState()); } if (g >= 1) p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 60, g - 1, false, false)); }
            default -> { }
        }
    }

    private static void fell(ServerPlayer p, ServerLevel l, BlockPos from, ItemStack tool, int max) {
        ArrayDeque<BlockPos> q = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        q.add(from);
        while (!q.isEmpty() && max > 0) for (BlockPos n : BlockPos.betweenClosed(q.peek().offset(-1, 0, -1), q.poll().offset(1, 1, 1))) {
            BlockPos b = n.immutable();
            if (!seen.add(b) || !l.getBlockState(b).is(BlockTags.LOGS) || !l.mayInteract(p, b)) continue;
            p.gameMode.destroyBlock(b);
            q.add(b);
            if (--max <= 0 || tool.isEmpty()) return;
        }
    }

    /** Madeira viva: as peças de Ran se refazem sob o sol; a enxada também apressa as plantas em volta. */
    private static void mend(ServerPlayer p) {
        ServerLevel l = p.serverLevel();
        if (l.isDay() && l.canSeeSky(p.blockPosition())) for (ItemStack s : p.getInventory().items) {
            AkujoArsenal.Piece k = AkujoArsenal.PIECES.get(s.getItem());
            if (k != null && k.clan() == Clan.RAN && s.isDamaged()) s.setDamageValue(s.getDamageValue() - 1 - k.grade().ordinal());
        }
        AkujoArsenal.Piece h = AkujoArsenal.PIECES.get(p.getMainHandItem().getItem());
        if (h != null && h.gear() == Gear.HOE && h.clan() == Clan.RAN) for (int i = 0; i < 2 + h.grade().ordinal() * 3; i++) {
            BlockPos q = p.blockPosition().offset(p.getRandom().nextInt(9) - 4, p.getRandom().nextInt(3) - 1, p.getRandom().nextInt(9) - 4);
            BlockState s = l.getBlockState(q);
            if (s.is(BlockTags.CROPS)) { s.randomTick(l, q, l.random); l.sendParticles(ParticleTypes.HAPPY_VILLAGER, q.getX() + .5, q.getY() + .5, q.getZ() + .5, 3, .3, .2, .3, 0); }
        }
    }

    private Powers() {}
}
