package br.akujo.woods;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.registry.CompostingChanceRegistry;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.fabricmc.fabric.api.registry.StrippableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Conjuntos de madeira. As folhas de quatro delas já existiam no mod de decoração. */
public class AkujoWoods implements ModInitializer {
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_woods", p); }

    public enum Wood {
        GINKGO(MapColor.COLOR_YELLOW, true), SUGI(MapColor.COLOR_ORANGE, false), MAPLE(MapColor.COLOR_RED, true), EMBER(MapColor.NETHER, false), PLUM(MapColor.COLOR_PINK, true), HINOKI(MapColor.SAND, false),
        WISTERIA(MapColor.COLOR_PURPLE, true), CAMPHOR(MapColor.COLOR_GREEN, false), FROST_PINE(MapColor.COLOR_LIGHT_BLUE, false), BLACK_PINE(MapColor.COLOR_BLACK, false);
        final MapColor color;
        /** As folhas vêm do mod de decoração. */
        public final boolean oldLeaves;
        Wood(MapColor c, boolean o) { color = c; oldLeaves = o; }
        public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    }

    private static final Map<String, Block> BLOCKS = new LinkedHashMap<>();
    public static final List<Block> CUTOUT = new ArrayList<>(), LEAVES = new ArrayList<>();

    public static Block get(String n) {
        Block b = BLOCKS.get(n);
        if (b == null) throw new IllegalArgumentException("Madeira inexistente: " + n);
        return b;
    }

    private static Block add(String n, Block b) {
        Registry.register(BuiltInRegistries.BLOCK, id(n), b);
        Registry.register(BuiltInRegistries.ITEM, id(n), b instanceof DoorBlock ? new DoubleHighBlockItem(b, new Item.Properties()) : new BlockItem(b, new Item.Properties()));
        BLOCKS.put(n, b);
        return b;
    }

    @Override public void onInitialize() {
        FlammableBlockRegistry fire = FlammableBlockRegistry.getDefaultInstance();
        for (Wood w : Wood.values()) {
            String n = w.id() + "_";
            boolean ember = w == Wood.EMBER;
            java.util.function.Function<Block, BlockBehaviour.Properties> like = b -> BlockBehaviour.Properties.ofFullCopy(b).mapColor(w.color);
            java.util.function.Function<Block, BlockBehaviour.Properties> bark = b -> ember ? like.apply(b).lightLevel(s -> 6) : like.apply(b);
            Block log = add(n + "log", new RotatedPillarBlock(bark.apply(Blocks.CHERRY_LOG))), wood = add(n + "wood", new RotatedPillarBlock(bark.apply(Blocks.CHERRY_WOOD)));
            Block sLog = add("stripped_" + n + "log", new RotatedPillarBlock(like.apply(Blocks.STRIPPED_CHERRY_LOG))), sWood = add("stripped_" + n + "wood", new RotatedPillarBlock(like.apply(Blocks.STRIPPED_CHERRY_WOOD)));
            StrippableBlockRegistry.register(log, sLog); StrippableBlockRegistry.register(wood, sWood);
            Block planks = add(n + "planks", new Block(like.apply(Blocks.CHERRY_PLANKS)));
            Block stairs = add(n + "stairs", new StairBlock(planks.defaultBlockState(), like.apply(Blocks.CHERRY_STAIRS))), slab = add(n + "slab", new SlabBlock(like.apply(Blocks.CHERRY_SLAB)));
            Block fence = add(n + "fence", new FenceBlock(like.apply(Blocks.CHERRY_FENCE))), gate = add(n + "fence_gate", new FenceGateBlock(WoodType.CHERRY, like.apply(Blocks.CHERRY_FENCE_GATE)));
            CUTOUT.add(add(n + "door", new DoorBlock(BlockSetType.CHERRY, like.apply(Blocks.CHERRY_DOOR)))); CUTOUT.add(add(n + "trapdoor", new TrapDoorBlock(BlockSetType.CHERRY, like.apply(Blocks.CHERRY_TRAPDOOR))));
            // Ripado vertical, típico das fachadas
            Block slats = add(n + "slats", new RotatedPillarBlock(like.apply(Blocks.CHERRY_PLANKS)));
            if (!w.oldLeaves) {
                Block leaves = add(n + "leaves", new LeavesBlock(ember ? like.apply(Blocks.CHERRY_LEAVES).lightLevel(s -> 5) : like.apply(Blocks.CHERRY_LEAVES)));
                LEAVES.add(leaves);
                if (!ember) fire.add(leaves, 30, 60);
                CompostingChanceRegistry.INSTANCE.add(leaves, .3f);
            }
            var grower = new TreeGrower("akujo_woods:" + w.id(), Optional.empty(), Optional.of(ResourceKey.create(Registries.CONFIGURED_FEATURE, id(w.id()))), Optional.empty());
            Block sapling = add(n + "sapling", new SaplingBlock(grower, like.apply(Blocks.CHERRY_SAPLING)));
            CUTOUT.add(sapling);
            CompostingChanceRegistry.INSTANCE.add(sapling, .3f);
            if (!ember) { // a madeira de brasa não pega fogo
                for (Block b : new Block[]{log, wood, sLog, sWood}) fire.add(b, 5, 5);
                for (Block b : new Block[]{planks, stairs, slab, fence, gate, slats}) fire.add(b, 5, 20);
            }
        }
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("main"), FabricItemGroup.builder().title(Component.translatable("itemGroup.akujo_woods"))
                .icon(() -> new ItemStack(get("ginkgo_planks"))).displayItems((p, o) -> BLOCKS.values().forEach(o::accept)).build());
    }
}
