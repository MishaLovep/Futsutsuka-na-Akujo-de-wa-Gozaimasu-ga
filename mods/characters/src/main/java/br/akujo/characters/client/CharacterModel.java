package br.akujo.characters.client;

import br.akujo.characters.Cast;
import br.akujo.core.mesh.Loft;
import br.akujo.core.mesh.Mesh;
import br.akujo.core.mesh.Part;
import br.akujo.core.mesh.Tube;

/** Constrói o boneco de cada personagem: rosto, penteado, vestes e adereços variam conforme o elenco. */
public class CharacterModel {
    // Regiões do atlas 512x512; as mesmas de tools/gen_characters.py
    static final float[] HEAD = r(0, 0, 256, 96), HAIR = r(256, 0, 512, 96), TORSO = r(0, 96, 256, 192), SLEEVE = r(256, 96, 512, 192),
            SKIRT = r(0, 192, 384, 352), SKIN = r(386, 194, 446, 222), GOLD = r(450, 194, 510, 222), SASH = r(384, 224, 512, 256),
            LONG = r(384, 256, 512, 352), SHOE = r(2, 354, 62, 382), HAT = r(66, 354, 190, 414), RIBBON = r(194, 354, 318, 414),
            LOCK = r(322, 354, 382, 414), GEM = r(386, 354, 446, 414), PETAL = r(450, 354, 510, 414), TRIM = r(2, 386, 62, 414);
    static final float BLINK_V = 416 / 512f, TALK_U = 0.5f;

    private static float[] r(int a, int b, int c, int d) { return new float[]{a / 512f, b / 512f, c / 512f, d / 512f}; }

    public final Part root = new Part(0, 0, 0), hips, torso, neck, head, skin, armR, armL, foreR, foreL, footR, footL, skirt, backHair, shawl;
    public final Part held;
    public final boolean female, clasped;
    private final Cast cast;

    public CharacterModel(Cast c) {
        cast = c;
        female = switch (c) { case GYOUMEI, SHINU, UNRAN, KEIKOU, KEISHOU, EAGLE_GUARD, SOUTHERN_VILLAGER, MERCHANT -> false; default -> true; };
        clasped = female && c != Cast.TOUSETSU;
        root.lift = 0.55f;
        double waist = female ? 14.2 : 12.4;
        footR = root.child(-1.6, 1.2, 0.2); footL = root.child(1.6, 1.2, 0.2);
        for (Part f : new Part[]{footR, footL}) f.add(Loft.of().uv(SHOE).seg(10)
                .ring(5, .01, .01).ring(5, 1.05, 1.1).ring(1.2, 1.1, 1.2).ring(.2, 1.25, 2.1, 0, .7).ring(-1.0, 1.3, 2.3, 0, .8).ring(-1.2, .01, .01, 0, .8).build());
        hips = root.child(0, waist, 0);
        skirt = hips.child(0, 0, 0);
        torso = hips.child(0, 0, 0);
        double sh = 22.2 - waist;
        buildBody(sh, waist);
        neck = torso.child(0, sh + .2, 0);
        neck.add(Loft.of().uv(SKIN).seg(10).pow(2).ring(1.8, 1.25, 1.25).ring(-.8, 1.5, 1.4).build());
        head = neck.child(0, 1.2, 0.1);
        skin = head.child(0, 0, 0);
        skin.lift = 1.6f;
        buildHead();
        backHair = head.child(0, 4, -2.6);
        buildHair();
        double sx = female ? 3.0 : 3.7;
        armR = torso.child(-sx, sh - .9, 0); armL = torso.child(sx, sh - .9, 0);
        foreR = buildArm(armR, -1); foreL = buildArm(armL, 1);
        held = foreR.child(0, -5.6, 0.4);
        held.lift = 1.8f;
        shawl = torso.child(0, sh - 1.5, 0);
        extras(sh);
    }

    private void buildBody(double sh, double waist) {
        double w = female ? 3.15 : 3.9, chest = female ? 2.25 : 2.35;
        torso.add(Loft.of().uv(TORSO).seg(20).pow(2.7)
                .ring(sh + .7, 1.3, 1.2).ring(sh + .3, 2.3, 1.7).ring(sh - .5, w - .1, 2.0).ring(sh - 2, w + .1, 2.15)
                .ring(sh - 4.2, w - .15, chest + (female ? .35 : 0), 0, female ? .25 : 0).ring(sh * .3, w - .45, 2.05).ring(-.4, w - .5, 2.0).build());
        // Gola cruzada em relevo
        for (int s : new int[]{1, -1}) {
            double z = s > 0 ? .12 : 0;
            torso.add(Tube.of().uv(TRIM).seg(6).to(1.5 * s, sh + .75, -1.0, .5, .22).to(1.75 * s, sh + .75, .4, .55, .24).to(1.0 * s, sh - 1.0, 2.15 + z, .55, .2)
                    .to(-.6 * s, sh - 4.0, 2.65 + z + (female ? .2 : -.1), .55, .2).to(-1.5 * s, sh - 6.2, 2.35 + z, .5, .16).smooth(4).build());
        }
        // Faixa e laço
        double top = female ? 1.3 : .9;
        torso.add(Loft.of().uv(SASH).seg(20).pow(2.7).ring(top, w - .5, 2.05).ring(top - .1, w - .1, 2.4).ring(-.9, w - .05, 2.45).ring(-1, w - .5, 2.05).build());
        // Saia: barra bem aberta, com leve ondulação dada pela textura
        double hem = female ? 5.7 : 4.7, len = waist - .5;
        if (cast == Cast.UNRAN || cast == Cast.SOUTHERN_VILLAGER) {
            hem = 4.2; len = waist - 5;
            legs(waist);
        }
        Loft l = Loft.of().uv(SKIRT).seg(24).pow(2.4).byLength();
        l.ring(0, w - .5, 2.0);
        for (int i = 1; i <= 7; i++) {
            double t = i / 7.0, k = female ? Math.pow(t, .8) * .75 + t * t * .25 : t;
            l.ring(-len * t, w - .4 + (hem - w + .4) * k, 2.1 + (hem * .86 - 2.1) * k, 0, -.35 * t);
        }
        skirt.add(l.build());
        // Pontas do laço
        for (int s : new int[]{-1, 1})
            skirt.add(Tube.of().uv(RIBBON).seg(6).to(.3 * s, .4, 2.6, .5, .15).to(.6 * s, -2.5, 3.1, .55, .1).to(.9 * s, -len * .55, 4.2, .75, .08).smooth(3).build());
        torso.add(Loft.ellipsoid(0, .2, 2.75, .8, .6, .4, RIBBON));
        torso.add(Loft.ellipsoid(1.1, .35, 2.6, .85, .5, .3, RIBBON)).add(Loft.ellipsoid(-1.1, .35, 2.6, .85, .5, .3, RIBBON));
    }

    private void legs(double waist) {
        for (Part f : new Part[]{footR, footL}) f.add(Loft.of().uv(SASH).seg(10).pow(2.4).ring(waist - 1.6, 1.8, 1.8).ring(5, 1.7, 1.7).ring(3, 1.2, 1.25).build());
    }

    private void buildHead() {
        double j = female ? 0 : .35;
        skin.add(Loft.of().uv(HEAD).seg(28).pow(3.1)
                .ring(8.9, .01, .01).ring(8.8, 2.4, 2.3).ring(8.1, 3.5, 3.4).ring(6.8, 4.1, 3.95).ring(4.6, 4.2, 4.0).ring(3.0, 4.1, 3.95)
                .ring(1.7, 3.6 + j * .5, 3.75).ring(.75, 2.7 + j, 3.35, 0, .2).ring(.15, 1.7 + j, 2.6, 0, .55).ring(0, .01, .01, 0, .4).build());
        for (int s : new int[]{-1, 1}) skin.add(Loft.ellipsoid(4.1 * s, 3.9, -.2, .45, 1.05, .75, SKIN));
        if (female) for (int s : new int[]{-1, 1}) skin.add(Loft.ellipsoid(4.3 * s, 2.4, -.1, .3, .55, .3, GEM));
    }

    /** Mecha afinando na ponta, que desce do alto da cabeça e acompanha a testa. */
    private static Mesh lock(double ang, double endY, double w, double bend) {
        double s = Math.sin(ang), c = Math.cos(ang);
        double rx = 4.55, rz = 4.45;
        return Tube.of().uv(LOCK).seg(6)
                .to(s * rx * .35, 9.2, c * rz * .35, w * .7, .4).to(s * rx * .85, 8.35, c * rz * .85, w, .42).to(s * rx * 1.02, 6.9, c * rz * 1.02, w, .38)
                .to(Math.sin(ang + bend * .5) * rx * 1.04, (6.9 + endY) / 2, Math.cos(ang + bend * .5) * rz * 1.04, w * .8, .3)
                .to(Math.sin(ang + bend) * rx * 1.03, endY, Math.cos(ang + bend) * rz * 1.03, .06, .05).smooth(3).build();
    }

    private void buildHair() {
        // Casco: a textura é recortada na altura do rosto
        head.add(Loft.of().uv(HAIR).seg(28).pow(2.8)
                .ring(9.55, .01, .01, 0, -.2).ring(9.4, 2.2, 2.1, 0, -.2).ring(8.7, 3.7, 3.6, 0, -.15).ring(7.2, 4.5, 4.4, 0, -.1)
                .ring(4.6, 4.6, 4.45, 0, -.12).ring(2, 4.45, 4.3, 0, -.2).ring(-.6, 3.7, 3.6, 0, -.45).build());
        boolean parted = switch (cast) { case REIRIN, KENSHUU, GABI, KASUI, TOUSETSU, KEISHOU, GYOUMEI, COURT_LADY -> true; default -> false; };
        if (parted) {
            for (int s : new int[]{-1, 1}) {
                head.add(lock(.14 * s, 5.0, .8, .5 * s)).add(lock(.42 * s, 4.3, .9, .4 * s)).add(lock(.72 * s, 3.0, .9, .26 * s)).add(lock(1.0 * s, 1.4, .8, .1 * s));
            }
        } else {
            double[] a = {-.95, -.66, -.4, -.13, .14, .42, .68, .97}, e = {3.4, 4.9, 5.4, 5.1, 5.6, 5.1, 4.8, 3.2};
            for (int i = 0; i < a.length; i++) head.add(lock(a[i], e[i] + (female ? 0 : .3), .8, i % 2 == 0 ? .1 : -.08));
        }
        boolean side = female || cast == Cast.KEISHOU || cast == Cast.SHINU;
        if (side) for (int s : new int[]{-1, 1})
            head.add(Tube.of().uv(LOCK).seg(6).to(3.9 * s, 6.5, 2.2, .6, .5).to(4.55 * s, 3.5, 2.0, .65, .45).to(4.4 * s, 0, 2.2, .55, .35).to(4.1 * s, female ? -4.5 : -1.5, 2.6, .4, .3).to(3.8 * s, female ? -7.5 : -3, 2.4, .05, .05).smooth(3).build());
        switch (cast) {
            case REIRIN -> { longHair(17, 3.5); loops(2.1, 3.0); pin(-1, true); pin(1, true); }
            case KEIGETSU -> { longHair(15, 3.6); bun(0, 10.4, -1.4, 2.2); loops(1.4, 1.8); pin(-1, true); pin(1, false); }
            case SEIKA -> { longHair(16, 3.6); bun(-2.3, 10.2, -1, 1.7); bun(2.3, 10.2, -1, 1.7); crown(); pin(-1, true); pin(1, true); }
            case HOUSHUN -> { longHair(8, 3.0); bun(-3.4, 8.9, -.6, 1.9); bun(3.4, 8.9, -.6, 1.9); pin(1, true); pin(-1, true); }
            case KASUI -> { longHair(19, 3.4); bun(0, 10.2, -2, 1.8); pin(1, false); }
            case KENSHUU -> { longHair(9, 3.2); bun(0, 11, -1.2, 2.8); crown(); pin(-1, true); pin(1, true); }
            case GABI -> { longHair(12, 3.3); bun(-1.4, 10.7, -1.4, 2.1); bun(1.6, 11.2, -1.4, 2.3); crown(); pin(-1, true); pin(1, true); }
            case LEELEE -> { bun(-3.2, 8.7, -1.6, 1.8); bun(3.2, 8.7, -1.6, 1.8); longHair(4, 2.6); }
            case TOUSETSU -> { bun(0, 8.6, -3.6, 2.0); longHair(5, 2.4); pin(1, false); }
            case COURT_LADY -> { bun(0, 9.9, -2.2, 2.3); longHair(6, 2.8); pin(1, true); }
            case GYOUMEI -> { longHair(14, 3.2); topknot(true); }
            case SHINU -> { topknot(false); pony(13); }
            case KEISHOU -> { longHair(15, 3.2); topknot(false); }
            case KEIKOU -> { topknot(false); pony(6); }
            case UNRAN -> pony(8);
            case EAGLE_GUARD -> { topknot(false); guardHat(); }
            case SOUTHERN_VILLAGER -> strawHat();
            case MERCHANT -> { topknot(false); guardHat(); }
        }
    }

    private void longHair(double len, double w) {
        backHair.add(Loft.of().uv(LONG).seg(16).pow(2.6)
                .ring(3.5, w * .8, 1.2, 0, -.6).ring(1, w, 1.55, 0, -.7).ring(-3, w * .95, 1.35, 0, -.6).ring(-len * .6, w * .92, 1.1, 0, -.5)
                .ring(-len * .85, w * .75, .9, 0, -.6).ring(-len, w * .4, .4, 0, -.8).build());
        for (int i = -1; i <= 1; i++)
            backHair.add(Tube.of().uv(LOCK).seg(6).to(i * w * .6, 0, -1.9, .8, .5).to(i * w * .65, -len * .5, -1.6, .85, .5).to(i * w * .7, -len * .9, -1.5, .6, .35).to(i * w * .55, -len - 1.8, -1.7, .05, .05).smooth(3).build());
    }

    private void bun(double x, double y, double z, double r) {
        head.add(Loft.ellipsoid(x, y, z, r, r * .82, r, LOCK));
        head.add(Loft.of().uv(RIBBON).seg(12).pow(2).ring(y - r * .35, r * .97, r * .97, x, z).ring(y - r * .4, r * 1.06, r * 1.06, x, z).ring(y - r * .6, r * 1.0, r * 1.0, x, z).build());
    }

    /** Laços altos no topo, penteado clássico das donzelas. */
    private void loops(double w, double h) {
        for (int s : new int[]{-1, 1})
            head.add(Tube.of().uv(LOCK).seg(8).to(.4 * s, 9, -1.5, .75, .55).to(1.0 * s, 9 + h, -1.8, .8, .5).to((w + .6) * s, 9.4 + h, -1.9, .85, .5)
                    .to((w + 1.6) * s, 8.6 + h * .5, -1.9, .85, .5).to(w * s, 8.2, -1.6, .7, .5).smooth(5).build());
        head.add(Loft.ellipsoid(0, 9.4, -1.2, 1.0, .8, .9, GOLD));
    }

    private void pin(int s, boolean flower) {
        head.add(Tube.of().uv(GOLD).seg(6).to(2.6 * s, 8.9, -.6, .16).to(5.1 * s, 9.5, -.4, .14).build());
        head.add(Loft.ellipsoid(5.3 * s, 9.55, -.4, .42, .42, .42, GEM));
        // Pingentes
        for (int i = 0; i < 2; i++) {
            double x = (4.9 - i * .7) * s;
            head.add(Tube.of().uv(GOLD).seg(5).to(x, 9.3, -.3, .07).to(x + .1 * s, 7.4 - i * .5, -.1, .07).build());
            head.add(Loft.ellipsoid(x + .1 * s, 7.1 - i * .5, -.1, .24, .38, .24, GEM));
        }
        if (!flower) return;
        double cx = 3.7 * s, cy = 8.2, cz = 2.3;
        for (int i = 0; i < 6; i++) {
            double a = i * Math.PI / 3;
            head.add(Loft.ellipsoid(cx + s * .3 * Math.abs(Math.cos(a)), cy + Math.sin(a) * .85, cz + Math.cos(a) * .8, .42, .6, .6, PETAL));
        }
        head.add(Loft.ellipsoid(cx + .55 * s, cy, cz + .2, .3, .32, .32, GOLD));
    }

    private void crown() {
        for (int i = -2; i <= 2; i++) {
            double a = i * .3, h = 3.0 - Math.abs(i) * .6;
            head.add(Tube.of().uv(GOLD).seg(6).to(Math.sin(a) * 4.2, 8.3, Math.cos(a) * 3.4, .5, .15).to(Math.sin(a) * 4.5, 8.8 + h * .5, Math.cos(a) * 3.8, .62, .14).to(Math.sin(a) * 4.6, 8.8 + h, Math.cos(a) * 3.9, .04, .04).smooth(3).build());
            head.add(Loft.ellipsoid(Math.sin(a) * 4.6, 9.2, Math.cos(a) * 3.95, .3, .36, .25, GEM));
        }
        head.add(Tube.of().uv(GOLD).seg(6).to(-4.2, 8.2, 1.0, .25).to(-2.7, 8.6, 3.0, .28).to(0, 8.7, 3.7, .3).to(2.7, 8.6, 3.0, .28).to(4.2, 8.2, 1.0, .25).smooth(3).build());
    }

    private void topknot(boolean royal) {
        head.add(Loft.ellipsoid(0, 10.4, -1.2, 1.5, 1.35, 1.5, LOCK));
        head.add(Loft.of().uv(GOLD).seg(12).pow(2.6).ring(10.6 + (royal ? 1.6 : 0), royal ? 1.1 : 1.6, royal ? .7 : 1.6, 0, -1.2).ring(10.1, 1.7, 1.7, 0, -1.2).ring(9.3, 1.6, 1.6, 0, -1.2).build());
        head.add(Tube.of().uv(GOLD).seg(6).to(-2.9, 10.3, -1.2, .16).to(2.9, 10.3, -1.2, .16).build());
        if (royal) {
            head.add(Loft.ellipsoid(0, 11.0, .3, .45, .6, .3, GEM));
            for (int s : new int[]{-1, 1}) head.add(Tube.of().uv(RIBBON).seg(5).to(1.6 * s, 10, -1.6, .35, .1).to(2.6 * s, 6, -3.8, .35, .08).to(2.4 * s, 0, -4.9, .4, .06).smooth(3).build());
        }
    }

    private void pony(double len) {
        backHair.add(Tube.of().uv(LOCK).seg(10).to(0, 5.6, 1.2, 1.1, .9).to(0, 5.2, -1.6, 1.3, 1.1).to(0, 1, -3.2, 1.7, 1.2).to(.3, -len * .6, -2.9, 1.5, 1.0).to(-.2, -len, -3.4, .06, .06).smooth(5).build());
        backHair.add(Loft.ellipsoid(0, 5.4, -.6, .5, 1.3, 1.2, RIBBON));
    }

    private void guardHat() {
        head.add(Loft.of().uv(HAT).seg(20).pow(3).ring(13, .01, .01, 0, -.6).ring(12.9, 2.3, 1.7, 0, -.8).ring(10.2, 3.2, 3.0, 0, -.5).ring(8.8, 4.4, 4.2, 0, -.2).ring(7.3, 4.85, 4.7, 0, -.1).build());
        for (int s : new int[]{-1, 1}) head.add(Tube.of().uv(HAT).seg(6).to(2 * s, 9.3, -4, .6, .15).to(6 * s, 9.1, -4.4, .8, .12).to(8.8 * s, 8.4, -4, .5, .1).smooth(3).build());
        head.add(Loft.ellipsoid(0, 8.6, 4.4, .7, .7, .3, GOLD));
    }

    private void strawHat() {
        head.add(Loft.of().uv(HAT).seg(20).pow(2).ring(12.2, .01, .01).ring(11.2, 2, 2).ring(8.8, 5.6, 5.6).ring(7.2, 8.4, 8.4).ring(7.1, 8.3, 8.3).ring(8.4, 5.2, 5.2).build());
    }

    private Part buildArm(Part arm, int s) {
        double slim = female ? 1 : 1.18;
        arm.add(Loft.of().uv(SLEEVE).seg(14).pow(2.3).ring(1.1, .01, .01, 0, 0).ring(.95, 1.0 * slim, 1.0 * slim).ring(.1, 1.55 * slim, 1.6 * slim).ring(-2.6, 1.55 * slim, 1.65 * slim).ring(-5.6, 1.6 * slim, 1.75 * slim).build());
        Part fore = arm.child(0, -5, 0);
        boolean tight = cast == Cast.SHINU || cast == Cast.KEIKOU || cast == Cast.UNRAN || cast == Cast.EAGLE_GUARD || cast == Cast.TOUSETSU || cast == Cast.SOUTHERN_VILLAGER || cast == Cast.LEELEE;
        double flare = tight ? 1.75 : female ? 4.2 : 3.5, drop = tight ? 0 : -(flare - 1.7);
        // Manga larga pendendo do punho
        fore.add(Loft.of().uv(SLEEVE).seg(16).pow(2.4).ring(.9, 1.5 * slim, 1.55 * slim).ring(-1, 1.6 * slim, 1.8 * slim, 0, drop * .15).ring(-3, 1.6 * slim, 1.7 + (flare - 1.7) * .55, 0, drop * .55)
                .ring(-5.2, 1.6 * slim, flare, 0, drop).build());
        fore.add(Loft.of().uv(TRIM).seg(16).pow(2.4).ring(-4.7, 1.66 * slim, flare + .06, 0, drop).ring(-5.4, 1.66 * slim, flare + .08, 0, drop).ring(-5.4, 1.35 * slim, flare - .3, 0, drop).ring(-2, 1.1, 1.1).build());
        fore.add(Loft.of().uv(SKIN).seg(10).pow(2.4).ring(-3, .75, .8).ring(-5.4, .8, .85).ring(-6.3, .85, 1.0).ring(-7.2, .7, .85).ring(-7.6, .01, .01).build());
        fore.add(Loft.ellipsoid(-.65 * s, -6.1, .75, .3, .7, .35, SKIN));
        return fore;
    }

    private void extras(double sh) {
        boolean pibo = switch (cast) { case REIRIN, KEIGETSU, SEIKA, HOUSHUN, KASUI, KENSHUU, GABI -> true; default -> false; };
        if (pibo) {
            // Echarpe de seda por trás das costas e sobre os braços
            shawl.add(Tube.of().uv(RIBBON).seg(8).to(-5.0, -13.5, 1.2, 1.1, .08).to(-5.8, -7.5, .2, 1.2, .1).to(-4.9, -3, -.6, 1.2, .12).to(-2.8, .4, -2.6, 1.0, .14).to(0, -.6, -3.3, 1.2, .14)
                    .to(2.8, .4, -2.6, 1.0, .14).to(4.9, -3, -.6, 1.2, .12).to(5.8, -7.5, .2, 1.2, .1).to(5.0, -13.5, 1.2, 1.1, .08).smooth(4).build());
        }
        if (cast == Cast.GYOUMEI || cast == Cast.KEISHOU || cast == Cast.KENSHUU || cast == Cast.GABI) {
            // Manto aberto na frente
            skirt.add(Loft.of().uv(SKIRT).seg(20).pow(2.4).arc(-.36, .36).ring(1, 4.2, 2.6).ring(-4, 4.9, 3.6, 0, -.3).ring(-11.2, 6.4, 5.6, 0, -.7).build());
        }
        boolean armor = cast == Cast.SHINU || cast == Cast.EAGLE_GUARD || cast == Cast.KEIKOU;
        if (armor) for (int s : new int[]{-1, 1}) {
            Part a = s < 0 ? armR : armL;
            a.add(Loft.of().uv(HAT).seg(12).pow(2.6).ring(1.7, .01, .01, .1 * s, 0).ring(1.5, 1.5, 1.7, .15 * s, 0).ring(0, 2.2, 2.3, .35 * s, 0).ring(-1.8, 2.25, 2.35, .4 * s, 0).build());
            a.add(Loft.of().uv(GOLD).seg(12).pow(2.6).ring(-1.7, 2.3, 2.4, .4 * s, 0).ring(-2.1, 2.3, 2.4, .4 * s, 0).build());
        }
        if (cast.role == Cast.Role.SWORD) {
            torso.add(Tube.of().uv(SHOE).seg(8).to(4.4, 1, 2.5, .55, .35).to(4.9, -3, -2, .55, .35).to(5.3, -7.4, -7.2, .5, .3).build());
            torso.add(Loft.ellipsoid(4.35, 1.3, 2.8, .85, .35, .6, GOLD));
            torso.add(Tube.of().uv(SASH).seg(8).to(4.3, 1.5, 3.1, .35).to(4.0, 3.2, 5.1, .32).build());
            torso.add(Loft.ellipsoid(4.0, 3.3, 5.2, .45, .45, .45, GOLD));
        }
        switch (cast) {
            case SEIKA, GABI, KENSHUU, HOUSHUN -> fan();
            case MERCHANT -> torso.add(Loft.of().uv(HAT).seg(14).pow(4).ring(7.5, 2.6, 1.6, 0, -4).ring(7, 3.4, 2, 0, -4).ring(-2, 3.4, 2, 0, -4).ring(-2.1, .01, .01, 0, -4).build());
            default -> { }
        }
    }

    /** Leque redondo de seda. */
    private void fan() {
        held.add(Tube.of().uv(GOLD).seg(6).to(0, -1.4, 0, .16).to(0, -1.4, 4.4, .14).build());
        held.add(Loft.of().uv(PETAL).seg(18).pow(2).ring(-1.25, .01, .01, 0, 6.4).ring(-1.25, 2.3, 2.3, 0, 6.4).ring(-1.5, 2.3, 2.3, 0, 6.4).ring(-1.5, .01, .01, 0, 6.4).build());
        held.add(Loft.of().uv(GOLD).seg(18).pow(2).ring(-1.2, 2.3, 2.3, 0, 6.4).ring(-1.2, 2.5, 2.5, 0, 6.4).ring(-1.55, 2.5, 2.5, 0, 6.4).ring(-1.55, 2.3, 2.3, 0, 6.4).build());
    }
}
