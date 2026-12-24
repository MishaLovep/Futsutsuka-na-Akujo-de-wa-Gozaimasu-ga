package br.akujo.harvest;

import br.akujo.core.AkujoEvents;
import br.akujo.core.ModEffects;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

import java.util.*;

public class AkujoHarvest implements ModInitializer {
    public static final String[] CROPS = {"rice", "tea", "chrysanthemum", "ginger", "radish", "sweet_potato"};
    public static final Map<String, Block> BLOCKS = new LinkedHashMap<>();
    private static final List<Item> TAB = new ArrayList<>();

    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_harvest", p); }

    private static class SeededCrop extends CropBlock {
        private final String name;
        SeededCrop(Properties p, String n) { super(p); name = n; }
        @Override protected ItemLike getBaseSeedId() { return BuiltInRegistries.ITEM.get(id(name + "_seeds")); }
    }

    private static Item item(String n, Item i) { TAB.add(i); return Registry.register(BuiltInRegistries.ITEM, id(n), i); }

    private static void food(String n, int nut, float sat, MobEffectInstance... e) {
        FoodProperties.Builder b = new FoodProperties.Builder().nutrition(nut).saturationModifier(sat);
        for (MobEffectInstance x : e) b.effect(x, 1f);
        if (e.length > 0) b.alwaysEdible();
        item(n, new Item(new Item.Properties().food(b.build())));
    }

    @Override public void onInitialize() {
        for (String c : CROPS) {
            Block b = Registry.register(BuiltInRegistries.BLOCK, id(c + "_crop"), new SeededCrop(BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT), c));
            BLOCKS.put(c, b);
            Item s = item(c + "_seeds", new ItemNameBlockItem(b, new Item.Properties()));
            CompostingChanceRegistry.INSTANCE.add(s, 0.3f);
        }
        item("rice", new Item(new Item.Properties()));
        item("tea_leaves", new Item(new Item.Properties()));
        item("chrysanthemum", new Item(new Item.Properties()));
        food("ginger", 1, .2f); food("radish", 3, .4f); food("sweet_potato", 2, .3f);
        food("cooked_rice", 5, .6f); food("onigiri", 6, .8f); food("mantou", 5, .7f);
        food("dango", 4, .5f, new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 400));
        food("roasted_sweet_potato", 7, .8f, new MobEffectInstance(MobEffects.ABSORPTION, 600));
        food("radish_soup", 8, .9f, new MobEffectInstance(MobEffects.REGENERATION, 100));
        food("ginger_tea", 2, .3f, new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 400), new MobEffectInstance(ModEffects.PURITY, 60));
        food("green_tea", 2, .3f, new MobEffectInstance(MobEffects.DIG_SPEED, 1200));

        br.akujo.harvest.farm.Farm.init(TAB::add);

        UseBlockCallback.EVENT.register((p, l, h, hit) -> {
            if (h != InteractionHand.MAIN_HAND || p.isSpectator() || p.isShiftKeyDown()) return InteractionResult.PASS;
            BlockPos pos = hit.getBlockPos();
            if (replanted(l.getBlockState(pos)) == null || !l.mayInteract(p, pos) || !p.mayBuild()) return InteractionResult.PASS;
            if (p instanceof ServerPlayer sp) {
                ItemStack held = p.getItemInHand(h);
                boolean hoe = held.is(ItemTags.HOES);
                int r = hoe ? 1 : 0, n = 0;
                for (BlockPos q : BlockPos.betweenClosed(pos.offset(-r, 0, -r), pos.offset(r, 0, r)))
                    if (l.mayInteract(p, q) && harvest(sp, (ServerLevel) l, q.immutable(), held)) n++;
                if (hoe) held.hurtAndBreak(Math.max(1, n / 3), p, EquipmentSlot.MAINHAND);
                br.akujo.core.net.Anims.play(sp, "harvest");
            }
            return InteractionResult.sidedSuccess(l.isClientSide);
        });

        // Sementes aparecem ao quebrar grama
        ResourceLocation grass = ResourceLocation.withDefaultNamespace("blocks/short_grass");
        LootTableEvents.MODIFY.register((key, t, src, reg) -> {
            if (!key.location().equals(grass) || !src.isBuiltin()) return;
            LootPool.Builder b = LootPool.lootPool().when(LootItemRandomChanceCondition.randomChance(0.1f));
            for (String c : CROPS) b.add(LootItem.lootTableItem(BuiltInRegistries.ITEM.get(id(c + "_seeds"))));
            t.withPool(b);
        });
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("main"), FabricItemGroup.builder().title(Component.translatable("itemGroup.akujo_harvest"))
                .icon(() -> new ItemStack(BuiltInRegistries.ITEM.get(id("onigiri")))).displayItems((p, o) -> TAB.forEach(o::accept)).build());
    }

    /** Estado da planta logo após a colheita, ou null se ainda não está madura. */
    static BlockState replanted(BlockState s) {
        if (s.getBlock() instanceof CropBlock c) return c.isMaxAge(s) ? c.getStateForAge(0) : null;
        if (s.getBlock() instanceof NetherWartBlock) return s.getValue(NetherWartBlock.AGE) == 3 ? s.setValue(NetherWartBlock.AGE, 0) : null;
        if (s.getBlock() instanceof CocoaBlock) return s.getValue(CocoaBlock.AGE) == 2 ? s.setValue(CocoaBlock.AGE, 0) : null;
        return null;
    }

    private static boolean harvest(ServerPlayer p, ServerLevel l, BlockPos pos, ItemStack tool) {
        BlockState s = l.getBlockState(pos), next = replanted(s);
        if (next == null) return false;
        List<ItemStack> drops = Block.getDrops(s, l, pos, null, p, tool);
        // Uma semente paga o replantio
        ItemStack seed = s.getBlock().getCloneItemStack(l, pos, s);
        for (ItemStack d : drops) if (d.is(seed.getItem())) { d.shrink(1); break; }
        drops.forEach(d -> { if (!d.isEmpty()) Block.popResource(l, pos, d); });
        l.setBlock(pos, next, 2);
        l.playSound(null, pos, br.akujo.core.ModSounds.get("harvest"), SoundSource.BLOCKS, 1, 1);
        AkujoEvents.HARVEST.invoker().harvest(p, s);
        AkujoEvents.EXPERIENCE.invoker().gain(p, 1);
        return true;
    }
}
