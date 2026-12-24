package br.akujo.bestiary;

import br.akujo.core.ModSounds;
import br.akujo.core.net.Fx;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/** Perigo que segue sozinho depois de solto: anel, lua, fileira ou explosão marcada. */
public abstract class Hazard {
    protected final Boss by; protected final float dmg; protected int age; private final Set<UUID> hit = new HashSet<>();
    protected Hazard(Boss b, float d) { by = b; dmg = d; }
    /** Verdadeiro quando acabou. */
    abstract boolean tick(ServerLevel l);
    /** Some se o chefe perder o equilíbrio. */
    boolean owned() { return age == 0; }

    boolean valid(Player p) { return p.isAlive() && !p.isSpectator() && !p.isCreative() && !hit.contains(p.getUUID()); }
    void hit(Player p, Vec3 from, double push, double lift) {
        // A esquiva também conta: quem passou pelo golpe não é cobrado de novo por ele
        hit.add(p.getUUID());
        if (p.hurt(by.damageSources().mobAttack(by), dmg)) Boss.push(p, from, push, lift);
    }

    static Hazard quake(Boss b, Vec3 c, double r, int ticks, float dmg) {
        Vec3 at = b.floor(c);
        return new Hazard(b, dmg) {
            @Override boolean tick(ServerLevel l) {
                if (age == 0) { Fx.send(l, Fx.RING, at, Vec3.ZERO, b.tone(), r, ticks, 1); Fx.shake(l, at, 1.1, 1); l.playSound(null, at.x, at.y, at.z, ModSounds.get("slam"), net.minecraft.sounds.SoundSource.HOSTILE, 2, 1.1f); }
                double now = r * ++age / ticks;
                for (Player p : java.util.List.copyOf(l.players())) if (valid(p)) { double d = p.position().subtract(at).horizontalDistance(); if (Math.abs(d - now) < .75 && p.getY() - at.y < .55 && p.getY() - at.y > -1.5) hit(p, at, .6, .45); }
                return age >= ticks;
            }
        };
    }

    static Hazard crescent(Boss b, Vec3 from, Vec3 dir, double len, double width, int ticks, float dmg) {
        Vec3 d = dir.multiply(1, 0, 1).normalize();
        return new Hazard(b, dmg) {
            @Override boolean tick(ServerLevel l) {
                if (age == 0) { Fx.send(l, Fx.WAVE, from, d.scale(len), b.tone(), width, ticks); l.playSound(null, from.x, from.y, from.z, ModSounds.get("whoosh"), net.minecraft.sounds.SoundSource.HOSTILE, 2, .8f); }
                Vec3 o = from.add(d.scale(len * ++age / ticks));
                for (Player p : java.util.List.copyOf(l.players())) if (valid(p)) { Vec3 q = p.position().subtract(o); double f = q.dot(d), s = Math.abs(q.x * -d.z + q.z * d.x), k = s / width; if (s < width && Math.abs(f + k * k * width * .45) < .95 && Math.abs(q.y) < 1.6) hit(p, o.subtract(d), .9, .4); }
                return age >= ticks;
            }
        };
    }

    static Hazard line(Boss b, Vec3 from, Vec3 dir, double len, double width, int delay, float dmg, int kind) {
        Vec3 d = dir.multiply(1, 0, 1).normalize(), o = b.floor(from); float yaw = (float) (Math.atan2(d.z, d.x) * 180 / Math.PI) - 90;
        return new Hazard(b, dmg) {
            @Override boolean tick(ServerLevel l) {
                if (age == 0) Signal.send(b, o, len, yaw, (float) -width / 2, delay);
                if (++age < delay) return false;
                if (kind < 0) return true; // só o aviso
                if (age == delay) {
                    if (kind == Fx.BEAM) { Fx.send(l, Fx.BEAM, o.add(0, 1, 0), d.scale(len), b.tone(), width * .22, 12); l.playSound(null, o.x, o.y, o.z, ModSounds.get("blade"), net.minecraft.sounds.SoundSource.HOSTILE, 1.6f, 1.1f); }
                    else { Fx.send(l, kind, o, d.scale(len), b.tone(), width, 30); l.playSound(null, o.x, o.y, o.z, ModSounds.get("slam"), net.minecraft.sounds.SoundSource.HOSTILE, 1.4f, 1.4f); }
                }
                double k = kind == Fx.BEAM ? len : len * (age - delay + 1) / 7.;
                for (Player p : java.util.List.copyOf(l.players())) if (valid(p)) { Vec3 q = p.position().subtract(o); double f = q.dot(d), s = Math.abs(q.x * -d.z + q.z * d.x); if (f > -.5 && f < Math.min(len, k) + .4 && s < width / 2 + .3 && q.y > -1.5 && q.y < 2) hit(p, p.position().subtract(d), .35, .5); }
                return age >= delay + (kind == Fx.BEAM ? 2 : 7);
            }
        };
    }

    static Hazard blast(Boss b, Vec3 at, double r, int delay, float dmg, int kind) {
        Vec3 o = b.floor(at);
        return new Hazard(b, dmg) {
            @Override boolean tick(ServerLevel l) {
                if (age == 0) { b.warn(o, r, delay); if (kind == Fx.METEOR) Fx.send(l, Fx.METEOR, o, new Vec3(l.random.nextGaussian() * 4, 17, l.random.nextGaussian() * 4), b.tone(), r * .5, delay); }
                if (++age < delay) return false;
                switch (kind) {
                    case Fx.BOLT -> { Fx.send(l, Fx.BOLT, o.add(0, 26, 0), new Vec3(0, -26, 0), b.tone(), .3, 14); Fx.send(l, Fx.IMPACT, o.add(0, .6, 0), b.tone(), r, 12); Fx.send(l, Fx.CRACK, o, b.tone(), r * 1.2, 36); }
                    case Fx.METEOR -> { Fx.send(l, Fx.BURST, o.add(0, .3, 0), b.tone(), r * .8, 24); Fx.send(l, Fx.RING, o, b.tone(), r * 1.2, 14); }
                    case Fx.SPIKES -> Fx.send(l, Fx.SPIKES, o, b.tone(), r, 26);
                    default -> { Fx.send(l, Fx.PILLAR, o, b.tone(), r * .55, 20); Fx.send(l, Fx.BURST, o.add(0, .2, 0), b.tone(), r * .6, 20); }
                }
                Fx.shake(l, o, .5, 1); l.playSound(null, o.x, o.y, o.z, ModSounds.get(kind == Fx.BOLT ? "thunder" : kind == Fx.SPIKES ? "ice" : "slam"), net.minecraft.sounds.SoundSource.HOSTILE, 1.5f, 1.1f + l.random.nextFloat() * .2f);
                for (Player p : java.util.List.copyOf(l.players())) if (valid(p) && Math.abs(p.getY() - o.y) < 3 && p.position().subtract(o).horizontalDistance() < r + .2) hit(p, o, .4, .5);
                return true;
            }
        };
    }
}
