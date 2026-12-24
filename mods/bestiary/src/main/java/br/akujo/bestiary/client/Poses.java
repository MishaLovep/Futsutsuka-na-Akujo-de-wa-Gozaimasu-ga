package br.akujo.bestiary.client;

import br.akujo.bestiary.*;
import br.akujo.core.client.Beast;
import br.akujo.core.client.Beast.Now;
import br.akujo.core.mesh.Rig;
import net.minecraft.util.Mth;

/** Coreografia de cada criatura: parada, passo, golpe e cada ataque especial. */
final class Poses {
    /** Postura de entrada e de fúria: encolhe, depois se abre rugindo. */
    private static float roar(Boss e, Now n) {
        if (e.action() == Boss.INTRO) return n.hump(22, 30, 50, 60);
        if (e.action() == Boss.FURY) return n.hump(6, 14, 32, 40);
        return 0;
    }

    static void lion(Rig r, TrialLion e, Now n) {
        Beast.alive(r, n, .8f); Beast.gait(r, n, .55f, .95f);
        r.get("mane").scale = 1 + n.sin(.075, 0) * .012f;
        float a = Mth.sin(n.attack() * Mth.PI), q = Math.max(roar(e, n), e.action() == TrialLion.ROAR ? n.hump(4, 14, 26, 34) : 0);
        r.get("leg_fr").turn(-1.35 * a, 0, -.3 * a); r.get("shin_fr").turn(.5 * a, 0, 0); r.get("head").turn(-.2 * a, .35 * a, 0);
        r.get("head").turn(-.55 * q, 0, Mth.sin(n.t() * 1.4f) * .05 * q); r.get("jaw").turn(Math.max(a * .5, q * (.7 + .08 * Mth.sin(n.t() * 1.9f))) + .04, 0, 0); r.get("mane").scale += .13f * q; r.get("body").turn(-.12 * q, 0, 0);
        if (e.action() == TrialLion.LEAP) {
            float crouch = n.hump(0, 8, 10, 13), air = n.hump(11, 14, 26, 34);
            r.get("body").oy -= 3 * crouch; r.get("body").turn(.14 * crouch - .3 * air, 0, 0);
            for (String s : new String[]{"fl", "fr"}) { r.get("leg_" + s).turn(.5 * crouch - 1.15 * air, 0, 0); r.get("shin_" + s).turn(-.6 * crouch + .3 * air, 0, 0); }
            for (String s : new String[]{"bl", "br"}) { r.get("leg_" + s).turn(-.5 * crouch + .95 * air, 0, 0); r.get("shin_" + s).turn(.9 * crouch, 0, 0); }
            r.get("jaw").turn(.6 * air, 0, 0);
        }
        if (e.preparation(n.dt())>0) { float k=e.preparation(n.dt()); r.get("mane").turn(-.18*k,0,0); r.get("leg_fr").turn(-.8*k,0,-.28*k); }
    }

    static void kyuubi(Rig r, Kyuubi e, Now n) {
        Beast.alive(r, n, .8f); Beast.gait(r, n, .6f, 1);
        int act = e.action();
        float q = roar(e, n), fire = act == Kyuubi.FOXFIRE ? n.hump(2, 14, 50, 60) : 0, sweep = act == Kyuubi.TAILS ? n.ramp(8, 24) * (1 - n.ramp(26, 32)) : 0;
        for (int i = 0; i < 9; i++) { // cada cauda num tempo próprio
            float ph = i * .7f, side = (i - 4) * .06f, w = n.sin(.07, ph) * .16f, up = Math.max(q, fire) * .5f;
            r.get("t" + i + "a").turn(w * .8 + up + n.speed() * -.45, n.sin(.05, ph) * .14 + side * (q + fire) * 1.6, 0);
            r.get("t" + i + "b").turn(n.sin(.07, ph - .9) * .22 + up * .3, n.sin(.05, ph - .7) * .18, 0);
            r.get("t" + i + "c").turn(n.sin(.07, ph - 1.8) * .28, n.sin(.05, ph - 1.5) * .22, 0);
            if (act == Kyuubi.TAILS) r.get("t" + i + "a").turn(-.9 * sweep, 0, 0);
        }
        if (act == Kyuubi.TAILS) { float spin = n.ramp(18, 27); r.get("root").turn(0, spin * Math.PI * 2, 0); r.get("body").oy -= 3 * n.hump(4, 14, 22, 30); }
        float a = Mth.sin(n.attack() * Mth.PI);
        r.get("neck").turn(.5 * a - .5 * q - .25 * fire, 0, 0); r.get("head").turn(-.3 * q - .2 * fire, 0, 0); r.get("jaw").turn(.55 * Math.max(a, Math.max(q, fire * .4f)), 0, 0);
        r.get("leg_fr").turn(-.9 * a, 0, 0); r.get("leg_fl").turn(-.6 * a, 0, 0);
        if (act == Kyuubi.POUNCE) { float c = n.hump(0, 9, 11, 14), f = n.hump(12, 15, 30, 36); r.get("body").oy -= 5 * c; r.get("body").turn(.2 * c - .35 * f, 0, 0); for (String s : new String[]{"fl", "fr"}) { r.get("leg_" + s).turn(.5 * c - 1.3 * f, 0, 0); r.get("shin_" + s).turn(-.8 * c, 0, 0); } for (String s : new String[]{"bl", "br"}) { r.get("leg_" + s).turn(-.6 * c + 1.1 * f, 0, 0); r.get("shin_" + s).turn(1.1 * c, 0, 0); } r.get("jaw").turn(.6 * f, 0, 0); }
        if (act == Kyuubi.MIRAGE) { float s = 1 - n.hump(2, 9, 10, 18); for (String b : new String[]{"root"}) { r.get(b).sx = r.get(b).sz = Math.max(.05f, s); r.get(b).sy = 1 + (1 - s) * .5f; } }
        if (e.preparation(n.dt())>0) { float k=e.preparation(n.dt()); r.get("neck").turn(-.21*k,.35*k,0); r.get("jaw").turn(.54*k,0,0); }
    }

    static void yuki(Rig r, YukiOnna e, Now n) {
        Beast.alive(r, n, .7f);
        r.get("root").oy = 5 + n.sin(.07, 0) * 1.6f; r.get("root").turn(n.speed() * .28, 0, n.sin(.04, 0) * .04);
        r.get("skirt").turn(n.speed() * .35 + n.sin(.08, 0) * .04, 0, 0); r.get("skirt2").turn(n.speed() * .35 + n.sin(.08, -.9) * .07, 0, n.sin(.05, 0) * .05); r.get("mist").turn(n.speed() * .3 + n.sin(.08, -1.8) * .1, 0, n.sin(.05, -1) * .07); r.get("mist").sx = r.get("mist").sz = 1 + n.sin(.09, 0) * .05f;
        r.get("armR").turn(-.45, .3, .1); r.get("armL").turn(-.45, -.3, -.1); r.get("foreR").turn(-.5, 0, 0); r.get("foreL").turn(-.5, 0, 0);
        // Na frente do rosto os cristais descem até a faixa da veste.
        float o = n.t() * .06f, orbit = Mth.sin(o);
        r.get("shardL").ox = Mth.cos(o) * 15 - 13;
        r.get("shardL").oz = orbit * 15;
        r.get("shardR").ox = -Mth.cos(o) * 15 + 13;
        r.get("shardR").oz = -orbit * 15;
        r.get("shardL").oy = n.sin(.1, 0)*2 - 18*Math.max(0, orbit)*Math.max(0, orbit);
        r.get("shardR").oy = n.sin(.1, 2)*2 - 18*Math.min(0, orbit)*Math.min(0, orbit);
        r.get("shardL").yr = r.get("shardR").yr = o * 3;
        r.get("orb").yr = o * 2; r.get("orb").xr = o; r.get("orb").scale = .5f + n.sin(.12, 0) * .08f; r.get("orb").oy = -6; r.get("orb").oz = -1;
        int act = e.action(); float q = roar(e, n), a = Mth.sin(n.attack() * Mth.PI);
        r.get("armR").turn(-1.2 * a, 0, -.3 * a); r.get("torso").turn(.2 * a, .3 * a, 0);
        float open = Math.max(q, act == YukiOnna.BLIZZARD ? n.hump(4, 18, 60, 70) : 0);
        r.get("armR").turn(-.7 * open, .5 * open, -1.35 * open); r.get("armL").turn(-.7 * open, -.5 * open, 1.35 * open); r.get("head").turn(-.4 * open, 0, 0); r.get("hair").turn(.7 * open, 0, 0); r.get("hair2").turn(.5 * open, 0, 0); r.get("lockL").turn(0, 0, .5 * open); r.get("lockR").turn(0, 0, -.5 * open); r.get("orb").scale += open;
        if (act == YukiOnna.BLIZZARD) r.get("root").yr = n.ramp(10, 64) * 12.566f;
        if (act == YukiOnna.SHARDS) { float c = n.hump(2, 14, 36, 44), j = Math.max(0, n.sin(.8, 0)) * c; r.get("armR").turn(-1.1 * c - .25 * j, 0, 0); r.get("armL").turn(-1.1 * c - .25 * j, 0, 0); r.get("orb").scale += .7f * c; r.get("orb").oz += 5 * c; }
        if (act == YukiOnna.VANISH) { float s = Math.max(.02f, 1 - n.hump(0, 5, 7, 14)); r.get("root").sx = r.get("root").sz = s; float up = n.hump(12, 26, 31, 35); r.get("armR").turn(-2.4 * up, 0, 0); r.get("armL").turn(-2.4 * up, 0, 0); float down = n.hump(32, 35, 40, 46); r.get("armR").turn(.4 * down, 0, 0); r.get("armL").turn(.4 * down, 0, 0); r.get("torso").turn(.4 * down, 0, 0); }
        if (e.preparation(n.dt())>0) { float k=e.preparation(n.dt()); r.get("armR").turn(-1.1*k,.32*k,-.41*k); r.get("torso").turn(-.14*k,.24*k,0); }
    }

    static void shuten(Rig r, Shuten e, Now n) {
        Beast.alive(r, n, .7f); Beast.stride(r, n, .5f, .75f);
        r.get("beads").turn(n.speed() * .1, 0, n.sin(.07, 0) * .04); r.get("gourd").turn(Mth.sin(n.walk() * .5f) * n.speed() * .4, 0, n.sin(.06, 0) * .08); r.get("armR").turn(-.15, 0, 0);
        int act = e.action(); float q = roar(e, n), a = n.attack();
        r.get("armR").turn(-2.2 * Mth.sin(Math.min(1, a * 2) * Mth.HALF_PI) * (a > 0 ? 1 - a : 0), 0, 0); r.get("torso").turn(.25 * Mth.sin(a * Mth.PI), -.3 * Mth.sin(a * Mth.PI), 0);
        r.get("armR").turn(-.5 * q, 0, -1.2 * q); r.get("armL").turn(-.5 * q, 0, 1.2 * q); r.get("head").turn(-.5 * q, 0, Mth.sin(n.t() * 1.5f) * .05 * q); r.get("torso").turn(-.2 * q, 0, 0); r.get("torso").scale = 1 + .06f * q;
        switch (act) {
            case Shuten.SMASH -> { float up = n.hump(2, 16, 23, 26), hit = n.hump(24, 27, 33, 40); r.get("armR").turn(-2.7 * up + .1 * hit, .2 * up, 0); r.get("armL").turn(-2.6 * up, -.5 * up, 0); r.get("torso").turn(-.35 * up + .75 * hit, 0, 0); r.get("armR").turn(-.9 * hit, 0, 0); r.get("armL").turn(-.9 * hit, 0, 0); r.get("hips").oy -= 3 * hit; r.get("legL").turn(-.4 * hit, 0, 0); r.get("shinL").turn(.5 * hit, 0, 0); r.get("root").oy = 2.5f * up; }
            case Shuten.CHARGE -> { float paw = n.hump(0, 4, 14, 18), go = n.hump(17, 20, 44, 52); r.get("torso").turn(.35 * paw + .7 * go, 0, 0); r.get("legR").turn(Mth.sin(n.t() * .9f) * .6 * paw, 0, 0); r.get("head").turn(-.3 * paw - .5 * go, 0, 0); r.get("armR").turn(.9 * go, 0, -.4 * go); r.get("armL").turn(.9 * go, 0, .4 * go); }
            case Shuten.SAKE -> { float d = n.hump(2, 8, 16, 21), b = n.hump(20, 24, 52, 60); r.get("armL").turn(-2.2 * d, -.5 * d, 0); r.get("foreL").turn(-1.1 * d, 0, 0); r.get("head").turn(-.7 * d + .15 * b, 0, 0); r.get("torso").turn(-.2 * d + .25 * b, 0, 0); r.get("gourd").ox = -4 * d; r.get("gourd").oy = 21 * d; r.get("gourd").oz = 9 * d; r.get("gourd").turn(2.2 * d, 0, 0); r.get("armR").turn(0, 0, -.6 * b); r.get("armL").turn(0, 0, .6 * b); }
            case Shuten.CALL -> { float c = n.hump(4, 14, 30, 40); r.get("armR").turn(-2.9 * c, 0, 0); r.get("head").turn(-.5 * c, 0, 0); }
            default -> { }
        }
        if (e.preparation(n.dt())>0) { float k=e.preparation(n.dt()); r.get("armR").turn(-1.9*k,.32*k,-.48*k); r.get("torso").turn(-.14*k,.52*k,0); }
    }

    static void tengu(Rig r, Tengu e, Now n) {
        Beast.alive(r, n, .75f); Beast.stride(r, n, .62f, .85f);
        boolean air = !e.onGround();
        float flap = air ? n.sin(.55, 0) : n.sin(.06, 0) * .08f, ex = air ? 1 : 0, lag = air ? n.sin(.55, -.9) : 0;
        r.get("wingL").turn(0, (-.55 + ex * .35), .25 + flap * (air ? .75 : 1)); r.get("wingR").turn(0, (.55 - ex * .35), -.25 - flap * (air ? .75 : 1)); r.get("tipL").turn(0, -.7 + ex * .7, lag * .6 - .2); r.get("tipR").turn(0, .7 - ex * .7, -lag * .6 + .2);
        if (air) { r.get("root").oy = flap * -1.6f; r.get("legR").turn(.35, 0, 0); r.get("legL").turn(.15, 0, 0); r.get("shinR").turn(.6, 0, 0); r.get("shinL").turn(.35, 0, 0); }
        r.get("armR").turn(-.35, 0, 0); r.get("armL").turn(-.25, 0, 0);
        int act = e.action(); float q = roar(e, n), a = Mth.sin(n.attack() * Mth.PI);
        r.get("armR").turn(-1.3 * a, -.4 * a, 0); r.get("torso").turn(.1 * a, -.35 * a, 0);
        r.get("wingL").turn(0, .5 * q, .9 * q); r.get("wingR").turn(0, -.5 * q, -.9 * q); r.get("tipL").turn(0, .6 * q, .3 * q); r.get("tipR").turn(0, -.6 * q, -.3 * q); r.get("head").turn(-.45 * q, 0, 0); r.get("armR").turn(-.6 * q, 0, -.8 * q); r.get("armL").turn(-.6 * q, 0, .8 * q);
        if (act == Tengu.GUST) { float back = n.hump(2, 16, 19, 23), blow = n.hump(20, 24, 30, 36); r.get("armR").turn(-1.2 * back - 1.5 * blow, 1.2 * back - 1.1 * blow, 0); r.get("torso").turn(0, .6 * back - .7 * blow, 0); r.get("wingL").turn(0, 0, .8 * back); r.get("wingR").turn(0, 0, -.8 * back); }
        if (act == Tengu.FEATHERS) { float c = n.hump(4, 14, 48, 56); r.get("wingL").turn(0, .5 * c, .5 * c); r.get("wingR").turn(0, -.5 * c, -.5 * c); r.get("armR").turn(-1.3 * c + n.sin(1, 0) * .3 * c, 0, 0); }
        if (act == Tengu.DIVE) { float d = n.ramp(30, 34) * (1 - n.ramp(58, 66)); r.get("root").turn(1.25 * d, 0, 0); r.get("wingL").turn(0, -.9 * d, .6 * d); r.get("wingR").turn(0, .9 * d, -.6 * d); r.get("armL").turn(-2.4 * d, 0, 0); r.get("head").turn(-.8 * d, 0, 0); }
        if (act == Tengu.WHIRL) { float c = n.hump(4, 14, 80, 90); r.get("armR").turn(-2.6 * c, 0, 0); r.get("fan").turn(0, 0, n.t() * .6 * c); r.get("armL").turn(-.7 * c, 0, .5 * c); }
        if (e.preparation(n.dt())>0) { float k=e.preparation(n.dt()); r.get("armR").turn(-1.7*k,.28*k,-.62*k); r.get("torso").turn(-.17*k,.37*k,0); }
    }

    static void jorogumo(Rig r, Jorogumo e, Now n) {
        Beast.alive(r, n, .8f);
        r.get("abdomen").turn(n.sin(.07, 0) * .05, n.sin(.05, 0) * .06, 0); r.get("abdomen").scale = 1 + n.sin(.09, 0) * .02f; r.get("body").oy = n.sin(.07, 1) * .5f;
        int act = e.action(); float q = roar(e, n), crouch = act == Jorogumo.POUNCE ? n.hump(0, 14, 18, 21) : 0, air = act == Jorogumo.POUNCE ? n.hump(20, 23, 34, 44) : 0, rain = act == Jorogumo.RAIN ? n.hump(4, 14, 52, 60) : 0, web = act == Jorogumo.WEB ? n.hump(4, 18, 30, 40) : 0;
        r.get("body").oy += -4 * crouch + 3 * q; r.get("body").turn(-.25 * q + .15 * crouch - .3 * air, 0, 0);
        for (int i = 0; i < 4; i++) for (int s = -1; s <= 1; s += 2) { // tetrápodes alternados
            float ph = n.walk() * .9f + (i + (s > 0 ? 0 : 1)) * Mth.PI + i * .35f, sw = Mth.sin(ph) * n.speed() * .5f, lift = Math.max(0, Mth.cos(ph)) * n.speed() * .5f, tap = Math.max(0, n.sin(.05, i * 1.7 + s) - .9f) * 2.5f, up = (i == 0 ? 1.1f : .15f) * Math.max(q, rain);
            String id = i + (s > 0 ? "L" : "R");
            r.get("l" + id).turn(0, sw * s, (lift + tap + up + .35 * crouch - .3 * air) * s); r.get("k" + id).turn(0, 0, (-lift * .6 - .4 * crouch + .7 * air) * s);
        }
        float a = Mth.sin(n.attack() * Mth.PI);
        for (String s : new String[]{"0L", "0R"}) { int g = s.endsWith("L") ? 1 : -1; r.get("l" + s).turn(0, -.5 * a * g, .9 * a * g); r.get("k" + s).turn(0, 0, .5 * a * g); }
        r.get("armR").turn(-.55, .4, 0); r.get("armL").turn(-.55, -.4, 0); r.get("foreR").turn(-.8, 0, 0); r.get("foreL").turn(-.8, 0, 0);
        r.get("armR").turn(-1.6 * rain - .8 * web - .6 * q, 0, -.5 * rain - .8 * q); r.get("armL").turn(-1.6 * rain - .8 * web - .6 * q, 0, .5 * rain + .8 * q); r.get("head").turn(-.4 * rain - .3 * q, 0, n.sin(.03, 0) * .1); r.get("torso").turn(.2 * web, n.sin(.04, 0) * .06, 0);
        if (e.preparation(n.dt())>0) { float k=e.preparation(n.dt()); r.get("l0R").turn(0,-.4*k,-.48*k); r.get("l0L").turn(0,.4*k,.48*k); }
    }

    static void oni(Rig r, Oni e, Now n) {
        Beast.alive(r, n, .8f); Beast.stride(r, n, .6f, .9f);
        float a = n.attack(), w = a > 0 ? Mth.sin(Math.min(1, a * 1.8f) * Mth.HALF_PI) : 0;
        r.get("armR").turn(-2.4 * w * (1 - a) - .2, 0, 0); r.get("torso").turn(.4 * Mth.sin(a * Mth.PI), 0, 0);
    }

    static void kappa(Rig r, Yokai e, Now n) {
        Beast.alive(r, n, .8f); Beast.stride(r, n, .8f, .9f);
        r.get("torso").turn(.12, 0, Mth.sin(n.walk() * .8f) * n.speed() * .14); float a = Mth.sin(n.attack() * Mth.PI); r.get("armR").turn(-1.3 * a, 0, 0); r.get("armL").turn(-1.3 * a, 0, 0);
        if (e.isInWater()) { r.get("root").turn(1.1, 0, 0); r.get("armR").turn(n.sin(.3, 0) * 1.2 - 1.4, 0, 0); r.get("armL").turn(n.sin(.3, 3.1) * 1.2 - 1.4, 0, 0); r.get("legR").turn(n.sin(.5, 0) * .6, 0, 0); r.get("legL").turn(n.sin(.5, 3.1) * .6, 0, 0); }
    }

    static void karakasa(Rig r, Yokai e, Now n) {
        float air = e.onGround() ? 0 : 1, sq = e.onGround() ? n.sin(.2, 0) * .03f : (float) Math.clamp(e.getDeltaMovement().y * .5, -.18, .22);
        r.get("body").sy = 1 + sq; r.get("body").sx = r.get("body").sz = 1 - sq * .7f; r.get("body").turn(n.pitch() * .4 + n.speed() * .2, n.yaw() * .8, n.sin(.09, 0) * .09); r.get("leg").turn(air * .5, 0, 0);
        float a = Mth.sin(n.attack() * Mth.PI); r.get("tongue").turn(n.sin(.17, 0) * .16 - 1.0 * a, n.sin(.11, 0) * .25, 0); r.get("tongue").sz = 1 + a * 1.6f; r.get("tongue2").turn(n.sin(.17, -.9) * .3 - .4 * a, n.sin(.11, -.8) * .3, 0);
        r.get("armL").turn(0, 0, .3 + n.sin(.2, 0) * .3 + air * .8); r.get("armR").turn(0, 0, -.3 - n.sin(.2, 1) * .3 - air * .8);
    }

    static void larva(Rig r, KodokuLarva e, Now n) {
        float w = n.t() * .22f + n.walk() * .9f;
        float bite = Mth.sin(n.attack() * Mth.PI);
        r.get("head").oz += 1.6f*bite;
        r.get("head").sy = 1 + .09f*bite;
        r.get("head").turn(n.pitch() * .5 - Mth.sin(n.attack() * Mth.PI) * .6, n.yaw() * .6 + Mth.sin(w) * .14, 0);
        for (int i = 0; i < 3; i++) { r.get("s" + i).turn(0, Mth.sin(w - (i + 1) * .9f) * .2, 0); r.get("s" + i).oy = Math.max(0, Mth.sin(w - i * 1.1f)) * (.3f + n.speed()); }
    }

    static void rat(Rig r, KodokuLarva e, Now n) {
        float twitch = Math.max(0, n.sin(.065,0)-.8f) * n.sin(.8,0);
        r.get("earL").turn(0,0,twitch*1.4);
        r.get("earR").turn(0,0,-twitch);
        r.get("head").oz += Mth.sin(n.attack()*Mth.PI)*1.4f;
        r.get("head").turn(n.pitch() * .6 + n.sin(.5, 0) * .03, n.yaw() * .7, 0); r.get("body").oy = Math.abs(Mth.sin(n.walk() * 1.1f)) * n.speed() * .9f; r.get("body").turn(-.25 * Mth.sin(n.attack() * Mth.PI), 0, Mth.sin(n.walk() * 1.1f) * n.speed() * .05);
        String[] id = {"fl", "fr", "bl", "br"}; float[] ph = {0, Mth.PI, Mth.PI, 0};
        for (int i = 0; i < 4; i++) r.get("leg_" + id[i]).turn(Mth.cos(n.walk() * 1.1f + ph[i]) * n.speed() * 1.1, 0, 0);
        r.get("tail").turn(n.sin(.1, 0) * .12, n.sin(.13, 0) * .4, 0); r.get("tail2").turn(n.sin(.1, -1) * .15, n.sin(.13, -1) * .5, 0);
    }

    static void ghost(Rig r, Onryo e, Now n) {
        Beast.alive(r, n, .8f);
        r.get("root").oy = 3 + n.sin(.08, 0) * 1.3f; r.get("root").turn(n.speed() * .3, 0, n.sin(.035, 0) * .08); r.get("head").turn(.12, 0, Math.max(0, n.sin(.021, 0) - .8f) * 2.2); // o pescoço pende de repente
        r.get("skirt").turn(n.speed() * .3 + n.sin(.08, 0) * .05, 0, 0); r.get("mist").turn(n.speed() * .4 + n.sin(.08, -1) * .1, 0, n.sin(.05, 0) * .08);
        float reach = e.isAggressive() ? 1 : .35f, a = Mth.sin(n.attack() * Mth.PI); r.get("armR").turn(-1.45 * reach - .5 * a + n.sin(.06, 0) * .08, .12, 0); r.get("armL").turn(-1.45 * reach - .5 * a + n.sin(.06, 1) * .08, -.12, 0); r.get("foreR").turn(.25 * reach, 0, 0); r.get("foreL").turn(.25 * reach, 0, 0);
    }

    static void butterfly(Rig r, SpiritButterfly e, Now n) {
        float rest = 1 - n.speed();
        float f = n.sin(.75,0) * (.95f - rest*.22f) + .25f;
        r.get("body").turn(-.14*n.speed(), .22*n.sin(.043,0), .18*n.sin(.09,1)); r.get("root").oy = n.sin(.75, 1.4) * .8f; r.get("body").turn(-.25, 0, 0);
        r.get("wingL").turn(0, 0, f); r.get("wingR").turn(0, 0, -f); r.get("hindL").turn(0, .25, f * .8); r.get("hindR").turn(0, -.25, -f * .8);
    }
    private Poses() {}
}
