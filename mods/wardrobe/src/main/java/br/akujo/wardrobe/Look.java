package br.akujo.wardrobe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * O que a pessoa está vestindo. Sem roupa escolhida, vale a skin dela; a cabeça é sempre a da skin.
 * body: 0 segue a skin, 1 braço largo (clássico), 2 braço fino (slim).
 */
public record Look(String outfit, int tone, String accessory, int body, boolean armor) {
    public static final Look NONE = new Look("", 0, "", 0, true);
    public static final Codec<Look> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.optionalFieldOf("outfit", "").forGetter(Look::outfit), Codec.INT.optionalFieldOf("tone", 0).forGetter(Look::tone),
            Codec.STRING.optionalFieldOf("accessory", "").forGetter(Look::accessory), Codec.INT.optionalFieldOf("body", 0).forGetter(Look::body), Codec.BOOL.optionalFieldOf("armor", true).forGetter(Look::armor)).apply(i, Look::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, Look> STREAM = StreamCodec.of((b, l) -> { b.writeUtf(l.outfit, 48); b.writeByte(l.tone); b.writeUtf(l.accessory, 48); b.writeByte(l.body); b.writeBoolean(l.armor); },
            b -> new Look(b.readUtf(48), b.readByte(), b.readUtf(48), b.readByte(), b.readBoolean()));
    public boolean dressed() { return !outfit.isEmpty(); }
    public Look wear(String o) { return new Look(o, tone, accessory, body, armor); }
    public Look tone(int t) { return new Look(outfit, t, accessory, body, armor); }
    public Look accessory(String a) { return new Look(outfit, tone, a, body, armor); }
    public Look body(int b) { return new Look(outfit, tone, accessory, b, armor); }
    public Look armor(boolean a) { return new Look(outfit, tone, accessory, body, a); }
}
