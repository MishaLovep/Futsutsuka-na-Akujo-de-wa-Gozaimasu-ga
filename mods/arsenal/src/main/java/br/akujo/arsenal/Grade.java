package br.akujo.arsenal;

import br.akujo.core.ModItems;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/** Graus do arsenal: Aprendiz equivale ao ferro, Mestre ao diamante e Lendário à netherita. */
public enum Grade implements Tier {
    APPRENTICE(250, 6, 2, 14, BlockTags.INCORRECT_FOR_IRON_TOOL, Rarity.COMMON), MASTER(1561, 8, 3, 12, BlockTags.INCORRECT_FOR_DIAMOND_TOOL, Rarity.RARE),
    LEGEND(2031, 9, 4, 18, BlockTags.INCORRECT_FOR_NETHERITE_TOOL, Rarity.EPIC);

    private final int uses, ench;
    private final float speed, damage;
    private final TagKey<Block> incorrect;
    public final Rarity rarity;

    Grade(int u, float s, float d, int e, TagKey<Block> i, Rarity r) { uses = u; speed = s; damage = d; ench = e; incorrect = i; rarity = r; }
    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    @Override public int getUses() { return uses; }
    @Override public float getSpeed() { return speed; }
    @Override public float getAttackDamageBonus() { return damage; }
    @Override public TagKey<Block> getIncorrectBlocksForDrops() { return incorrect; }
    @Override public int getEnchantmentValue() { return ench; }
    @Override public Ingredient getRepairIngredient() { return this == APPRENTICE ? Ingredient.of(Items.IRON_INGOT) : this == MASTER ? Ingredient.of(Items.DIAMOND) : Ingredient.of(ModItems.QI_CRYSTAL); }
}
