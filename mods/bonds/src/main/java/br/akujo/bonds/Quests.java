package br.akujo.bonds;

import br.akujo.core.AkujoEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class Quests {
    /** Dias até uma missão recusada ou repetível voltar a ser oferecida. */
    private static final int WAIT = 1;

    public static long day(ServerPlayer p) { return p.serverLevel().getServer().overworld().getDayTime() / 24000L; }

    static boolean matchesItem(ItemStack s, String target) {
        if (target.startsWith("#")) return s.is(TagKey.create(Registries.ITEM, ResourceLocation.parse(target.substring(1))));
        return BuiltInRegistries.ITEM.getKey(s.getItem()).toString().equals(target);
    }

    public static int progress(ServerPlayer p, Persona.Quest q) {
        if (q.type().equals("collect")) {
            int n = 0;
            for (ItemStack s : p.getInventory().items) if (matchesItem(s, q.target())) n += s.getCount();
            return Math.min(n, q.count());
        }
        return Bonds.of(p).active.getOrDefault(q.id(), 0);
    }

    public static boolean ready(ServerPlayer p, Persona.Quest q) { return progress(p, q) >= q.count(); }

    /** Primeira missão que o personagem pode oferecer agora. */
    static Persona.Quest offer(ServerPlayer p, Persona who) {
        Bonds b = Bonds.of(p);
        long day = day(p);
        for (Persona.Quest q : who.quests) {
            if (b.active.containsKey(q.id()) || b.with(who.id).affection < q.min()) continue;
            if (!q.requires().isEmpty() && !b.done.containsKey(q.requires().contains("/") ? q.requires() : who.id + "/" + q.requires())) continue;
            if (b.done.containsKey(q.id()) && (!q.repeat() || day - b.done.get(q.id()) < WAIT)) continue;
            if (b.refused.containsKey(q.id()) && day - b.refused.get(q.id()) < WAIT) continue;
            return q;
        }
        return null;
    }

    static Persona.Quest active(ServerPlayer p, Persona who) {
        for (Persona.Quest q : who.quests) if (Bonds.of(p).active.containsKey(q.id())) return q;
        return null;
    }

    static void complete(ServerPlayer p, Persona.Quest q) {
        Bonds b = Bonds.of(p);
        if (b.active.remove(q.id()) == null) return;
        if (q.type().equals("collect")) {
            int left = q.count();
            for (ItemStack s : p.getInventory().items) {
                if (left <= 0) break;
                if (matchesItem(s, q.target())) { int t = Math.min(left, s.getCount()); s.shrink(t); left -= t; }
            }
        }
        b.done.put(q.id(), day(p));
        b.with(q.giver()).memory = "helped";
        Conversation.addAffection(p, q.giver(), q.affection());
        give(p, q.items());
        AkujoEvents.EXPERIENCE.invoker().gain(p, q.xp());
        AkujoEvents.RENOWN.invoker().gain(p, Math.max(1, q.xp() / 12));
        p.level().playSound(null, p.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.5f, 1.3f);
        p.sendSystemMessage(Component.translatable("msg.akujo.quest_done", q.title()).withColor(0xE8B23A));
    }

    static void give(ServerPlayer p, List<Persona.ItemReward> items) {
        for (Persona.ItemReward r : items) {
            Item i = BuiltInRegistries.ITEM.get(ResourceLocation.parse(r.item()));
            ItemStack s = new ItemStack(i, r.count());
            if (!s.isEmpty() && !p.getInventory().add(s)) p.drop(s, false);
        }
    }

    static void abandon(ServerPlayer p, String id) {
        Bonds b = Bonds.of(p);
        Persona.Quest q = Personas.QUESTS.get(id);
        if (b.active.remove(id) == null || q == null) return;
        b.refused.put(id, day(p));
        b.with(q.giver()).memory = "abandoned";
        Conversation.addAffection(p, q.giver(), -5);
    }

    private static void advance(ServerPlayer p, Persona.Quest q, int n) {
        Bonds b = Bonds.of(p);
        int old = b.active.getOrDefault(q.id(), 0), now = Math.min(q.count(), old + n);
        if (now == old) return;
        b.active.put(q.id(), now);
        p.displayClientMessage(Component.translatable(now >= q.count() ? "msg.akujo.quest_ready" : "msg.akujo.quest_progress", q.title(), now, q.count()).withColor(0xF3E7CC), true);
    }

    static void onKill(ServerPlayer p, LivingEntity e) {
        for (String id : List.copyOf(Bonds.of(p).active.keySet())) {
            Persona.Quest q = Personas.QUESTS.get(id);
            if (q == null || !q.type().equals("kill")) continue;
            String t = q.target();
            boolean ok = t.startsWith("#") ? e.getType().is(TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse(t.substring(1))))
                    : BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().equals(t);
            if (ok) advance(p, q, 1);
        }
    }

    /** Missões de levar recado contam quando se conversa com o destinatário. */
    static void onTalk(ServerPlayer p, String persona) {
        for (String id : List.copyOf(Bonds.of(p).active.keySet())) {
            Persona.Quest q = Personas.QUESTS.get(id);
            if (q != null && q.type().equals("talk") && q.target().equals(persona)) advance(p, q, 1);
        }
    }

    static void checkPlaces(ServerPlayer p) {
        for (String id : List.copyOf(Bonds.of(p).active.keySet())) {
            Persona.Quest q = Personas.QUESTS.get(id);
            if (q == null || !q.type().equals("visit") || ready(p, q)) continue;
            var reg = p.serverLevel().registryAccess().registryOrThrow(Registries.STRUCTURE);
            var s = reg.get(ResourceLocation.parse(q.target()));
            if (s != null && p.serverLevel().structureManager().getStructureAt(p.blockPosition(), s).isValid()) advance(p, q, 1);
        }
    }

    private static String name(Bonds b, String k) { String a = b.with(k).alias; return a.isEmpty() ? Personas.ALL.get(k).name : a.split("\\|")[0]; }

    static void sendJournal(ServerPlayer p) {
        Bonds b = Bonds.of(p);
        List<BondPackets.Entry> qs = new ArrayList<>();
        for (String id : b.active.keySet()) {
            Persona.Quest q = Personas.QUESTS.get(id);
            if (q != null) qs.add(new BondPackets.Entry(id, name(b, q.giver()), q.title(), q.desc(), progress(p, q), q.count()));
        }
        List<BondPackets.Relation> rs = new ArrayList<>();
        java.util.Map.copyOf(b.bonds).forEach((k, v) -> {
            Persona who = Personas.ALL.get(k);
            if (who != null && v.met) rs.add(new BondPackets.Relation(name(b, k), v.stage.equals("married") ? "§d♥ Casamento§r · " + who.title : v.stage.equals("dating") ? "§d♥ Namoro§r · " + who.title : who.title, v.alias.contains("|") ? v.alias.split("\\|")[1] : who.clan, v.affection));
        });
        rs.sort((x, y) -> y.affection() - x.affection());
        ServerPlayNetworking.send(p, new BondPackets.Journal(qs, rs, b.done.size()));
    }

    private Quests() {}
}
