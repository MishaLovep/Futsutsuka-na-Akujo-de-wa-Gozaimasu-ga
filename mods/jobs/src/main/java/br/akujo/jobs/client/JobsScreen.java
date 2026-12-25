package br.akujo.jobs.client;

import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import br.akujo.jobs.Job;
import br.akujo.jobs.JobData;
import br.akujo.jobs.JobPackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class JobsScreen extends Screen {
    private int W = 114, H = 124; private boolean small;
    private final Theme theme = Theme.mine();

    public JobsScreen() { super(Component.translatable("key.akujo.jobs")); }

    void refresh() { rebuildWidgets(); }
    private int x(Job j) { return width / 2 - W * 2 + j.ordinal() % 4 * W; }
    private int y(Job j) { return height / 2 - H + 10 + j.ordinal() / 4 * H; }

    @Override public boolean isPauseScreen() { return false; }

    @Override protected void init() {
        W = Math.min(114, (width - 4) / 4); H = Math.min(124, (height - 26) / 2); small = W < 114 || H < 124; // telas pequenas: a descrição vai para a dica
        for (Job j : Job.values()) {
            boolean on = AkujoJobsClient.state.active().contains(j.id());
            addRenderableWidget(new Ui.Btn(x(j) + 14, y(j) + H - 26, W - 30, 14, Component.translatable(on ? "screen.akujo.job_leave" : "screen.akujo.job_join"), theme,
                    () -> ClientPlayNetworking.send(new JobPackets.Toggle(j.id()))));
        }
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        super.renderBackground(g, mx, my, dt);
        var s = AkujoJobsClient.state;
        Ui.plate(g, Component.translatable("screen.akujo.jobs_title", s.active().size(), JobData.SLOTS), width / 2, height / 2 - H - 10, theme);
        for (Job j : Job.values()) {
            int x = x(j), y = y(j), lv = s.levels().getOrDefault(j.id(), 1);
            boolean on = s.active().contains(j.id());
            Ui.panel(g, x + 2, y + 2, W - 6, H - 6, theme);
            Ui.slot(g, x + 13, y + 11, theme);
            if (on) { g.renderOutline(x + 1, y + 1, W - 4, H - 4, 0xFFFFF0B8); g.renderOutline(x, y, W - 2, H - 2, 0xFF000000 | theme.accent); }
            g.renderFakeItem(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(j.icon))), x + 14, y + 12);
            Ui.fit(g, Component.translatable("job.akujo." + j.id()), x + 35, y + 11, W - 48, theme.title, !theme.light, 0);
            g.drawString(font, Component.translatable("screen.akujo.level", lv), x + 35, y + 21, theme.muted, false);
            Ui.bar(g, x + 14, y + 33, W - 32, 3, s.xp().getOrDefault(j.id(), 0) / (float) Job.needed(lv), 0xFF000000 | Ui.mix(j.color, 0, .5f), 0xFF000000 | j.color, theme);
            int ty = small ? y + 40 : Ui.wrap(g, Component.translatable("job.akujo." + j.id() + ".desc"), x + 13, y + 42, W - 30, theme.text);
            Ui.wrap(g, Component.translatable("job.akujo." + j.id() + ".perk"), x + 13, ty + 1, W - 30, theme.light ? 0xFF2E7A3A : 0xFF9AD8A0);
        }
    }

    @Override public void render(GuiGraphics g, int mx, int my, float dt) {
        super.render(g, mx, my, dt);
        if (small) for (Job j : Job.values()) if (mx >= x(j) && mx < x(j) + W - 4 && my >= y(j) && my < y(j) + H - 28) g.renderTooltip(font, font.split(Component.translatable("job.akujo." + j.id() + ".desc"), 170), mx, my);
    }
}
