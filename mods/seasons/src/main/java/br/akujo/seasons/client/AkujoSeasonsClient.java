package br.akujo.seasons.client;

import br.akujo.core.Clan;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import br.akujo.realm.Realm;
import br.akujo.seasons.AkujoSeasons;
import br.akujo.seasons.Season;
import br.akujo.seasons.Sky;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashMap;
import java.util.Map;

public class AkujoSeasonsClient implements ClientModInitializer {
    static Sky sky = Sky.CLEAR;
    static Realm realm;
    /** Vento que arrasta as partículas. */
    static double wind;
    /** De 0 a 1: quanto a névoa do fenômeno já tomou conta. */
    public static float haze;
    /** Cor da estação sobre a grama; muda com a estação. */
    public static Season tint = null;

    private static String shownBiome = "", candidate = "";
    private static int stable;
    private static long bannerSince;
    private static Component bannerName = Component.empty();
    private static Theme bannerTheme = Theme.COURT;
    private static final Map<String, Long> SEEN = new HashMap<>();

    static Clan region(double x, double z) {
        Minecraft mc = Minecraft.getInstance();
        return realm == null || mc.level == null || mc.level.dimension() != Level.OVERWORLD ? null : realm.clanAt(x, z);
    }
    static Clan here() { var p = Minecraft.getInstance().player; return p == null ? null : region(p.getX(), p.getZ()); }

    @Override public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(AkujoSeasons.State.TYPE, (s, c) -> { sky = Sky.values()[s.sky()]; if (s.realm() == 0) realm = null; else if (realm == null || realm.key != s.realm()) realm = new Realm(s.realm()); });
        ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> { realm = null; sky = Sky.CLEAR; shownBiome = candidate = ""; SEEN.clear(); tint = null; wind = haze = 0; bannerSince = 0; Aurora.clear(); });
        Map<String, DriftParticle.Style> st = Map.of(
                "ginkgo_leaf", new DriftParticle.Style(.11f, .032f, .022f, .12f, false, 160), "maple_leaf", new DriftParticle.Style(.12f, .036f, .026f, .14f, false, 160),
                "plum_petal", new DriftParticle.Style(.07f, .022f, .024f, .1f, false, 180), "wisteria_petal", new DriftParticle.Style(.07f, .024f, .016f, .08f, false, 170),
                "ember", new DriftParticle.Style(.045f, -.03f, .02f, 0, true, 90), "ash", new DriftParticle.Style(.05f, .014f, .012f, .05f, false, 160),
                "firefly", new DriftParticle.Style(.05f, 0, .028f, 0, true, 140), "frost", new DriftParticle.Style(.06f, .02f, .014f, .06f, true, 150),
                "gold_mote", new DriftParticle.Style(.05f, .004f, .02f, .03f, true, 120), "book_page", new DriftParticle.Style(.1f, .02f, .03f, .1f, false, 160));
        AkujoSeasons.PARTICLES.forEach((n, t) -> ParticleFactoryRegistry.getInstance().register(t, set -> new DriftParticle.Provider(set, st.get(n))));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> { if (mc.level != null && mc.player != null && !mc.isPaused()) tick(mc); });
        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_TRANSLUCENT.register(Aurora::render);
        HudRenderCallback.EVENT.register((g, dt) -> hud(g));
    }

    private static void tick(Minecraft mc) {
        ClientLevel l = mc.level;
        boolean over = l.dimension() == Level.OVERWORLD;
        Season s = Season.of(l);
        if (over && s != tint) { boolean first = tint == null; tint = s; if (!first) mc.levelRenderer.allChanged(); }
        Clan c = here();
        boolean storm = sky == Sky.STORM || sky == Sky.SNOW && c == Clan.GEN || sky == Sky.WONDER && (c == Clan.KOU || c == Clan.SHU);
        wind += ((storm ? .09 : .012) * (1 + .5 * Mth.sin(l.getGameTime() * .011f)) - wind) * .05;
        float want = !over ? 0 : sky == Sky.WONDER && c == Clan.RAN ? .8f : sky == Sky.WONDER && c == Clan.SHU ? .6f : sky == Sky.SNOW && c == Clan.GEN ? 1 : sky == Sky.STORM ? .76f : sky == Sky.SNOW ? .48f : sky.wet() ? .28f : 0;
        haze += (want - haze) * .02f;
        if (over) { // recado para o shader próprio
            br.akujo.core.client.ShaderState.color(0, c == null ? 0xFFFFFF : switch (c) { case KOU -> 0xF0B84A; case SHU -> 0xE0503A; case KIN -> 0xF0DCC0; case RAN -> 0x6A90E8; case GEN -> 0x8AB4E8; }, c == null ? 0 : c == Clan.KIN ? .45f : .62f);
            br.akujo.core.client.ShaderState.color(4, switch (s) { case SPRING -> 0xFFDCE4; case SUMMER -> 0xF4FFD8; case AUTUMN -> 0xFFD8A0; case WINTER -> 0xD0E4FF; }, .5f);
            { // cada clima tem a cor da terra onde cai
                int k = c == null ? 5 : c.ordinal(); float wet = l.getRainLevel(1); boolean snow = sky == Sky.SNOW || c == Clan.GEN && sky.wet() && l.getBiome(mc.player.blockPosition()).value().coldEnoughToSnow(mc.player.blockPosition());
                int[] tone = switch (sky) { case SNOW -> new int[]{0xF4ECDC, 0xE8D4D0, 0xF0EEE8, 0xD0E0FF, 0xCCE0FF, 0xDCE6F4}; case STORM -> new int[]{0xA89058, 0x9A4A34, 0xA09478, 0x4C6898, 0x6880A8, 0x6C7888};
                    case RAIN -> new int[]{0xD8BE80, 0xC87450, 0xD0C09C, 0x7CA4DC, 0xA8C0E0, 0x98A8B8}; case WONDER -> new int[]{0xFFCE68, 0xFF7440, 0xFFC4DC, 0xB4DCE8, 0x90E8D4, 0xFFE4C8}; default -> new int[]{0xFFF0C8, 0xFFD0B0, 0xFFF4E0, 0xC8E0FF, 0xD0E4FF, 0xFFFFFF}; };
                br.akujo.core.client.ShaderState.color(16, tone[k], sky == Sky.CLEAR ? .22f : sky == Sky.WONDER ? .5f : Math.max(.22f, wet * (sky == Sky.STORM ? .85f : .7f)));
                br.akujo.core.client.ShaderState.set(20, snow ? 0 : wet); br.akujo.core.client.ShaderState.set(21, snow ? wet : 0); br.akujo.core.client.ShaderState.set(22, sky == Sky.STORM ? wet : 0);
            }
            br.akujo.core.client.ShaderState.set(8, l.getRainLevel(1)); br.akujo.core.client.ShaderState.set(9, haze); br.akujo.core.client.ShaderState.set(10, sky == Sky.WONDER ? 1 : 0); br.akujo.core.client.ShaderState.set(12, 0); br.akujo.core.client.ShaderState.set(13, 0);
        }
        long day = l.getDayTime() % 24000;
        Aurora.tick(over && sky == Sky.WONDER && c == Clan.GEN && day > 13000 && day < 23200);
        if (over) ambient(mc, l, s, c);
        if (mc.player.tickCount % 10 == 0) banner(mc, l);
    }

    // ---------- Partículas de ambiente

    private static void ambient(Minecraft mc, ClientLevel l, Season s, Clan c) {
        RandomSource r = l.random;
        BlockPos at = mc.gameRenderer.getMainCamera().getBlockPosition();
        if (l.canSeeSky(at) || l.getHeight(Heightmap.Types.MOTION_BLOCKING, at.getX(), at.getZ()) - at.getY() < 14) {
            boolean night = l.getDayTime() % 24000 > 12800, wonder = sky == Sky.WONDER;
            if (sky == Sky.STORM || sky == Sky.SNOW || sky.wet() && r.nextInt(5)!=0) return;
            int n = switch (mc.options.particles().get()) { case ALL -> 3; case DECREASED -> 1; case MINIMAL -> 0; };
            for (int i = 0; i < n; i++) {
                String k = pick(r, s, c, night, wonder);
                if (k == null) continue;
                boolean up = k.equals("ember") || k.equals("firefly") || k.equals("gold_mote");
                BlockPos p = at.offset(r.nextInt(37) - 18, up ? r.nextInt(9) - 4 : r.nextInt(14) + 1, r.nextInt(37) - 18);
                if (!l.getBlockState(p).isAir() || l.getBrightness(LightLayer.SKY, p) < 9) continue;
                l.addParticle(AkujoSeasons.PARTICLES.get(k), p.getX() + r.nextDouble(), p.getY() + r.nextDouble(), p.getZ() + r.nextDouble(), 0, 0, 0);
            }
        }
    }

    private static String pick(RandomSource r, Season s, Clan c, boolean night, boolean wonder) {
        int d = r.nextInt(100);
        if (c == null) return s == Season.SPRING && d < 34 ? "plum_petal" : s == Season.SUMMER && night && d < 26 ? "firefly" : s == Season.AUTUMN && d < 26 ? r.nextBoolean() ? "maple_leaf" : "ginkgo_leaf" : s == Season.WINTER && d < 14 ? "frost" : null;
        return switch (c) {
            case KOU -> wonder ? d < 70 ? "gold_mote" : "ginkgo_leaf" : d < (s == Season.AUTUMN ? 46 : 14) ? "ginkgo_leaf" : night ? d > 80 ? "firefly" : null : d > 88 ? "gold_mote" : null;
            case SHU -> wonder ? d < 55 ? "ember" : "ash" : d < 26 ? "ember" : d < 48 ? "ash" : d < (s == Season.AUTUMN ? 82 : 58) ? "maple_leaf" : null;
            case KIN -> wonder ? d < 84 ? "plum_petal" : "gold_mote" : d < (s == Season.SPRING ? 52 : 20) ? "plum_petal" : d > 93 ? "gold_mote" : null;
            case RAN -> wonder ? d < 60 ? "wisteria_petal" : d < 74 ? "book_page" : night ? "firefly" : null : d < (s == Season.SPRING ? 48 : 22) ? "wisteria_petal" : night && d > 62 ? "firefly" : null;
            case GEN -> wonder ? d < 60 ? "frost" : null : d < (s == Season.WINTER ? 50 : 22) ? "frost" : null;
        };
    }

    // ---------- Barra de bioma

    private static void banner(Minecraft mc, ClientLevel l) {
        String b = l.getBiome(mc.player.blockPosition()).unwrapKey().map(k -> k.location().toString()).orElse("");
        if (!b.equals(candidate)) { candidate = b; stable = 0; return; }
        if (++stable < 3 || b.equals(shownBiome) || b.isEmpty() || b.endsWith("river") || mc.screen != null) return;
        shownBiome = b;
        long now = System.currentTimeMillis();
        if (now - SEEN.getOrDefault(b, 0L) < 45000) return;
        SEEN.put(b, now);
        ResourceLocation id = ResourceLocation.parse(b);
        bannerName = Component.translatable("biome." + id.getNamespace() + "." + id.getPath());
        Clan c = id.getNamespace().equals("akujo_realm") ? Clan.byId(id.getPath()) : null;
        var bio = l.getBiome(mc.player.blockPosition());
        bannerTheme = id.getNamespace().equals("akujo_realm") ? Theme.of(c) : bio.value().getBaseTemperature() < .2f || l.dimension() == Level.END ? Theme.GEN : bio.value().getBaseTemperature() > 1.2f ? Theme.SHU
                : bio.is(net.minecraft.tags.BiomeTags.IS_FOREST) || bio.is(net.minecraft.tags.BiomeTags.IS_JUNGLE) || bio.is(net.minecraft.tags.BiomeTags.IS_OCEAN) ? Theme.RAN : bio.is(net.minecraft.tags.BiomeTags.IS_MOUNTAIN) ? Theme.KIN : Theme.KOU;
        bannerSince = now;
    }

    private static void hud(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || mc.level == null) return;
        long age = System.currentTimeMillis() - bannerSince;
        if (age < 4600 && mc.screen == null && Ui.topUsed == 0) drawBanner(g, mc, age);
        if (mc.level.dimension() == Level.OVERWORLD && !mc.getDebugOverlay().showDebugScreen() && (mc.screen == null || mc.screen instanceof net.minecraft.client.gui.screens.ChatScreen)) calendar(g, mc);
    }

    /** Pergaminho que se desenrola com a paisagem da região. */
    private static void drawBanner(GuiGraphics g, Minecraft mc, long age) {
        float open = Mth.clamp(Math.min(age / 520f, (4600 - age) / 420f), 0, 1);
        open = 1 - (1 - open) * (1 - open) * (1 - open);
        Theme t = bannerTheme;
        boolean over = mc.level.dimension() == Level.OVERWORLD;
        Component sub = over ? Season.of(mc.level).display().copy().append(Component.literal("  ·  ").withColor(0xFFC8B8A8)).append(AkujoSeasons.name(sky, here())) : Component.translatable("banner.akujo.beyond");
        int full = Math.max(mc.font.width(bannerName) * 3 / 2, mc.font.width(sub)) + 96, w = Math.max(16, (int) (full * open)), h = 40, cx = g.guiWidth() / 2, x = cx - w / 2, y = 20 + Ui.topUsed;
        g.enableScissor(x, y - 6, x + w, y + h + 8);
        Ui.scene(g, t, cx - full / 2, y, full, h, 1, .5f);
        Ui.petals(g, t, g.guiWidth(), y + h, 26, .8f);
        g.fillGradient(cx - full / 2, y, cx + full / 2, y + h, 0x70000000, 0xB0000000);
        g.fill(x, y, x + w, y + 1, 0xFF000000 | t.accent); g.fill(x, y + 2, x + w, y + 3, Ui.alpha(t.accent, 120));
        g.fill(x, y + h - 1, x + w, y + h, 0xFF000000 | t.accent); g.fill(x, y + h - 3, x + w, y + h - 2, Ui.alpha(t.accent, 120));
        Ui.title(g, bannerName, cx, y + 8, 1.5f, 0xFFFFF4DC);
        g.drawCenteredString(mc.font, sub, cx, y + 25, 0xFFE8DCC8);
        g.disableScissor();
        for (int s = -1; s <= 1; s += 2) { // rolos
            int rx = s < 0 ? x - 5 : x + w - 1;
            g.fill(rx, y - 5, rx + 6, y + h + 5, 0xFF2A1410); g.fill(rx + 1, y - 4, rx + 5, y + h + 4, 0xFF000000 | Ui.mix(t.accent, 0x5A2418, .5f)); g.fill(rx + 2, y - 4, rx + 3, y + h + 4, 0x70FFFFFF);
            g.fill(rx - 1, y - 7, rx + 7, y - 4, 0xFFE0B050); g.fill(rx - 1, y + h + 4, rx + 7, y + h + 7, 0xFFE0B050);
        }
        Ui.crest(g, cx - 14, y + h - 9, 28, t);
    }

    private static void calendar(GuiGraphics g, Minecraft mc) {
        if (Ui.topUsed > 0 && g.guiWidth() < 500) return; // na luta, em tela estreita, o lugar é do chefe e do Qi
        Theme t = Theme.mine();
        Season s = Season.of(mc.level);
        Component a = Component.translatable("hud.akujo.date", s.display(), Season.date(mc.level)), b = AkujoSeasons.name(sky, here());
        int time = (int) ((mc.level.getDayTime() + 6000) % 24000), hh = time / 1000, mm = time % 1000 * 6 / 100;
        String clock = String.format("%02d:%d0", hh, mm / 10);
        int w = Math.max(mc.font.width(a) + 10 + mc.font.width(clock), mc.font.width(b)) + 32;
        // Em telas estreitas a barra do chefe chega até aqui: o painel desce
        int down = 5 + w > g.guiWidth() / 2 - 145 ? Ui.topUsed : 0;
        g.pose().pushPose(); g.pose().translate(0, down, 0);
        g.fillGradient(5, 5, 5+w, 31, 0xD034172C, 0xCA170E22);
        g.fill(7, 5, 5+w, 6, 0xBBDDA869);
        g.fill(7, 30, 5+w, 31, 0xBB986249);
        g.fill(5, 5, 7, 31, 0xFF000000 | t.accent);
        g.blit(AkujoSeasons.id("textures/gui/season_" + s.id() + ".png"), 10, 10, 0, 0, 16, 16, 16, 16);
        g.drawString(mc.font, a, 30, 9, 0xFFFFF0DC);
        g.drawString(mc.font, b, 30, 20, 0xFFC8BCB0);
        g.drawString(mc.font, clock, 1 + w - mc.font.width(clock), 9, 0xFFE8D8A0);
        g.pose().popPose();
    }

    /** Cor da grama e da folhagem conforme a estação. */
    public static int season(int rgb, boolean leaves) {
        if (tint == null) return rgb;
        return switch (tint) {
            case SPRING -> Ui.mix(rgb, 0x9ADA6A, .14f); case SUMMER -> Ui.mix(rgb, 0x5AAE3A, .16f);
            case AUTUMN -> Ui.mix(rgb, leaves ? 0xD8742A : 0xC89A48, leaves ? .5f : .34f); case WINTER -> Ui.mix(rgb, 0xB8C4B8, .42f);
        };
    }
}
