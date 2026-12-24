package br.akujo.core.magic;

import br.akujo.core.Clan;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public class Spell {
    @FunctionalInterface public interface Action { boolean cast(ServerPlayer p, float power); }

    public final String id;
    /** null para artes que não pertencem a nenhum clã. */
    public final Clan clan;
    public final int cost;
    public final int cooldown;
    public final Action action;

    Spell(String id, Clan clan, int cost, int cooldown, Action action) {
        this.id = id; this.clan = clan; this.cost = cost; this.cooldown = cooldown; this.action = action;
    }

    public int color() { return clan == null ? 0xC79BFF : clan.text(); }
    public Component display() { return Component.translatable("spell.akujo." + id).withColor(color()); }
    public Component description() { return Component.translatable("spell.akujo." + id + ".desc"); }
}
