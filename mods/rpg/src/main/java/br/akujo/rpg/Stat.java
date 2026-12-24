package br.akujo.rpg;

import br.akujo.core.ModAttributes;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.List;

/** Atributos em que se gastam os pontos de cada nível. */
public enum Stat {
    VIGOR("golden_apple", new Bonus(Attributes.MAX_HEALTH, .5, Operation.ADD_VALUE), new Bonus(Attributes.KNOCKBACK_RESISTANCE, .01, Operation.ADD_VALUE)),
    STRENGTH("iron_sword", new Bonus(Attributes.ATTACK_DAMAGE, .15, Operation.ADD_VALUE), new Bonus(Attributes.BLOCK_BREAK_SPEED, .01, Operation.ADD_MULTIPLIED_BASE)),
    AGILITY("feather", new Bonus(Attributes.MOVEMENT_SPEED, .004, Operation.ADD_MULTIPLIED_BASE), new Bonus(Attributes.ATTACK_SPEED, .006, Operation.ADD_MULTIPLIED_BASE)),
    SPIRIT("amethyst_shard", new Bonus(ModAttributes.MAX_QI, 3, Operation.ADD_VALUE), new Bonus(ModAttributes.SPELL_POWER, .015, Operation.ADD_VALUE)),
    GRACE("peony", new Bonus(ModAttributes.QI_REGEN, .06, Operation.ADD_VALUE), new Bonus(Attributes.LUCK, .08, Operation.ADD_VALUE));

    public record Bonus(Holder<Attribute> attr, double per, Operation op) {}
    public static final int CAP = 30;
    public final String icon;
    public final List<Bonus> bonuses;
    Stat(String icon, Bonus... b) { this.icon = icon; bonuses = List.of(b); }
    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
}
