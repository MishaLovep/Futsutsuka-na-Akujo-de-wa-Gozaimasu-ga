package br.akujo.core.magic;

import br.akujo.core.AkujoCore;
import br.akujo.core.Clan;
import br.akujo.core.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/** Projétil de qi; o tipo define cor e efeito. */
public class SpiritBolt extends ThrowableProjectile implements ItemSupplier {
    private static final EntityDataAccessor<String> KIND = SynchedEntityData.defineId(SpiritBolt.class, EntityDataSerializers.STRING);
    private float damage = 4;

    public SpiritBolt(EntityType<? extends SpiritBolt> t, Level l) { super(t, l); }

    public SpiritBolt(Level l, LivingEntity owner, String kind, float damage) {
        super(AkujoCore.SPIRIT_BOLT, owner, l);
        entityData.set(KIND, kind);
        this.damage = damage;
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(KIND, "shu"); }
    @Override protected double getDefaultGravity() { return 0.004; }

    public String kind() { return entityData.get(KIND); }

    @Override public ItemStack getItem() { return new ItemStack(ModItems.essence(kind())); }

    @Override public void tick() {
        super.tick();
        if (level().isClientSide) {
            Clan c = Clan.byId(kind());
            int col = c == null ? 0x7A2A8C : c.color, dark = c == null ? 0x1A0620 : c.dark;
            var dir=getDeltaMovement();
            var normal=dir.cross(new net.minecraft.world.phys.Vec3(0,1,0)).normalize();
            var up=normal.cross(dir).normalize();
            // Hélice dupla e núcleo claro, alinhados com o movimento do projétil.
            for (int i=0;i<4;i++) {
                double k=i*.25, angle=(tickCount-k)*1.2+i*Math.PI;
                var p=position().subtract(dir.scale(k)).add(normal.scale(.13*Math.cos(angle))).add(up.scale(.13*Math.sin(angle)));
                level().addParticle(Spells.dust(col,dark,1.05f-.13f*i),p.x,p.y,p.z,0,0,0);
            }
            level().addParticle(Spells.dust(0xFFF9E7,col,.78f),getX(),getY(),getZ(),0,0,0);
        } else if (tickCount > 80) discard();
    }

    @Override protected boolean canHitEntity(Entity e) {
        return super.canHitEntity(e) && e != getOwner() && !(getOwner() != null && getOwner().isAlliedTo(e)) && !e.getType().is(AkujoCore.COURT);
    }

    @Override protected void onHitEntity(EntityHitResult r) {
        super.onHitEntity(r);
        if (level().isClientSide) return;
        Entity e = r.getEntity();
        // Projéteis de uma mesma salva respeitam a proteção após o primeiro acerto.
        if (!(e instanceof net.minecraft.world.entity.player.Player)) e.invulnerableTime = 0;
        if (!e.hurt(damageSources().indirectMagic(this, getOwner()), damage)) return;
        if (kind().equals("shu")) e.igniteForSeconds(4);
        if (kind().equals("curse") && e instanceof LivingEntity l)
            l.addEffect(new net.minecraft.world.effect.MobEffectInstance(br.akujo.core.ModEffects.KODOKU, 160, 0));
    }

    @Override protected void onHit(HitResult r) {
        super.onHit(r);
        if (!level().isClientSide) discard();
    }

    @Override protected void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); t.putFloat("Damage", damage); t.putString("Kind", kind()); }
    @Override protected void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        damage = t.getFloat("Damage");
        if (t.contains("Kind")) entityData.set(KIND, t.getString("Kind"));
    }
}
