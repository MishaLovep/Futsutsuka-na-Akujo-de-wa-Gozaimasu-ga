package br.akujo.characters;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

import java.util.EnumMap;
import java.util.Map;

public class AkujoCharacters implements ModInitializer {
    public static final Map<Cast, EntityType<CourtNpc>> TYPES = new EnumMap<>(Cast.class);
    public static final Map<Cast, Item> EGGS = new EnumMap<>(Cast.class);

    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_characters", p); }

    @Override public void onInitialize() {
        for (Cast c : Cast.values()) {
            EntityType<CourtNpc> t = Registry.register(BuiltInRegistries.ENTITY_TYPE, id(c.id()),
                    EntityType.Builder.<CourtNpc>of((type, l) -> new CourtNpc(type, l, c), MobCategory.MISC)
                            .sized(0.6f, 1.9f * c.scale).eyeHeight(1.68f * c.scale).clientTrackingRange(10).build(c.id()));
            TYPES.put(c, t);
            FabricDefaultAttributeRegistry.register(t, CourtNpc.attributes());
            EGGS.put(c, Registry.register(BuiltInRegistries.ITEM, id(c.id() + "_spawn_egg"), new SpawnEggItem(t, c.eggA, c.eggB, new Item.Properties())));
        }
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("main"), FabricItemGroup.builder()
                .title(Component.translatable("itemGroup.akujo_characters")).icon(() -> new ItemStack(EGGS.get(Cast.REIRIN)))
                .displayItems((p, out) -> EGGS.values().forEach(out::accept)).build());
    }
}
