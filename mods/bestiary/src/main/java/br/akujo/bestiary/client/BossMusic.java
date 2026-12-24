package br.akujo.bestiary.client;

import br.akujo.bestiary.AkujoBestiary;
import br.akujo.bestiary.Boss;
import br.akujo.bestiary.CelestialDragon;
import br.akujo.core.ModSounds;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

/** Tema de batalha: entra com o chefe e some aos poucos quando ele cai. */
final class BossMusic extends AbstractTickableSoundInstance {
    private static BossMusic now; private static Boss foe;
    private final String name; private boolean out;
    private BossMusic(String n) { super(ModSounds.get(n), SoundSource.MUSIC, SoundInstance.createUnseededRandom()); name = n; looping = true; delay = 0; volume = .01f; relative = true; }
    @Override public boolean canStartSilent() { return true; }
    @Override public void tick() { volume = Math.clamp(volume + (out ? -.02f : .02f), 0, .85f); if (out && volume <= 0) stop(); }

    static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.level == null || mc.player == null) { now = null; foe = null; return; }
            if (mc.level.getGameTime() % 10 == 0) { foe = null; double best = 60 * 60; for (Entity e : mc.level.entitiesForRendering()) if (e instanceof Boss b && b.isAlive() && b.distanceToSqr(mc.player) < best) { best = b.distanceToSqr(mc.player); foe = b; } }
            String want = foe == null || !foe.isAlive() ? null : foe instanceof CelestialDragon ? "battle_dragon" : foe.getType().is(AkujoBestiary.LEGENDS) ? "battle_legend" : "battle_clan";
            if (now != null && !now.name.equals(want)) { now.out = true; now = null; }
            if (want != null && now == null) { mc.getMusicManager().stopPlaying(); mc.getSoundManager().play(now = new BossMusic(want)); }
            if (now != null && mc.level.getGameTime() % 40 == 0) mc.getMusicManager().stopPlaying();
        });
    }
}
