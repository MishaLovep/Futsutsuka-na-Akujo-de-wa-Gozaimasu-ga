package br.akujo.core.mesh;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Modelo de ossos e cubos, escrito por tools/rig.py em assets/&lt;mod&gt;/rigs/&lt;nome&gt;.json. */
public class Rig {
    private static final Part NONE = new Part(0, 0, 0);
    public final Map<String, Part> bones = new HashMap<>();
    /** Ossos sem pai; criaturas encadeadas desenham cada um em separado. */
    public final List<Part> roots = new ArrayList<>();

    public Rig(ResourceLocation id) {
        String path = "/assets/" + id.getNamespace() + "/rigs/" + id.getPath() + ".json";
        try (var in = Rig.class.getResourceAsStream(path)) {
            JsonObject o = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            double size = o.get("size").getAsDouble();
            for (JsonElement e : o.getAsJsonArray("bones")) {
                JsonObject b = e.getAsJsonObject();
                double[] at = nums(b.getAsJsonArray("at"));
                Part p;
                if (b.has("parent")) p = bones.get(b.get("parent").getAsString()).child(at[0], at[1], at[2]);
                else { p = new Part(at[0], at[1], at[2]); p.lift = .25f; roots.add(p); }
                if (b.has("rot")) { double[] r = nums(b.getAsJsonArray("rot")); p.bx = (float) Math.toRadians(r[0]); p.by = (float) Math.toRadians(r[1]); p.bz = (float) Math.toRadians(r[2]); }
                for (JsonElement c : b.getAsJsonArray("cubes")) { double[] q = nums(c.getAsJsonArray()); p.add(Mesh.box(q[0], q[1], q[2], q[3], q[4], q[5], q[6], q[7], size, q[8])); }
                bones.put(b.get("name").getAsString(), p);
            }
            roots.forEach(Part::settle);
        } catch (Exception e) { throw new IllegalStateException("Modelo ilegível: " + path, e); }
    }

    private static double[] nums(JsonArray a) { double[] r = new double[a.size()]; for (int i = 0; i < r.length; i++) r[i] = a.get(i).getAsDouble(); return r; }

    /** Osso pelo nome; os que o modelo não tem viram um osso solto, sem efeito. */
    public Part get(String n) { return bones.getOrDefault(n, NONE); }
    public boolean has(String n) { return bones.containsKey(n); }
    public void reset() { roots.forEach(Part::reset); NONE.reset(); }
}
