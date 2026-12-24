package br.akujo.bestiary;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class AkujoBestiary implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_bestiary", p); }
    private static final List<Item> TAB = new ArrayList<>();

    private static <T extends Entity> EntityType<T> type(String n, EntityType.EntityFactory<T> f, MobCategory c, float w, float h, int range) {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, id(n), EntityType.Builder.of(f, c).sized(w, h).clientTrackingRange(range).build(n));
    }

    public static final EntityType<CelestialDragon> CELESTIAL_DRAGON = type("celestial_dragon", CelestialDragon::new, MobCategory.MONSTER, 2.4f, 2.2f, 16);
    public static final EntityType<KodokuQueen> KODOKU_QUEEN = type("kodoku_queen", KodokuQueen::new, MobCategory.MONSTER, 1.9f, 2.0f, 12);
    public static final EntityType<TrialLion> TRIAL_LION = type("trial_lion", TrialLion::new, MobCategory.MONSTER, 1.7f, 1.9f, 12);
    public static final EntityType<KodokuLarva> KODOKU_LARVA = type("kodoku_larva", KodokuLarva::new, MobCategory.MONSTER, 0.6f, 0.4f, 8);
    public static final EntityType<CursedRat> CURSED_RAT = type("cursed_rat", CursedRat::new, MobCategory.MONSTER, 0.6f, 0.45f, 8);
    public static final EntityType<Onryo> ONRYO = type("onryo", Onryo::new, MobCategory.MONSTER, 0.6f, 1.9f, 10);
    public static final EntityType<SpiritButterfly> SPIRIT_BUTTERFLY = type("spirit_butterfly", SpiritButterfly::new, MobCategory.AMBIENT, 0.35f, 0.35f, 6);

    private static <T extends Item> T item(String n, T i) { TAB.add(i); return Registry.register(BuiltInRegistries.ITEM, id(n), i); }

    public static final Item DRAGON_SCALE = item("dragon_scale", new Item(new Item.Properties().fireResistant().rarity(Rarity.EPIC)));
    public static final Item LION_FANG = item("lion_fang", new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final Item QUEEN_CHITIN = item("queen_chitin", new Item(new Item.Properties().rarity(Rarity.RARE)));

    /** Espada com efeito ao acertar; o bônus de cada uma está no texto do item. */
    private static class SpecialSword extends SwordItem {
        private final String key;
        SpecialSword(Tier t, int dmg, float spd, Rarity r, String key) { super(t, new Item.Properties().rarity(r).attributes(SwordItem.createAttributes(t, dmg, spd))); this.key = key; }

        @Override public boolean hurtEnemy(ItemStack s, LivingEntity t, LivingEntity a) {
            if (a.level() instanceof ServerLevel l) switch (key) {
                case "celestial_blade" -> {
                    if (a.getRandom().nextInt(4) == 0) {
                        LightningBolt b = EntityType.LIGHTNING_BOLT.create(l);
                        if (b != null) { b.moveTo(t.position()); b.setVisualOnly(true); l.addFreshEntity(b); }
                        t.invulnerableTime = 0;
                        t.hurt(a.damageSources().indirectMagic(a, a), 8);
                    }
                }
                case "lion_dagger" -> a.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 40, 1, false, false));
                default -> t.addEffect(new MobEffectInstance(br.akujo.core.ModEffects.KODOKU, 120, 1), a);
            }
            return super.hurtEnemy(s, t, a);
        }

        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) { t.add(Component.translatable("tooltip.akujo." + key).withStyle(ChatFormatting.GOLD)); }
    }

    public static final Item CELESTIAL_BLADE = item("celestial_blade", new SpecialSword(Tiers.NETHERITE, 5, -2.3f, Rarity.EPIC, "celestial_blade"));
    public static final Item LION_DAGGER = item("lion_dagger", new SpecialSword(Tiers.DIAMOND, 1, -1.4f, Rarity.RARE, "lion_dagger"));
    public static final Item VENOM_HAIRPIN = item("venom_hairpin", new SpecialSword(Tiers.DIAMOND, 2, -2.0f, Rarity.RARE, "venom_hairpin"));

    /** Item que invoca um chefe. */
    private static class SummonItem extends Item {
        private final Supplier<EntityType<? extends Mob>> boss;
        private final int up;
        SummonItem(Supplier<EntityType<? extends Mob>> b, int up) { super(new Properties().stacksTo(8).rarity(Rarity.RARE)); boss = b; this.up = up; }

        @Override public InteractionResult useOn(UseOnContext c) {
            if (c.getLevel() instanceof ServerLevel l) {
                if (l.getDifficulty() == Difficulty.PEACEFUL) return InteractionResult.FAIL;
                BlockPos p = c.getClickedPos().relative(c.getClickedFace()).above(up);
                if (boss.get().spawn(l, p, MobSpawnType.TRIGGERED) == null) return InteractionResult.FAIL;
                l.playSound(null, p, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 3, 0.5f);
                c.getItemInHand().consume(1, c.getPlayer());
            }
            return InteractionResult.sidedSuccess(c.getLevel().isClientSide);
        }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) { t.add(Component.translatable("tooltip.akujo.summon", boss.get().getDescription()).withStyle(ChatFormatting.GRAY)); }
    }

    public static final Item DRAGON_INCENSE = item("dragon_incense", new SummonItem(() -> CELESTIAL_DRAGON, 10));
    public static final Item QUEEN_JAR = item("queen_jar", new SummonItem(() -> KODOKU_QUEEN, 0));
    public static final Item TRIAL_BELL = item("trial_bell", new SummonItem(() -> TRIAL_LION, 0));

    private static void egg(EntityType<? extends Mob> t, int a, int b) { item(BuiltInRegistries.ENTITY_TYPE.getKey(t).getPath() + "_spawn_egg", new SpawnEggItem(t, a, b, new Item.Properties())); }

    @Override public void onInitialize() {
        FabricDefaultAttributeRegistry.register(CELESTIAL_DRAGON, CelestialDragon.attributes());
        FabricDefaultAttributeRegistry.register(KODOKU_QUEEN, KodokuQueen.attributes());
        FabricDefaultAttributeRegistry.register(TRIAL_LION, TrialLion.attributes());
        FabricDefaultAttributeRegistry.register(KODOKU_LARVA, KodokuLarva.attributes(12, 3, 0.28));
        FabricDefaultAttributeRegistry.register(CURSED_RAT, KodokuLarva.attributes(9, 3, 0.34));
        FabricDefaultAttributeRegistry.register(ONRYO, Onryo.attributes());
        FabricDefaultAttributeRegistry.register(SPIRIT_BUTTERFLY, SpiritButterfly.attributes());
        egg(CELESTIAL_DRAGON, 0x3FA8C8, 0xF0C860); egg(KODOKU_QUEEN, 0x3A1448, 0xB05AD0); egg(TRIAL_LION, 0xD8A048, 0x7A3A18); egg(KODOKU_LARVA, 0x5A2A6A, 0xD08AE0);
        egg(CURSED_RAT, 0x4A4048, 0xA040D0); egg(ONRYO, 0xE8ECF4, 0x14101C); egg(SPIRIT_BUTTERFLY, 0xFFD0E8, 0x9AC8FF);

        SpawnPlacements.register(KODOKU_LARVA, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(CURSED_RAT, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(ONRYO, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(SPIRIT_BUTTERFLY, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, (t, l, s, p, r) -> l.canSeeSky(p));
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.MONSTER, KODOKU_LARVA, 25, 2, 4);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.MONSTER, CURSED_RAT, 40, 2, 5);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.MONSTER, ONRYO, 22, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.tag(BiomeTags.IS_OCEAN).negate()), MobCategory.AMBIENT, SPIRIT_BUTTERFLY, 12, 2, 4);

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("main"), FabricItemGroup.builder().title(Component.translatable("itemGroup.akujo_bestiary"))
                .icon(() -> new ItemStack(DRAGON_SCALE)).displayItems((p, o) -> TAB.forEach(o::accept)).build());
    }
}
