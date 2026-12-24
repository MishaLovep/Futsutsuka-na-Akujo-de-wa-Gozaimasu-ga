package br.akujo.jobs;

import br.akujo.core.ModAttributes;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Ofícios. O bônus cresce a cada 5 níveis enquanto o ofício estiver ativo. */
public enum Job {
    FARMER("minecraft:golden_hoe", 0x9CBF4A, Attributes.MAX_HEALTH, 1, Operation.ADD_VALUE),
    MINER("minecraft:iron_pickaxe", 0x8FA3B8, Attributes.BLOCK_BREAK_SPEED, .08, Operation.ADD_MULTIPLIED_BASE),
    LUMBERJACK("minecraft:iron_axe", 0xA87442, Attributes.ATTACK_SPEED, .04, Operation.ADD_MULTIPLIED_BASE),
    HUNTER("minecraft:bow", 0xC0483C, Attributes.ATTACK_DAMAGE, .5, Operation.ADD_VALUE),
    FISHER("minecraft:fishing_rod", 0x4A9AC8, Attributes.LUCK, .5, Operation.ADD_VALUE),
    COOK("minecraft:cooked_chicken", 0xE8A048, Attributes.MOVEMENT_SPEED, .02, Operation.ADD_MULTIPLIED_BASE),
    APOTHECARY("akujo_core:medicinal_tea", 0x6AC0A0, ModAttributes.QI_REGEN, .5, Operation.ADD_VALUE),
    ARTISAN("minecraft:painting", 0xD0A84A, Attributes.BLOCK_INTERACTION_RANGE, .4, Operation.ADD_VALUE);

    public final String icon;
    public final int color;
    public final Holder<Attribute> attr;
    public final double amount;
    public final Operation op;

    Job(String i, int c, Holder<Attribute> a, double n, Operation o) { icon = i; color = c; attr = a; amount = n; op = o; }
    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    public static int needed(int level) { return 60 + level * 45; }
    public static final int MAX_LEVEL = 30;
}
