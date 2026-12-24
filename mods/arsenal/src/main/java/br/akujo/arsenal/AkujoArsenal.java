package br.akujo.arsenal;

import br.akujo.core.Clan;
import br.akujo.core.ModAttributes;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AkujoArsenal implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_arsenal", p); }

    public record Piece(Clan clan, Gear gear, Grade grade) {}
    public static final Map<Item, Piece> PIECES = new LinkedHashMap<>();

    private static ItemAttributeModifiers attributes(Grade g, double dmg, float speed, double reach, Clan c, boolean weapon) {
        ItemAttributeModifiers m = DiggerItem.createAttributes(g, (float) dmg, speed);
        if (reach > 0) m = m.withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(id("reach"), reach, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        // Arma na mão afina o qi de quem a empunha
        if (weapon && g != Grade.APPRENTICE) m = m.withModifierAdded(ModAttributes.SPELL_POWER, new AttributeModifier(id("focus"), g == Grade.MASTER ? .1 : .25, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
        return m;
    }

    private static Item create(Clan c, Gear k, Grade g) {
        Item.Properties p = new Item.Properties().rarity(g.rarity);
        if (g == Grade.LEGEND) p.fireResistant();
        return switch (k) {
            case WEAPON, SIDEARM -> new SwordItem(g, p.attributes(attributes(g, k.damage(c), k.speed(c), k.reach(c), c, true))) { @Override public void appendHoverText(ItemStack s, TooltipContext x, List<Component> t, TooltipFlag f) { tip(this, t); } };
            case PICKAXE -> new PickaxeItem(g, p.attributes(attributes(g, 1, -2.8f, 0, c, false))) { @Override public void appendHoverText(ItemStack s, TooltipContext x, List<Component> t, TooltipFlag f) { tip(this, t); } };
            case AXE -> new AxeItem(g, p.attributes(attributes(g, 6, -3.1f, 0, c, false))) { @Override public void appendHoverText(ItemStack s, TooltipContext x, List<Component> t, TooltipFlag f) { tip(this, t); } };
            case SHOVEL -> new ShovelItem(g, p.attributes(attributes(g, 1.5, -3, 0, c, false))) { @Override public void appendHoverText(ItemStack s, TooltipContext x, List<Component> t, TooltipFlag f) { tip(this, t); } };
            case HOE -> new HoeItem(g, p.attributes(attributes(g, -2, -1, 0, c, false))) { @Override public void appendHoverText(ItemStack s, TooltipContext x, List<Component> t, TooltipFlag f) { tip(this, t); } };
        };
    }

    private static void tip(Item i, List<Component> t) {
        Piece p = PIECES.get(i);
        t.add(p.clan.display().copy().append(Component.literal(" · ").withColor(0x888888)).append(Component.translatable("grade.akujo." + p.grade.id()).withColor(p.grade == Grade.LEGEND ? 0xFFD76A : p.grade == Grade.MASTER ? 0x8FD8FF : 0xC8C0B0)));
        String k = p.gear == Gear.WEAPON || p.gear == Gear.SIDEARM ? "weapon" : p.gear.id(p.clan);
        for (int g = 0; g <= p.grade.ordinal(); g++) { String key = "gear.akujo." + p.clan.id + "." + k + "." + g; if (net.minecraft.locale.Language.getInstance().has(key)) t.add(Component.literal("◆ ").append(Component.translatable(key)).withColor(0xD8CBB0)); }
    }

    public static Item item(Clan c, Gear k, Grade g) { return BuiltInRegistries.ITEM.get(id(c.id + "_" + g.id() + "_" + k.id(c))); }

    @Override public void onInitialize() {
        for (Clan c : Clan.values()) for (Gear k : Gear.values()) for (Grade g : Grade.values())
            PIECES.put(Registry.register(BuiltInRegistries.ITEM, id(c.id + "_" + g.id() + "_" + k.id(c)), create(c, k, g)), new Piece(c, k, g));
        Powers.init();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("main"), FabricItemGroup.builder().title(Component.translatable("itemGroup.akujo_arsenal"))
                .icon(() -> new ItemStack(item(Clan.SHU, Gear.WEAPON, Grade.LEGEND))).displayItems((p, o) -> PIECES.keySet().forEach(o::accept)).build());
    }
}
