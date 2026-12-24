package br.akujo.core;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerPlayer;

/** Ganchos usados para os mods do pacote conversarem sem depender uns dos outros. */
public final class AkujoEvents {
    @FunctionalInterface public interface Experience { void gain(ServerPlayer p, int amount); }

    /** Experiência de cultivo ganha por missões, ofícios, colheitas etc. O mod de RPG escuta este evento. */
    public static final Event<Experience> EXPERIENCE = EventFactory.createArrayBacked(Experience.class,
            ls -> (p, n) -> { for (Experience l : ls) l.gain(p, n); });

    @FunctionalInterface public interface Harvest { void harvest(ServerPlayer p, net.minecraft.world.level.block.state.BlockState crop); }

    /** Colheita sem destruir a planta; o mod de ofícios escuta este evento. */
    public static final Event<Harvest> HARVEST = EventFactory.createArrayBacked(Harvest.class,
            ls -> (p, s) -> { for (Harvest l : ls) l.harvest(p, s); });

    /** Renome: a fama do jogador no reino. O mod Renascer escuta este evento. */
    public static final Event<Experience> RENOWN = EventFactory.createArrayBacked(Experience.class,
            ls -> (p, n) -> { for (Experience l : ls) l.gain(p, n); });

    private AkujoEvents() {}
}
