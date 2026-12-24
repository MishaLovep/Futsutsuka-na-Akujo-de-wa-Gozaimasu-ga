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

    /** Preparo e impacto de cada batida da lista (idade da ação, em ticks): devolve {preparo, impacto, qual}. */
    private static float[] beat(Now n, float... at) {
        float w = 0, h = 0; int k = 0;
        for (int i = 0; i < at.length; i++) { float a = n.hump(at[i] - 9, at[i] - 2, at[i] - 1, at[i] + 1), b = n.hump(at[i] - 1, at[i] + 1.5f, at[i] + 4, at[i] + 10); if (a > w || b > h) k = i; w = Math.max(w, a); h = Math.max(h, b); }
        return new float[]{w, h, k};
    }
    private static void smash(Rig r, float w, float h) { r.get("armR").turn(-2.6 * w - .7 * h, 0, .1 * w); r.get("armL").turn(-2.6 * w - .7 * h, 0, -.1 * w); r.get("torso").turn(-.25 * w + .65 * h, 0, 0); r.get("head").turn(-.2 * w, 0, 0); r.get("hips").oy -= 2.5f * h; }
    private static void sweep(Rig r, float w, float h, int side) { r.get("armR").turn(-1.5 * Math.max(w, h), (side > 0 ? -.9 : 1.1) * w + (side > 0 ? 1.2 : -1.2) * h, .3 * w); r.get("torso").turn(.15 * h, (side > 0 ? -.55 : .55) * w + (side > 0 ? .65 : -.65) * h, 0); r.get("armL").turn(.3 * h, 0, .4 * Math.max(w, h)); }
    private static void raise(Rig r, Now n, float k) { r.get("armR").turn(-2.5 * k + n.sin(.4, 0) * .06 * k, 0, .35 * k); r.get("armL").turn(-2.5 * k + n.sin(.4, 1) * .06 * k, 0, -.35 * k); r.get("head").turn(-.35 * k, 0, 0); r.get("torso").turn(-.12 * k, 0, 0); }
    private static void spread(Rig r, Now n, float k) { r.get("armR").turn(-.4 * k, 0, -1.35 * k + n.sin(.3, 0) * .08 * k); r.get("armL").turn(-.4 * k, 0, 1.35 * k - n.sin(.3, 0) * .08 * k); r.get("torso").turn(-.15 * k, 0, 0); r.get("head").turn(-.25 * k, 0, 0); }

    /** O que vale para todos: perder o equilíbrio, saltar para trás e os golpes novos dos guardiões. */
    static void common(Rig r, Boss e, Now n) {
        int act = e.action();
        if (act == Boss.STAGGER) { float k = n.hump(0, 6, 64, 76), z = Mth.sin(n.t() * .35f) * .05f * k; r.get("torso").turn(.55 * k, 0, z); r.get("head").turn(.55 * k, 0, z * 2); r.get("armR").turn(.35 * k, 0, -.2 * k); r.get("armL").turn(.35 * k, 0, .2 * k); if (r.has("legR")) { r.get("hips").oy -= 4 * k; r.get("legR").turn(-1.1 * k, 0, 0); r.get("shinR").turn(1.5 * k, 0, 0); r.get("legL").turn(.4 * k, 0, 0); r.get("shinL").turn(.9 * k, 0, 0); } else if (r.has("body")) { r.get("body").oy -= 4.5f * k; r.get("body").turn(.08 * k, 0, .1 * k); r.get("neck").turn(.5 * k, 0, 0); } return; }
        if (act == Boss.EVADE) { float k = n.hump(0, 3, 11, 16); r.get("root").turn(-.3 * k, 0, 0); r.get("armR").turn(-.7 * k, 0, -.5 * k); r.get("armL").turn(-.7 * k, 0, .5 * k); r.get("legR").turn(-.7 * k, 0, 0); r.get("legL").turn(-.3 * k, 0, 0); return; }
        if (e instanceof YukiOnna) switch (act) {
            case YukiOnna.GARDEN -> { float[] b = beat(n, 10, 28, 48); smash(r, b[0] * .8f, b[1] * .6f); }
            case YukiOnna.LANCE -> { float k = n.hump(6, 18, 52, 58); r.get("armR").turn(-1.5 * k, -.25 * k, 0); r.get("armL").turn(-1.5 * k, .25 * k, 0); r.get("torso").turn(.1 * k, 0, 0); }
            case YukiOnna.MOON -> { float k = n.hump(2, 14, 84, 96); raise(r, n, k); r.get("root").oy += 7 * k + n.sin(.1, 0) * k; }
            default -> { }
        } else if (e instanceof Shuten) switch (act) {
            case Shuten.STOMP -> { float[] b = beat(n, 18, 32, 46); r.get("legR").turn(-1.3 * b[0], 0, 0); r.get("shinR").turn(1.1 * b[0], 0, 0); r.get("torso").turn(-.2 * b[0] + .35 * b[1], 0, 0); r.get("armR").turn(0, 0, -.8 * b[0]); r.get("armL").turn(0, 0, .8 * b[0]); r.get("hips").oy -= 2 * b[1]; }
            case Shuten.WHEEL -> { float k = n.hump(4, 16, 68, 76); r.get("armR").turn(-1.45 * k, -1.0 * k, 0); r.get("armL").turn(-1.45 * k, .4 * k, 0); r.get("torso").turn(.25 * k, 0, 0); }
            case Shuten.ERUPT -> { float[] b = beat(n, 14, 35, 56, 72); spread(r, n, n.hump(2, 10, 74, 84) * .7f); smash(r, b[0] * .6f, b[1] * .8f); }
            default -> { }
        } else if (e instanceof Kyuubi) switch (act) {
            case Kyuubi.RUSH -> { float k = n.hump(0, 6, 66, 74); r.get("neck").turn(.5 * k, 0, 0); r.get("head").turn(-.3 * k, 0, 0); r.get("body").oy -= 2 * k; for (int i = 0; i < 9; i++) r.get("t" + i + "a").turn(-.35 * k, 0, 0); }
            case Kyuubi.FALL -> { float k = n.hump(2, 12, 78, 88); r.get("neck").turn(-.5 * k, 0, 0); r.get("head").turn(-.35 * k, 0, 0); r.get("jaw").turn(.4 * k, 0, 0); for (int i = 0; i < 9; i++) { r.get("t" + i + "a").turn(.55 * k, (i - 4) * .09 * k, 0); r.get("t" + i + "b").turn(.2 * k, 0, 0); } }
            default -> { }
        } else if (e instanceof Tengu) switch (act) {
            case Tengu.BLADES -> { float[] b = beat(n, 2, 18, 35, 52); sweep(r, b[0], b[1], b[2] % 2 == 0 ? 1 : -1); }
            case Tengu.FLASH -> { float[] b = beat(n, 20, 45, 70); r.get("torso").turn(.35 * b[0] + .5 * b[1], 0, 0); r.get("armR").turn(-.4 * b[0] - 1.7 * b[1], 1.1 * b[0] - .9 * b[1], 0); r.get("wingL").turn(0, -.5 * b[1], .5 * b[0]); r.get("wingR").turn(0, .5 * b[1], -.5 * b[0]); }
            default -> { }
        } else if (e instanceof Jorogumo) switch (act) {
            case Jorogumo.LATTICE -> raise(r, n, n.hump(0, 8, 58, 70));
            case Jorogumo.STAB -> { float[] b = beat(n, 18, 33, 51); for (int s = -1; s <= 1; s += 2) { String x = s > 0 ? "L" : "R"; r.get("l0" + x).turn(0, 0, .75 * s * b[0] - .25 * s * b[1]); r.get("k0" + x).turn(0, 0, .5 * s * b[0]); } r.get("torso").turn(-.25 * b[0] + .4 * b[1], 0, 0); r.get("body").turn(-.12 * b[0] + .1 * b[1], 0, 0); }
            default -> { }
        } else if (e instanceof TrialLion && act == TrialLion.PAWS) { float[] b = beat(n, 2, 20, 38); String x = b[2] == 1 ? "fl" : "fr"; r.get("leg_" + x).turn(-1.5 * b[0] - .5 * b[1], 0, 0); r.get("body").turn(-.15 * b[0] + .08 * b[1], 0, 0); r.get("jaw").turn(.4 * b[1], 0, 0); }
    }

    /** Chefes de clã de duas pernas (ou sem elas, no caso do Umibōzu). */
    static void champion(Rig r, Boss e, Now n) {
        Beast.alive(r, n, .7f); Beast.stride(r, n, .55f, e instanceof Jubokko ? .5f : .8f);
        float q = roar(e, n), a = Mth.sin(n.attack() * Mth.PI), p = e.preparation(n.dt()); int act = e.action();
        r.get("armR").turn(-.2, 0, 0); r.get("armR").turn(-1.7 * a - 1.8 * p, -.5 * a + .4 * p, -.3 * p); r.get("torso").turn(.2 * a - .12 * p, -.45 * a + .4 * p, 0);
        spread(r, n, q); r.get("torso").scale = 1 + .05f * q; r.get("flag").turn(n.speed() * -.3 + n.sin(.09, 0) * .05, 0, n.sin(.07, 1) * .05); r.get("beads").turn(n.speed() * .1, 0, n.sin(.07, 0) * .05);
        if (r.has("skirt")) { r.get("skirt").turn(n.sin(.07, 0) * .04, n.t() * .01, n.sin(.06, 1) * .05); r.get("skirt2").turn(n.sin(.09, 1) * .06, -n.t() * .02, n.sin(.08, 0) * .06); if (e instanceof Umibozu) r.get("root").oy += n.sin(.08, 0) * 1.6f; }
        if (e instanceof Ibaraki) { r.get("foreR").scale = 1 + n.sin(.6, 0) * .04f; switch (act) {
            case Ibaraki.PALM -> { float[] b = beat(n, 18, 34); r.get("armR").turn(1.0 * b[0] - 1.7 * b[1], .3 * b[0], 0); r.get("torso").turn(0, .5 * b[0] - .55 * b[1], 0); r.get("legL").turn(-.5 * b[1], 0, 0); r.get("legR").turn(.4 * b[1], 0, 0); }
            case Ibaraki.LEAP -> { float c = n.hump(2, 8, 11, 14), f = n.hump(12, 16, 26, 32); r.get("hips").oy -= 4 * c; r.get("legL").turn(-.7 * c - .8 * f, 0, 0); r.get("legR").turn(-.7 * c + .2 * f, 0, 0); r.get("shinL").turn(1.1 * c + .9 * f, 0, 0); r.get("shinR").turn(1.1 * c + .7 * f, 0, 0); r.get("armR").turn(-2.7 * f, 0, 0); r.get("armL").turn(-2.4 * f, 0, 0); float h = n.hump(30, 33, 40, 48); r.get("torso").turn(.7 * h, 0, 0); }
            case Ibaraki.ARM -> { float[] b = beat(n, 20); sweep(r, b[0], b[1], 1); float g = n.hump(20, 21, 62, 64); r.get("foreR").scale = 1 - .97f * g; r.get("armR").turn(-.9 * g, 0, -.5 * g); }
            case Ibaraki.RUSH -> { float[] b = beat(n, 13, 33, 59); String x = b[2] == 1 ? "armL" : "armR"; r.get(x).turn(.9 * b[0] - 1.7 * b[1], 0, 0); r.get("torso").turn(.2 * b[0] + .3 * b[1], (b[2] == 1 ? -.5 : .5) * b[0] + (b[2] == 1 ? .5 : -.5) * b[1], 0); }
            default -> { } } }
        if (e instanceof Musha) switch (act) {
            case Musha.IAI -> { float s = n.hump(0, 8, 30, 32), h = n.hump(31, 33, 40, 44); r.get("armR").turn(-.4 * s - 1.6 * h, .9 * s - 1.1 * h, 0); r.get("armL").turn(-.5 * s, -.7 * s, 0); r.get("torso").turn(.35 * s + .3 * h, .55 * s - .7 * h, 0); r.get("hips").oy -= 3 * s; r.get("legL").turn(-.6 * s - .3 * h, 0, 0); r.get("legR").turn(.5 * s + .4 * h, 0, 0); r.get("shinL").turn(.6 * s, 0, 0); r.get("shinR").turn(.4 * s, 0, 0); r.get("blade").turn(-1.5 * s, 0, 0); }
            case Musha.FLURRY -> { float[] b = beat(n, 12, 23, 34, 50, 62); if (b[2] == 4) smash(r, b[0], b[1]); else sweep(r, b[0], b[1], b[2] % 2 == 0 ? 1 : -1); }
            case Musha.COUNTER -> { float g = n.hump(2, 8, 41, 44), h = n.hump(47, 50, 53, 56); r.get("armR").turn(-1.35 * g - .5 * h, -.7 * g + 1.1 * h, 0); r.get("armL").turn(-1.3 * g, .6 * g, 0); r.get("blade").turn(0, 0, 1.2 * g); r.get("torso").turn(0, .25 * g - .7 * h, 0); }
            case Musha.SWORDS -> { float k = n.hump(4, 14, 62, 74); r.get("armR").turn(-2.7 * k, 0, 0); r.get("head").turn(-.3 * k, 0, 0); }
            default -> { }
        }
        if (e instanceof Jubokko) switch (act) {
            case Jubokko.ROOTS -> { float[] b = beat(n, 6, 24, 44); smash(r, b[0], b[1]); }
            case Jubokko.SEEDS -> { float k = n.hump(2, 10, 56, 66); raise(r, n, k * .8f); r.get("head").turn(Mth.sin(n.t() * 1.1f) * .12 * k, 0, Mth.sin(n.t() * .9f) * .12 * k); }
            case Jubokko.GRASP -> { float k = n.hump(2, 12, 66, 76); r.get("torso").turn(.45 * k, 0, 0); r.get("armR").turn(-.8 * k + n.sin(.5, 0) * .1 * k, 0, 0); r.get("armL").turn(-.8 * k + n.sin(.5, 1) * .1 * k, 0, 0); }
            case Jubokko.POLLEN -> spread(r, n, n.hump(4, 14, 60, 70));
            case Jubokko.STRIDE -> { float d = n.hump(6, 14, 34, 38); r.get("root").oy -= 74 * d; r.get("root").turn(0, d * 3, 0); }
            default -> { }
        }
        if (e instanceof Umibozu) switch (act) {
            case Umibozu.TIDE -> { float[] b = beat(n, 16, 32, 48); if (b[2] == 2) smash(r, b[0], b[1]); else sweep(r, b[0], b[1], b[2] == 0 ? 1 : -1); }
            case Umibozu.SPOUTS -> raise(r, n, n.hump(2, 12, 68, 78));
            case Umibozu.MAELSTROM -> { spread(r, n, n.hump(4, 14, 62, 66)); float[] b = beat(n, 66); smash(r, b[0], b[1]); r.get("skirt2").turn(0, n.t() * .3, 0); }
            case Umibozu.FISTS -> { float[] b = beat(n, 14, 32, 50); if (b[2] == 2) smash(r, b[0], b[1]); else { r.get(b[2] == 0 ? "armR" : "armL").turn(-2.5 * b[0] - .7 * b[1], 0, 0); r.get("torso").turn(.4 * b[1] - .15 * b[0], 0, 0); } }
            default -> { }
        }
    }

    static void namazu(Rig r, Namazu e, Now n) {
        float w = n.sin(.12, 0), k = n.speed(), q = roar(e, n), a = Mth.sin(n.attack() * Mth.PI), p = e.preparation(n.dt());
        r.get("body").turn(w * .02 - .1 * p, Mth.sin(n.walk() * .5f) * .12 * k, Mth.sin(n.walk() * .5f) * .05 * k); r.get("body").oy += n.sin(.08, 0) * .5f;
        r.get("head").turn(n.pitch() * .4 - .3 * q - .25 * p + .3 * a, n.yaw() * .5, 0); r.get("jaw").turn(.06 + w * .03 + .55 * q + .5 * p, 0, 0);
        for (int s = -1; s <= 1; s += 2) { String x = s > 0 ? "L" : "R"; r.get("whisker" + x).turn(n.sin(.09, s) * .18, n.sin(.07, 0) * .25 * s, 0); r.get("whisk2" + x).turn(n.sin(.09, s - 1) * .3, n.sin(.07, -1) * .3 * s, 0); r.get("fin" + x).turn(0, 0, (Mth.sin(n.walk() * .5f + s) * .5 * k + n.sin(.1, 0) * .1) * s); }
        double t = Mth.sin(n.walk() * .5f - .6f) * .4 * k + n.sin(.08, 0) * .12; r.get("tail").turn(0, t, 0); r.get("tail2").turn(0, t * 1.2, 0); r.get("tail3").turn(0, t * 1.5, 0); r.get("dorsal").turn(-.25 * q, 0, 0);
        switch (e.action()) {
            case Namazu.BURROW -> { float d = n.hump(8, 17, 70, 75), up = n.hump(74, 77, 82, 90); r.get("root").oy -= 44 * d; r.get("body").turn(.5 * n.hump(5, 10, 14, 20) - .9 * up, 0, 0); r.get("jaw").turn(.7 * up, 0, 0); }
            case Namazu.QUAKE -> { float[] b = beat(n, 20, 34, 48); r.get("body").oy += 5 * b[0] - 3 * b[1]; r.get("body").turn(-.18 * b[0] + .08 * b[1], 0, 0); r.get("tail").turn(-.6 * b[0] + .3 * b[1], 0, 0); }
            case Namazu.TAIL -> { float s = n.ramp(14, 24), c = n.hump(2, 12, 15, 18); r.get("root").turn(0, -.5 * c + s * Math.PI * 2, 0); r.get("tail").turn(0, .8 * c, 0); }
            case Namazu.ROCKS -> { float g = n.hump(2, 10, 62, 72); r.get("body").turn(-.3 * g, 0, 0); r.get("jaw").turn((.4 + .2 * Mth.sin(n.t() * .9f)) * g, 0, 0); }
            default -> { }
        }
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
