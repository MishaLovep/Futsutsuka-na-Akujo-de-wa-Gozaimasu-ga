package br.akujo.origins;

import br.akujo.core.Clan;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Onde e em que família o jogador renasceu. */
public class Origin {
    /** role é father, mother, brother, sister ou grandmother. */
    public record Kin(String role, String name) {
        static final Codec<Kin> CODEC = Codec.STRING.xmap(s -> new Kin(s.split(":")[0], s.split(":")[1]), k -> k.role + ":" + k.name);
    }

    public static final Codec<Origin> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.optionalFieldOf("clan", "").forGetter(o -> o.clan), Codec.STRING.optionalFieldOf("birth", "common").forGetter(o -> o.birth),
            Kin.CODEC.listOf().optionalFieldOf("kin", List.of()).forGetter(o -> o.kin), Codec.INT.optionalFieldOf("renown", 0).forGetter(o -> o.renown),
            Codec.BOOL.optionalFieldOf("settled", false).forGetter(o -> o.settled), Codec.BOOL.optionalFieldOf("awake", false).forGetter(o -> o.awake),
            BlockPos.CODEC.optionalFieldOf("home", BlockPos.ZERO).forGetter(o -> o.home)
    ).apply(i, Origin::new));
    public static final AttachmentType<Origin> TYPE = AttachmentRegistry.<Origin>builder().persistent(CODEC).copyOnDeath().initializer(Origin::new).buildAndRegister(AkujoOrigins.id("origin"));

    public String clan = "", birth = "common";
    public final List<Kin> kin;
    public int renown;
    /** settled: a família já está no mundo. awake: o jogador já viu a história e recebeu a herança. */
    public boolean settled, awake;
    public BlockPos home = BlockPos.ZERO;

    public Origin() { kin = new ArrayList<>(); }
    private Origin(String c, String b, List<Kin> k, int r, boolean s, boolean a, BlockPos h) { clan = c; birth = b; kin = new ArrayList<>(k); renown = r; settled = s; awake = a; home = h; }

    public static Origin of(ServerPlayer p) { return p.getAttachedOrCreate(TYPE); }

    private static final String[][] MEN = {{"Masato", "Isamu", "Koji", "Daigo"}, {"Goen", "Ryouma", "Katsuro", "Jin"}, {"Seiichi", "Haruka", "Tomoya", "Kinji"}, {"Shigure", "Aogi", "Nagi", "Ritsu"}, {"Tatsuo", "Genma", "Yukio", "Kaito"}};
    private static final String[][] WOMEN = {{"Sachi", "Inaho", "Mugi", "Tomoe"}, {"Homura", "Benika", "Suzu", "Kagari"}, {"Kinuko", "Botan", "Chiyo", "Mayu"}, {"Asagi", "Sumire", "Fumi", "Wakana"}, {"Mizuki", "Koyuki", "Tsurara", "Nami"}};

    void roll(Random r, Clan forced) {
        Clan c = forced != null ? forced : Clan.values()[r.nextInt(5)];
        clan = c.id;
        birth = Rank.roll(r).id();
        List<String> m = new ArrayList<>(List.of(MEN[c.ordinal()])), w = new ArrayList<>(List.of(WOMEN[c.ordinal()]));
        java.util.Collections.shuffle(m, r); java.util.Collections.shuffle(w, r);
        kin.clear();
        kin.add(new Kin("father", m.removeFirst())); kin.add(new Kin("mother", w.removeFirst())); kin.add(new Kin("grandmother", w.removeFirst()));
        int s = r.nextInt(3);
        if (s != 1) kin.add(new Kin("brother", m.removeFirst()));
        if (s != 0) kin.add(new Kin("sister", w.removeFirst()));
    }
}
