package br.akujo.jobs;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.*;

public class JobData {
    public static final int SLOTS = 2;
    public static final Codec<JobData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.listOf().optionalFieldOf("active", List.of()).forGetter(d -> d.active),
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("levels", Map.of()).forGetter(d -> d.levels),
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("xp", Map.of()).forGetter(d -> d.xp),
            Codec.INT.optionalFieldOf("cents", 0).forGetter(d -> d.cents)).apply(i, JobData::new));
    public static final AttachmentType<JobData> TYPE = AttachmentRegistry.<JobData>builder().persistent(CODEC).copyOnDeath()
            .initializer(() -> new JobData(List.of(), Map.of(), Map.of(), 0)).buildAndRegister(AkujoJobs.id("jobs"));

    public final List<String> active;
    public final Map<String, Integer> levels, xp;
    /** Centésimos de moeda ainda não pagos. */
    public int cents;
    int fishSeen = -1;

    private JobData(List<String> a, Map<String, Integer> l, Map<String, Integer> x, int c) { active = new ArrayList<>(a); levels = new HashMap<>(l); xp = new HashMap<>(x); cents = c; }

    public static JobData of(ServerPlayer p) { return p.getAttachedOrCreate(TYPE); }
    public int level(Job j) { return levels.getOrDefault(j.id(), 1); }
    public boolean has(Job j) { return active.contains(j.id()); }

    void toggle(ServerPlayer p, String id) {
        if (active.remove(id)) { /* saiu do ofício; o progresso fica guardado */ }
        else if (Arrays.stream(Job.values()).noneMatch(j -> j.id().equals(id))) return;
        else if (active.size() >= SLOTS) { p.displayClientMessage(Component.translatable("msg.akujo.jobs_full", SLOTS), true); return; }
        else active.add(id);
        apply(p);
        sync(p);
    }

    void apply(ServerPlayer p) {
        for (Job j : Job.values()) {
            var a = p.getAttribute(j.attr);
            if (a == null) continue;
            a.removeModifier(AkujoJobs.id(j.id()));
            int tiers = has(j) ? level(j) / 5 : 0;
            if (tiers > 0) a.addPermanentModifier(new AttributeModifier(AkujoJobs.id(j.id()), j.amount * tiers, j.op));
        }
    }

    void sync(ServerPlayer p) { ServerPlayNetworking.send(p, new JobPackets.State(List.copyOf(active), Map.copyOf(levels), Map.copyOf(xp), false)); }
}
