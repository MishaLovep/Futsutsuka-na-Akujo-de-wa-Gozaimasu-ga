package br.akujo.characters.client;

import br.akujo.characters.Cast;
import br.akujo.core.mesh.Mesh;
import br.akujo.core.mesh.Part;

/**
 * Boneco em blocos, com as proporções do jogador do Minecraft. As vestes, penteados e adereços são caixas extras.
 * As posições de textura (em unidades de um atlas 128x128) são as mesmas de tools/gen_characters.py.
 */
public class CharacterModel {
    private static final double T = 128;
    // Retalhos para peças pequenas
    private static final double[] GOLD = {112, 50}, GEM = {120, 50}, PETAL = {112, 58}, TRIM = {120, 58}, RIBBON = {0, 64}, SASH = {0, 50}, SKIN = {0, 58}, DARK = {8, 58}, HAIR = {100, 62};

    public final Part root = new Part(0, 0, 0), torso, head, lids, armR, armL, foreR, foreL, legR, legL, shinR, shinL, skirt, hair, shawl, cloak, held, pendant, bite, blade, scabbard, hem;
    public final boolean female, clasped;
    /** Mangas largas: gestos altos cobririam o rosto. */
    public boolean wide;
    public final Part[] shoes = new Part[2];
    private final Cast cast;
    public Part sheathed;
    private final int variant;

    public CharacterModel(Cast c, int v) {
        cast = c; variant = v;
        female = switch (c) { case GYOUMEI, SHINU, UNRAN, KEIKOU, KEISHOU, EAGLE_GUARD, SOUTHERN_VILLAGER, MERCHANT, TRAVELER, CLAN_MAN, FATHER, BROTHER, SUITOR_MAN -> false; default -> true; };
        clasped = female && c != Cast.TOUSETSU && c != Cast.LEELEE && c != Cast.GRANDMOTHER && c != Cast.INNKEEPER && c != Cast.SISTER && c != Cast.SUITOR_WOMAN;
        root.lift = 0.25f;
        legR = root.child(-1.95, 12, 0); legL = root.child(1.95, 12, 0);
        shinR = legR.child(0, -6, 0); shinL = legL.child(0, -6, 0);
        for (Part l : new Part[]{legR, legL}) l.add(Mesh.box(-2, -6, -2, 4, 6, 4, 0, 16, T, -0.02));
        for (Part l : new Part[]{shinR, shinL}) l.add(Mesh.box(-2, -6, -2, 4, 6, 4, 0, 22, T, -0.04));
        skirt = root.child(0, 12, 0);
        torso = root.child(0, 12, 0);
        torso.add(Mesh.box(-4, 0, -2, 8, 12, 4, 16, 16, T, 0)).add(Mesh.box(-4, 0, -2, 8, 12, 4, 16, 32, T, 0.3));
        hem = skirt.child(0, female ? -7.6 : -5.4, 0);
        robe();
        double aw = female ? 3 : 4, ax = 4 + aw / 2;
        armR = torso.child(-ax, 10.5, 0); armL = torso.child(ax, 10.5, 0);
        armR.lift = armL.lift = 1.1f; // as mangas unidas mostram a parte de baixo
        foreR = armR.child(0, -4.5, 0); foreL = armL.child(0, -4.5, 0);
        arm(armR, foreR, aw, -1); arm(armL, foreL, aw, 1);
        held = foreR.child(0, -5.5, 1.6);
        // Pequena porção de alimento usada no gesto de provar um presente.
        bite = foreR.child(0,-6,0);
        bite.add(p(-1,-1,-1,2,2,2,PETAL)).add(p(-.8,-1.4,-.8,1.6,.5,1.6,TRIM));
        pendant = torso.child(female ? 3.1 : -3.1, female ? 2.4 : 1.4, 3);
        pendant.add(p(-.65,-.55,-.4,1.3,1.3,.85,GOLD))
                .add(p(-.4,-.3,.45,.8,.8,.25,GEM))
                .add(p(-.15,-2.6,-.15,.3,2.2,.3,GOLD))
                .add(p(-.48,-3.4,-.4,.96,1,.8,GEM))
                .add(p(-.55,-5.3,-.3,1.1,2,.6,RIBBON));
        head = torso.child(0, 12, 0);
        head.lift = .9f; skirt.lift = .8f; // o queixo e a barra vistos de baixo não ficam pretos
        head.add(Mesh.box(-4, 0, -4, 8, 8, 8, 0, 0, T, 0)).add(Mesh.box(-4, 0, -4, 8, 8, 8, 32, 0, T, 0.45));
        lids = head.child(0, 0, 0);
        for (int s : new int[]{-1, 1}) lids.add(p(s < 0 ? -2.5 : 1, 2.5, 4, 1.5, 2, .06, SKIN)).add(p(s < 0 ? -2.75 : 1, 2.6, 4.05, 1.75, .4, .05, DARK));
        hair = head.child(0, 6, -4);
        shawl = torso.child(0, 9, 0);
        cloak = torso.child(0, 11, -2.2);
        hairdo();
        scabbard = torso.child(4.8,1.35,0);
        blade = foreR.child(0,-5.05,0);
        extras();
        root.settle();
    }

    private static Mesh p(double x, double y, double z, double w, double h, double d, double[] patch) { return Mesh.patch(x, y, z, w, h, d, patch[0], patch[1], T); }

    private void robe() {
        boolean shortTunic = cast == Cast.UNRAN || cast == Cast.SOUTHERN_VILLAGER || cast == Cast.TRAVELER || cast == Cast.BROTHER;
        // A veste longa cobre as coxas e canelas. Só os sapatos emergem sob a barra.
        if (!shortTunic) {
            legL.visible = legR.visible = false;
            for (int side : new int[]{-1, 1}) {
                Part shoe = root.child(side * 2, .05, 0);
                shoe.add(p(-1.65,0,-1.7,3.3,1.55,4.6,DARK));
                shoe.add(p(-1.65,.2,2.6,3.3,.38,.5,TRIM));
                shoes[side < 0 ? 0 : 1] = shoe;
            }
        }
        if (female) skirt.add(Mesh.box(-4.5, -4, -2.5, 9, 4, 5, 64, 0, T, 0)).add(Mesh.box(-5, -8, -3.5, 10, 4, 7, 64, 10, T, 0));
        if (female) hem.add(Mesh.box(-6, -3.4, -4.5, 12, 4, 9, 64, 22, T, 0));
        else {
            skirt.add(Mesh.box(-4.5, -6, -2.5, 9, 6, 5, 64, 0, T, 0));
            if (!shortTunic) hem.add(Mesh.box(-5, -5.45, -3, 10, 6, 6, 64, 12, T, 0));
        }
        // Faixa e laço
        torso.add(p(-4.4, female ? 1.2 : .2, -2.45, 8.8, 2.4, 4.9, SASH));
        torso.add(p(-1.2, female ? 1.5 : .5, 2.4, 2.4, 1.8, .7, TRIM));
        for (int s : new int[]{-1, 1}) skirt.add(p(s < 0 ? -1.5 : .3, female ? -6 : -7, female ? 3.55 : 3.05, 1.2, female ? 7.4 : 7.4, .35, RIBBON));
    }

    private void arm(Part a, Part f, double w, int s) {
        a.add(Mesh.box(-w / 2, -4.5, -2, w, 6, 4, 40, 16, T, 0)).add(Mesh.box(-w / 2, -4.5, -2, w, 6, 4, 40, 32, T, 0.27));
        f.add(Mesh.box(-w / 2, -6, -2, w, 6, 4, 40, 22, T, -0.01)).add(Mesh.box(-w / 2, -6, -2, w, 6, 4, 40, 38, T, 0.25));
        boolean tight = switch (cast) { case SHINU, KEIKOU, UNRAN, EAGLE_GUARD, TOUSETSU, SOUTHERN_VILLAGER, LEELEE, INNKEEPER, TRAVELER, BROTHER, SISTER -> true; case SUITOR_MAN -> variant == 1 || variant == 4; case SUITOR_WOMAN -> variant == 4 || variant == 0; default -> false; };
        wide = !tight;
        // Punho bordado em duas camadas, com a cor secundária da veste.
        if (tight) {
            f.add(p(-w/2-.32,-4.6,-2.32,w+.64,1.1,4.64,TRIM));
            f.add(p(-w/2-.34,-4.7,-2.34,w+.68,.34,4.68,GOLD));
        }
        if (!tight) f.add(Mesh.box(-2.5, -5.1, -4.4, 5, 5, 7, 64, 36, T, female ? -0.1 : 0));
        if (cast == Cast.SHINU || cast == Cast.EAGLE_GUARD || cast == Cast.KEIKOU) {
            a.add(Mesh.box(-2.5 + .3 * s, -2, -2.5, 5, 4, 5, 80, 62, T, .15));
            a.add(p(-2.7 + .3 * s, -2.6, -2.7, 5.4, .7, 5.4, GOLD));
        }
    }

    // ---------- Cabelo

    private void back(double len) {
        hair.add(Mesh.box(-4, -Math.min(14, len), -1.6, 8, 14, 2, 88, 36, T, 0.05));
        if (len > 14) hair.add(Mesh.box(-3.5, -len, -1.4, 7, 8, 2, 108, 36, T, 0));
    }

    private void sides(double len) { for (int s : new int[]{-1, 1}) head.add(Mesh.box(s < 0 ? -5.1 : 3.1, 4.6 - len, 2.3, 2, 9, 2, 64, 50, T, len < 9 ? -.2 : 0)); }
    private void bun(double x, double y, double z) { head.add(Mesh.box(x - 2.5, y, z - 2, 5, 4, 4, 72, 50, T, 0)); head.add(p(x - 2.7, y + .2, z - 2.2, 5.4, .8, 4.4, RIBBON)); }
    private void smallBun(double x, double y, double z) { head.add(Mesh.box(x - 1.5, y, z - 1.5, 3, 3, 3, 90, 50, T, .2)); head.add(p(x - 1.75, y - .1, z - 1.75, 3.5, .7, 3.5, RIBBON)); }

    /** Laços altos das donzelas, montados em degraus. */
    private void loops(int h) {
        for (int s : new int[]{-1, 1}) {
            double a = s < 0 ? -1 : 1;
            head.add(p(a * 1.6 - 1, 8, -2.4, 2, h, 2, HAIR)).add(p(a * 4.6 - 1, 8, -2.4, 2, h, 2, HAIR)).add(p(Math.min(a * .6, a * 5.6), 8 + h, -2.4, 5, 2, 2, HAIR));
        }
        head.add(p(-1, 8, -1.8, 2, 1.6, 2, GOLD));
    }

    private void flower(int s) {
        double x = s < 0 ? -5.2 : 4.4;
        head.add(p(x, 5.4, .2, .8, 3, 3, PETAL)).add(p(x + (s < 0 ? -.3 : .4), 6.4, 1.2, .7, 1, 1, GOLD));
        for (int i = 0; i < 2; i++) head.add(p(x + .2, 2.8 - i, .5 + i * 1.8, .4, 2.6 + i, .4, GOLD)).add(p(x + .05, 1.9 - i, .35 + i * 1.8, .7, 1, .7, GEM));
    }

    private void pin(double y) { head.add(p(-6, y, -2, 12, .7, .7, GOLD)); for (int s : new int[]{-1, 1}) head.add(p(s < 0 ? -6.7 : 5.7, y - .3, -2.3, 1, 1.3, 1.3, GEM)); }

    private void crown() {
        head.add(p(-4.6, 7.2, 3.2, 9.2, 1.2, 1.5, GOLD));
        double[] h = {1.4, 2.4, 3.6, 2.4, 1.4};
        for (int i = 0; i < 5; i++) head.add(p(-4.2 + i * 1.75, 8.4, 3.6, 1.3, h[i], .8, GOLD));
        head.add(p(-.6, 9, 4.3, 1.2, 1.4, .4, GEM));
    }

    private void topknot(boolean royal) {
        head.add(Mesh.box(-1.5, 8.2, -2, 3, 3, 3, 90, 50, T, 0)); head.add(p(-1.9, 8, -2.4, 3.8, 1.4, 3.8, GOLD)); head.add(p(-3.6, 9.4, -.8, 7.2, .6, .6, GOLD));
        if (royal) { head.add(p(-1.7, 9.4, -1, 3.4, 4, 1.4, GOLD)); head.add(p(-.6, 10.4, .4, 1.2, 1.6, .4, GEM)); for (int s : new int[]{-1, 1}) head.add(p(s * 2.6 - .4, 0, -4.9, .8, 9, .3, RIBBON)); }
    }

    private void hairdo() {
        switch (cast) {
            case REIRIN -> { back(20); sides(10); loops(4); flower(1); flower(-1); }
            case KEIGETSU -> { back(18); sides(10); bun(0, 8.2, -1.5); pin(9.6); flower(1); }
            case SEIKA -> { back(18); sides(9); smallBun(-3, 8, -1); smallBun(3, 8, -1); crown(); flower(1); flower(-1); }
            case HOUSHUN -> { back(9); sides(9); smallBun(-4, 6.6, -.5); smallBun(4, 6.6, -.5); flower(1); }
            case KASUI -> { back(22); sides(11); smallBun(0, 8, -2); pin(9.2); }
            case KENSHUU -> { back(10); sides(8); bun(0, 8, -1.5); smallBun(0, 12, -1.5); crown(); flower(1); flower(-1); }
            case GABI -> { back(14); sides(10); bun(-1, 8, -1.5); smallBun(1.6, 11.6, -1.5); crown(); flower(1); }
            case LEELEE -> { back(5); sides(6); smallBun(-3.4, 7.4, -2); smallBun(3.4, 7.4, -2); }
            case TOUSETSU -> { back(6); sides(8); bun(0, 5.4, -5); pin(7.4); }
            case COURT_LADY -> { back(7); sides(7); bun(0, 8, -2); flower(1); }
            case INNKEEPER -> { bun(0, 7.4, -3.6); sides(5); head.add(p(-4.7, 5.6, -4.7, 9.4, 1.4, 9.4, RIBBON)); }
            case CLAN_WOMAN -> { back(8); sides(7); smallBun(0, 8, -1.5); flower(1); }
            case GYOUMEI -> { back(16); topknot(true); }
            case KEISHOU -> { back(17); sides(9); topknot(false); }
            case SHINU -> { topknot(false); pony(17); sides(6); }
            case KEIKOU -> { topknot(false); pony(8); }
            case UNRAN -> pony(10);
            case EAGLE_GUARD, MERCHANT -> guardHat();
            case SOUTHERN_VILLAGER, TRAVELER -> strawHat();
            case CLAN_MAN -> topknot(false);
            case FATHER -> { topknot(false); sides(5); head.add(p(-2.2, -1.6, 3.4, 4.4, 2.6, 1.2, HAIR)).add(p(-1.2, -3, 3.4, 2.4, 1.6, 1, HAIR)); }
            case BROTHER -> { pony(9); sides(5); }
            case MOTHER -> { back(7); sides(7); bun(0, 6.4, -4.4); pin(8); }
            case SISTER -> { back(5); sides(6); smallBun(-3.4, 7.2, -1); smallBun(3.4, 7.2, -1); flower(1); }
            case GRANDMOTHER -> { bun(0, 5.4, -5); sides(5); pin(7); }
            case SUITOR_MAN -> { switch (variant) { case 0 -> { pony(12); sides(7); } case 1 -> { back(6); sides(8); pony(16); } case 2 -> { back(19); sides(10); topknot(false); } case 3 -> { back(14); sides(9); } default -> { topknot(false); pony(20); sides(6); } } }
            case SUITOR_WOMAN -> { switch (variant) { case 0 -> { pony(18); sides(9); flower(1); } case 1 -> { back(10); sides(10); smallBun(-3.6, 7.4, -1); smallBun(3.6, 7.4, -1); pin(8); } case 2 -> { back(21); sides(10); loops(3); flower(1); flower(-1); } case 3 -> { back(12); sides(8); bun(0, 6.6, -4); pin(8.4); } default -> { pony(22); sides(10); smallBun(0, 8, -2); } } }
        }
    }

    private void pony(double len) { hair.add(p(-1.6, -1, -2.4, 3.2, 3, 3, RIBBON)); hair.add(Mesh.box(-2.5, -len, -3.4, 5, 4, 4, 72, 50, T, -.6)); for (double y = 4; y < len; y += 3.4) hair.add(Mesh.box(-2.5, -y, -3.2, 5, 4, 4, 72, 50, T, -.35)); }
    private void guardHat() {
        head.add(Mesh.box(-4.5, 5.6, -4.5, 9, 4, 9, 24, 64, T, .3)).add(Mesh.box(-2.5, 9.6, -4, 5, 3, 5, 60, 62, T, .2));
        for (int s : new int[]{-1, 1}) head.add(p(s < 0 ? -10.5 : 4.5, 7.4, -4.4, 6, 1.4, .5, DARK)); head.add(p(-.9, 6.6, 4.7, 1.8, 1.8, .5, GOLD));
    }
    private void strawHat() { head.add(Mesh.box(-7.5, 6.6, -7.5, 15, 1, 15, 64, 72, T, 0)).add(Mesh.box(-4.5, 7.6, -4.5, 9, 3, 9, 24, 78, T, 0)).add(Mesh.box(-2.5, 10.6, -2.5, 5, 2, 5, 60, 62, T, 0)); }

    // ---------- Adereços

    private void extras() {
        switch (cast) {
            case REIRIN, KEIGETSU, SEIKA, HOUSHUN, KASUI, KENSHUU, GABI -> {
                shawl.add(p(-6, -1, -3.2, 12, 2.2, .6, RIBBON));
                for (int s : new int[]{-1, 1}) shawl.add(p(s < 0 ? -7.6 : 7, -13, -2.6, .6, 13.6, 2.4, RIBBON)).add(p(s < 0 ? -7.6 : 6, -.8, -3, 1.6, 2, 3, RIBBON));
            }
            default -> { }
        }
        if (cast == Cast.GYOUMEI || cast == Cast.KEISHOU || cast == Cast.KENSHUU || cast == Cast.GABI) cloak.add(Mesh.box(-5, -18, -1, 10, 18, 1, 0, 84, T, 0.1));
        if (cast.role == Cast.Role.SWORD) {
            // Bainha presa ao cinto. No golpe só a empunhadura passa à mão.
            scabbard.bx = -.31f;
            scabbard.add(p(-.56,-.65,-11,1.12,1.3,13,DARK))
                    .add(p(-.62,-.7,-11.2,1.24,1.4,1,GOLD))
                    .add(p(-.67,-.78,-1,1.34,1.56,1.6,SASH));
            for (Part grip : new Part[]{sheathed = scabbard.child(0,0,4.6), blade}) {
                grip.add(p(-1.3,-1.6,-2.6,2.6,3.2,.55,GOLD))
                        .add(p(-.48,-.48,-2.1,.96,.96,4.8,SASH))
                        .add(p(-.62,-.62,2.6,1.24,1.24,.7,GOLD));
                for (int i = 0; i < 4; i++) grip.add(p(-.5,-.5,-1.8+i*1.1,1,1,.25,GOLD));
            }
            blade.add(p(-.23,-.65,-16,.46,1.3,13.5,TRIM))
                    .add(p(-.25,-.65,-17,.5,.45,14.3,SKIN));
            blade.by = (float)Math.PI;
        }
        switch (cast) {
            case SEIKA, GABI, KENSHUU, HOUSHUN -> held.add(p(-.3, -1, 0, .6, .6, 3.4, GOLD)).add(p(-2.4, -1.05, 3, 4.8, .5, 4.8, PETAL)).add(p(-2.8, -.95, 2.7, 5.6, .3, 5.4, GOLD));
            case MERCHANT, TRAVELER -> torso.add(p(-3.6, 1, -6.4, 7.2, 9.6, 4, TRIM)).add(p(-3.9, 9.4, -6.7, 7.8, 1.2, 4.6, DARK)).add(p(-3.9, 3.4, -6.6, 7.8, .9, 4.4, GOLD));
            case GRANDMOTHER -> held.add(p(-.5, -9, .2, 1, 16, 1, DARK)).add(p(-1, 6.6, -.3, 2, 1.4, 2, GOLD));
            case FATHER -> cloak.add(Mesh.box(-5, -18, -1, 10, 18, 1, 0, 84, T, 0.1));
            case INNKEEPER -> skirt.add(p(-3.4, -9, 4.55, 6.8, 9, .3, SKIN));
            default -> { }
        }
    }
}
