package br.akujo.rpg;

import br.akujo.core.AkujoEvents;
import br.akujo.core.ModItems;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

public class AkujoRpg implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_rpg", p); }

    /** Incenso do Esquecimento: devolve os pontos gastos em atributos. */
    public static final Item FORGETTING_INCENSE = Registry.register(BuiltInRegistries.ITEM, id("forgetting_incense"), new Item(new Item.Properties().stacksTo(16).rarity(Rarity.RARE)) {
        @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
            ItemStack s = p.getItemInHand(h);
            if (p instanceof ServerPlayer sp && RpgData.of(sp).reset(sp)) {
                s.consume(1, p);
                sp.displayClientMessage(Component.translatable("msg.akujo.reset"), true);
            }
            return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
        }
    });

    @Override public void onInitialize() {
        RpgPackets.init();
        Technique.init();
        AkujoEvents.EXPERIENCE.register((p, n) -> RpgData.of(p).addXp(p, n));
        ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((l, k, dead) -> {
            if (k instanceof ServerPlayer p && dead instanceof Enemy) AkujoEvents.RENOWN.invoker().gain(p, dead.getMaxHealth() >= 150 ? 40 : dead.getMaxHealth() >= 60 ? 3 : p.getRandom().nextInt(6) == 0 ? 1 : 0);
            if (k instanceof ServerPlayer p) RpgData.of(p).addXp(p, Math.max(1, Math.round(dead.getMaxHealth() * (dead instanceof Enemy ? 0.3f : 0.08f))));
        });
        ServerPlayConnectionEvents.JOIN.register((h, s, server) -> { RpgData.of(h.player).apply(h.player); RpgData.of(h.player).sync(h.player); });
        ServerPlayerEvents.AFTER_RESPAWN.register((o, n, alive) -> { RpgData.of(n).apply(n); n.setHealth(n.getMaxHealth()); RpgData.of(n).sync(n); });
        ItemGroupEvents.modifyEntriesEvent(ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.fromNamespaceAndPath("akujo_core", "main")))
                .register(e -> e.addAfter(ModItems.QI_ELIXIR, FORGETTING_INCENSE));
        CommandRegistrationCallback.EVENT.register((d, r, e) -> d.register(Commands.literal("akujo_xp").requires(s -> s.hasPermission(2))
                .then(Commands.argument("quantia", IntegerArgumentType.integer(1, 1000000)).executes(c -> {
                    var p = c.getSource().getPlayerOrException();
                    RpgData.of(p).addXp(p, IntegerArgumentType.getInteger(c, "quantia"));
                    return 1;
                }))));
    }
}
