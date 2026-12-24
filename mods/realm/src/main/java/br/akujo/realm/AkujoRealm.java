package br.akujo.realm;

import br.akujo.core.Clan;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;

public class AkujoRealm implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_realm", p); }

    public static final StructurePlacementType<SitePlacement> SITE_PLACEMENT = Registry.register(BuiltInRegistries.STRUCTURE_PLACEMENT, id("site"), () -> SitePlacement.CODEC);
    public static final net.minecraft.world.level.levelgen.placement.PlacementModifierType<ClearFilter> CLEAR = Registry.register(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, id("clear"), () -> ClearFilter.CODEC);
    public static final Feature<NoneFeatureConfiguration> ROAD = Registry.register(BuiltInRegistries.FEATURE, id("road"), new RoadFeature());
    public static final Feature<OutcropFeature.Kind> OUTCROP = Registry.register(BuiltInRegistries.FEATURE, id("outcrop"), new OutcropFeature());

    public static String roof(Clan c) { return switch (c) { case KOU -> "yellow"; case SHU -> "red"; case KIN -> "ivory"; case RAN -> "blue"; case GEN -> "black"; }; }

    public static boolean hasRealm(ServerLevel l) { return l.dimension() == Level.OVERWORLD && l.getChunkSource().getGenerator().getBiomeSource() instanceof RealmBiomeSource; }

    /** Precisa valer antes de o primeiro chunk ser gerado. */
    private static void starting(MinecraftServer s) {
        LevelStem stem = s.registryAccess().registryOrThrow(Registries.LEVEL_STEM).get(LevelStem.OVERWORLD);
        boolean has = stem != null && stem.generator().getBiomeSource() instanceof RealmBiomeSource;
        Realm.activate(has ? Realm.fromSeed(s.getWorldData().worldGenOptions().seed()) : null);
    }

    /** Quem chega ao mundo começa diante do portão da Corte. */
    private static void started(MinecraftServer s) {
        Realm r = Realm.active();
        ServerLevel l = s.overworld();
        if (r == null || l.getGameTime() > 20) return;
        double[] g = r.sites.getFirst().local(0, 68);
        int x = (int) g[0], z = (int) g[1];
        l.getChunk(x >> 4, z >> 4);
        l.setDefaultSpawnPos(new BlockPos(x, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z), 0);
        l.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_SPAWN_RADIUS).set(3, s);
    }

    @Override public void onInitialize() {
        Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, id("shape"), RealmDensity.CODEC);
        Registry.register(BuiltInRegistries.BIOME_SOURCE, id("realm"), RealmBiomeSource.CODEC);
        BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Decoration.TOP_LAYER_MODIFICATION, ResourceKey.create(Registries.PLACED_FEATURE, id("road")));
        ServerLifecycleEvents.SERVER_STARTING.register(AkujoRealm::starting);
        ServerLifecycleEvents.SERVER_STARTED.register(AkujoRealm::started);
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> Realm.activate(null));
        CommandRegistrationCallback.EVENT.register((d, reg, env) -> d.register(Commands.literal("akujo_ir").requires(s -> s.hasPermission(2))
                .then(Commands.argument("lugar", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Realm.active() == null ? java.util.stream.Stream.empty() : Realm.active().sites.stream().map(Realm.Site::id), b))
                        .executes(c -> {
                            Realm r = Realm.active();
                            String w = StringArgumentType.getString(c, "lugar");
                            Realm.Site s = r == null ? null : r.sites.stream().filter(q -> q.id().equals(w)).findFirst().orElse(null);
                            if (s == null) return 0;
                            ServerLevel l = c.getSource().getServer().overworld();
                            double[] f = s.local(0, s.hz() + 4);
                            l.getChunk((int) f[0] >> 4, (int) f[1] >> 4);
                            c.getSource().getPlayerOrException().teleportTo(l, f[0], l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) f[0], (int) f[1]) + 1, f[1], 0, 0);
                            return 1;
                        }))));
    }
}
