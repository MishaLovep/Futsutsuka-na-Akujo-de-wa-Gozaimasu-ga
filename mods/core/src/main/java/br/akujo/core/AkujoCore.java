package br.akujo.core;

import br.akujo.core.item.ExorcistBowItem;
import br.akujo.core.magic.Spell;
import br.akujo.core.magic.Spells;
import br.akujo.core.magic.SpiritBolt;
import br.akujo.core.net.CorePackets;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.GenerationStep;

public class AkujoCore implements ModInitializer {
    public static final String ID = "akujo_core";

    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath(ID, p); }

    /** Criaturas nascidas de maldição: o Arco Exorcista as fere mais. */
    public static final TagKey<EntityType<?>> CURSED = TagKey.create(Registries.ENTITY_TYPE, id("cursed"));
    /** Moradores da corte: magias não os machucam e curas os alcançam. */
    public static final TagKey<EntityType<?>> COURT = TagKey.create(Registries.ENTITY_TYPE, id("court"));
    public static final TagKey<EntityType<?>> SWAP_IMMUNE = TagKey.create(Registries.ENTITY_TYPE, id("swap_immune"));

    public static final EntityType<SpiritBolt> SPIRIT_BOLT = Registry.register(BuiltInRegistries.ENTITY_TYPE, id("spirit_bolt"),
            EntityType.Builder.<SpiritBolt>of(SpiritBolt::new, MobCategory.MISC).sized(0.3f, 0.3f).clientTrackingRange(6).updateInterval(2).build("spirit_bolt"));

    @Override public void onInitialize() {
        ModAttributes.init();
        ModEffects.init();
        ModSounds.init();
        ModItems.init();
        CorePackets.init();

        ServerTickEvents.END_SERVER_TICK.register(s -> s.getPlayerList().getPlayers().forEach(p -> Cultivator.of(p).tick(p)));
        ServerPlayConnectionEvents.JOIN.register((h, sender, server) -> {
            var p = h.player;
            Cultivator c = Cultivator.of(p);
            if (!c.welcomed) {
                c.welcomed = true;
                // Com o mod Renascer, o clã vem do nascimento e não de uma escolha
                if (!net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("akujo_origins")) {
                    p.getInventory().add(new ItemStack(ModItems.INVITATION));
                    p.sendSystemMessage(Component.translatable("msg.akujo.welcome").withColor(0xE8B23A));
                }
            }
            c.sync(p);
        });
        ServerPlayerEvents.AFTER_RESPAWN.register((o, n, alive) -> { Cultivator c = Cultivator.of(n); c.qi = Cultivator.maxQi(n); c.sync(n); });
        ServerLivingEntityEvents.AFTER_DAMAGE.register((e, src, base, taken, blocked) -> {
            var d = src.getDirectEntity();
            if (d != null && !blocked && d.getTags().contains(ExorcistBowItem.ARROW_TAG) && e.getType().is(CURSED)) {
                d.removeTag(ExorcistBowItem.ARROW_TAG);
                e.invulnerableTime = 0;
                e.hurt(e.damageSources().indirectMagic(d, src.getEntity()), base * 0.8f + 4);
            }
        });
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.UNDERGROUND_ORES,
                ResourceKey.create(Registries.PLACED_FEATURE, id("qi_crystal_ore")));

        CommandRegistrationCallback.EVENT.register((d, reg, env) -> d.register(Commands.literal("akujo").requires(s -> s.hasPermission(2))
                .then(Commands.literal("aprender").then(Commands.argument("arte", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Spells.all().stream().map(s -> s.id), b))
                        .executes(c -> Cultivator.learn(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "arte")) ? 1 : 0)))
                .then(Commands.literal("aprender_tudo").executes(c -> {
                    for (Spell s : Spells.all()) Cultivator.learn(c.getSource().getPlayerOrException(), s.id);
                    return 1;
                }))
                .then(Commands.literal("trocar_cla").executes(c -> {
                    var p = c.getSource().getPlayerOrException();
                    Cultivator.of(p).clan = "";
                    Cultivator.of(p).sync(p);
                    net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(p, new CorePackets.OpenClans());
                    return 1;
                }))));
    }
}
