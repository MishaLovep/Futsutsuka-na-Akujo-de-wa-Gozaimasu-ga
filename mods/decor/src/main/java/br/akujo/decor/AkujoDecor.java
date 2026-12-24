package br.akujo.decor;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AkujoDecor implements ModInitializer {
    public static final String[] ROOFS = {"yellow", "red", "ivory", "blue", "black", "jade", "violet"};
    public static final String[] CLANS = {"kou", "shu", "kin", "ran", "gen"};
    public static final String[] LANTERNS = {"red", "white", "gold", "blue", "violet"};
    public static final String[] LEAVES = {"ginkgo", "maple", "plum", "wisteria"};
    private static final Map<String, Block> BLOCKS = new LinkedHashMap<>();
    /** Blocos com recortes transparentes. */
    public static final List<Block> CUTOUT = new ArrayList<>();

    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_decor", p); }

    public static Block get(String n) {
        Block b = BLOCKS.get(n);
        if (b == null) throw new IllegalArgumentException("Bloco de decoração inexistente: " + n);
        return b;
    }

    private static BlockBehaviour.Properties like(Block b) { return BlockBehaviour.Properties.ofFullCopy(b); }

    private static Block add(String n, Block b) {
        Registry.register(BuiltInRegistries.BLOCK, id(n), b);
        Item i = b instanceof DoorBlock ? new DoubleHighBlockItem(b, new Item.Properties()) : new BlockItem(b, new Item.Properties());
        Registry.register(BuiltInRegistries.ITEM, id(n), i);
        BLOCKS.put(n, b);
        return b;
    }

    private static void cutout(String n, Block b) { CUTOUT.add(add(n, b)); }

    private static void furniture(String n, Block base, int light, boolean solid, double... s) {
        cutout(n, new Furniture(like(base).noOcclusion().lightLevel(x -> light), s[0], s[1], s[2], s[3], s[4], s[5], solid));
    }

    @Override public void onInitialize() {
        for (String c : ROOFS) {
            Block b = add("roof_" + c, new Block(like(Blocks.BRICKS)));
            add("roof_" + c + "_stairs", new StairBlock(b.defaultBlockState(), like(Blocks.BRICKS)));
            add("roof_" + c + "_slab", new SlabBlock(like(Blocks.BRICKS)));
        }
        for (String p : new String[]{"plaster_white", "plaster_cream", "plaster_rose", "plaster_slate"}) add(p, new Block(like(Blocks.WHITE_TERRACOTTA)));
        for (String p : new String[]{"lacquer_red", "lacquer_black", "lacquer_brown", "lacquer_green"}) {
            Block b = add(p + "_planks", new Block(like(Blocks.CHERRY_PLANKS)));
            add(p + "_stairs", new StairBlock(b.defaultBlockState(), like(Blocks.CHERRY_PLANKS)));
            add(p + "_slab", new SlabBlock(like(Blocks.CHERRY_PLANKS)));
            add(p + "_pillar", new RotatedPillarBlock(like(Blocks.CHERRY_LOG)));
            add(p + "_fence", new FenceBlock(like(Blocks.CHERRY_FENCE)));
        }
        add("golden_beam", new RotatedPillarBlock(like(Blocks.CHERRY_LOG)));
        add("painted_beam_blue", new RotatedPillarBlock(like(Blocks.CHERRY_LOG)));
        add("painted_beam_red", new RotatedPillarBlock(like(Blocks.CHERRY_LOG)));
        for (String p : new String[]{"paving_stone", "dark_paving", "carved_cloud_stone", "jade_tile"}) add(p, new Block(like(Blocks.STONE_BRICKS)));
        add("tatami", new RotatedPillarBlock(like(Blocks.HAY_BLOCK)));
        add("scroll_shelf", new Block(like(Blocks.BOOKSHELF)));
        for (String p : new String[]{"shoji_panel", "lattice_red", "lattice_gold", "lattice_black"}) cutout(p, new IronBarsBlock(like(Blocks.CHERRY_PLANKS).noOcclusion()));
        for (String p : new String[]{"shoji_door", "lacquer_door"}) cutout(p, new DoorBlock(BlockSetType.CHERRY, like(Blocks.CHERRY_DOOR)));
        for (String c : LANTERNS) cutout("lantern_" + c, new LanternBlock(like(Blocks.LANTERN).sound(SoundType.WOOL).lightLevel(s -> 15)));
        for (String l : LEAVES) {
            cutout(l + "_leaves", new LeavesBlock(like(Blocks.CHERRY_LEAVES)));
            FlammableBlockRegistry.getDefaultInstance().add(get(l + "_leaves"), 30, 60);
        }
        for (String c : CLANS) {
            furniture("screen_" + c, Blocks.CHERRY_PLANKS, 0, true, 0, 0, 6, 16, 16, 10);
            furniture("cushion_" + c, Blocks.WHITE_WOOL, 0, true, 2, 0, 2, 14, 4, 14);
            furniture("noren_" + c, Blocks.WHITE_WOOL, 0, false, 0, 4, 7, 16, 16, 9);
            furniture("banner_" + c, Blocks.WHITE_WOOL, 0, false, 2, 0, 14, 14, 16, 16);
        }
        for (String c : new String[]{"red", "green"}) furniture("dougong_" + c, Blocks.CHERRY_PLANKS, 0, true, 2, 0, 4, 14, 16, 16);
        furniture("sudare", Blocks.BAMBOO_PLANKS, 0, false, 0, 0, 14, 16, 16, 16);
        furniture("kamado", Blocks.MUD_BRICKS, 11, true, 0, 0, 0, 16, 14, 16);
        furniture("irori", Blocks.CHERRY_PLANKS, 12, true, 0, 0, 0, 16, 6, 16);
        furniture("tansu", Blocks.CHERRY_PLANKS, 0, true, 0, 0, 3, 16, 16, 16);
        furniture("dragon_throne", Blocks.GOLD_BLOCK, 0, true, 0, 0, 1, 16, 16, 16);
        furniture("bronze_ding", Blocks.COPPER_BLOCK, 0, true, 1, 0, 3, 15, 15, 13);
        furniture("bronze_crane", Blocks.COPPER_BLOCK, 7, true, 4, 0, 2, 12, 16, 14);
        furniture("weapon_rack", Blocks.CHERRY_PLANKS, 0, true, 0, 0, 10, 16, 16, 16);
        furniture("ikebana", Blocks.FLOWER_POT, 0, true, 3, 0, 3, 13, 15, 13);
        furniture("rice_sack", Blocks.WHITE_WOOL, 0, true, 2, 0, 2, 14, 11, 14);
        furniture("paper_umbrella", Blocks.BAMBOO_PLANKS, 0, false, 0, 0, 0, 16, 16, 16);
        furniture("tea_set", Blocks.DECORATED_POT, 0, false, 3, 0, 3, 13, 5, 13);
        cutout("moon_lattice", new IronBarsBlock(like(Blocks.CHERRY_PLANKS).noOcclusion()));
        add("bamboo_fence", new FenceBlock(like(Blocks.BAMBOO_FENCE)));
        add("thatch", new RotatedPillarBlock(like(Blocks.HAY_BLOCK)));
        add("thatch_stairs", new StairBlock(get("thatch").defaultBlockState(), like(Blocks.HAY_BLOCK)));
        add("thatch_slab", new SlabBlock(like(Blocks.HAY_BLOCK)));
        furniture("tea_table", Blocks.CHERRY_PLANKS, 0, true, 0, 0, 0, 16, 9, 16);
        furniture("writing_desk", Blocks.CHERRY_PLANKS, 0, true, 0, 0, 2, 16, 10, 14);
        furniture("porcelain_vase", Blocks.DECORATED_POT, 0, true, 4, 0, 4, 12, 14, 12);
        furniture("bonsai", Blocks.FLOWER_POT, 0, true, 2, 0, 2, 14, 13, 14);
        furniture("incense_burner", Blocks.IRON_BLOCK, 9, true, 3, 0, 3, 13, 14, 13);
        furniture("stone_lantern", Blocks.STONE, 14, true, 2, 0, 2, 14, 16, 14);
        furniture("floor_lamp", Blocks.CHERRY_PLANKS, 14, true, 4, 0, 4, 12, 16, 12);
        furniture("gong", Blocks.GOLD_BLOCK, 0, true, 0, 0, 5, 16, 16, 11);
        furniture("wall_scroll", Blocks.WHITE_WOOL, 0, false, 3, 0, 15, 13, 16, 16);
        furniture("ridge_dragon", Blocks.GOLD_BLOCK, 0, true, 5, 0, 1, 11, 15, 15);

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("main"), FabricItemGroup.builder().title(Component.translatable("itemGroup.akujo_decor"))
                .icon(() -> new ItemStack(get("lantern_red"))).displayItems((p, o) -> BLOCKS.values().forEach(o::accept)).build());
    }
}
