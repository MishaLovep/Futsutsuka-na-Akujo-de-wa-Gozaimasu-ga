package br.akujo.bonds;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Personalidade carregada de data/&lt;mod&gt;/akujo_persona/&lt;id&gt;.json. */
public class Persona {
    public record Reply(String label, int affection, String text, String next) {}
    public record Topic(String id, int min, String label, List<String> text, List<Reply> replies) {}
    public record ItemReward(String item, int count) {}
    public record Quest(String id, String giver, String title, String desc, String type, String target, int count, int min,
                        String requires, boolean repeat, String offer, String accept, String refuse, String progress, String complete,
                        int xp, int affection, List<ItemReward> items) {}

    public final String id, name, title, clan, mood, status;
    /** Pode namorar e casar. Só para adultos criados para o modpack. */
    public final boolean romance;
    public final Map<String, List<String>> lines = new HashMap<>();
    public final List<String> loved, liked, disliked;
    public final List<Topic> topics = new ArrayList<>();
    public final List<Quest> quests = new ArrayList<>();
    public final List<ItemReward> keepsake;

    public Persona(String id, JsonObject o) {
        this.id = id;
        name = GsonHelper.getAsString(o, "name");
        title = GsonHelper.getAsString(o, "title", "");
        clan = GsonHelper.getAsString(o, "clan", "kou");
        mood = GsonHelper.getAsString(o, "mood", "cheerful");
        status = GsonHelper.getAsString(o, "status", "");
        romance = GsonHelper.getAsBoolean(o, "romance", false);
        JsonObject gifts = GsonHelper.getAsJsonObject(o, "gifts", new JsonObject());
        loved = strings(gifts, "loved"); liked = strings(gifts, "liked"); disliked = strings(gifts, "disliked");
        JsonObject l = GsonHelper.getAsJsonObject(o, "lines", new JsonObject());
        for (String k : l.keySet()) lines.put(k, strings(l, k));
        for (JsonElement e : GsonHelper.getAsJsonArray(o, "topics", new JsonArray())) {
            JsonObject t = e.getAsJsonObject();
            List<Reply> rs = new ArrayList<>();
            for (JsonElement r : GsonHelper.getAsJsonArray(t, "replies", new JsonArray())) {
                JsonObject q = r.getAsJsonObject();
                rs.add(new Reply(GsonHelper.getAsString(q, "label"), GsonHelper.getAsInt(q, "affection", 0), GsonHelper.getAsString(q, "text"), GsonHelper.getAsString(q, "next", "")));
            }
            topics.add(new Topic(GsonHelper.getAsString(t, "id"), GsonHelper.getAsInt(t, "min", 0), GsonHelper.getAsString(t, "label"), strings(t, "text"), rs));
        }
        for (JsonElement e : GsonHelper.getAsJsonArray(o, "quests", new JsonArray())) {
            JsonObject q = e.getAsJsonObject();
            quests.add(new Quest(id + "/" + GsonHelper.getAsString(q, "id"), id, GsonHelper.getAsString(q, "title"), GsonHelper.getAsString(q, "desc"),
                    GsonHelper.getAsString(q, "type"), GsonHelper.getAsString(q, "target"), GsonHelper.getAsInt(q, "count", 1), GsonHelper.getAsInt(q, "min", 0),
                    GsonHelper.getAsString(q, "requires", ""), GsonHelper.getAsBoolean(q, "repeat", false),
                    GsonHelper.getAsString(q, "offer"), GsonHelper.getAsString(q, "accept"), GsonHelper.getAsString(q, "refuse"),
                    GsonHelper.getAsString(q, "progress"), GsonHelper.getAsString(q, "complete"),
                    GsonHelper.getAsInt(q, "xp", 40), GsonHelper.getAsInt(q, "affection", 12), rewards(q, "items")));
        }
        keepsake = rewards(o, "keepsake");
    }

    private static List<ItemReward> rewards(JsonObject o, String k) {
        List<ItemReward> r = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(o, k, new JsonArray())) {
            JsonObject i = e.getAsJsonObject();
            r.add(new ItemReward(GsonHelper.getAsString(i, "item"), GsonHelper.getAsInt(i, "count", 1)));
        }
        return r;
    }

    private static List<String> strings(JsonObject o, String k) {
        List<String> r = new ArrayList<>();
        if (!o.has(k)) return r;
        if (o.get(k).isJsonArray()) o.getAsJsonArray(k).forEach(e -> r.add(e.getAsString()));
        else r.add(o.get(k).getAsString());
        return r;
    }

    public String line(RandomSource r, String... keys) {
        for (String k : keys) {
            List<String> l = lines.get(k);
            if (l != null && !l.isEmpty()) return l.get(r.nextInt(l.size()));
        }
        return "...";
    }
}
