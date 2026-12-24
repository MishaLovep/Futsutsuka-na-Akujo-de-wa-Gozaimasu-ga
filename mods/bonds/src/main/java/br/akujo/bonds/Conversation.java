package br.akujo.bonds;

import br.akujo.core.Clan;
import br.akujo.core.Cultivator;
import br.akujo.core.ModEffects;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Conversa em andamento. O servidor decide tudo; o cliente só mostra a fala e devolve o índice escolhido. */
public final class Conversation {
    private static final Map<UUID, Conversation> OPEN = new HashMap<>();
    private static final int CHATS_PER_DAY = 3;

    private final ServerPlayer p;
    private final Entity entity;
    private final Persona body, who;
    private final Bonds.Bond bond;
    private final RandomSource r;
    private final List<Runnable> actions = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();

    private Conversation(ServerPlayer p, Entity e, Persona body, Persona who) {
        this.p = p; this.entity = e; this.body = body; this.who = who; this.r = p.getRandom();
        this.bond = Bonds.of(p).with(who.id);
    }

    public static boolean open(ServerPlayer p, Entity e, Speaker s) {
        Persona body = Personas.ALL.get(s.personaId()), who = Personas.ALL.getOrDefault(s.soulId(), body);
        if (body == null) return false;
        Conversation c = new Conversation(p, e, body, who);
        OPEN.put(p.getUUID(), c);
        s.startTalking(p);
        Quests.onTalk(p, who.id);
        c.greet();
        return true;
    }

    static void choose(ServerPlayer p, int i) {
        Conversation c = OPEN.get(p.getUUID());
        if (c == null) return;
        if (i < 0 || i >= c.actions.size() || c.entity.isRemoved() || c.entity.distanceToSqr(p) > 100) { c.close(); return; }
        Runnable a = c.actions.get(i);
        a.run();
    }

    static void drop(ServerPlayer p) {
        Conversation c = OPEN.remove(p.getUUID());
        if (c != null && c.entity instanceof Speaker s) s.stopTalking();
    }

    private void close() { drop(p); }

    private boolean swapped() { return body != who; }

    private void greet() {
        String line;
        if (!bond.met) {
            line = swapped() ? who.line(r, "swapped") : who.line(r, "first");
            bond.met = true;
        } else if (!bond.memory.isEmpty() && who.lines.containsKey("memory_" + bond.memory)) {
            line = who.line(r, "memory_" + bond.memory);
            bond.memory = "";
        } else line = pickGreeting();
        menu(line);
    }

    private String pickGreeting() {
        if (swapped() && r.nextInt(3) > 0) return who.line(r, "swapped");
        if (ModEffects.isCursed(p) && who.lines.containsKey("cursed")) return who.line(r, "cursed");
        if (p.getHealth() < p.getMaxHealth() * 0.45f && who.lines.containsKey("wounded")) return who.line(r, "wounded");
        long t = p.level().getDayTime() % 24000;
        List<String> pool = new ArrayList<>();
        String tier = switch (bond.tier()) {
            case FOE -> "foe"; case STRANGER -> "stranger"; case KNOWN -> "known"; case FRIEND -> "friend"; default -> "close";
        };
        for (int i = 0; i < 2; i++) pool.addAll(who.lines.getOrDefault(tier, List.of()));
        if (bond.tier() != Bonds.Tier.FOE) {
            if (p.level().isRaining()) pool.addAll(who.lines.getOrDefault("rain", List.of()));
            if (t < 4000) pool.addAll(who.lines.getOrDefault("morning", List.of()));
            if (t > 13000) pool.addAll(who.lines.getOrDefault("night", List.of()));
        }
        return pool.isEmpty() ? who.line(r, "known", "stranger") : pool.get(r.nextInt(pool.size()));
    }

    private void option(String label, Runnable a) { labels.add(label); actions.add(a); }

    private void send(String text) {
        Clan c = Cultivator.of(p).clan();
        text = text.replace("{player}", p.getGameProfile().getName())
                .replace("{clan}", c == null ? "nenhum" : Character.toUpperCase(c.id.charAt(0)) + c.id.substring(1));
        ServerPlayNetworking.send(p, new BondPackets.Talk(entity.getId(), body.name + "|" + body.title + "|" + body.clan, bond.affection, text, List.copyOf(labels)));
    }

    private void begin() { labels.clear(); actions.clear(); }

    private void menu(String text) {
        begin();
        Persona.Quest act = Quests.active(p, who);
        if (act != null) option((Quests.ready(p, act) ? "§6[Entregar]§r " : "§7[Em curso]§r ") + act.title(), () -> {
            if (Quests.ready(p, act)) { Quests.complete(p, act); keepsakeOr(act.complete()); }
            else menu(act.progress());
        });
        else {
            Persona.Quest q = Quests.offer(p, who);
            if (q != null && bond.tier() != Bonds.Tier.FOE) option("§e[Missão]§r Posso ajudar em algo?", () -> offer(q));
        }
        if (bond.tier() != Bonds.Tier.FOE) {
            // Até três assuntos por vez, sorteados pelo dia e priorizando os que ainda não foram ouvidos.
            List<Persona.Topic> ts = new ArrayList<>(who.topics.stream().filter(t -> bond.affection >= t.min()).toList());
            java.util.Collections.shuffle(ts, new java.util.Random(Quests.day(p) * 31 + who.id.hashCode()));
            ts.sort(java.util.Comparator.comparing(t -> bond.heard.contains(t.id())));
            ts.stream().limit(3).forEach(t -> option(t.label(), () -> topic(t)));
        } else option("Quero me desculpar.", () -> {
            addAffection(p, who.id, 6);
            menu(who.line(r, "apology", "stranger"));
        });
        ItemStack held = p.getMainHandItem();
        if (!held.isEmpty()) option("§d[Presentear]§r " + held.getHoverName().getString(), this::gift);
        option("Até logo.", () -> { begin(); send(who.line(r, bond.affection >= 45 ? "bye_friend" : "bye", "bye")); close(); });
        send(text);
    }

    private void topic(Persona.Topic t) {
        begin();
        if (!bond.heard.contains(t.id())) bond.heard.add(t.id());
        long day = Quests.day(p);
        if (bond.chatDay != day) { bond.chatDay = day; bond.chats = 0; }
        boolean counts = bond.chats < CHATS_PER_DAY;
        for (Persona.Reply rep : t.replies()) option(rep.label(), () -> {
            if (counts) { bond.chats++; addAffection(p, who.id, rep.affection()); }
            keepsakeOr(rep.text());
        });
        String text = t.text().get(r.nextInt(t.text().size()));
        if (t.replies().isEmpty()) menu(text); else send(text);
    }

    private void offer(Persona.Quest q) {
        begin();
        option("Aceito.", () -> { Bonds.of(p).active.put(q.id(), 0); addAffection(p, who.id, 1); menu(q.accept()); });
        option("O que exatamente preciso fazer?", () -> {
            begin();
            option("Entendi. Aceito.", () -> { Bonds.of(p).active.put(q.id(), 0); addAffection(p, who.id, 1); menu(q.accept()); });
            option("Desta vez não posso.", () -> refuse(q));
            send(q.desc());
        });
        option("Desta vez não posso.", () -> refuse(q));
        send(q.offer());
    }

    private void refuse(Persona.Quest q) {
        Bonds.of(p).refused.put(q.id(), Quests.day(p));
        bond.memory = "refused";
        addAffection(p, who.id, -1);
        menu(q.refuse());
    }

    private void gift() {
        ItemStack held = p.getMainHandItem();
        if (held.isEmpty()) { menu(who.line(r, "gift_none", "known")); return; }
        long day = Quests.day(p);
        if (bond.giftDay == day) { menu(who.line(r, "gift_again")); return; }
        int score; String key;
        if (matches(held, who.loved)) { score = 16; key = "gift_loved"; }
        else if (matches(held, who.disliked)) { score = -6; key = "gift_disliked"; }
        else if (matches(held, who.liked)) { score = 8; key = "gift_liked"; }
        else { score = 2; key = "gift_neutral"; }
        bond.giftDay = day;
        String name = held.getHoverName().getString();
        if (score > 0) held.shrink(1);
        if (key.equals("gift_loved")) bond.memory = "gift";
        addAffection(p, who.id, score);
        keepsakeOr(who.line(r, key).replace("{item}", name));
    }

    /** Ao chegar a Confidente, o personagem entrega uma lembrança única. */
    private void keepsakeOr(String text) {
        if (!bond.keepsake && bond.affection >= Bonds.Tier.CONFIDANT.min && !who.keepsake.isEmpty()) {
            bond.keepsake = true;
            Quests.give(p, who.keepsake);
            p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6f, 1.1f);
            text = text + "\n" + who.line(r, "keepsake");
        }
        menu(text);
    }

    private static boolean matches(ItemStack s, List<String> l) { return l.stream().anyMatch(t -> Quests.matchesItem(s, t)); }

    static void addAffection(ServerPlayer p, String persona, int n) {
        Bonds.Bond b = Bonds.of(p).with(persona);
        Bonds.Tier old = b.tier();
        b.affection = Math.clamp(b.affection + n, -100, 250);
        Persona who = Personas.ALL.get(persona);
        if (b.tier() != old && who != null)
            p.sendSystemMessage(Component.translatable("msg.akujo.tier", who.name, Component.translatable("tier.akujo." + b.tier().id)).withColor(b.tier().ordinal() > old.ordinal() ? 0xFFB7D5 : 0xB06A6A));
        Conversation c = OPEN.get(p.getUUID());
        if (n != 0 && c != null && c.who.id.equals(persona))
            p.serverLevel().sendParticles(n > 0 ? ParticleTypes.HEART : ParticleTypes.ANGRY_VILLAGER, c.entity.getX(), c.entity.getY() + 2.2, c.entity.getZ(), Math.min(6, Math.abs(n) / 2 + 1), 0.3, 0.2, 0.3, 0);
    }

    /** Chamado quando o jogador bate no personagem. */
    public static String struck(ServerPlayer p, Speaker s) {
        Persona who = Personas.ALL.get(s.soulId());
        if (who == null) return null;
        Bonds.of(p).with(who.id).memory = "struck";
        addAffection(p, who.id, -8);
        return who.line(p.getRandom(), "struck", "foe");
    }
}
