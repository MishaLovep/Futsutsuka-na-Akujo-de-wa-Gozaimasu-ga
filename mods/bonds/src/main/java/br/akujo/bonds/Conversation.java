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
    /** Itens que ninguém dá de presente sem querer. */
    private static final List<String> KEEP = List.of("akujo_map:realm_map", "akujo_recipes:compendium", "akujo_core:court_invitation", "akujo_bonds:love_letter", "akujo_bonds:red_thread");
    private static final int CHATS_PER_DAY = 3;

    private final ServerPlayer p;
    private final Entity entity;
    private final Speaker sp;
    private final Persona body, who;
    private final Bonds.Bond bond;
    private final RandomSource r;
    private final List<Runnable> actions = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();

    private Conversation(ServerPlayer p, Entity e, Persona body, Persona who) {
        this.p = p; this.entity = e; this.sp = (Speaker) e; this.body = body; this.who = who; this.r = p.getRandom();
        this.bond = Bonds.of(p).with(who.id);
    }

    public static boolean open(ServerPlayer p, Entity e, Speaker s) {
        Persona body = Personas.ALL.get(s.personaFor(p)), who = s.personaFor(p).equals(s.personaId()) ? Personas.ALL.getOrDefault(s.soulId(), body) : body;
        if (body == null) return false;
        Conversation c = new Conversation(p, e, body, who);
        if (!s.givenName().isEmpty() && body.id.equals(s.personaId())) c.bond.alias = s.givenName() + "|" + s.clanId();
        OPEN.put(p.getUUID(), c);
        s.startTalking(p);
        if (e instanceof net.minecraft.world.entity.LivingEntity le) br.akujo.core.net.Anims.play(le, "bow");
        br.akujo.core.net.Anims.play(p, "bow");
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
        if (bond.stage.equals("married") && r.nextInt(3) > 0 && who.lines.containsKey("spouse")) return who.line(r, "spouse");
        if (bond.stage.equals("dating") && r.nextInt(2) > 0 && who.lines.containsKey("lover")) return who.line(r, "lover");
        String rank = Cultivator.of(p).rank;
        if (!rank.isEmpty() && bond.affection < 45 && bond.affection > -20 && r.nextInt(5) == 0 && Smalltalk.of(who).has("rank_" + rank) && !who.lines.containsKey("family")) return Smalltalk.of(who).line(r, "rank_" + rank);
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
        ServerPlayNetworking.send(p, new BondPackets.Talk(entity.getId(), name() + "|" + body.title + status() + "|" + (sp.clanId().isEmpty() ? body.clan : sp.clanId()), bond.affection, text, List.copyOf(labels)));
    }

    private String name() { return sp.givenName().isEmpty() ? body.name : sp.givenName(); }

    private String status() {
        if (sp.spouse() != null) return " · Casamento com " + sp.spouseName();
        if (bond.stage.equals("dating")) return " · Namorando você";
        return switch (body.status) { case "" -> ""; default -> " · " + body.status; };
    }

    private void act(String n) { if (entity instanceof net.minecraft.world.entity.LivingEntity le) br.akujo.core.net.Anims.play(le, n); }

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
            ts.removeIf(t -> t.min() >= 999); // continuação de outro assunto
            ts.stream().limit(3).forEach(t -> option(t.label(), () -> topic(t)));
            option("Conversar um pouco...", this::chat);
            if (Romance.open(who, sp, p) && bond.affection >= Bonds.Tier.FRIEND.min) option("§d♥§r " + (bond.stage.isEmpty() ? "Falar do coração" : "Nós dois"), this::heart);
            if (who.lines.containsKey("blessing") && !Romance.partner(p).isEmpty() && !Romance.married(p) && !Bonds.of(p).blessed)
                option("§d♥§r Encontrei alguém especial.", () -> { Bonds.of(p).blessed = true; menu(who.line(r, "blessing")); });
        } else option("Quero me desculpar.", () -> {
            addAffection(p, who.id, 6);
            menu(who.line(r, "apology", "stranger"));
        });
        ItemStack held = p.getMainHandItem();
        if (!held.isEmpty() && !KEEP.contains(BuiltInRegistries.ITEM.getKey(held.getItem()).toString())) option("§d[Presentear]§r " + held.getHoverName().getString(), this::gift);
        option("Até logo.", () -> { begin(); send(who.line(r, bond.affection >= 45 ? "bye_friend" : "bye", "bye")); close(); });
        send(text);
    }

    private void topic(Persona.Topic t) { topic(t, ""); }

    private void topic(Persona.Topic t, String before) {
        begin();
        if (!bond.heard.contains(t.id())) bond.heard.add(t.id());
        long day = Quests.day(p);
        if (bond.chatDay != day) { bond.chatDay = day; bond.chats = 0; }
        boolean counts = bond.chats < CHATS_PER_DAY;
        for (Persona.Reply rep : t.replies()) option(rep.label(), () -> {
            if (counts) { bond.chats++; addAffection(p, who.id, rep.affection()); }
            if (!rep.next().isEmpty()) for (Persona.Topic n : who.topics) if (n.id().equals(rep.next())) { topic(n, rep.text() + "\n"); return; }
            keepsakeOr(rep.text());
        });
        String text = before + t.text().get(r.nextInt(t.text().size()));
        if (t.replies().isEmpty()) menu(text); else send(text);
    }

    // ---------- Conversa do dia a dia

    private void chat() {
        begin();
        Smalltalk.Mood m = Smalltalk.of(who);
        option("Como foi o seu dia?", () -> respond(m.line(r, "day"), 3));
        option("Queria um conselho.", () -> respond(m.line(r, "advice"), 2));
        option("O que está preocupando você?", () -> respond(bond.affection >= 12 ? m.line(r, "worry") : m.line(r, "private"), bond.affection >= 12 ? 4 : 0));
        option("Alguma novidade por aí?", this::gossip);
        option("Voltar a outros assuntos.", () -> menu(m.line(r, "back")));
        send(m.line(r, "chat"));
    }

    /** O personagem fala e o jogador escolhe um jeito de responder; o temperamento decide se cai bem. */
    private void respond(String text, int worth) {
        begin();
        if (worth == 0) { chatBack(text); return; }
        long day = Quests.day(p);
        if (bond.chatDay != day) { bond.chatDay = day; bond.chats = 0; }
        boolean counts = bond.chats < CHATS_PER_DAY;
        Smalltalk.Mood m = Smalltalk.of(who);
        List<String> ways = new ArrayList<>(List.of(Smalltalk.WAYS));
        java.util.Collections.shuffle(ways, new java.util.Random(r.nextLong()));
        String sure = m.likes().get(r.nextInt(m.likes().size()));
        ways.remove(sure);
        ways = new ArrayList<>(ways.subList(0, 2));
        ways.add(r.nextInt(3), sure);
        for (String w : ways) option(Smalltalk.label(r, w), () -> {
            boolean good = m.likes().contains(w), bad = m.hates().contains(w);
            if (counts) { bond.chats++; addAffection(p, who.id, good ? worth : bad ? -2 : 1); }
            chatBack(m.line(r, good ? "good_" + w : bad ? "bad" : "ok"));
        });
        send(text);
    }

    private void chatBack(String text) {
        begin();
        option("Vamos falar de outra coisa.", this::chat);
        option("Voltar.", () -> menu(Smalltalk.of(who).line(r, "back")));
        send(text);
    }

    /** Fofoca útil: revela um presente que outra pessoa adora. */
    private void gossip() {
        List<Persona> l = Personas.ALL.values().stream().filter(q -> q != who && q != body && !q.loved.isEmpty() && !q.loved.getFirst().startsWith("#") && !q.lines.containsKey("family")).toList();
        if (l.isEmpty()) { chatBack(Smalltalk.of(who).line(r, "back")); return; }
        Persona o = l.get(r.nextInt(l.size()));
        String it = o.loved.get(r.nextInt(o.loved.size()));
        if (it.startsWith("#")) it = o.loved.getFirst();
        chatBack(Smalltalk.of(who).line(r, "gossip").replace("{other}", o.name).replace("{item}", new ItemStack(BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(it))).getHoverName().getString()));
    }

    // ---------- Coração

    private boolean loveToday() { return bond.loveDay == Quests.day(p); }

    private void heartBack(String text) {
        begin();
        option("Continuar.", this::heart);
        option("Voltar.", () -> menu(who.line(r, "bye_friend", "friend")));
        send(text);
    }

    private void heart() {
        begin();
        long day = Quests.day(p);
        switch (bond.stage) {
            case "" -> {
                if (!loveToday()) option("Dizer o que admiro em você.", this::flirt);
                option("Quer namorar comigo?" + (has("love_letter") ? "" : " §7(leve uma Carta de Amor)"), () -> {
                    if (!has("love_letter")) { heartBack(who.line(r, "love_wait")); return; }
                    if (bond.love < Romance.LOVE_DATE || bond.affection < Romance.AFF_DATE) { heartBack(who.line(r, "love_early")); return; }
                    Romance.take(p, Romance.item("love_letter"));
                    bond.stage = "dating"; bond.since = day;
                    addAffection(p, who.id, 10);
                    heartBack(who.line(r, "love_yes"));
                });
                option("Voltar.", () -> menu(who.line(r, "friend")));
                send(who.line(r, bond.love < Romance.LOVE_DATE ? "heart_shy" : "heart_open", "friend"));
            }
            case "dating" -> {
                if (!loveToday()) option("Vamos dar um passeio?", () -> {
                    bond.loveDay = day; Romance.addLove(bond, 12); addAffection(p, who.id, 5);
                    sp.follow(p, 20 * 180);
                    begin(); send(who.line(r, "date")); close();
                });
                option("Quero me casar com você." + (has("red_thread") ? "" : " §7(leve um Fio Vermelho)"), this::propose);
                option("É melhor terminarmos.", () -> sure("Terminar o namoro?", () -> { bond.stage = ""; bond.love = 0; addAffection(p, who.id, -25); menu(who.line(r, "breakup")); }));
                option("Voltar.", () -> menu(who.line(r, "lover")));
                send(who.line(r, "lover"));
            }
            default -> {
                if (!loveToday()) {
                    option("Como foi o seu dia, meu bem?", () -> {
                        bond.loveDay = day; Romance.addLove(bond, 5); addAffection(p, who.id, 3);
                        if (!who.keepsake.isEmpty()) Quests.give(p, List.of(who.keepsake.get(r.nextInt(who.keepsake.size()))));
                        heartBack(who.line(r, "spouse_gift"));
                    });
                }
                option("Dar um abraço.", () -> { p.heal(4); br.akujo.core.net.Anims.play(p, "hug"); act("hug"); p.serverLevel().sendParticles(ParticleTypes.HEART, entity.getX(), entity.getY() + 2, entity.getZ(), 5, .4, .2, .4, 0); heartBack(who.line(r, "hug")); });
                if (sp.following()) { option("Espere por aqui.", () -> { sp.follow(p, 0); menu(who.line(r, "stay")); }); option("Que tal morarmos aqui?", () -> { sp.follow(p, 0); sp.settle(); menu(who.line(r, "settle")); }); }
                else option("Venha comigo.", () -> { sp.follow(p, -1); begin(); send(who.line(r, "come")); close(); });
                option("Precisamos nos separar.", () -> sure("Encerrar o casamento?", () -> { bond.stage = ""; bond.love = 0; Bonds.of(p).blessed = false; sp.setSpouse(null); sp.follow(p, 0); addAffection(p, who.id, -60); menu(who.line(r, "breakup")); }));
                option("Voltar.", () -> menu(who.line(r, "spouse")));
                send(who.line(r, "spouse"));
            }
        }
    }

    private boolean has(String item) { return p.getInventory().hasAnyMatching(s -> s.is(Romance.item(item))); }

    private void flirt() {
        begin();
        Smalltalk.Mood m = Smalltalk.of(who);
        List<String> ways = new ArrayList<>(List.of(Smalltalk.WAYS));
        java.util.Collections.shuffle(ways, new java.util.Random(r.nextLong()));
        String sure = m.likes().get(r.nextInt(m.likes().size()));
        ways.remove(sure); ways = new ArrayList<>(ways.subList(0, 2)); ways.add(r.nextInt(3), sure);
        for (String w : ways) option(Smalltalk.label(r, "love_" + w), () -> {
            boolean good = m.likes().contains(w), bad = m.hates().contains(w);
            bond.loveDay = Quests.day(p);
            Romance.addLove(bond, good ? 14 : bad ? 0 : 6);
            addAffection(p, who.id, good ? 4 : bad ? -2 : 1);
            heartBack(who.line(r, good ? "flirt_good" : bad ? "flirt_bad" : "flirt_ok"));
        });
        send(who.line(r, "flirt_ask"));
    }

    private void propose() {
        long day = Quests.day(p);
        boolean family = Personas.ALL.containsKey("mother") && Bonds.of(p).with("mother").met;
        if (!has("red_thread")) { heartBack(who.line(r, "love_wait")); return; }
        if (bond.love < Romance.LOVE_WED || day - bond.since < Romance.DAYS_WED) { heartBack(who.line(r, "wed_early")); return; }
        if (family && !Bonds.of(p).blessed) { heartBack(who.line(r, "wed_family")); return; }
        Romance.take(p, Romance.item("red_thread"));
        bond.stage = "married"; bond.since = day; bond.loveDay = day;
        sp.setSpouse(p);
        Romance.ceremony(p, entity, name());
        act("cheer"); br.akujo.core.net.Anims.play(p, "cheer");
        addAffection(p, who.id, 30);
        br.akujo.core.AkujoEvents.EXPERIENCE.invoker().gain(p, 200);
        br.akujo.core.AkujoEvents.RENOWN.invoker().gain(p, 25);
        heartBack(who.line(r, "wed_yes"));
    }

    private void sure(String q, Runnable yes) {
        begin();
        option("Sim, já decidi.", yes);
        option("Não. Esqueça o que eu disse.", this::heart);
        send("(" + q + " Esta decisão pesa sobre o laço de vocês.)");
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
        br.akujo.core.net.Anims.play(p, "gift");
        act(score > 0 && held.has(net.minecraft.core.component.DataComponents.FOOD) ? "eat" : "gift");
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
