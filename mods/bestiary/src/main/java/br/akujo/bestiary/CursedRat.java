package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class CursedRat extends KodokuLarva {
    public CursedRat(EntityType<? extends CursedRat> t, Level l) { super(t, l); }
    @Override protected SoundEvent getAmbientSound() { return ModSounds.get("rat"); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return ModSounds.get("rat"); }
    @Override protected SoundEvent getDeathSound() { return ModSounds.get("rat"); }
}
