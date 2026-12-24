package br.akujo.core;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

/** Sons próprios; a lista vem de tools/gen_sounds.py. */
public final class ModSounds {
    private static final Map<String, SoundEvent> ALL = new HashMap<>();

    static void init() {
        try (var r = new BufferedReader(new InputStreamReader(ModSounds.class.getResourceAsStream("/assets/akujo_core/sound_names.txt")))) {
            for (String n; (n = r.readLine()) != null; ) if (!n.isBlank()) ALL.put(n, Registry.register(BuiltInRegistries.SOUND_EVENT, AkujoCore.id(n), SoundEvent.createVariableRangeEvent(AkujoCore.id(n))));
        } catch (IOException e) { throw new IllegalStateException(e); }
    }

    public static SoundEvent get(String n) {
        SoundEvent s = ALL.get(n);
        if (s == null) throw new IllegalArgumentException("Som inexistente: " + n);
        return s;
    }
    private ModSounds() {}
}
