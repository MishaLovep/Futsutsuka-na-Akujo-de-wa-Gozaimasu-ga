package br.akujo.characters;

import br.akujo.core.ModItems;
import br.akujo.core.magic.Spell;
import br.akujo.core.magic.Spells;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import java.util.ArrayList;
import java.util.List;

final class MerchantStock {
    static MerchantOffers create(RandomSource r) {
        MerchantOffers o = new MerchantOffers();
        // Compra produtos do jogador
        buy(o, Items.WHEAT, 16, 3); buy(o, Items.STRING, 12, 3); buy(o, Items.PAPER, 16, 3); buy(o, Items.GOLD_INGOT, 1, 4);
        // Itens de outros mods do pacote só entram se estiverem instalados
        opt(o, "akujo_harvest:tea_leaves", 8, 4); opt(o, "akujo_harvest:rice", 16, 3);
        sell(o, new ItemStack(ModItems.TALISMAN_PAPER, 4), 4);
        sell(o, new ItemStack(ModItems.MEDICINAL_TEA, 2), 6);
        sell(o, new ItemStack(ModItems.QI_ELIXIR), 10);
        sell(o, new ItemStack(ModItems.PURIFYING_TALISMAN), 8);
        List<Spell> spells = new ArrayList<>(Spells.all());
        for (int i = 0; i < 2; i++) sell(o, new ItemStack(ModItems.scroll(spells.remove(r.nextInt(spells.size())).id)), 40 + r.nextInt(20));
        for (String s : new String[]{"akujo_decor:porcelain_vase", "akujo_decor:bonsai", "akujo_decor:lantern_red", "akujo_harvest:rice_seeds", "akujo_harvest:tea_seeds"}) {
            Item i = BuiltInRegistries.ITEM.get(ResourceLocation.parse(s));
            if (i != Items.AIR) sell(o, new ItemStack(i, 2), 5);
        }
        return o;
    }

    private static void opt(MerchantOffers o, String id, int n, int coins) {
        Item i = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
        if (i != Items.AIR) buy(o, i, n, coins);
    }
    private static void buy(MerchantOffers o, Item i, int n, int coins) { o.add(new MerchantOffer(new ItemCost(i, n), new ItemStack(ModItems.COIN, coins), Integer.MAX_VALUE, 0, 0)); }
    private static void sell(MerchantOffers o, ItemStack s, int coins) { o.add(new MerchantOffer(new ItemCost(ModItems.COIN, coins), s, Integer.MAX_VALUE, 0, 0)); }
    private MerchantStock() {}
}
