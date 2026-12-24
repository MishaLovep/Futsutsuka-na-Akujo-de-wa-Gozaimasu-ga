package br.akujo.rpg.client;

import br.akujo.core.client.AkujoCoreClient;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import br.akujo.rpg.RpgData;
import br.akujo.rpg.RpgPackets;
import br.akujo.rpg.Stat;
import br.akujo.rpg.Vocation;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

/** Ficha: retrato, posição social, atributos e vocação. */
public class StatusScreen extends Screen {
    public record Standing(Component rank, Component birth, float progress, String renown) {}
    /** Preenchido pelo mod Renascer, quando presente. */
    public static Supplier<Standing> standing = () -> null;

    private final Theme theme = Theme.mine();
    private RpgPackets.State shown;

    public StatusScreen() { super(Component.translatable("screen.akujo.sheet")); }

    private int x() { return width / 2 - 200; }
    private int y() { return height / 2 - 104; }

    @Override protected void init() {
        shown = AkujoRpgClient.state;
        addRenderableWidget(new Ui.Btn(width / 2 + 128, y() - 14, 72, 16, Component.translatable("screen.akujo.to_tree"), theme, () -> minecraft.setScreen(new TreeScreen())));
        for (Stat s : Stat.values()) addRenderableWidget(new Ui.Btn(x() + 266, y() + 33 + s.ordinal() * 20, 16, 16, Component.literal("+"), theme,
                () -> ClientPlayNetworking.send(new RpgPackets.Act("stat", s.id()))).off(shown.free() < 1 || shown.stat(s) >= Stat.CAP));
        if (shown.vocation().isEmpty()) for (Vocation v : Vocation.values())
            addRenderableWidget(new Ui.Btn(x() + 114 + v.ordinal() * 55, y() + 158, 52, 34, Component.translatable("vocation.akujo." + v.id()), theme,
                    () -> ClientPlayNetworking.send(new RpgPackets.Act("vocation", v.id()))).off(shown.level() < Vocation.LEVEL));
    }

    @Override public void tick() { if (shown != AkujoRpgClient.state) rebuildWidgets(); }
    @Override public boolean isPauseScreen() { return false; }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        super.renderBackground(g, mx, my, dt);
        int x = x(), y = y();
        var s = AkujoRpgClient.state;
        Ui.petals(g, theme, width, height, 20, .5f);
        Ui.panel(g, x, y, 400, 208, theme);
        Ui.plate(g, title, width / 2, y - 14, theme);
        // Retrato
        int px = x + 14, py = y + 14, pw = 88, ph = 118;
        g.fill(px - 2, py - 2, px + pw + 2, py + ph + 2, 0xFF000000 | theme.accent);
        Ui.scene(g, theme, px, py, pw, ph, 1, .3f);
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, px, py, px + pw, py + ph, 46, .06f, mx, my, minecraft.player);
        Ui.crest(g, px - 7, py - 7, 24, theme);
        Component name = minecraft.player.getName();
        g.drawString(font, name, px, py + ph + 7, theme.title, !theme.light);
        g.drawString(font, Component.translatable("screen.akujo.level", s.level()), px, py + ph + 18, theme.text, false);
        Ui.bar(g, px + 2, py + ph + 32, pw - 4, 4, s.xp() / (float) RpgData.needed(s.level()), 0xFF7A5A22, 0xFFFFE28A, theme);
        Standing st = standing.get();
        if (st != null) {
            g.drawString(font, st.rank(), px, py + ph + 42, theme.title, !theme.light);
            Ui.bar(g, px + 2, py + ph + 56, pw - 4, 4, st.progress(), 0xFF8A2F55, 0xFFFFB0CC, theme);
        }
        // Atributos
        g.drawString(font, Component.translatable("screen.akujo.stats"), x + 114, y + 17, theme.title, !theme.light);
        Component f = Component.translatable("screen.akujo.free", s.free());
        g.drawString(font, f, x + 282 - font.width(f), y + 17, s.free() > 0 ? theme.light ? 0xFF2E7A3A : 0xFF9AF0A0 : theme.muted, false);
        for (Stat k : Stat.values()) {
            int ry = y + 33 + k.ordinal() * 20;
            Ui.slot(g, x + 113, ry - 1, theme);
            g.renderFakeItem(icon(k.icon), x + 114, ry);
            g.drawString(font, Component.translatable("stat.akujo." + k.id()), x + 136, ry, theme.text, false);
            Ui.bar(g, x + 138, ry + 11, 96, 3, s.stat(k) / (float) Stat.CAP, Ui.mix(0x302028, theme.accent, .6f), theme.accent, theme);
            g.drawString(font, "" + s.stat(k), x + 242, ry + 4, theme.title, false);
        }
        // Resumo à direita
        int sx = x + 296, sy = y + 17;
        g.drawString(font, Component.translatable("screen.akujo.sums"), sx, sy, theme.title, !theme.light);
        for (Stat k : Stat.values()) for (Stat.Bonus b : k.bonuses) {
            sy += 11;
            double v = b.per() * s.stat(k);
            boolean mul = b.op() != net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE;
            String n = "+" + (mul ? String.format("%.0f%%", v * 100) : String.format("%.1f", v));
            g.drawString(font, n, sx, sy, v > 0 ? theme.text : theme.muted, false);
            g.drawString(font, font.plainSubstrByWidth(Component.translatable("stat.akujo." + k.id() + "." + k.bonuses.indexOf(b)).getString(), 62), sx + 34, sy, theme.muted, false);
        }
        // Vocação
        g.fill(x + 112, y + 138, x + 388, y + 139, Ui.alpha(theme.accent, 150));
        Vocation v = Vocation.byId(s.vocation());
        if (v == null) g.drawString(font, Component.translatable(s.level() < Vocation.LEVEL ? "screen.akujo.vocation_wait" : "screen.akujo.vocation_pick", Vocation.LEVEL), x + 114, y + 145, theme.title, !theme.light);
        else {
            Ui.slot(g, x + 114, y + 146, theme);
            g.renderFakeItem(icon(v.icon), x + 115, y + 147);
            g.drawString(font, Component.translatable("vocation.akujo." + v.id()), x + 137, y + 146, theme.title, !theme.light);
            g.drawString(font, Component.translatable("vocation.akujo." + v.id() + ".art"), x + 137, y + 157, theme.text, false);
            Ui.wrap(g, Component.translatable("vocation.akujo." + v.id() + ".desc"), x + 114, y + 170, 274, theme.muted);
        }
    }

    @Override public void render(GuiGraphics g, int mx, int my, float dt) {
        super.render(g, mx, my, dt);
        int x = x(), y = y();
        for (Stat k : Stat.values()) if (mx >= x + 112 && mx < x + 262 && my >= y + 31 + k.ordinal() * 20 && my < y + 51 + k.ordinal() * 20)
            g.renderTooltip(font, font.split(Component.translatable("stat.akujo." + k.id() + ".desc"), 180), mx, my);
        if (AkujoRpgClient.state.vocation().isEmpty()) for (Vocation v : Vocation.values()) if (mx >= x + 114 + v.ordinal() * 55 && mx < x + 166 + v.ordinal() * 55 && my >= y + 158 && my < y + 192)
            g.renderTooltip(font, font.split(Component.translatable("vocation.akujo." + v.id() + ".art").append("\n").append(Component.translatable("vocation.akujo." + v.id() + ".desc")), 200), mx, my);
        Standing st = standing.get();
        if (st != null && mx >= x + 12 && mx < x + 104 && my >= y + 170 && my < y + 200) g.renderComponentTooltip(font, java.util.List.of(st.rank(), st.birth(), Component.translatable("screen.akujo.renown", st.renown())), mx, my);
    }

    static ItemStack icon(String i) { return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(i))); }
}
