package br.akujo.core;

import br.akujo.core.magic.Spell;
import br.akujo.core.magic.Spells;
import br.akujo.core.net.CorePackets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Estado de cultivo do jogador: qi, clã e artes aprendidas. */
public class Cultivator {
    public static final Codec<Cultivator> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.optionalFieldOf("qi", 60f).forGetter(c -> c.qi),
            Codec.STRING.optionalFieldOf("clan", "").forGetter(c -> c.clan),
            Codec.STRING.listOf().optionalFieldOf("spells", List.of()).forGetter(c -> c.spells),
            Codec.STRING.optionalFieldOf("selected", "").forGetter(c -> c.selected),
            Codec.BOOL.optionalFieldOf("welcomed", false).forGetter(c -> c.welcomed),
            Codec.STRING.optionalFieldOf("rank", "").forGetter(c -> c.rank)
    ).apply(i, Cultivator::new));

    public static final AttachmentType<Cultivator> TYPE = AttachmentRegistry.<Cultivator>builder()
            .persistent(CODEC).copyOnDeath().initializer(Cultivator::new).buildAndRegister(AkujoCore.id("cultivator"));

    public float qi = 60;
    public String clan = "";
    public final List<String> spells;
    public String selected = "";
    public boolean welcomed;
    /** Posição de nascimento: common, court, noble ou heir; vazio antes do renascimento. */
    public String rank = "";
    /** Recargas, em tempo de jogo; não são salvas. */
    public final Map<String, Long> cooldowns = new HashMap<>();
    private float lastSynced = -1;

    public Cultivator() { spells = new ArrayList<>(); }

    private Cultivator(float qi, String clan, List<String> spells, String selected, boolean welcomed, String rank) {
        this.rank = rank;
        this.qi = qi; this.clan = clan; this.spells = new ArrayList<>(spells); this.selected = selected; this.welcomed = welcomed;
    }

    public static Cultivator of(Player p) { return p.getAttachedOrCreate(TYPE); }

    public static float maxQi(Player p) { return (float) p.getAttributeValue(ModAttributes.MAX_QI); }

    public Clan clan() { return Clan.byId(clan); }

    public static boolean learn(ServerPlayer p, String spell) {
        Cultivator c = of(p);
        if (Spells.get(spell) == null || c.spells.contains(spell)) return false;
        c.spells.add(spell);
        if (c.selected.isEmpty()) c.selected = spell;
        c.sync(p);
        return true;
    }

    public static void forget(ServerPlayer p, String spell) {
        Cultivator c = of(p);
        c.spells.remove(spell);
        if (c.selected.equals(spell)) c.selected = c.spells.isEmpty() ? "" : c.spells.getFirst();
        c.sync(p);
    }

    public float costOf(Spell s) { return s.cost * (s.clan != null && s.clan == clan() ? 0.75f : 1f); }

    public void tick(ServerPlayer p) {
        float max = maxQi(p);
        if (p.tickCount % 10 == 0) {
            float regen = (float) p.getAttributeValue(ModAttributes.QI_REGEN) / 2f;
            if (p.hasEffect(ModEffects.KODOKU)) regen *= 0.15f;
            if (p.isCrouching() && p.getDeltaMovement().horizontalDistanceSqr() < 0.001) regen *= 2; // meditação
            qi = Math.min(max, qi + regen);
        }
        if (qi > max) qi = max;
        if (p.tickCount % 5 == 0 && (Math.abs(lastSynced - qi) > 0.4f || qi >= max && lastSynced < max)) sync(p);
    }

    public void sync(ServerPlayer p) {
        lastSynced = qi;
        if (p.connection != null && ServerPlayNetworking.canSend(p, CorePackets.Sync.TYPE))
            ServerPlayNetworking.send(p, new CorePackets.Sync(qi, clan, List.copyOf(spells), selected));
    }
}
