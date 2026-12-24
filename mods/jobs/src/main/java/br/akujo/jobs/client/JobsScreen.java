package br.akujo.jobs.client;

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
    private static final int W = 112, H = 122;

    public JobsScreen() { super(Component.translatable("key.akujo.jobs")); }

    void refresh() { rebuildWidgets(); }
    private int x(Job j) { return width / 2 - W * 2 + j.ordinal() % 4 * W; }
    private int y(Job j) { return height / 2 - H + 12 + j.ordinal() / 4 * H; }

    @Override public boolean isPauseScreen() { return false; }

    @Override protected void init() {
        for (Job j : Job.values()) {
            boolean on = AkujoJobsClient.state.active().contains(j.id());
            addRenderableWidget(new Ui.Btn(x(j) + 12, y(j) + H - 26, W - 28, 14, Component.translatable(on ? "screen.akujo.job_leave" : "screen.akujo.job_join"), on ? 0x7A2020 : j.color,
                    () -> ClientPlayNetworking.send(new JobPackets.Toggle(j.id()))));
        }
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        super.renderBackground(g, mx, my, dt);
        var s = AkujoJobsClient.state;
        Ui.title(g, Component.translatable("screen.akujo.jobs_title", s.active().size(), JobData.SLOTS), width / 2, height / 2 - H - 4, 1.2f, Ui.GOLD);
        for (Job j : Job.values()) {
            int x = x(j), y = y(j), lv = s.levels().getOrDefault(j.id(), 1);
            boolean on = s.active().contains(j.id());
            Ui.panel(g, x + 2, y + 2, W - 8, H - 8, j.color);
            if (on) g.renderOutline(x + 1, y + 1, W - 6, H - 6, 0xFFFFF0B8);
            g.renderFakeItem(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(j.icon))), x + 14, y + 10);
            g.drawString(font, Component.translatable("job.akujo." + j.id()), x + 34, y + 9, 0xFFFFE9B8);
            g.drawString(font, Component.translatable("screen.akujo.level", lv), x + 34, y + 20, Ui.MUTED);
            Ui.bar(g, x + 14, y + 33, W - 32, 3, s.xp().getOrDefault(j.id(), 0) / (float) Job.needed(lv), 0xFF000000 | Ui.mix(j.color, 0, .5f), 0xFF000000 | j.color);
            int ty = Ui.wrap(g, Component.translatable("job.akujo." + j.id() + ".desc"), x + 12, y + 41, W - 28, Ui.CREAM);
            Ui.wrap(g, Component.translatable("job.akujo." + j.id() + ".perk"), x + 12, ty + 1, W - 28, 0xFF9AD8A0);
        }
    }
}
