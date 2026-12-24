package br.akujo.core;

import br.akujo.core.item.*;
import br.akujo.core.magic.Spell;
import br.akujo.core.magic.Spells;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModItems {
    public static final List<Item> TAB = new ArrayList<>();
    private static final Map<String, Item> ESSENCES = new HashMap<>();
    private static final Map<String, Item> SCROLLS = new HashMap<>();

    public static final Block QI_ORE = block("qi_crystal_ore", new DropExperienceBlock(UniformInt.of(2, 5), BlockBehaviour.Properties.ofFullCopy(Blocks.DIAMOND_ORE).lightLevel(s -> 4)));
    public static final Block DEEP_QI_ORE = block("deepslate_qi_crystal_ore", new DropExperienceBlock(UniformInt.of(2, 5), BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_DIAMOND_ORE).lightLevel(s -> 4)));

    public static final Item QI_CRYSTAL = item("qi_crystal", new Item(new Item.Properties()));
    public static final Item COIN = item("imperial_coin", new Item(new Item.Properties()));
    public static final Item TALISMAN_PAPER = item("talisman_paper", new Item(new Item.Properties()));

    static { for (Clan c : Clan.values()) ESSENCES.put(c.id, item("essence_" + c.id, new Item(new Item.Properties()))); }
    public static final Item CURSED_ESSENCE = item("essence_curse", new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    public static final Item INVITATION = item("court_invitation", new InvitationItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final Item EXORCIST_BOW = item("exorcist_bow", new ExorcistBowItem(new Item.Properties().durability(700).rarity(Rarity.RARE)));
    public static final Item PURIFYING_TALISMAN = item("purifying_talisman", new TalismanItem(new Item.Properties(), "purification"));
    public static final Item FLAME_TALISMAN = item("flame_talisman", new TalismanItem(new Item.Properties(), "phoenix_burst"));
    public static final Item FROST_TALISMAN = item("frost_talisman", new TalismanItem(new Item.Properties(), "ice_mirror"));
    public static final Item HEALING_TALISMAN = item("healing_talisman", new TalismanItem(new Item.Properties(), "spring_breeze"));
    public static final Item KODOKU_JAR = item("kodoku_jar", new KodokuJarItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    public static final Item MEDICINAL_TEA = item("medicinal_tea", new MedicineItem(new Item.Properties().stacksTo(16).food(
            new FoodProperties.Builder().nutrition(3).saturationModifier(0.6f).alwaysEdible().effect(new MobEffectInstance(ModEffects.PURITY, 200), 1f).build()), 15));
    public static final Item QI_ELIXIR = item("qi_elixir", new MedicineItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON).food(
            new FoodProperties.Builder().nutrition(1).saturationModifier(0.2f).alwaysEdible().build()), 80));

    static { for (Spell s : Spells.all()) SCROLLS.put(s.id, item("scroll_" + s.id, new ScrollItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), s))); }

    public static Item essence(String kind) { return ESSENCES.getOrDefault(kind, CURSED_ESSENCE); }
    public static Item scroll(String spell) { return SCROLLS.get(spell); }

    private static <T extends Item> T item(String id, T i) { TAB.add(i); return Registry.register(BuiltInRegistries.ITEM, AkujoCore.id(id), i); }

    private static Block block(String id, Block b) {
        Registry.register(BuiltInRegistries.BLOCK, AkujoCore.id(id), b);
        item(id, new BlockItem(b, new Item.Properties()));
        return b;
    }

    public static void init() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, AkujoCore.id("main"), FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.akujo_core")).icon(() -> new ItemStack(INVITATION))
                .displayItems((p, out) -> TAB.forEach(out::accept)).build());
    }

    private ModItems() {}
}
