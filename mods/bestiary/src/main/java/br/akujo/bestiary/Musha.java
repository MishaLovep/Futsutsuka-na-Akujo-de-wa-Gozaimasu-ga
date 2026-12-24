package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import br.akujo.core.net.Fx;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** O Musha Dourado: armadura vazia movida pela honra. Saque relâmpago, sequência de cortes e uma guarda que pune. Chefe do Clã Kin. */
public class Musha extends GroundBoss {
    public static final int IAI = 1, FLURRY = 2, COUNTER = 3, SWORDS = 4;
    public Musha(EntityType<? extends Musha> t, Level l) { super(t, l); }
    public static AttributeSupplier.Builder attributes() { return base(200, 9, 12, .31); }
    @Override protected SoundEvent roar() { return ModSounds.get("armor_roar"); }
    @Override protected int tone() { return 0xFFDC7A; }
    @Override protected double prefer() { return 5; }
    @Override protected List<Move> moves() { return List.of(Move.of(IAI, 44, 4, 17, 6).chase(), Move.of(FLURRY, 74, 0, 8, 5), Move.of(COUNTER, 56, 0, 7, 3), Move.of(SWORDS, 78, 3, 24, 4)); }
    @Override protected void begin(ServerLevel l, LivingEntity t, int id) { lock(t); if (id == COUNTER) { Fx.attach(this, Fx.GLYPH, Vec3.ZERO, tone(), 2.6, 50); playSound(ModSounds.get("koto"), 2, .8f); } if (id == IAI) playSound(ModSounds.get("koto"), 2, 1.3f); }

    @Override public boolean hurt(DamageSource s, float n) {
        // Bater nele durante a guarda chama a resposta
        if (action() == COUNTER && actionTicks < 48 && actionTicks > 14 && s.getEntity() instanceof Player p && s.getDirectEntity() == p && !level().isClientSide) {
            playSound(ModSounds.get("parry"), 2, .8f); lock(p); Fx.send(level(), Fx.IMPACT, position().add(0, 1.4, 0).add(forward().scale(.8)), tone(), 1.8, 12); actionTicks = 13; return false;
        }
        return super.hurt(s, n);
    }

    private void draw(ServerLevel l, double len) { add(Hazard.line(this, position(), forward(), len, 2.4, 1, 11, Fx.BEAM)); Vec3 e = floor(position().add(forward().scale(len - 1))); if (arena == null || e.subtract(arena).horizontalDistance() < arenaRadius) randomTeleport(e.x, e.y, e.z, false); swing(net.minecraft.world.InteractionHand.MAIN_HAND); Fx.shake(l, position(), 1.3, 1); playSound(ModSounds.get("blade"), 3, .7f); }

    @Override protected void act(ServerLevel l, LivingEntity t, int a, int left) {
        getNavigation().stop();
        switch (a) {
            case IAI -> { // mão na bainha, silêncio, e o corte já passou
                if (left > 20) { face(t); heading = getYRot(); }
                if (left == 34) Fx.attach(this, Fx.CHARGE, new Vec3(.5, 1.1, .3), tone(), .4, 14);
                if (left == 20) Signal.send(this, position(), 13, heading, -1.3f, 8);
                if (left == 12) draw(l, 13);
                if (left == 9 && enraged() && random.nextInt(10) < 6) { lock(t); actionTicks = 24; }
            }
            case FLURRY -> { // cinco cortes que avançam; o ritmo muda no meio
                int[] at = {62, 51, 40, 24, 12};
                for (int i = 0; i < 5; i++) { if (left == at[i] + 8) { lock(t); Signal.send(this, position(), 4.6, heading, 1.1f, 8); } if (left == at[i]) { dash(forward(), .8); swing(net.minecraft.world.InteractionHand.MAIN_HAND); slash(4.4, new int[]{-30, 30, -70, 0, 88}[i]); playSound(ModSounds.get("blade"), 1.8f, .8f + i * .06f); for (Player p : players(4.6)) if (inArc(p, 4.8, .3) && p.hurt(damageSources().mobAttack(this), i == 4 ? 10 : 6)) push(p, position(), .3, .2); } }
                if (left == 11) crescent(position().add(forward()), forward(), 14, 2.4, 14, 7);
            }
            case COUNTER -> { if (left == 13) Signal.send(this, position(), 5, heading, 1.4f, 5); if (left == 7) { slash(5, 0); slash(4, 60); swing(net.minecraft.world.InteractionHand.MAIN_HAND); playSound(ModSounds.get("blade"), 3, .6f); for (Player p : players(5)) if (inArc(p, 5.2, .1) && p.hurt(damageSources().mobAttack(this), 13)) push(p, position(), 1.0, .45); } }
            case SWORDS -> { // espadas de ouro caem em cruz e depois em volta
                if (left == 70 || left == 40) for (int i = -3; i <= 3; i++) { Vec3 c = t.position(); boolean x = left == 70; blast(c.add(x ? i * 2.4 : i * 1.7, 0, x ? 0 : i * 1.7), 1.35, 18 + Math.abs(i) * 2, 7, Fx.PILLAR); blast(c.add(x ? 0 : i * 1.7, 0, x ? i * 2.4 : -i * 1.7), 1.35, 18 + Math.abs(i) * 2, 7, Fx.PILLAR); }
                if (left == 16 && enraged()) for (int i = 0; i < 10; i++) { double q = i * Math.PI / 5; blast(t.position().add(Math.cos(q) * 3.4, 0, Math.sin(q) * 3.4), 1.3, 14, 7, Fx.PILLAR); }
            }
            default -> { }
        }
    }
    @Override protected SoundEvent getAmbientSound() { return null; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return net.minecraft.sounds.SoundEvents.IRON_GOLEM_HURT; }
}
