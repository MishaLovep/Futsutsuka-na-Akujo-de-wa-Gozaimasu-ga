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

    public static final EntityType<YukiOnna> YUKI_ONNA = type("yuki_onna", YukiOnna::new, MobCategory.MONSTER, .8f, 2.5f, 12);
    public static final EntityType<Kyuubi> KYUUBI = type("kyuubi", Kyuubi::new, MobCategory.MONSTER, 1.6f, 2.4f, 12);
    public static final EntityType<Shuten> SHUTEN = type("shuten", Shuten::new, MobCategory.MONSTER, 1.8f, 3.6f, 12);
    public static final EntityType<Tengu> TENGU = type("tengu", Tengu::new, MobCategory.MONSTER, 1f, 2.7f, 12);
    public static final EntityType<Jorogumo> JOROGUMO = type("jorogumo", Jorogumo::new, MobCategory.MONSTER, 2.2f, 2.6f, 12);
    public static final EntityType<Oni> ONI = type("oni", Oni::new, MobCategory.MONSTER, .8f, 2.0f, 8);
    public static final EntityType<Yokai> KARAKASA = type("karakasa", (t, l) -> new Yokai(t, l, "karakasa", true), MobCategory.MONSTER, .8f, 1.6f, 8);
    public static final EntityType<Yokai> KAPPA = type("kappa", (t, l) -> new Yokai(t, l, "kappa", false), MobCategory.MONSTER, .7f, 1.5f, 8);

    public static final EntityType<Ibaraki> IBARAKI = type("ibaraki", Ibaraki::new, MobCategory.MONSTER, 1.1f, 2.5f, 12);
    public static final EntityType<Namazu> NAMAZU = type("namazu", Namazu::new, MobCategory.MONSTER, 2.2f, 1.7f, 12);
    public static final EntityType<Musha> MUSHA = type("musha", Musha::new, MobCategory.MONSTER, 1f, 2.5f, 12);
    public static final EntityType<Jubokko> JUBOKKO = type("jubokko", Jubokko::new, MobCategory.MONSTER, 1.9f, 3.6f, 12);
    public static final EntityType<Umibozu> UMIBOZU = type("umibozu", Umibozu::new, MobCategory.MONSTER, 2.2f, 3.6f, 12);
    public static final net.minecraft.tags.TagKey<EntityType<?>> LEGENDS = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, id("guardians"));

    private static <T extends net.minecraft.world.level.block.Block> T block(String n, T b) { return Registry.register(BuiltInRegistries.BLOCK, id(n), b); }
    public static final Altar ALTAR = block("altar", new Altar(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().strength(4, 1200).noOcclusion().lightLevel(s -> s.getValue(Altar.LIT) ? 14 : 4).sound(net.minecraft.world.level.block.SoundType.STONE)));
    public static final Altar.Gate GATE = block("gate", new Altar.Gate(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().strength(-1, 3600000).noOcclusion().noCollission().lightLevel(s -> 15).noLootTable()));
    /** Espelho d'água do domínio do dragão. */
    public static final net.minecraft.world.level.block.Block MIRROR = block("mirror", new net.minecraft.world.level.block.TransparentBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().strength(-1, 3600000).noOcclusion().noLootTable().lightLevel(s -> 9).sound(net.minecraft.world.level.block.SoundType.GLASS).isValidSpawn((s, g, p, t) -> false).isSuffocating((s, g, p) -> false).isViewBlocking((s, g, p) -> false)));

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

    /** Oferenda: no chão, ergue um altar aceso; num altar apagado, acende-o. */
    private static class Offering extends Item {
        private final Domain domain;
        Offering(Domain d) { super(new Properties().stacksTo(8).rarity(Rarity.RARE)); domain = d; }
        @Override public InteractionResult useOn(UseOnContext c) {
            var l = c.getLevel(); BlockPos p = c.getClickedPos().relative(c.getClickedFace());
            if (l.getBlockState(c.getClickedPos()).is(ALTAR) || !l.getBlockState(p).canBeReplaced() || Domain.of(l) != null) return InteractionResult.PASS;
            if (!l.isClientSide) { Altar.light(l, p, domain); c.getItemInHand().consume(1, c.getPlayer()); }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) { t.add(Component.translatable("tooltip.akujo.offering", domain.boss().getDescription()).withStyle(ChatFormatting.GRAY)); }
    }

    public static final Item ALTAR_ITEM = item("altar", new BlockItem(ALTAR, new Item.Properties().rarity(Rarity.RARE)));
    public static final Item DRAGON_INCENSE = item("dragon_incense", new Offering(Domain.CELESTIAL_DRAGON));
    public static final Item QUEEN_JAR = item("queen_jar", new SummonItem(() -> KODOKU_QUEEN, 0));
    public static final Item TRIAL_BELL = item("trial_bell", new SummonItem(() -> TRIAL_LION, 0));

    /** Oferendas chamam o guardião de cada região; cada guardião deixa um selo, e os cinco abrem o caminho até o dragão. */
    static {
        item("fox_offering", new Offering(Domain.KYUUBI)); item("sake_offering", new Offering(Domain.SHUTEN)); item("silk_offering", new Offering(Domain.JOROGUMO)); item("feather_offering", new Offering(Domain.TENGU)); item("ice_offering", new Offering(Domain.YUKI_ONNA));
        for (String c : new String[]{"kou", "shu", "kin", "ran", "gen"}) item("seal_" + c, new Item(new Item.Properties().fireResistant().stacksTo(16).rarity(Rarity.EPIC)) { @Override public void appendHoverText(ItemStack s, TooltipContext x, List<Component> t, TooltipFlag f) { t.add(Component.translatable("tooltip.akujo.seal").withStyle(ChatFormatting.GRAY)); } });
    }

    private static void egg(EntityType<? extends Mob> t, int a, int b) { item(BuiltInRegistries.ENTITY_TYPE.getKey(t).getPath() + "_spawn_egg", new SpawnEggItem(t, a, b, new Item.Properties())); }

    @Override public void onInitialize() {
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C().register(Signal.TYPE, Signal.CODEC);
        FabricDefaultAttributeRegistry.register(CELESTIAL_DRAGON, CelestialDragon.attributes());
        FabricDefaultAttributeRegistry.register(KODOKU_QUEEN, KodokuQueen.attributes());
        FabricDefaultAttributeRegistry.register(TRIAL_LION, TrialLion.attributes());
        FabricDefaultAttributeRegistry.register(KODOKU_LARVA, KodokuLarva.attributes(12, 3, 0.28));
        FabricDefaultAttributeRegistry.register(CURSED_RAT, KodokuLarva.attributes(9, 3, 0.34));
        FabricDefaultAttributeRegistry.register(ONRYO, Onryo.attributes());
        FabricDefaultAttributeRegistry.register(SPIRIT_BUTTERFLY, SpiritButterfly.attributes());
        FabricDefaultAttributeRegistry.register(YUKI_ONNA, YukiOnna.attributes()); FabricDefaultAttributeRegistry.register(KYUUBI, Kyuubi.attributes()); FabricDefaultAttributeRegistry.register(SHUTEN, Shuten.attributes());
        FabricDefaultAttributeRegistry.register(TENGU, Tengu.attributes()); FabricDefaultAttributeRegistry.register(JOROGUMO, Jorogumo.attributes());
        FabricDefaultAttributeRegistry.register(ONI, Yokai.attributes(40, 7, .25)); FabricDefaultAttributeRegistry.register(KARAKASA, Yokai.attributes(18, 4, .3)); FabricDefaultAttributeRegistry.register(KAPPA, Yokai.attributes(24, 4, .27));
        Domain.init();
        FabricDefaultAttributeRegistry.register(IBARAKI, Ibaraki.attributes()); FabricDefaultAttributeRegistry.register(NAMAZU, Namazu.attributes()); FabricDefaultAttributeRegistry.register(MUSHA, Musha.attributes()); FabricDefaultAttributeRegistry.register(JUBOKKO, Jubokko.attributes()); FabricDefaultAttributeRegistry.register(UMIBOZU, Umibozu.attributes());
        egg(IBARAKI, 0x5E4A78, 0xFF8A2A); egg(NAMAZU, 0x5A6E78, 0xE09A3A); egg(MUSHA, 0xF0C048, 0xA81C28); egg(JUBOKKO, 0x5A3C2C, 0xD8485E); egg(UMIBOZU, 0x0E1C40, 0x6AC8F8);
        egg(YUKI_ONNA, 0xF0F8FF, 0x5A8AD0); egg(KYUUBI, 0xFFF4E4, 0xF07A2A); egg(SHUTEN, 0xC83428, 0x2A0A0A); egg(TENGU, 0x26264A, 0xD0402E); egg(JOROGUMO, 0x2A1230, 0xF0C030); egg(ONI, 0x4A7AC8, 0xE8A030); egg(KARAKASA, 0x7A3AA0, 0xF8ECD0); egg(KAPPA, 0x5AA84A, 0xF0C040);
        egg(CELESTIAL_DRAGON, 0x3FA8C8, 0xF0C860); egg(KODOKU_QUEEN, 0x3A1448, 0xB05AD0); egg(TRIAL_LION, 0xD8A048, 0x7A3A18); egg(KODOKU_LARVA, 0x5A2A6A, 0xD08AE0);
        egg(CURSED_RAT, 0x4A4048, 0xA040D0); egg(ONRYO, 0xE8ECF4, 0x14101C); egg(SPIRIT_BUTTERFLY, 0xFFD0E8, 0x9AC8FF);

        SpawnPlacements.register(KODOKU_LARVA, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(CURSED_RAT, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        SpawnPlacements.register(ONRYO, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        for (EntityType<? extends Monster> t : List.of(ONI, KARAKASA, KAPPA)) SpawnPlacements.register(t, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules);
        java.util.function.Predicate<net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext> shu = c -> c.getBiomeKey().location().toString().equals("akujo_realm:shu"), realm = c -> c.getBiomeKey().location().getNamespace().equals("akujo_realm");
        BiomeModifications.addSpawn(shu.or(BiomeSelectors.tag(BiomeTags.IS_MOUNTAIN)), MobCategory.MONSTER, ONI, 30, 1, 2);
        BiomeModifications.addSpawn(realm, MobCategory.MONSTER, KARAKASA, 28, 1, 3);
        BiomeModifications.addSpawn(BiomeSelectors.tag(BiomeTags.IS_RIVER).or(BiomeSelectors.tag(net.fabricmc.fabric.api.tag.convention.v2.ConventionalBiomeTags.IS_SWAMP)).or(c -> c.getBiomeKey().location().toString().equals("akujo_realm:ran")), MobCategory.MONSTER, KAPPA, 34, 1, 3);
        SpawnPlacements.register(SPIRIT_BUTTERFLY, SpawnPlacementTypes.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING, (t, l, s, p, r) -> l.canSeeSky(p));
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.MONSTER, KODOKU_LARVA, 25, 2, 4);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.MONSTER, CURSED_RAT, 40, 2, 5);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld(), MobCategory.MONSTER, ONRYO, 22, 1, 1);
        BiomeModifications.addSpawn(BiomeSelectors.foundInOverworld().and(BiomeSelectors.tag(BiomeTags.IS_OCEAN).negate()), MobCategory.AMBIENT, SPIRIT_BUTTERFLY, 12, 2, 4);

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("main"), FabricItemGroup.builder().title(Component.translatable("itemGroup.akujo_bestiary"))
                .icon(() -> new ItemStack(DRAGON_SCALE)).displayItems((p, o) -> TAB.forEach(o::accept)).build());
    }
}
