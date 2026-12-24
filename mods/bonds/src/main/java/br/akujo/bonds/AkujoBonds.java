package br.akujo.bonds;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;

public class AkujoBonds implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_bonds", p); }

    @Override public void onInitialize() {
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new Personas());
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new Smalltalk());
        for (String n : new String[]{"love_letter", "red_thread"}) net.minecraft.core.Registry.register(net.minecraft.core.registries.BuiltInRegistries.ITEM, id(n), new net.minecraft.world.item.Item(new net.minecraft.world.item.Item.Properties().stacksTo(16).rarity(net.minecraft.world.item.Rarity.RARE)));
        net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents.modifyEntriesEvent(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("akujo_core", "main"))).register(e -> { e.accept(Romance.item("love_letter")); e.accept(Romance.item("red_thread")); });
        BondPackets.init();
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((l, killer, dead) -> { if (killer instanceof ServerPlayer p) Quests.onKill(p, dead); });
        ServerTickEvents.END_SERVER_TICK.register(s -> { if (s.getTickCount() % 40 == 0) s.getPlayerList().getPlayers().forEach(Quests::checkPlaces); });
        ServerPlayConnectionEvents.DISCONNECT.register((h, s) -> Conversation.drop(h.player));
        CommandRegistrationCallback.EVENT.register((d, reg, env) -> d.register(Commands.literal("akujo_laco").requires(s -> s.hasPermission(2))
                .then(Commands.argument("personagem", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Personas.ALL.keySet(), b))
                        .then(Commands.argument("afeto", IntegerArgumentType.integer(-100, 250)).executes(c -> {
                            String w = StringArgumentType.getString(c, "personagem");
                            if (!Personas.ALL.containsKey(w)) return 0;
                            var b = Bonds.of(c.getSource().getPlayerOrException()).with(w);
                            b.met = true;
                            b.affection = IntegerArgumentType.getInteger(c, "afeto");
                            b.love = Math.max(b.love, b.affection / 2);
                            return 1;
                        })))));
    }
}
