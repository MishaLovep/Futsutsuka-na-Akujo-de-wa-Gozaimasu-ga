package br.akujo.harvest.farm;

import br.akujo.core.AkujoEvents;
import br.akujo.core.Clan;
import br.akujo.core.ModItems;
import br.akujo.harvest.AkujoHarvest;
import br.akujo.realm.AkujoRealm;
import br.akujo.realm.Realm;
import br.akujo.seasons.Season;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Plantio por dias, estações e regiões, com qualidade, regador, adubo, espantalho e caixa de remessa. */
public final class Farm {
    /** Qualidade da colheita: 1 prata, 2 ouro, 3 imperial. */
    public static final DataComponentType<Integer> QUALITY = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, AkujoHarvest.id("quality"),
            DataComponentType.<Integer>builder().persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT).build());
    public static final Map<String, FarmCropBlock> CROPS = new LinkedHashMap<>();
    public static BlockEntityType<FarmCropEntity> CROP_ENTITY;
    public static BlockEntityType<ShippingBox.Entity> BOX_ENTITY;
    public static final Block SCARECROW = new Scarecrow(BlockBehaviour.Properties.ofFullCopy(Blocks.HAY_BLOCK).noOcclusion());
    public static final Block SHIPPING_BOX = new ShippingBox(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL));
    private static final Map<Item, Integer> PRICES = new HashMap<>();
    private static final int[] BONUS = {100, 125, 150, 200};

    public static Item item(String n) { return BuiltInRegistries.ITEM.get(AkujoHarvest.id(n)); }

    public static Clan region(Level l, BlockPos p) { Realm r = Realm.active(); return r == null || !(l instanceof ServerLevel s) || !AkujoRealm.hasRealm(s) ? null : r.clanAt(p.getX(), p.getZ()); }
    /** Sem reino (mundo plano, por exemplo) tudo pode ser plantado. */
    public static boolean fits(Crop c, Level l, BlockPos p) { return c.clan() == null || Realm.active() == null || !(l instanceof ServerLevel s) || !AkujoRealm.hasRealm(s) || region(l, p) == c.clan(); }

    /** Um teto de vidro faz as vezes de estufa. */
    public static boolean greenhouse(Level l, BlockPos p) {
        for (int i = 1; i < 14; i++) if (l.getBlockState(p.above(i)).is(ConventionalBlockTags.GLASS_BLOCKS)) return true;
        return false;
    }

    static ItemStack produce(Crop c, int n, int quality) {
        ItemStack s = new ItemStack(item(c.id()), n);
        if (quality > 0) {
            s.set(QUALITY, quality);
            s.set(DataComponents.FOOD, new FoodProperties.Builder().nutrition(c.food() + quality).saturationModifier(.3f + quality * .15f).build());
        }
        return s;
    }

    public static int price(ItemStack s) { return PRICES.getOrDefault(s.getItem(), 0) * BONUS[Math.clamp(s.getOrDefault(QUALITY, 0), 0, 3)]; }

    private static Item food(int n, float s, MobEffectInstance... fx) {
        var b = new FoodProperties.Builder().nutrition(n).saturationModifier(s);
        for (var e : fx) b.effect(e, 1);
        return new Item(new Item.Properties().food(b.build()));
    }

    public static void init(Consumer<Item> tab) {
        for (Crop c : Crop.ALL.values()) {
            FarmCropBlock b = Registry.register(BuiltInRegistries.BLOCK, AkujoHarvest.id("farm_" + c.id()), new FarmCropBlock(c, BlockBehaviour.Properties.ofFullCopy(Blocks.WHEAT).lightLevel(s -> c.id().equals("lantern_mushroom") && s.getValue(FarmCropBlock.STAGE) == 4 ? 8 : 0)));
            CROPS.put(c.id(), b);
        }
        for (Crop c : Crop.ALL.values()) tab.accept(Registry.register(BuiltInRegistries.ITEM, AkujoHarvest.id(c.id() + "_seeds"), new FarmTools.Seeds(c)));
        for (Crop c : Crop.ALL.values()) {
            Item i = Registry.register(BuiltInRegistries.ITEM, AkujoHarvest.id(c.id()), new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(c.food()).saturationModifier(.3f).build())) {
                @Override public void appendHoverText(ItemStack s, TooltipContext x, List<Component> t, TooltipFlag f) {
                    int q = s.getOrDefault(QUALITY, 0);
                    if (q > 0) t.add(Component.translatable("quality.akujo." + q).withColor(new int[]{0, 0xD8E0E8, 0xFFD24A, 0xE88AF0}[Math.min(3, q)]));
                    t.add(Component.translatable("tooltip.akujo.price", String.valueOf(price(s) / 100.0).replaceAll("\\.0$", "")).withColor(0xC8B070));
                }
            });
            PRICES.put(i, c.price()); tab.accept(i);
        }
        Block wither = Registry.register(BuiltInRegistries.BLOCK, AkujoHarvest.id("withered_crop"), new net.minecraft.world.level.block.DeadBushBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DEAD_BUSH)) {
            @Override protected boolean mayPlaceOn(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.BlockGetter g, BlockPos p) { return true; }
        });
        tab.accept(Registry.register(BuiltInRegistries.ITEM, AkujoHarvest.id("watering_can"), new FarmTools.WateringCan(24, 0)));
        tab.accept(Registry.register(BuiltInRegistries.ITEM, AkujoHarvest.id("jade_watering_can"), new FarmTools.WateringCan(90, 1)));
        tab.accept(Registry.register(BuiltInRegistries.ITEM, AkujoHarvest.id("compost"), new FarmTools.Compost(1)));
        tab.accept(Registry.register(BuiltInRegistries.ITEM, AkujoHarvest.id("spirit_compost"), new FarmTools.Compost(2)));
        tab.accept(Registry.register(BuiltInRegistries.ITEM, AkujoHarvest.id("almanac"), new FarmTools.Almanac()));
        for (var e : Map.of("scarecrow", SCARECROW, "shipping_box", SHIPPING_BOX).entrySet()) {
            Registry.register(BuiltInRegistries.BLOCK, AkujoHarvest.id(e.getKey()), e.getValue());
            tab.accept(Registry.register(BuiltInRegistries.ITEM, AkujoHarvest.id(e.getKey()), new net.minecraft.world.item.BlockItem(e.getValue(), new Item.Properties())));
        }
        Object[][] dishes = {{"kabocha_stew", 10, 1f, MobEffects.DAMAGE_RESISTANCE}, {"fire_ramen", 9, .9f, MobEffects.DAMAGE_BOOST}, {"saffron_rice", 9, .9f, MobEffects.LUCK}, {"indigo_mochi", 7, .8f, MobEffects.MOVEMENT_SPEED}, {"snow_hotpot", 10, 1f, MobEffects.REGENERATION}};
        for (Object[] d : dishes) { @SuppressWarnings("unchecked") var fx = (net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect>) d[3]; Item i = Registry.register(BuiltInRegistries.ITEM, AkujoHarvest.id((String) d[0]), food((int) d[1], (float) d[2], new MobEffectInstance(fx, fx == MobEffects.REGENERATION ? 200 : 2400))); PRICES.put(i, 24); tab.accept(i); }
        CROP_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, AkujoHarvest.id("farm_crop"), BlockEntityType.Builder.of(FarmCropEntity::new, CROPS.values().toArray(new Block[0])).build());
        BOX_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, AkujoHarvest.id("shipping_box"), BlockEntityType.Builder.of(ShippingBox.Entity::new, SHIPPING_BOX).build());
        for (String s : new String[]{"rice:2", "tea_leaves:3", "chrysanthemum:3", "ginger:2", "radish:2", "sweet_potato:2", "cooked_rice:4", "onigiri:6", "mantou:4", "dango:7", "roasted_sweet_potato:4", "radish_soup:9", "ginger_tea:7", "green_tea:8"}) PRICES.put(item(s.split(":")[0]), Integer.parseInt(s.split(":")[1]));
        for (String s : new String[]{"wheat:1", "carrot:1", "potato:1", "beetroot:1", "pumpkin:2", "melon:2", "cod:2", "salmon:3", "honeycomb:3", "honey_bottle:4", "egg:1", "leather:2", "white_wool:2", "sweet_berries:1", "peony:1", "amethyst_shard:2"}) PRICES.put(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(s.split(":")[0])), Integer.parseInt(s.split(":")[1]));

        // Mato rende sementes da estação e do lugar
        PlayerBlockBreakEvents.AFTER.register((l, p, pos, s, be) -> {
            if (l instanceof ServerLevel sl && !p.isCreative() && (s.is(Blocks.SHORT_GRASS) || s.is(Blocks.TALL_GRASS) || s.is(Blocks.FERN)) && l.random.nextInt(14) == 0) {
                List<Crop> can = inSeason(sl, pos);
                if (!can.isEmpty()) Block.popResource(l, pos, new ItemStack(item(can.get(l.random.nextInt(can.size())).id() + "_seeds")));
            }
        });
        AkujoEvents.MERCHANT.register(Farm::stock);
    }

    private static List<Crop> inSeason(ServerLevel l, BlockPos p) { return new ArrayList<>(Crop.ALL.values().stream().filter(c -> c.seasons().contains(Season.of(l)) && fits(c, l, p)).toList()); }

    private static void stock(ServerLevel l, BlockPos p, MerchantOffers o) {
        for (Crop c : inSeason(l, p)) {
            o.add(new MerchantOffer(new ItemCost(ModItems.COIN, Math.max(2, c.price() / 2)), new ItemStack(item(c.id() + "_seeds"), c.regrow() > 0 ? 2 : 3), Integer.MAX_VALUE, 0, 0));
        }
        o.add(new MerchantOffer(new ItemCost(ModItems.COIN, 6), new ItemStack(item("almanac")), Integer.MAX_VALUE, 0, 0));
        o.add(new MerchantOffer(new ItemCost(ModItems.COIN, 3), new ItemStack(item("compost"), 4), Integer.MAX_VALUE, 0, 0));
    }
    private Farm() {}
}
