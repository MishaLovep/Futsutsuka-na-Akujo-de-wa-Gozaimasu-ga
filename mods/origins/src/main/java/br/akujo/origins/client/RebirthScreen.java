package br.akujo.origins.client;

import br.akujo.core.Clan;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import br.akujo.origins.AkujoOrigins;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** A história do renascimento, contada em cenas, até a certidão de nascimento no novo mundo. */
public class RebirthScreen extends Screen {
    private static final int SCENES = 4, WHEEL = 4, CHILDHOOD = 5, PAPER = 6;
    private final AkujoOrigins.Story s;
    private final Clan clan;
    private final Theme theme;
    private int page;
    private long since = System.currentTimeMillis();
    private int lastTick = -1;

    public RebirthScreen(AkujoOrigins.Story s) { super(Component.empty()); this.s = s; clan = Clan.byId(s.clan()); theme = Theme.of(clan); }

    private void go(int p) { page = p; since = System.currentTimeMillis(); lastTick = -1; rebuildWidgets(); }
    private float age() { return (System.currentTimeMillis() - since) / 1000f; }

    @Override protected void init() {
        if (page < PAPER) addRenderableWidget(new Ui.Btn(width - 78, height - 26, 68, 16, Component.translatable("screen.akujo.skip"), Theme.COURT, () -> go(PAPER)));
        else addRenderableWidget(new Ui.Btn(width / 2 - 70, height / 2 + 82, 140, 20, Component.translatable("screen.akujo.wake"), theme, this::onClose));
    }

    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean shouldCloseOnEsc() { return page == PAPER; }
    @Override public void onClose() { ClientPlayNetworking.send(new AkujoOrigins.Awake()); super.onClose(); }

    @Override public boolean mouseClicked(double x, double y, int b) {
        if (super.mouseClicked(x, y, b)) return true;
        if (page < PAPER && age() > (page == WHEEL ? 5.4f : .8f)) go(page + 1);
        return true;
    }

    private void art(GuiGraphics g, String n, float a) {
        float k = Math.max(width / 384f, height / 216f) * (1 + .065f * (1-(float)Math.exp(-age()*.29f)));
        int w = (int) (384 * k), h = (int) (216 * k);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.setColor(1, 1, 1, a);
        g.blit(ResourceLocation.fromNamespaceAndPath("akujo_origins", "textures/gui/story/" + n + ".png"), (width - w) / 2, (height - h) / (n.equals("goddess") ? 5 : 2), w, h, 0, 0, 384, 216, 384, 216);
        g.setColor(1, 1, 1, 1);
    }

    private static String picture(int i) {
        return i==2 ? "goddess" : "scene_"+i;
    }

    private void atmosphere(GuiGraphics g, float t, float a) {
        if (page==0) {
            for (int i=0;i<120;i++) {
                int y=(int)((i*87+t*(130+i%7*12))%(height+12))-10;
                int x=Math.floorMod(i*167-y/3,width);
                for(int k=0;k<3;k++) g.fill(x-k,y+3*k,x-k+1,y+3*k+3,Ui.alpha(0xC6DEFF,(int)(a*45)));
            }
        } else {
            Ui.petals(g,Theme.COURT,width,height,16,.36f*a);
            for(int i=0;i<60;i++) {
                float q=(i*.618034f+t*(.036f+.008f*(i%5)))%1;
                int x=(int)(width*(i*.3927f%1)+Mth.sin(q*7+i)*12);
                int y=(int)((1-q)*height);
                int alpha=(int)(a*200*Mth.sin(q*Mth.PI));
                g.fill(x-1,y-1,x+2,y+2,Ui.alpha(0xFF7E47,alpha/4));
                g.fill(x,y,x+1,y+1,Ui.alpha(0xFFEAA7,alpha));
            }
        }
    }

    private void words(GuiGraphics g, Component c) {
        float t=age();
        int a=(int)(255*Mth.clamp((t-.32f)/.78f,0,1));
        if (a<5) return;
        var lines=font.split(c, Math.min(392,width-48));
        int y=height-33-lines.size()*12;
        g.fillGradient(0, y-42,width,height,0,0xF5090516);
        g.fillGradient(0, y-18,width,height,0,0xBF090516);
        int center=width/2;
        g.fill(center-52,y-11,center+52,y-10,Ui.alpha(0xE3AB6A,a*2/3));
        g.fill(center-2,y-13,center+2,y-8,Ui.alpha(0xFFE2AA,a));
        for (var line:lines) {
            g.drawString(font,line,(width-font.width(line))/2,y,0xFFF4E8 | a<<24,true);
            y+=12;
        }
        if (t>1.6f && page<PAPER) {
            Component n=Component.translatable("screen.akujo.click");
            g.drawString(font,n,(width-font.width(n))/2,height-17,0xFAD7B6 | (int)(164+65*Mth.sin(t*3))<<24,true);
        }
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        g.fill(0, 0, width, height, 0xFF050308);
        float t = age(), in = Mth.clamp(t / 1.1f, 0, 1);
        if (page < SCENES) {
            if (page>0 && in<1) art(g,picture(page-1),1);
            art(g,picture(page),in*in*(3-2*in));
            atmosphere(g,t,in);
            words(g,Component.translatable("story.akujo."+page));
        }
        else if (page == WHEEL) wheel(g, t);
        else if (page == CHILDHOOD) {
            Ui.scene(g, theme, 0, 0, width, height, in, .5f);
            Ui.petals(g, theme, width, height, 40, .8f);
            words(g, Component.translatable("story.akujo.child_" + s.rank(), Component.translatable("clan.akujo." + clan.id)));
        } else paper(g, in);
    }

    /** Cinco lanternas giram e uma se acende: o clã sorteado. */
    private void wheel(GuiGraphics g, float t) {
        art(g, "scene_3", .55f);
        float done = Mth.clamp(t / 4.6f, 0, 1), turn = (1 - (1 - done) * (1 - done) * (1 - done)) * 4; // desacelera até parar no clã
        double base = -Math.PI / 2 - clan.ordinal() * Math.PI * 2 / 5 + (turn - 4) * Math.PI * 2;
        int cx = width / 2, cy = height / 2 - 24, tick = (int) (turn * 5);
        if (tick != lastTick && done < 1) { lastTick = tick; minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME.value(), .7f + done * .7f)); }
        if (done >= 1 && lastTick != 999) { lastTick = 999; minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BELL_BLOCK, .8f)); }
        if (done >= 1) { float k = Mth.clamp((t - 4.6f) / .8f, 0, 1); Ui.scene(g, theme, 0, 0, width, height, k * .8f, .5f); Ui.petals(g, theme, width, height, 50, k); }
        for (Clan c : Clan.values()) {
            double a = base + c.ordinal() * Math.PI * 2 / 5;
            boolean win = c == clan && done >= 1;
            int size = win ? 74 + (int) (4 * Mth.sin(t * 3)) : 42, x = cx + (int) (Math.cos(a) * 78), y = cy + (int) (Math.sin(a) * 62);
            g.setColor(1, 1, 1, done >= 1 && !win ? .35f : 1);
            Ui.crest(g, x - size / 2, y - size / 2, size, Theme.of(c));
            g.setColor(1, 1, 1, 1);
        }
        words(g, done < 1 ? Component.translatable("story.akujo.wheel") : Component.translatable("story.akujo.chosen", Component.translatable("clan.akujo." + clan.id), Component.translatable("element.akujo." + clan.id)));
    }

    private void paper(GuiGraphics g, float in) {
        Ui.scene(g, theme, 0, 0, width, height, 1, .5f);
        Ui.petals(g, theme, width, height, 40, .9f);
        int w = 330, h = 196, x = (width - w) / 2, y = height / 2 - h / 2 - 24;
        Ui.panel(g, x, y, w, h, theme);
        Ui.plate(g, Component.translatable("screen.akujo.birth"), width / 2, y - 8, theme);
        Ui.crest(g, x + w - 76, y + 18, 58, theme);
        Ui.title(g, Component.literal(clan.kanji), x + w - 47, y + 84, 2.6f, Ui.alpha(theme.accent, 255), !theme.light);
        int c1 = x + 18, yy = y + 20;
        g.drawString(font, minecraft.player.getGameProfile().getName(), c1, yy, theme.title, !theme.light);
        g.drawString(font, Component.translatable("screen.akujo.of_clan", Component.translatable("clan.akujo." + clan.id), Component.translatable("element.akujo." + clan.id)), c1, yy + 13, theme.text, false);
        g.drawString(font, Component.translatable("rank.akujo." + s.rank()), c1, yy + 26, theme.title, !theme.light);
        yy = Ui.wrap(g, Component.translatable("rank.akujo." + s.rank() + ".desc"), c1, yy + 39, 222, theme.muted) + 6;
        g.fill(c1, yy, x + w - 18, yy + 1, Ui.alpha(theme.accent, 150)); yy += 7;
        g.drawString(font, Component.translatable("screen.akujo.family"), c1, yy, theme.title, !theme.light); yy += 13;
        int i = 0;
        for (String k : s.kin()) { String[] q = k.split(":"); g.drawString(font, Component.translatable("kin.akujo." + q[0]).append(": ").append(q[1]), c1 + (i % 2) * 146, yy + i / 2 * 12, theme.text, false); i++; }
    }
}
