package br.akujo.bonds;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

/**
 * Namoro e casamento. Só existe para personagens adultos criados para o modpack e marcados com "romance";
 * as donzelas da obra são adolescentes, e com elas o laço é sempre de amizade.
 */
public final class Romance {
    public static final int LOVE_DATE = 30, AFF_DATE = 70, LOVE_WED = 90, DAYS_WED = 4;

    static boolean open(Persona who, Speaker s, ServerPlayer p) {
        if (!who.romance || s.spouse() != null && !s.spouse().equals(p.getUUID())) return false;
        String mine = partner(p);
        return mine.isEmpty() || mine.equals(who.id);
    }

    /** Persona com quem o jogador namora ou é casado, ou vazio. */
    public static String partner(ServerPlayer p) {
        for (Map.Entry<String, Bonds.Bond> e : Bonds.of(p).bonds.entrySet()) if (!e.getValue().stage.isEmpty()) return e.getKey();
        return "";
    }
    public static boolean married(ServerPlayer p) { String k = partner(p); return !k.isEmpty() && Bonds.of(p).with(k).stage.equals("married"); }

    static Item item(String n) { return BuiltInRegistries.ITEM.get(AkujoBonds.id(n)); }

    static boolean take(ServerPlayer p, Item i) {
        for (ItemStack s : p.getInventory().items) if (s.is(i)) { s.shrink(1); return true; }
        return false;
    }

    static void addLove(Bonds.Bond b, int n) { b.love = Math.clamp(b.love + n, 0, 200); }

    static void ceremony(ServerPlayer p, net.minecraft.world.entity.Entity e, String name) {
        var l = p.serverLevel();
        for (int i = 0; i < 5; i++) l.sendParticles(ParticleTypes.CHERRY_LEAVES, p.getX(), p.getY() + 4, p.getZ(), 60, 5, 1.5, 5, 0);
        l.sendParticles(ParticleTypes.HEART, e.getX(), e.getY() + 2, e.getZ(), 20, 1.4, .8, 1.4, 0);
        l.sendParticles(ParticleTypes.FIREWORK, p.getX(), p.getY() + 3, p.getZ(), 80, .6, .6, .6, .18);
        l.playSound(null, p.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 2, .8f);
        l.playSound(null, p.blockPosition(), SoundEvents.FIREWORK_ROCKET_TWINKLE, SoundSource.PLAYERS, 1.4f, 1);
        for (ServerPlayer q : l.players()) q.sendSystemMessage(Component.translatable("msg.akujo.wedding", p.getDisplayName(), name).withColor(0xFF9AC0));
    }

    private Romance() {}
}
