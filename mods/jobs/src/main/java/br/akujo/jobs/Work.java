package br.akujo.jobs;

import br.akujo.core.AkujoEvents;
import br.akujo.core.ModItems;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Converte ações do dia a dia em pagamento e experiência de ofício. */
public final class Work {
    private static final TagKey<Item> MEDICINES = TagKey.create(Registries.ITEM, AkujoJobs.id("medicines"));
    private static final Set<GlobalPos> PLACED = Collections.newSetFromMap(new LinkedHashMap<>() {
        @Override protected boolean removeEldestEntry(Map.Entry<GlobalPos, Boolean> e) { return size() > 20000; }
    });

    public static void markPlaced(Level l, BlockPos p) { PLACED.add(GlobalPos.of(l.dimension(), p.immutable())); }

    static void broke(ServerPlayer p, Level l, BlockPos pos, BlockState s) {
        if (PLACED.remove(GlobalPos.of(l.dimension(), pos)) && !(s.getBlock() instanceof CropBlock)) return;
        if (s.is(ConventionalBlockTags.ORES)) earn(p, Job.MINER, 9, 45);
        else if (s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.BASE_STONE_NETHER)) earn(p, Job.MINER, 1, 3);
        else if (s.is(BlockTags.LOGS)) earn(p, Job.LUMBERJACK, 4, 16);
        else if (s.getBlock() instanceof CropBlock c && c.isMaxAge(s)) earn(p, Job.FARMER, 3, 12);
    }

    static void harvested(ServerPlayer p) { earn(p, Job.FARMER, 4, 16); }

    static void killed(ServerPlayer p, LivingEntity e) { if (e instanceof Enemy) earn(p, Job.HUNTER, Math.min(60, (int) (e.getMaxHealth() / 2.5)), Math.min(500, (int) (e.getMaxHealth() * 2.5))); }

    public static void crafted(ServerPlayer p, ItemStack s, int n) {
        n = Math.min(n, 64);
        if (s.is(MEDICINES)) earn(p, Job.APOTHECARY, 8 * n, 40 * n);
        else if (s.has(DataComponents.FOOD)) earn(p, Job.COOK, 3 * n, 12 * n);
        else if (s.getItem() instanceof BlockItem) earn(p, Job.ARTISAN, n, 2 * n);
        else if (s.getMaxStackSize() == 1) earn(p, Job.ARTISAN, 6, 25);
    }

    static void tickFishing(ServerPlayer p) {
        JobData d = JobData.of(p);
        int now = p.getStats().getValue(Stats.CUSTOM.get(Stats.FISH_CAUGHT));
        if (d.fishSeen >= 0 && now > d.fishSeen) earn(p, Job.FISHER, 12 * (now - d.fishSeen), 60 * (now - d.fishSeen));
        d.fishSeen = now;
    }

    private static void earn(ServerPlayer p, Job j, int xp, int cents) {
        JobData d = JobData.of(p);
        if (!d.has(j) || p.isCreative()) return;
        int lv = d.level(j), x = d.xp.getOrDefault(j.id(), 0) + xp;
        while (lv < Job.MAX_LEVEL && x >= Job.needed(lv)) {
            x -= Job.needed(lv);
            d.levels.put(j.id(), ++lv);
            p.sendSystemMessage(Component.translatable("msg.akujo.job_level", Component.translatable("job.akujo." + j.id()), lv).withColor(j.color));
            p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_CELEBRATE, SoundSource.PLAYERS, 0.6f, 1.2f);
            AkujoEvents.EXPERIENCE.invoker().gain(p, 15 + lv * 3);
            d.apply(p);
        }
        d.xp.put(j.id(), lv >= Job.MAX_LEVEL ? 0 : x);
        d.cents += cents * (100 + (lv - 1) * 5) / 100;
        int coins = d.cents / 100;
        d.cents %= 100;
        if (coins > 0) {
            ItemStack s = new ItemStack(ModItems.COIN, coins);
            if (!p.getInventory().add(s)) p.drop(s, false);
        }
        p.displayClientMessage(Component.translatable("msg.akujo.job_xp", Component.translatable("job.akujo." + j.id()), xp).withColor(j.color)
                .append(coins > 0 ? Component.translatable("msg.akujo.job_pay", coins).withColor(0xE8B23A) : Component.empty()), true);
        d.sync(p);
    }

    private Work() {}
}
