package br.akujo.map;

import br.akujo.realm.Realm;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** O que o jogador já viu do reino: uma grade de células e os lugares descobertos. */
public class Explored {
    public static final int CELL = 24, SIZE = 92;
    public static final Codec<Explored> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.optionalFieldOf("cells", "").forGetter(e -> Base64.getEncoder().encodeToString(e.cells)),
            Codec.STRING.listOf().optionalFieldOf("sites", List.of()).forGetter(e -> e.sites),
            Codec.STRING.optionalFieldOf("target", "").forGetter(e -> e.target),
            Codec.BOOL.optionalFieldOf("given", false).forGetter(e -> e.given)).apply(i, Explored::new));
    public static final AttachmentType<Explored> TYPE = AttachmentRegistry.<Explored>builder().persistent(CODEC).copyOnDeath()
            .initializer(() -> new Explored("", List.of(), "", false)).buildAndRegister(AkujoMap.id("explored"));

    public final byte[] cells;
    public final List<String> sites;
    public String target;
    public boolean given;
    /** Última região visitada; só para avisar a mudança. */
    String region = "?";

    private Explored(String c, List<String> s, String t, boolean g) {
        byte[] b = c.isEmpty() ? new byte[0] : Base64.getDecoder().decode(c);
        cells = java.util.Arrays.copyOf(b, SIZE * SIZE / 8 + 1);
        sites = new ArrayList<>(s); target = t; given = g;
    }

    public static Explored of(ServerPlayer p) { return p.getAttachedOrCreate(TYPE); }
    public static boolean get(byte[] c, int x, int z) { if (x < 0 || z < 0 || x >= SIZE || z >= SIZE) return false; int i = z * SIZE + x; return (c[i >> 3] >> (i & 7) & 1) != 0; }

    /** Revela um círculo em volta do ponto. Devolve true se algo novo apareceu. */
    boolean reveal(Realm r, double x, double z, int radius) {
        double gx = (x - r.cx) / CELL + SIZE / 2.0, gz = (z - r.cz) / CELL + SIZE / 2.0;
        boolean any = false;
        for (int i = (int) gx - radius; i <= gx + radius; i++) for (int j = (int) gz - radius; j <= gz + radius; j++) {
            if (i < 0 || j < 0 || i >= SIZE || j >= SIZE || Math.hypot(i + .5 - gx, j + .5 - gz) > radius || get(cells, i, j)) continue;
            int k = j * SIZE + i;
            cells[k >> 3] |= (byte) (1 << (k & 7));
            any = true;
        }
        return any;
    }
}
