package br.akujo.map;

import br.akujo.core.AkujoEvents;
import br.akujo.core.Clan;
import br.akujo.core.ModItems;
import br.akujo.realm.AkujoRealm;
import br.akujo.realm.Realm;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;

public class AkujoMap implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_map", p); }

    public static final Item MAP = Registry.register(BuiltInRegistries.ITEM, id("realm_map"), new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)) {
        @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
            if (p instanceof ServerPlayer sp) sync(sp, true);
            return InteractionResultHolder.sidedSuccess(p.getItemInHand(h), l.isClientSide);
        }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) { t.add(Component.translatable("tooltip.akujo.realm_map").withColor(0xB8A888)); }
    });

    static boolean carries(ServerPlayer p) { return p.getInventory().contains(s -> s.is(MAP)); }

    static void sync(ServerPlayer p, boolean open) {
        Realm r = Realm.active();
        Explored e = Explored.of(p);
        if (open && r == null) { p.displayClientMessage(Component.translatable("msg.akujo.no_realm"), true); return; }
        ServerPlayNetworking.send(p, new MapPackets.State(r == null ? 0 : r.key, e.cells.clone(), List.copyOf(e.sites), e.target, open));
    }

    /** Quem leva o mapa vê os amigos que estão no reino; espectadores não aparecem. */
    private static void friends(net.minecraft.server.MinecraftServer s) {
        var all = s.getPlayerList().getPlayers(); if (Realm.active() == null) return;
        for (ServerPlayer p : all) if (carries(p) && ServerPlayNetworking.canSend(p, MapPackets.Friends.TYPE)) ServerPlayNetworking.send(p, new MapPackets.Friends(all.stream().filter(o -> o != p && !o.isSpectator() && AkujoRealm.hasRealm(o.serverLevel())).limit(64).map(o -> new MapPackets.Friend(o.getUUID(), o.getGameProfile().getName(), o.getBlockX(), o.getBlockZ())).toList()));
    }

    private static void tick(ServerPlayer p) {
        Realm r = Realm.active();
        if (r == null || !AkujoRealm.hasRealm(p.serverLevel())) return;
        Explored e = Explored.of(p);
        boolean in = r.inland(p.getX(), p.getZ()) > 0;
        Clan c = r.clanAt(p.getX(), p.getZ());
        String region = !in ? "" : c == null ? "imperial" : c.id;
        if (!region.equals(e.region)) {
            if (!region.isEmpty()) ServerPlayNetworking.send(p, new MapPackets.Notice("region", region, c == null ? "" : c.id));
            e.region = region;
        }
        if (!carries(p)) return; // é preciso levar o mapa para desenhá-lo
        boolean changed = e.reveal(r, p.getX(), p.getZ(), 4);
        if (!e.sites.contains("maiden_court")) { e.sites.add("maiden_court"); e.reveal(r, r.cx, r.cz, 5); changed = true; } // o mapa já vem com a Corte desenhada
        Realm.Site s = r.siteNear(p.getX(), p.getZ(), 12);
        if (s != null && !e.sites.contains(s.id())) {
            e.sites.add(s.id());
            changed = true;
            e.reveal(r, s.x(), s.z(), 4);
            ServerPlayNetworking.send(p, new MapPackets.Notice("site", s.structure(), s.clan() == null ? "" : s.clan().id));
            p.level().playSound(null, p.blockPosition(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1, 1);
            AkujoEvents.EXPERIENCE.invoker().gain(p, 15);
        }
        if (s != null && s.id().equals(e.target)) { e.target = ""; changed = true; p.displayClientMessage(Component.translatable("msg.akujo.arrived"), true); }
        if (changed) sync(p, false);
    }

    static void act(ServerPlayer p, String action, String value) {
        Realm r = Realm.active();
        if (r == null || !carries(p)) { if (action.equals("open")) p.displayClientMessage(Component.translatable("msg.akujo.no_map"), true); return; }
        Explored e = Explored.of(p);
        switch (action) {
            case "open" -> sync(p, true);
            case "target" -> { if (value.isEmpty() || e.sites.contains(value)) { e.target = value; sync(p, false); } }
            case "travel" -> travel(p, r, e, value);
            default -> { }
        }
    }

    public static int fare(double blocks) { return Math.max(3, (int) Math.round(blocks / 90)); }
    public static boolean hasStable(Realm.Site s) { return s.structure().equals("rest_stop") || s.structure().equals("maiden_court") || s.structure().startsWith("residence_"); }

    /** Carroça entre pousadas, sedes e a Corte, só para lugares já conhecidos e pago em moedas. */
    private static void travel(ServerPlayer p, Realm r, Explored e, String to) {
        Realm.Site here = r.siteNear(p.getX(), p.getZ(), 14), dest = r.sites.stream().filter(s -> s.id().equals(to)).findFirst().orElse(null);
        if (dest == null || here == null || here == dest || !AkujoRealm.hasRealm(p.serverLevel()) || !hasStable(here) || !hasStable(dest) || !e.sites.contains(to)) return;
        int cost = fare(Math.hypot(here.x() - dest.x(), here.z() - dest.z()));
        if (!p.isCreative()) {
            if (p.getInventory().countItem(ModItems.COIN) < cost) { p.displayClientMessage(Component.translatable("msg.akujo.no_fare", cost), true); return; }
            p.getInventory().clearOrCountMatchingItems(s -> s.is(ModItems.COIN), cost, p.inventoryMenu.getCraftSlots());
        }
        ServerLevel l = p.serverLevel();
        double[] f = dest.local(0, dest.hz() + 3);
        int x = (int) Math.floor(f[0]), z = (int) Math.floor(f[1]);
        l.getChunk(x >> 4, z >> 4);
        p.stopRiding();
        p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, false, false));
        p.teleportTo(l, x + .5, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z + .5, p.getYRot(), 0);
        l.playSound(null, p.blockPosition(), SoundEvents.HORSE_GALLOP, SoundSource.PLAYERS, 1, 1);
        p.displayClientMessage(Component.translatable("msg.akujo.travelled", cost), true);
    }

    @Override public void onInitialize() {
        MapPackets.init();
        ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTickCount() % 10 == 0) s.getPlayerList().getPlayers().forEach(AkujoMap::tick); if (s.getTickCount() % 20 == 0) friends(s); });
        ServerPlayConnectionEvents.JOIN.register((h, x, s) -> {
            Explored e = Explored.of(h.player);
            if (!e.given) { e.given = true; h.player.getInventory().add(new ItemStack(MAP)); }
            sync(h.player, false);
        });
        ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("akujo_core", "main"))).register(e -> e.accept(MAP));
    }
}
