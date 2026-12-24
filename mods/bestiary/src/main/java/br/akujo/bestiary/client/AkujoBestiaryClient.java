package br.akujo.bestiary.client;

import br.akujo.bestiary.AkujoBestiary;
import br.akujo.core.client.Beast;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

public class AkujoBestiaryClient implements ClientModInitializer {
    private static <T extends LivingEntity> void reg(EntityType<T> t, String n, float scale, float shadow, Beast.Animator<T> a) { EntityRendererRegistry.register(t, c -> new Beast<>(c, AkujoBestiary.id(n), scale, shadow, a)); }

    @Override public void onInitializeClient() {
        Sigil.init();
        EntityRendererRegistry.register(AkujoBestiary.CELESTIAL_DRAGON, Chained.Dragon::new);
        EntityRendererRegistry.register(AkujoBestiary.KODOKU_QUEEN, Chained.Queen::new);
        reg(AkujoBestiary.TRIAL_LION, "trial_lion", 1.1f, 1, Poses::lion); reg(AkujoBestiary.KYUUBI, "kyuubi", 1.1f, 1, Poses::kyuubi); reg(AkujoBestiary.YUKI_ONNA, "yuki_onna", 1.1f, .5f, Poses::yuki);
        reg(AkujoBestiary.SHUTEN, "shuten", 1.15f, 1.1f, Poses::shuten); reg(AkujoBestiary.TENGU, "tengu", 1.1f, .7f, Poses::tengu); reg(AkujoBestiary.JOROGUMO, "jorogumo", 1.05f, 1.4f, Poses::jorogumo);
        reg(AkujoBestiary.ONI, "oni", 1, .5f, Poses::oni); reg(AkujoBestiary.KARAKASA, "karakasa", 1, .4f, Poses::karakasa); reg(AkujoBestiary.KAPPA, "kappa", 1, .4f, Poses::kappa);
        reg(AkujoBestiary.KODOKU_LARVA, "kodoku_larva", 1, .3f, Poses::larva); reg(AkujoBestiary.CURSED_RAT, "cursed_rat", 1, .3f, Poses::rat); reg(AkujoBestiary.ONRYO, "onryo", 1, .3f, Poses::ghost); reg(AkujoBestiary.SPIRIT_BUTTERFLY, "spirit_butterfly", .8f, .1f, Poses::butterfly);
        HudRenderCallback.EVENT.register((g, dt) -> BossBar.draw(g));
        ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> { BossBar.clear(); Sigil.clear(); });
    }
}
