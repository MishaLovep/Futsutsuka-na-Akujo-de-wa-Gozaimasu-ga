package br.akujo.bonds;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Conversa do dia a dia, por temperamento (data/&lt;mod&gt;/akujo_smalltalk/&lt;temperamento&gt;.json). */
public class Smalltalk extends SimpleJsonResourceReloadListener implements IdentifiableResourceReloadListener {
    public record Mood(List<String> likes, List<String> hates, Map<String, List<String>> lines) {
        public String line(RandomSource r, String k) { List<String> l = lines.getOrDefault(k, List.of()); return l.isEmpty() ? "..." : l.get(r.nextInt(l.size())); }
        public boolean has(String k) { return !lines.getOrDefault(k, List.of()).isEmpty(); }
    }

    /** Jeitos de responder; cada temperamento gosta de uns e se incomoda com outros. */
    public static final String[] WAYS = {"empathy", "humor", "praise", "direct", "curious"};
    static final Map<String, Mood> ALL = new HashMap<>();
    /** Falas do jogador para cada jeito. */
    static final Map<String, List<String>> LABELS = new HashMap<>();

    public Smalltalk() { super(new Gson(), "akujo_smalltalk"); }
    @Override public ResourceLocation getFabricId() { return AkujoBonds.id("smalltalk"); }

    public static Mood of(Persona p) { return ALL.getOrDefault(p.mood, ALL.get("cheerful")); }
    static String label(RandomSource r, String way) { List<String> l = LABELS.getOrDefault(way, List.of(way)); return l.get(r.nextInt(l.size())); }

    @Override protected void apply(Map<ResourceLocation, JsonElement> m, ResourceManager rm, ProfilerFiller pf) {
        ALL.clear(); LABELS.clear();
        m.forEach((k, v) -> {
            JsonObject o = v.getAsJsonObject();
            Map<String, List<String>> lines = new HashMap<>();
            for (String q : o.keySet()) { List<String> l = new ArrayList<>(); o.getAsJsonArray(q).forEach(e -> l.add(e.getAsString())); lines.put(q, l); }
            if (k.getPath().equals("player")) LABELS.putAll(lines);
            else ALL.put(k.getPath(), new Mood(lines.getOrDefault("likes", List.of()), lines.getOrDefault("hates", List.of()), lines));
        });
    }
}
