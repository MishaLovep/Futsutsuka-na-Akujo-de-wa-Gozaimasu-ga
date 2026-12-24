package br.akujo.core.client.anim;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;
import java.util.Map;

/** Movimentos em curso, por entidade. */
public final class Moves {
    /** Duração de cada movimento, em ticks. */
    private static final Map<String, Integer> LENGTH = Map.ofEntries(Map.entry("none", 1), Map.entry("guard", 4000), Map.entry("charge", 400), Map.entry("heavy", 15), Map.entry("parry", 9), Map.entry("broken", 26), Map.entry("eat", 36), Map.entry("respond", 21), Map.entry("harvest", 16), Map.entry("plant", 16), Map.entry("water", 26), Map.entry("bow", 34), Map.entry("gift", 34), Map.entry("roll", 13), Map.entry("cast", 16), Map.entry("hug", 40), Map.entry("chat", 70), Map.entry("wave", 34), Map.entry("cheer", 34),
            Map.entry("blade", 16), Map.entry("onmyoji", 26), Map.entry("shadow", 14), Map.entry("healer", 30), Map.entry("guardian", 24));
    public record Move(String name, long start) {}
    private static final Map<Integer, Move> NOW = new HashMap<>();

    public static void start(int entity, String name) { if (Minecraft.getInstance().level != null) NOW.put(entity, new Move(name, Minecraft.getInstance().level.getGameTime())); }
    public static void clear() { NOW.clear(); }

    public static String name(Entity e) { Move m = NOW.get(e.getId()); return m == null ? "" : m.name; }

    /** Progresso de 0 a 1 do movimento em curso, ou -1 se não há nenhum. */
    public static float progress(Entity e, float dt) {
        Move m = NOW.get(e.getId());
        if (m == null) return -1;
        float p = (e.level().getGameTime() - m.start + dt) / LENGTH.getOrDefault(m.name, 20);
        if (p >= 1 || p < 0) { NOW.remove(e.getId()); return -1; }
        return p;
    }

    /** Ticks desde o começo; serve às poses mantidas, como a guarda. */
    public static float age(Entity e, float dt) { Move m = NOW.get(e.getId()); return m == null ? 0 : e.level().getGameTime() - m.start + dt; }

    public static float ease(float x) { x = Mth.clamp(x, 0, 1); return x * x * (3 - 2 * x); }
    /** Sobe até a, segura, e desce a partir de b. */
    public static float hold(float p, float a, float b) { return ease(p / a) * (1 - ease((p - b) / (1 - b))); }
    private Moves() {}
}
