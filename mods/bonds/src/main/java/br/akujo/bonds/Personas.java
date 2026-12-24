package br.akujo.bonds;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.HashMap;
import java.util.Map;

public class Personas extends SimpleJsonResourceReloadListener implements IdentifiableResourceReloadListener {
    public static final Map<String, Persona> ALL = new HashMap<>();
    public static final Map<String, Persona.Quest> QUESTS = new HashMap<>();

    public Personas() { super(new Gson(), "akujo_persona"); }

    @Override public ResourceLocation getFabricId() { return AkujoBonds.id("personas"); }

    @Override protected void apply(Map<ResourceLocation, JsonElement> m, ResourceManager rm, ProfilerFiller pf) {
        ALL.clear(); QUESTS.clear();
        m.forEach((k, v) -> {
            try {
                Persona p = new Persona(k.getPath(), v.getAsJsonObject());
                ALL.put(p.id, p);
                p.quests.forEach(q -> QUESTS.put(q.id(), q));
            } catch (RuntimeException e) {
                LogUtils.getLogger().error("Persona inválida: {}", k, e);
            }
        });
        LogUtils.getLogger().info("Akujo: {} personagens e {} missões carregados", ALL.size(), QUESTS.size());
    }
}
