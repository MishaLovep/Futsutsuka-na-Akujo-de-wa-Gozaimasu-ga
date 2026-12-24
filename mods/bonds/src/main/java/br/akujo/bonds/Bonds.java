package br.akujo.bonds;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** O que cada jogador viveu com cada personagem. */
public class Bonds {
    public static class Bond {
        public static final Codec<Bond> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.optionalFieldOf("affection", 0).forGetter(b -> b.affection),
                Codec.BOOL.optionalFieldOf("met", false).forGetter(b -> b.met),
                Codec.LONG.optionalFieldOf("gift_day", -1L).forGetter(b -> b.giftDay),
                Codec.LONG.optionalFieldOf("chat_day", -1L).forGetter(b -> b.chatDay),
                Codec.INT.optionalFieldOf("chats", 0).forGetter(b -> b.chats),
                Codec.STRING.listOf().optionalFieldOf("heard", List.of()).forGetter(b -> b.heard),
                Codec.STRING.optionalFieldOf("memory", "").forGetter(b -> b.memory),
                Codec.BOOL.optionalFieldOf("keepsake", false).forGetter(b -> b.keepsake),
                Codec.INT.optionalFieldOf("love", 0).forGetter(b -> b.love),
                Codec.STRING.optionalFieldOf("stage", "").forGetter(b -> b.stage),
                Codec.LONG.optionalFieldOf("since", -1L).forGetter(b -> b.since),
                Codec.LONG.optionalFieldOf("love_day", -1L).forGetter(b -> b.loveDay),
                Codec.STRING.optionalFieldOf("alias", "").forGetter(b -> b.alias)
        ).apply(i, Bond::new));

        public int affection;
        public boolean met;
        public long giftDay = -1, chatDay = -1;
        public int chats;
        public final List<String> heard;
        /** Último acontecimento marcante; o personagem o comenta na próxima conversa. */
        public String memory = "";
        public boolean keepsake;

        /** Amor, à parte da amizade; stage é "", "dating" ou "married". */
        public int love;
        public String stage = "";
        public long since = -1, loveDay = -1;
        /** Nome e clã de quem não os tem na persona, como os parentes: "Nome|clã". */
        public String alias = "";

        public Bond() { heard = new ArrayList<>(); }
        private Bond(int a, boolean m, long g, long c, int n, List<String> h, String mem, boolean k, int lv, String st, long si, long ld, String al) {
            love = lv; stage = st; since = si; loveDay = ld; alias = al;
            affection = a; met = m; giftDay = g; chatDay = c; chats = n; heard = new ArrayList<>(h); memory = mem; keepsake = k;
        }

        public Tier tier() { return Tier.of(affection); }
    }

    public enum Tier {
        FOE("foe", -9999), STRANGER("stranger", -20), KNOWN("known", 12), FRIEND("friend", 45), CONFIDANT("confidant", 100), SWORN("sworn", 180);
        public final String id; public final int min;
        Tier(String id, int min) { this.id = id; this.min = min; }
        public static Tier of(int a) { Tier r = FOE; for (Tier t : values()) if (a >= t.min) r = t; return r; }
        public int next() { return ordinal() + 1 < values().length ? values()[ordinal() + 1].min : min; }
    }

    public static final Codec<Bonds> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.unboundedMap(Codec.STRING, Bond.CODEC).optionalFieldOf("bonds", Map.of()).forGetter(b -> b.bonds),
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("active", Map.of()).forGetter(b -> b.active),
            Codec.unboundedMap(Codec.STRING, Codec.LONG).optionalFieldOf("done", Map.of()).forGetter(b -> b.done),
            Codec.unboundedMap(Codec.STRING, Codec.LONG).optionalFieldOf("refused", Map.of()).forGetter(b -> b.refused),
            Codec.BOOL.optionalFieldOf("blessed", false).forGetter(b -> b.blessed)
    ).apply(i, Bonds::new));

    public static final AttachmentType<Bonds> TYPE = AttachmentRegistry.<Bonds>builder()
            .persistent(CODEC).copyOnDeath().initializer(Bonds::new).buildAndRegister(AkujoBonds.id("bonds"));

    public final Map<String, Bond> bonds;
    /** Missões aceitas e o progresso de cada uma. */
    public final Map<String, Integer> active;
    /** Dia em que cada missão foi concluída ou recusada. */
    public final Map<String, Long> done, refused;

    /** Bênção da família para o casamento. */
    public boolean blessed;

    public Bonds() { this(Map.of(), Map.of(), Map.of(), Map.of(), false); }
    private Bonds(Map<String, Bond> b, Map<String, Integer> a, Map<String, Long> d, Map<String, Long> r, boolean bl) {
        blessed = bl;
        bonds = new HashMap<>(b); active = new HashMap<>(a); done = new HashMap<>(d); refused = new HashMap<>(r);
    }

    public static Bonds of(Player p) { return p.getAttachedOrCreate(TYPE); }
    public Bond with(String persona) { return bonds.computeIfAbsent(persona, k -> new Bond()); }
}
