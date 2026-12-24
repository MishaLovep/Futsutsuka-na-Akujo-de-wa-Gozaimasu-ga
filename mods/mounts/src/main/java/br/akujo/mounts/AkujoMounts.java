package br.akujo.mounts;

import br.akujo.realm.Realm;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class AkujoMounts implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_mounts", p); }
    public static final Map<Mount.Kind, EntityType<Mount>> TYPES = new EnumMap<>(Mount.Kind.class);
    private static final Map<Mount.Kind, TagKey<Item>> FOOD = new EnumMap<>(Mount.Kind.class);
    static TagKey<Item> food(Mount.Kind k) { return FOOD.computeIfAbsent(k, q -> TagKey.create(Registries.ITEM, id(q.id() + "_food"))); }

    /** Apito: chama a montaria domada mais próxima. */
    private static class Whistle extends Item {
        Whistle() { super(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON)); }
        @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
            ItemStack s = p.getItemInHand(h);
            if (l instanceof ServerLevel sl) {
                Mount best = null;
                for (var e : sl.getAllEntities()) if (e instanceof Mount m && m.isAlive() && !m.isVehicle() && p.getUUID().equals(m.getOwnerUUID()) && (best == null || m.distanceToSqr(p) < best.distanceToSqr(p))) best = m;
                if (best == null) p.displayClientMessage(Component.translatable("msg.akujo.no_mount"), true);
                else {
                    if (best.distanceToSqr(p) > 24 * 24) { var v = p.position().subtract(p.getLookAngle().multiply(3, 0, 3)); if (!best.randomTeleport(v.x, v.y, v.z, true)) best.teleportTo(p.getX(), p.getY(), p.getZ()); }
                    else best.getNavigation().moveTo(p, 1.6);
                    p.displayClientMessage(Component.translatable("msg.akujo.mount_comes", best.getDisplayName()), true);
                }
                l.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.PLAYERS, 2, 1.4f);
                p.getCooldowns().addCooldown(this, 60);
            }
            return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
        }
        @Override public void appendHoverText(ItemStack s, TooltipContext x, List<Component> t, TooltipFlag f) { t.add(Component.translatable("tooltip.akujo.whistle").withColor(0xB8C8A0)); }
    }

    @Override public void onInitialize() {
        Item whistle = Registry.register(BuiltInRegistries.ITEM, id("jade_whistle"), new Whistle());
        List<Item> tab = new java.util.ArrayList<>(List.of(whistle));
        int[][] egg = {{0xFFFFFF, 0xD8A0F0}, {0xE8B84A, 0x5AB09A}, {0x2E2226, 0xFF8A2A}, {0xF0F6FF, 0x7A94BC}, {0x8A6A4A, 0xB890E8}, {0xFFFFFF, 0xE02838}};
        String[] home = {"kin", "kou", "shu", "gen", "ran", "imperial"};
        for (Mount.Kind k : Mount.Kind.values()) {
            EntityType<Mount> t = Registry.register(BuiltInRegistries.ENTITY_TYPE, id(k.id()), EntityType.Builder.<Mount>of((e, l) -> new Mount(e, l, k), MobCategory.CREATURE).sized(1.35f, k.flies() ? 1.7f : 1.6f).passengerAttachments(k.flies() ? 1.75f : k == Mount.Kind.MOSS_STAG ? 1.6f : 1.42f).clientTrackingRange(10).build(k.id()));
            TYPES.put(k, t);
            FabricDefaultAttributeRegistry.register(t, Mount.attributes(k));
            tab.add(Registry.register(BuiltInRegistries.ITEM, id(k.id() + "_spawn_egg"), new SpawnEggItem(t, egg[k.ordinal()][0], egg[k.ordinal()][1], new Item.Properties())));
            SpawnPlacements.register(t, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (e, l, s, p, r) -> l.getRawBrightness(p, 0) > 8 && l.getBlockState(p.below()).isFaceSturdy(l, p.below(), net.minecraft.core.Direction.UP) && (Realm.active() == null || Realm.active().wild(p.getX(), p.getZ())));
            String b = "akujo_realm:" + home[k.ordinal()];
            BiomeModifications.addSpawn(c -> c.getBiomeKey().location().toString().equals(b), MobCategory.CREATURE, t, k.flies() ? 5 : 4, 1, 2);
        }
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("main"), FabricItemGroup.builder().title(Component.translatable("itemGroup.akujo_mounts")).icon(() -> new ItemStack(whistle)).displayItems((p, o) -> tab.forEach(o::accept)).build());
    }
}
