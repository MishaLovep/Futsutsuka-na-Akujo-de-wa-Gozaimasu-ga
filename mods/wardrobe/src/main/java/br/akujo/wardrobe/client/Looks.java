package br.akujo.wardrobe.client;

import br.akujo.core.mesh.Part;
import br.akujo.core.mesh.Rig;
import br.akujo.wardrobe.Look;
import br.akujo.wardrobe.Wardrobe;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;

import java.util.*;

/** Quem veste o quê, os modelos já carregados e a cor de pele tirada de cada skin. */
public final class Looks {
    private static final Map<UUID, Look> ALL = new HashMap<>();
    /** Enquanto a tela está aberta, o próprio jogador aparece com a prova. */
    static Look trying;
    private static final Map<String, Rig> RIGS = new HashMap<>();
    private static final Map<ResourceLocation, Integer> SKIN = new HashMap<>();
    private static final Map<ResourceLocation, Long> RETRY = new HashMap<>();

    static void put(UUID u, Look l) { ALL.put(u, l); }
    static void clear() { ALL.clear(); trying = null; SKIN.clear(); RETRY.clear(); }
    public static Look of(AbstractClientPlayer p) { return trying != null && p == Minecraft.getInstance().player ? trying : ALL.getOrDefault(p.getUUID(), Look.NONE); }
    static Look saved(AbstractClientPlayer p) { return ALL.getOrDefault(p.getUUID(), Look.NONE); }

    static Rig rig(String n) { return RIGS.computeIfAbsent(n, k -> new Rig(Wardrobe.id(k))); }
    static ResourceLocation texture(Look l) { return Wardrobe.id("textures/entity/" + l.outfit() + (l.tone() == 0 ? "" : "_" + l.tone()) + ".png"); }
    static boolean slim(AbstractClientPlayer p, Look l) { return l.body() == 0 ? p.getSkin().model() == PlayerSkin.Model.SLIM : l.body() == 2; }

    /** Tom de pele: a cor do meio entre os pontos das bochechas e do queixo na skin. */
    static int skin(AbstractClientPlayer p) {
        ResourceLocation t = p.getSkin().texture(); Integer c = SKIN.get(t); if (c != null) return c;
        long now = System.currentTimeMillis(); if (RETRY.getOrDefault(t, 0L) > now) return 0xFFE8B894; RETRY.put(t, now + 1500);
        try (NativeImage im = new NativeImage(64, 64, false)) {
            GlStateManager._bindTexture(Minecraft.getInstance().getTextureManager().getTexture(t).getId()); im.downloadTexture(0, false);
            List<int[]> s = new ArrayList<>();
            for (int y = 11; y < 16; y++) for (int x = 8; x < 16; x++) { int a = im.getPixelRGBA(x, y); if ((a >>> 24) > 200) s.add(new int[]{a & 255, a >> 8 & 255, a >> 16 & 255}); }
            if (s.size() < 10) return 0xFFE8B894;
            // Entre as cores do rosto, a que mais se parece com as vizinhas é a pele
            int[] best = null; double low = 1e9; for (int[] q : s) { double d = 0; for (int[] r : s) d += Math.min(60, Math.abs(q[0] - r[0]) + Math.abs(q[1] - r[1]) + Math.abs(q[2] - r[2])); if (d < low) { low = d; best = q; } }
            int v = 0xFF000000 | best[0] << 16 | best[1] << 8 | best[2]; SKIN.put(t, v); return v;
        }
    }
    static boolean has(Rig r, String n) { return r.has(n); }
    static Part part(Rig r, String n) { return r.get(n); }
    private Looks() {}
}
