package br.akujo.rpg;

import br.akujo.core.Clan;
import br.akujo.core.ModAttributes;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Árvore de habilidades: um centro e cinco ramos, um por elemento, dispostos em estrela. */
public final class Tree {
    /** spell não nulo ensina uma arte; senão, attr/amount/op dão um bônus permanente. icon é um item. */
    public record Node(String id, Clan branch, int x, int y, List<String> parents, int cost, int level, String icon,
                       String spell, Holder<Attribute> attr, double amount, Operation op) {}

    public static final Map<String, Node> NODES = new LinkedHashMap<>();
    private static final Operation ADD = Operation.ADD_VALUE, MUL = Operation.ADD_MULTIPLIED_BASE;

    static {
        put(new Node("awakening", null, 0, 0, List.of(), 1, 1, "akujo_core:qi_crystal", null, ModAttributes.MAX_QI, 15, ADD));
        branch(Clan.KOU, "earth_guard", "seismic_pulse",
                stat("kou_health", "golden_apple", Attributes.MAX_HEALTH, 4, ADD), stat("kou_armor", "iron_chestplate", Attributes.ARMOR, 3, ADD),
                stat("kou_steady", "anvil", Attributes.KNOCKBACK_RESISTANCE, .3, ADD), stat("kou_mastery", "golden_chestplate", Attributes.MAX_HEALTH, 8, ADD));
        branch(Clan.SHU, "crimson_flame", "phoenix_burst",
                stat("shu_power", "blaze_powder", ModAttributes.SPELL_POWER, .15, ADD), stat("shu_attack", "iron_sword", Attributes.ATTACK_DAMAGE, 1, ADD),
                stat("shu_qi", "magma_cream", ModAttributes.MAX_QI, 25, ADD), stat("shu_mastery", "fire_charge", ModAttributes.SPELL_POWER, .4, ADD));
        branch(Clan.KIN, "golden_blades", "resonance",
                stat("kin_speed", "golden_sword", Attributes.ATTACK_SPEED, .1, MUL), stat("kin_attack", "diamond_sword", Attributes.ATTACK_DAMAGE, 1.5, ADD),
                stat("kin_mining", "golden_pickaxe", Attributes.BLOCK_BREAK_SPEED, .2, MUL), stat("kin_mastery", "netherite_sword", Attributes.ATTACK_DAMAGE, .15, MUL));
        branch(Clan.RAN, "spring_breeze", "binding_roots",
                stat("ran_regen", "wheat_seeds", ModAttributes.QI_REGEN, 1, ADD), stat("ran_luck", "rabbit_foot", Attributes.LUCK, 1, ADD),
                stat("ran_reach", "bamboo", Attributes.BLOCK_INTERACTION_RANGE, 1, ADD), stat("ran_mastery", "flowering_azalea", ModAttributes.QI_REGEN, 2.5, ADD));
        branch(Clan.GEN, "water_step", "ice_mirror",
                stat("gen_speed", "feather", Attributes.MOVEMENT_SPEED, .06, MUL), stat("gen_fall", "slime_ball", Attributes.SAFE_FALL_DISTANCE, 4, ADD),
                stat("gen_qi", "prismarine_crystals", ModAttributes.MAX_QI, 35, ADD), stat("gen_mastery", "heart_of_the_sea", Attributes.MOVEMENT_SPEED, .1, MUL));
        // Artes livres, entre os ramos
        put(new Node("purification", null, 62, 86, List.of("awakening"), 2, 4, "", "purification", null, 0, null));
        put(new Node("butterfly_rat_swap", null, 105, 145, List.of("purification"), 4, 15, "", "butterfly_rat_swap", null, 0, null));
    }

    private record Stat(String id, String icon, Holder<Attribute> attr, double amount, Operation op) {}
    private static Stat stat(String id, String icon, Holder<Attribute> a, double n, Operation op) { return new Stat(id, "minecraft:" + icon, a, n, op); }

    private static void branch(Clan c, String s1, String s2, Stat a, Stat b, Stat d, Stat m) {
        String r1 = c.id + "_1", r4 = c.id + "_4";
        put(node(a, c, 58, 0, List.of("awakening"), 1, 1));
        put(new Node(r1, c, px(c, 108, 0), py(c, 108, 0), List.of(a.id), 1, 3, "", s1, null, 0, null));
        put(node(b, c, 152, -26, List.of(r1), 2, 5));
        put(node(d, c, 152, 26, List.of(r1), 2, 5));
        put(new Node(r4, c, px(c, 198, 0), py(c, 198, 0), List.of(b.id, d.id), 3, 9, "", s2, null, 0, null));
        put(node(m, c, 248, 0, List.of(r4), 4, 14));
    }

    private static Node node(Stat s, Clan c, int dist, int side, List<String> parents, int cost, int level) {
        return new Node(s.id, c, px(c, dist, side), py(c, dist, side), parents, cost, level, s.icon, null, s.attr, s.amount, s.op);
    }

    private static double angle(Clan c) { return Math.PI * 2 * c.ordinal() / 5 - Math.PI / 2; }
    private static int px(Clan c, int d, int s) { return (int) Math.round(Math.cos(angle(c)) * d - Math.sin(angle(c)) * s); }
    private static int py(Clan c, int d, int s) { return (int) Math.round(Math.sin(angle(c)) * d + Math.cos(angle(c)) * s); }
    private static void put(Node n) { NODES.put(n.id, n); }
    private Tree() {}
}
