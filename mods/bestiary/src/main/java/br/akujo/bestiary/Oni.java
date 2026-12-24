package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Oni azul: lento, forte e barulhento. */
public class Oni extends Yokai {
    public Oni(EntityType<? extends Oni> t, Level l) { super(t, l, "oni_idle", false); xpReward = 12; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get("oni_hurt"); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.get("oni_roar"); }
}
