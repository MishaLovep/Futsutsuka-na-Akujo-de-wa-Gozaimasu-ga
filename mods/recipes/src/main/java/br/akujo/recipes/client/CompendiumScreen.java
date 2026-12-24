package br.akujo.recipes.client;

import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;

import java.text.Normalizer;
import java.util.*;
import java.util.function.Predicate;

/** Compêndio: à esquerda, o catálogo com busca e categorias; à direita, a receita do item escolhido. */
public class CompendiumScreen extends Screen {
    private record Tab(String id, String icon, Predicate<Item> test) {}
    private static final List<Tab> TABS = List.of(
            new Tab("realm", "akujo_core:court_invitation", i -> mod(i).startsWith("akujo") && !(i instanceof SpawnEggItem)),
            new Tab("magic", "akujo_core:qi_crystal", i -> mod(i).equals("akujo_core") || mod(i).equals("akujo_rpg")),
            new Tab("decor", "akujo_decor:lantern_red", i -> mod(i).equals("akujo_decor")),
            new Tab("food", "akujo_harvest:onigiri", i -> i.components().has(DataComponents.FOOD) || mod(i).equals("akujo_harvest") || mod(i).equals("farmersdelight")),
            new Tab("gear", "minecraft:iron_sword", i -> i.components().has(DataComponents.MAX_DAMAGE)),
            new Tab("blocks", "minecraft:bricks", i -> i instanceof BlockItem),
            new Tab("all", "minecraft:chest", i -> true));

    private static String mod(Item i) { return BuiltInRegistries.ITEM.getKey(i).getNamespace(); }
    private static final Map<Item, List<RecipeHolder<?>>> MAKES = new HashMap<>(), USES = new HashMap<>();
    private static RecipeManager indexed;
    private static Item selected;
    private static int tab, page;
    private static String query = "";

    private final Screen parent;
    private final Theme theme = Theme.mine();
    private final Deque<Object[]> history = new ArrayDeque<>();
    private boolean showUses;
    private int recipe;
    private List<Item> shown = List.of();
    private EditBox search;
    /** Espaços clicáveis desenhados no último quadro. */
    private final List<Object[]> hot = new ArrayList<>();

    public CompendiumScreen(Screen parent) { super(Component.translatable("item.akujo_recipes.compendium")); this.parent = parent; }

    public void show(ItemStack s, boolean uses) {
        if (selected != null) history.push(new Object[]{selected, showUses, recipe});
        selected = s.getItem(); showUses = uses; recipe = 0;
        if (minecraft != null) rebuildWidgets();
    }

    private void index() {
        RecipeManager m = minecraft.level.getRecipeManager();
        if (indexed == m && !MAKES.isEmpty()) return;
        MAKES.clear(); USES.clear();
        for (RecipeHolder<?> h : m.getRecipes()) {
            ItemStack out = h.value().getResultItem(minecraft.level.registryAccess());
            if (out.isEmpty()) continue;
            MAKES.computeIfAbsent(out.getItem(), k -> new ArrayList<>()).add(h);
            Set<Item> in = new HashSet<>();
            for (Ingredient g : h.value().getIngredients()) for (ItemStack s : g.getItems()) in.add(s.getItem());
            for (Item i : in) USES.computeIfAbsent(i, k -> new ArrayList<>()).add(h);
        }
        indexed = m;
    }

    private int w() { return Math.min(width - 16, 420); }
    private int h() { return Math.min(height - 34, 236); }
    private int x() { return (width - w()) / 2; }
    private int y() { return (height - h()) / 2 + 8; }
    private int cols() { return (w() / 2 - 34) / 18; }
    private int rows() { return (h() - 92) / 18; }
    private int rightX() { return x() + w() / 2 + 6; }
    private int rightW() { return w() / 2 - 24; }

    private static String plain(String s) { return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT); }

    private void filter() {
        String q = plain(query);
        shown = BuiltInRegistries.ITEM.stream().filter(i -> i != Items.AIR && TABS.get(tab).test.test(i) && (q.isEmpty() || plain(new ItemStack(i).getHoverName().getString()).contains(q))).toList();
        page = Math.clamp(page, 0, Math.max(0, (shown.size() - 1) / Math.max(1, cols() * rows())));
    }

    private List<RecipeHolder<?>> list() { return selected == null ? List.of() : (showUses ? USES : MAKES).getOrDefault(selected, List.of()); }

    @Override protected void init() {
        index(); filter();
        search = addRenderableWidget(new EditBox(font, x() + 18, y() + 38, w() / 2 - 34, 14, Component.translatable("screen.akujo.search")));
        search.setHint(Component.translatable("screen.akujo.search").withColor(0xA09080));
        search.setValue(query);
        search.setResponder(s -> { if (!s.equals(query)) { query = s; page = 0; filter(); } });
        int by = y() + h() - 32;
        addRenderableWidget(new Ui.Btn(x() + 18, by, 22, 16, Component.literal("<"), theme, () -> { page--; filter(); }));
        addRenderableWidget(new Ui.Btn(x() + w() / 2 - 38, by, 22, 16, Component.literal(">"), theme, () -> { page++; filter(); }));
        if (selected == null) return;
        int rx = rightX(), half = rightW() / 2 - 2;
        addRenderableWidget(new Ui.Btn(rx, y() + 56, half, 16, Component.translatable("screen.akujo.recipes_tab"), theme, () -> { showUses = false; recipe = 0; rebuildWidgets(); }).off(!showUses));
        addRenderableWidget(new Ui.Btn(rx + half + 4, y() + 56, half, 16, Component.translatable("screen.akujo.uses_tab"), theme, () -> { showUses = true; recipe = 0; rebuildWidgets(); }).off(showUses));
        int n = list().size();
        if (n > 1) {
            addRenderableWidget(new Ui.Btn(rx, by, 22, 16, Component.literal("<"), theme, () -> { recipe = Math.floorMod(recipe - 1, list().size()); rebuildWidgets(); }));
            addRenderableWidget(new Ui.Btn(rx + rightW() - 22, by, 22, 16, Component.literal(">"), theme, () -> { recipe = Math.floorMod(recipe + 1, list().size()); rebuildWidgets(); }));
        }
        if (n > 0 && (parent instanceof InventoryScreen || parent instanceof CraftingScreen) && list().get(recipe).value() instanceof CraftingRecipe c && c.canCraftInDimensions(parent instanceof CraftingScreen ? 3 : 2, parent instanceof CraftingScreen ? 3 : 2)) {
            RecipeHolder<?> r = list().get(recipe);
            addRenderableWidget(new Ui.Btn(rx + rightW() / 2 - 34, by, 68, 16, Component.translatable("screen.akujo.assemble"), theme, () -> {
                minecraft.gameMode.handlePlaceRecipe(minecraft.player.containerMenu.containerId, r, hasShiftDown());
                onClose();
            }));
        }
    }

    @Override public void onClose() { minecraft.setScreen(parent); }
    @Override public boolean isPauseScreen() { return false; }

    @Override public boolean keyPressed(int k, int s, int m) {
        if (search != null && search.isFocused()) { if (k == 256) { search.setFocused(false); return true; } return search.keyPressed(k, s, m) || super.keyPressed(k, s, m); }
        if (k == 259 && !history.isEmpty()) { back(); return true; } // Backspace
        if (minecraft.options.keyInventory.matches(k, s) || AkujoRecipesClient.open.matches(k, s)) { onClose(); return true; }
        return super.keyPressed(k, s, m);
    }

    private void back() { Object[] o = history.pop(); selected = (Item) o[0]; showUses = (boolean) o[1]; recipe = (int) o[2]; rebuildWidgets(); }

    @Override public boolean mouseScrolled(double mx, double my, double a, double v) {
        if (mx < width / 2.0) { page -= (int) Math.signum(v); filter(); } else if (list().size() > 1) { recipe = Math.floorMod(recipe - (int) Math.signum(v), list().size()); rebuildWidgets(); }
        return true;
    }

    @Override public boolean mouseClicked(double mx, double my, int b) {
        for (int i = 0; i < TABS.size(); i++) if (mx >= tabX(i) && mx < tabX(i) + 22 && my >= y() + 12 && my < y() + 36) { tab = i; page = 0; filter(); return true; }
        for (Object[] o : hot) if (mx >= (int) o[0] && mx < (int) o[0] + 18 && my >= (int) o[1] && my < (int) o[1] + 18 && !((ItemStack) o[2]).isEmpty()) { show((ItemStack) o[2], b == 1); return true; }
        return super.mouseClicked(mx, my, b);
    }

    private int tabX(int i) { return x() + 18 + i * 24; }

    private void slot(GuiGraphics g, int sx, int sy, ItemStack s) {
        Ui.slot(g, sx, sy, theme);
        if (s.isEmpty()) return;
        g.renderItem(s, sx + 1, sy + 1);
        g.renderItemDecorations(font, s, sx + 1, sy + 1);
        hot.add(new Object[]{sx, sy, s});
    }

    /** Ingredientes com várias opções se alternam a cada segundo. */
    private static ItemStack cycle(Ingredient g) { ItemStack[] a = g.getItems(); return a.length == 0 ? ItemStack.EMPTY : a[(int) (System.currentTimeMillis() / 1000 % a.length)]; }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        super.renderBackground(g, mx, my, dt);
        hot.clear();
        int x = x(), y = y(), w = w(), h = h();
        Ui.panel(g, x, y, w, h, theme);
        Ui.plate(g, title, width / 2, y - 9, theme);
        g.fill(x + w / 2 - 2, y + 14, x + w / 2 - 1, y + h - 14, Ui.alpha(theme.accent, 150));
        for (int i = 0; i < TABS.size(); i++) {
            int tx = tabX(i);
            if (i == tab) g.fill(tx - 1, y + 13, tx + 21, y + 35, Ui.alpha(theme.accent, 170));
            Ui.slot(g, tx + 1, y + 15, theme);
            g.renderFakeItem(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(TABS.get(i).icon))), tx + 2, y + 16);
        }
        int per = cols() * rows();
        for (int i = 0; i < per && page * per + i < shown.size(); i++) {
            Item it = shown.get(page * per + i);
            int sx = x + 18 + i % cols() * 18, sy = y + 56 + i / cols() * 18;
            if (it == selected) g.fill(sx - 1, sy - 1, sx + 19, sy + 19, 0xFF000000 | theme.accent);
            slot(g, sx, sy, new ItemStack(it));
        }
        String pg = (page + 1) + "/" + (Math.max(0, shown.size() - 1) / Math.max(1, per) + 1);
        g.drawString(font, pg, x + w / 4 - font.width(pg) / 2, y + h - 28, theme.muted, false);
        right(g, rightX(), y, rightW(), h);
    }

    private void right(GuiGraphics g, int x, int y, int w, int h) {
        Ui.scene(g, theme, x, y + 14, w, 38, 1, .5f);
        g.fill(x, y + 14, x + w, y + 52, 0x70000000);
        g.renderOutline(x - 1, y + 13, w + 2, 40, 0xFF000000 | theme.accent);
        if (selected == null) { Ui.wrap(g, Component.translatable("screen.akujo.compendium_hint"), x + 4, y + 66, w - 8, theme.text); return; }
        ItemStack sel = new ItemStack(selected);
        g.pose().pushPose(); g.pose().translate(x + 5, y + 17, 0); g.pose().scale(2, 2, 1); g.renderFakeItem(sel, 0, 0); g.pose().popPose();
        var name = font.split(sel.getHoverName(), w - 48);
        for (int i = 0; i < Math.min(2, name.size()); i++) g.drawString(font, name.get(i), x + 44, y + 20 + i * 10, 0xFFFFF0D0);
        g.drawString(font, font.plainSubstrByWidth(modName(mod(selected)).replace("Akujo: ", ""), w - 48), x + 44, y + 41, 0xFFB8C8E8);
        List<RecipeHolder<?>> l = list();
        int ry = y + 78;
        if (l.isEmpty()) {
            String key = "hint.akujo." + BuiltInRegistries.ITEM.getKey(selected).getPath();
            Ui.wrap(g, Component.translatable(!showUses && Language.getInstance().has(key) ? key : showUses ? "screen.akujo.no_uses" : "screen.akujo.no_recipe"), x + 4, ry + 8, w - 8, theme.text);
            return;
        }
        recipe = Math.min(recipe, l.size() - 1);
        Recipe<?> r = l.get(recipe).value();
        ItemStack out = r.getResultItem(minecraft.level.registryAccess()), station = r.getToastSymbol();
        String type = "station.akujo." + BuiltInRegistries.RECIPE_TYPE.getKey(r.getType()).getPath();
        Component st = Language.getInstance().has(type) ? Component.translatable(type) : station.getHoverName();
        g.renderFakeItem(station, x, ry - 3);
        g.drawString(font, st, x + 20, ry + 2, theme.title, !theme.light);
        if (l.size() > 1) { String n = (recipe + 1) + "/" + l.size(); g.drawString(font, n, x + w - font.width(n), ry + 2, theme.muted, false); }
        ry += 18;
        List<Ingredient> in = r.getIngredients();
        int grid = r instanceof CraftingRecipe ? 3 : Math.clamp((int) Math.ceil(Math.sqrt(in.size())), 1, 3), wide = r instanceof ShapedRecipe s ? s.getWidth() : grid;
        int gw = grid * 18, ox = x + Math.max(0, (w - gw - 54) / 2), rows = r instanceof CraftingRecipe ? 3 : (in.size() + grid - 1) / grid;
        for (int i = 0; i < (r instanceof CraftingRecipe ? 9 : in.size()); i++) {
            int cx = i % grid, cy = i / grid, k = cx < wide ? cy * wide + cx : -1;
            slot(g, ox + cx * 18, ry + cy * 18, k >= 0 && k < in.size() ? cycle(in.get(k)) : ItemStack.EMPTY);
        }
        int ay = ry + rows * 9 - 4, ax = ox + gw + 6;
        g.fill(ax, ay + 3, ax + 14, ay + 6, 0xFF000000 | theme.accent);
        for (int i = 0; i < 5; i++) g.fill(ax + 14 + i, ay + i, ax + 15 + i, ay + 9 - i, 0xFF000000 | theme.accent);
        int oy = ay - 5;
        g.fill(ax + 25, oy - 3, ax + 49, oy + 21, 0xFF000000 | theme.accent);
        slot(g, ax + 28, oy, out);
        int ny = ry + rows * 18 + 5;
        if (r instanceof AbstractCookingRecipe c) g.drawString(font, Component.translatable("screen.akujo.cooking", c.getCookingTime() / 20, String.valueOf(c.getExperience())), x + 2, ny, theme.muted, false);
        else if (r instanceof ShapelessRecipe) g.drawString(font, Component.translatable("screen.akujo.shapeless"), x + 2, ny, theme.muted, false);
    }

    private static String modName(String id) { return net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(id).map(m -> m.getMetadata().getName()).orElse(id); }

    @Override public void render(GuiGraphics g, int mx, int my, float dt) {
        super.render(g, mx, my, dt);
        for (Object[] o : hot) if (mx >= (int) o[0] && mx < (int) o[0] + 18 && my >= (int) o[1] && my < (int) o[1] + 18) { g.renderTooltip(font, (ItemStack) o[2], mx, my); return; }
        for (int i = 0; i < TABS.size(); i++) if (mx >= tabX(i) && mx < tabX(i) + 22 && my >= y() + 12 && my < y() + 36) g.renderTooltip(font, Component.translatable("tab.akujo." + TABS.get(i).id), mx, my);
    }
}
