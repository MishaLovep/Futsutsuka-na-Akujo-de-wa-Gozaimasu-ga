package br.akujo.rpg;

import br.akujo.core.ModAttributes;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Caminho escolhido no nível 8. Cada um dá um dom permanente e uma técnica. */
public enum Vocation {
    BLADE("iron_sword", 0xE0503A, 22, 160, Attributes.ATTACK_DAMAGE, .1, Operation.ADD_MULTIPLIED_BASE),
    ONMYOJI("enchanted_book", 0xA070F0, 30, 220, ModAttributes.SPELL_POWER, .2, Operation.ADD_VALUE),
    SHADOW("ender_pearl", 0x6A7AA0, 20, 180, Attributes.MOVEMENT_SPEED, .08, Operation.ADD_MULTIPLIED_BASE),
    HEALER("glistering_melon_slice", 0x6AD08A, 30, 300, ModAttributes.QI_REGEN, 1.5, Operation.ADD_VALUE),
    GUARDIAN("shield", 0xE8B23A, 24, 280, Attributes.ARMOR, 4, Operation.ADD_VALUE);

    public static final int LEVEL = 8;
    public final String icon;
    public final int color, cost, cooldown;
    public final Holder<Attribute> attr;
    public final double amount;
    public final Operation op;
    Vocation(String i, int c, int cost, int cd, Holder<Attribute> a, double n, Operation o) { icon = i; color = c; this.cost = cost; cooldown = cd; attr = a; amount = n; op = o; }
    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    public static Vocation byId(String s) { for (Vocation v : values()) if (v.id().equals(s)) return v; return null; }
}
