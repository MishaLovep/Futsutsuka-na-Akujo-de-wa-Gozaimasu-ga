package br.akujo.rpg.client;

import br.akujo.core.AkujoCore;
import br.akujo.core.Clan;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import br.akujo.core.magic.Spells;
import br.akujo.rpg.RpgData;
import br.akujo.rpg.RpgPackets;
import br.akujo.rpg.Tree;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** Árvore de habilidades navegável: arraste para mover, roda do mouse para aproximar. */
public class TreeScreen extends Screen {
    private final Theme theme = Theme.mine();
    private double panX, panY;
    private float zoom = 0.85f;

    public TreeScreen() { super(Component.translatable("key.akujo.tree")); }

    /** Enquadra a árvore inteira ao abrir. */
    @Override protected void init() {
        addRenderableWidget(new Ui.Btn(width / 2 + 142, 10, 60, 18, Component.translatable("screen.akujo.sheet"), theme, () -> minecraft.setScreen(new StatusScreen()))); zoom = Math.clamp(Math.min(width, (height - 56) * 1.1f) / 520f, 0.45f, 1.2f); }

    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean mouseDragged(double x, double y, int b, double dx, double dy) { panX += dx; panY += dy; return true; }
    @Override public boolean mouseScrolled(double x, double y, double h, double v) { zoom = Math.clamp(zoom + (float) v * 0.1f, 0.45f, 1.6f); return true; }

    private int sx(int x) { return (int) (width / 2.0 + panX + x * zoom); }
    private int sy(int y) { return (int) (height / 2.0 + 14 + panY + y * zoom); }
    private int half() { return Math.max(11, Math.round(14 * zoom)); }

    private Tree.Node at(double mx, double my) {
        for (Tree.Node n : Tree.NODES.values()) if (Math.abs(mx - sx(n.x())) <= half() && Math.abs(my - sy(n.y())) <= half()) return n;
        return null;
    }

    private static boolean has(String id) { return AkujoRpgClient.state.nodes().contains(id); }
    private static boolean open(Tree.Node n) { return n.parents().isEmpty() || n.parents().stream().anyMatch(TreeScreen::has); }
    private static boolean can(Tree.Node n) { var s = AkujoRpgClient.state; return !has(n.id()) && open(n) && s.points() >= n.cost() && s.level() >= n.level(); }

    @Override public boolean mouseClicked(double x, double y, int b) {
        Tree.Node n = at(x, y);
        if (n != null && can(n)) { ClientPlayNetworking.send(new RpgPackets.Act("node", n.id())); return true; }
        return super.mouseClicked(x, y, b);
    }

    private static int color(Tree.Node n) { return n.branch() == null ? 0xC79BFF : n.branch() == Clan.GEN ? 0x7E8CB8 : n.branch().color; }

    private void line(GuiGraphics g, int x0, int y0, int x1, int y1, int w, int col) {
        g.pose().pushPose();
        g.pose().translate(x0, y0, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotation((float) Math.atan2(y1 - y0, x1 - x0)));
        g.fill(0, -w, (int) Math.hypot(x1 - x0, y1 - y0), w, col);
        g.pose().popPose();
    }

    @Override public void render(GuiGraphics g, int mx, int my, float dt) {
        Ui.scene(g, theme, 0, 0, width, height, 1, .5f);
        g.fillGradient(0, 0, width, height, 0xD0100814, 0xE8080610);
        Ui.petals(g, theme, width, height, 24, .35f);
        // Céu estrelado e leques de cor de cada clã
        java.util.Random r = new java.util.Random(7);
        for (int i = 0; i < 160; i++) {
            int x = Math.floorMod((int) (r.nextInt(width) + panX * 0.3), width), y = Math.floorMod((int) (r.nextInt(height) + panY * 0.3), height);
            int a = 60 + (int) (60 * Math.sin(System.currentTimeMillis() / 700.0 + i));
            g.fill(x, y, x + 1, y + 1, Ui.alpha(0xFFF2D0, a));
        }
        for (Clan c : Clan.values()) {
            double a = Math.PI * 2 * c.ordinal() / 5 - Math.PI / 2;
            Ui.title(g, Component.literal(c.kanji), sx((int) (Math.cos(a) * 175)), sy((int) (Math.sin(a) * 175)) - (int) (36 * zoom), 9 * zoom, Ui.alpha(c == Clan.GEN ? 0x7E8CB8 : c.color, 26));
        }
        for (Tree.Node n : Tree.NODES.values()) for (String p : n.parents()) {
            Tree.Node q = Tree.NODES.get(p);
            boolean lit = has(n.id()) && has(p);
            line(g, sx(q.x()), sy(q.y()), sx(n.x()), sy(n.y()), lit ? 2 : 1, lit ? Ui.alpha(color(n), 255) : has(p) ? Ui.alpha(color(n), 130) : 0x50808080);
        }
        int h = half();
        for (Tree.Node n : Tree.NODES.values()) {
            int x = sx(n.x()), y = sy(n.y()), col = color(n);
            boolean got = has(n.id()), can = can(n);
            if (can) { int a = 70 + (int) (50 * Math.sin(System.currentTimeMillis() / 220.0)); g.fill(x - h - 3, y - h - 3, x + h + 3, y + h + 3, Ui.alpha(col, a)); }
            Theme nt = Theme.of(n.branch());
            if (got) g.fill(x - h - 2, y - h - 2, x + h + 2, y + h + 2, 0xFFFFF0B8);
            Ui.crest(g, x - h - 3, y - h - 3, h * 2 + 6, nt);
            Ui.slot(g, x - 9, y - 9, nt);
            float s = 1;
            g.pose().pushPose();
            g.pose().translate(x - 8 * s, y - 8 * s, 0);
            g.pose().scale(s, s, 1);
            if (n.spell() != null) g.blit(AkujoCore.id("textures/spell/" + n.spell() + ".png"), 0, 0, 16, 16, 0, 0, 32, 32, 32, 32);
            else g.renderFakeItem(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(n.icon()))), 0, 0);
            g.pose().popPose();
            if (!got && !can) { g.pose().pushPose(); g.pose().translate(0, 0, 200); g.fill(x - 8, y - 8, x + 8, y + 8, 0x90100818); g.pose().popPose(); }
        }
        // Cabeçalho
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        var s = AkujoRpgClient.state;
        Ui.panel(g, width / 2 - 136, 4, 272, 44, theme);
        g.drawString(font, Component.translatable("screen.akujo.level", s.level()), width / 2 - 116, 16, theme.title, !theme.light);
        Component pts = Component.translatable("screen.akujo.points", s.points());
        g.drawString(font, pts, width / 2 + 116 - font.width(pts), 16, theme.light ? 0xFF2E7A3A : 0xFF9AF0A0, !theme.light);
        Ui.bar(g, width / 2 - 116, 31, 232, 4, s.xp() / (float) RpgData.needed(s.level()), 0xFF7A5A22, 0xFFFFE28A, theme);
        g.drawCenteredString(font, Component.translatable("screen.akujo.tree_help"), width / 2, height - 14, 0xFFD8C8B0);
        renderables(g, mx, my, dt);
        Tree.Node n = at(mx, my);
        if (n != null) g.renderComponentTooltip(font, tooltip(n), mx, my);
        g.pose().popPose();
    }

    private void renderables(GuiGraphics g, int mx, int my, float dt) { for (var c : children()) if (c instanceof net.minecraft.client.gui.components.Renderable r) r.render(g, mx, my, dt); }

    private List<Component> tooltip(Tree.Node n) {
        List<Component> t = new ArrayList<>();
        if (n.spell() != null) {
            t.add(Spells.get(n.spell()).display());
            t.add(Spells.get(n.spell()).description().copy().withColor(0xC8BBA0));
            t.add(Component.translatable("tooltip.akujo.cost", Spells.get(n.spell()).cost).withColor(0x7FC8E8));
        } else {
            t.add(Component.translatable("node.akujo." + n.id()).withColor(color(n)));
            boolean mul = n.op() != AttributeModifier.Operation.ADD_VALUE;
            String v = mul ? Math.round(n.amount() * 100) + "%" : n.amount() == Math.rint(n.amount()) ? String.valueOf((int) n.amount()) : String.valueOf(n.amount());
            t.add(Component.literal("+" + v + " ").append(Component.translatable(n.attr().value().getDescriptionId())).withColor(0x9AF0A0));
        }
        var s = AkujoRpgClient.state;
        if (has(n.id())) t.add(Component.translatable("screen.akujo.unlocked").withColor(0xFFF0B8));
        else {
            t.add(Component.translatable("screen.akujo.node_cost", n.cost()).withColor(s.points() >= n.cost() ? 0xF3E7CC : 0xE07070));
            t.add(Component.translatable("screen.akujo.node_level", n.level()).withColor(s.level() >= n.level() ? 0xF3E7CC : 0xE07070));
            if (!open(n)) t.add(Component.translatable("screen.akujo.node_parent").withColor(0xE07070));
        }
        return t;
    }
}
