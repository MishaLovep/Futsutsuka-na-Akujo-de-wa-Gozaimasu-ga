package br.akujo.structures;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

import java.util.List;

public class AkujoStructures implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_structures", p); }

    public static final StructureType<CourtStructure> TYPE = Registry.register(BuiltInRegistries.STRUCTURE_TYPE, id("court"), () -> CourtStructure.CODEC);
    public static final StructurePieceType PIECE = Registry.register(BuiltInRegistries.STRUCTURE_PIECE, id("piece"), CourtPiece::new);
    private static final AttachmentType<Boolean> GUIDED = AttachmentRegistry.<Boolean>builder().persistent(com.mojang.serialization.Codec.BOOL).copyOnDeath().buildAndRegister(id("guided"));

    /** Mapa do Mensageiro: vira um mapa com a construção mais próxima do tipo marcado. */
    private static class MessengerMap extends Item {
        private final String target;
        MessengerMap(String t) { super(new Properties().stacksTo(16).rarity(Rarity.UNCOMMON)); target = t; }

        @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
            ItemStack s = p.getItemInHand(h);
            if (l instanceof ServerLevel sl) {
                var reg = sl.registryAccess().registryOrThrow(Registries.STRUCTURE);
                var holder = reg.getHolder(ResourceKey.create(Registries.STRUCTURE, id(target)));
                var hit = holder.isEmpty() ? null : sl.getChunkSource().getGenerator().findNearestMapStructure(sl, HolderSet.direct(holder.get()), p.blockPosition(), 100, false);
                if (hit == null) { p.displayClientMessage(Component.translatable("msg.akujo.no_place"), true); return InteractionResultHolder.fail(s); }
                BlockPos t = hit.getFirst();
                ItemStack map = MapItem.create(sl, t.getX(), t.getZ(), (byte) 2, true, true);
                MapItem.renderBiomePreviewMap(sl, map);
                MapItemSavedData.addTargetDecoration(map, t, "+", MapDecorationTypes.RED_X);
                map.set(net.minecraft.core.component.DataComponents.ITEM_NAME, getName(s));
                s.consume(1, p);
                if (!p.getInventory().add(map)) p.drop(map, false);
                p.displayClientMessage(Component.translatable("msg.akujo.place_at", t.getX(), t.getZ()), false);
            }
            return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
        }

        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) { t.add(Component.translatable("tooltip.akujo.map").withColor(0xB8A888)); }
    }

    private static Item map(String n, String target) { return Registry.register(BuiltInRegistries.ITEM, id(n), new MessengerMap(target)); }
    public static final Item COURT_MAP = map("court_map", "maiden_court");
    public static final Item VILLAGE_MAP = map("village_map", "southern_village");
    public static final Item ARENA_MAP = map("arena_map", "lion_arena");
    public static final Item CURSED_MAP = map("cursed_map", "cursed_shrine");
    public static final Item DRAGON_MAP = map("dragon_map", "dragon_temple");

    @Override public void onInitialize() {
        ServerPlayConnectionEvents.JOIN.register((h, s, server) -> {
            if (h.player.hasAttached(GUIDED)) return;
            h.player.setAttached(GUIDED, true);
            h.player.getInventory().add(new ItemStack(COURT_MAP));
        });
        ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("akujo_core", "main")))
                .register(e -> { for (Item i : new Item[]{COURT_MAP, VILLAGE_MAP, ARENA_MAP, CURSED_MAP, DRAGON_MAP}) e.accept(i); });
    }
}
