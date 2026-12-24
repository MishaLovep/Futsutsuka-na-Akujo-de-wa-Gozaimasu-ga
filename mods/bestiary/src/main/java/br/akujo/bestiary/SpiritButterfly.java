package br.akujo.bestiary;

import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Borboleta espiritual: pura ambientação, vaga perto do chão e brilha à noite. */
public class SpiritButterfly extends AmbientCreature {
    private Vec3 goal;

    public SpiritButterfly(EntityType<? extends SpiritButterfly> t, Level l) { super(t, l); setNoGravity(true); }

    public static AttributeSupplier.Builder attributes() { return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 2); }

    public int variant() { return Math.floorMod(getUUID().hashCode(), 5); }

    @Override protected void customServerAiStep() {
        super.customServerAiStep();
        if (goal == null || random.nextInt(50) == 0 || goal.distanceToSqr(position()) < 1) {
            int x = getBlockX() + random.nextInt(13) - 6, z = getBlockZ() + random.nextInt(13) - 6;
            goal = new Vec3(x + .5, level().getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) + 1 + random.nextDouble() * 2.5, z + .5);
        }
        Vec3 d = goal.subtract(position()).normalize().scale(0.11).add(0, Mth.sin(tickCount * 0.5f) * 0.05, 0);
        setDeltaMovement(getDeltaMovement().lerp(d, 0.12));
        setYRot((float) (Mth.atan2(getDeltaMovement().z, getDeltaMovement().x) * Mth.RAD_TO_DEG) - 90);
        yBodyRot = getYRot();
    }

    @Override public boolean isPushable() { return false; }
    @Override protected void pushEntities() { }
    @Override public boolean causeFallDamage(float a, float b, DamageSource s) { return false; }
    @Override protected net.minecraft.world.entity.Entity.MovementEmission getMovementEmission() { return MovementEmission.NONE; }
}
