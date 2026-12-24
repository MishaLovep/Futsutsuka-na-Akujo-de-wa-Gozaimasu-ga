package br.akujo.bestiary.client;

import br.akujo.core.mesh.Loft;
import br.akujo.core.mesh.Part;
import br.akujo.core.mesh.Tube;

/** Modelos das criaturas. A frente é +Z e o chão é Y = 0. */
final class Beasts {
    // Atlas 256x384: corpo grande em cima, seis amostras de 64x64 e a listra de olhos embaixo
    static final float[] BODY = r(0, 0, 256, 192), A = r(2, 194, 62, 254), B = r(66, 194, 126, 254), C = r(130, 194, 190, 254), D = r(194, 194, 254, 254),
            E = r(2, 258, 62, 318), F = r(66, 258, 126, 318), EYE = r(130, 258, 190, 318), G = r(194, 258, 254, 318);
    private static float[] r(int a, int b, int c, int d) { return new float[]{a / 256f, b / 384f, c / 256f, d / 384f}; }
    private static final int[] S = {-1, 1};

    static final class Dragon {
        final Part head = new Part(0, 0, 0), jaw, manes, legL, legR, foreL, foreR;
        final Part[] whiskers = new Part[2];

        Dragon() {
            head.lift = .5f;
            head.add(Tube.of().uv(BODY).seg(14).to(0, 0, -9, 5.2, 5).to(0, .8, -3, 6.2, 5.8).to(0, 1.2, 2, 5.8, 5).to(0, .2, 7, 4.2, 3).to(0, -.2, 13, 3.5, 2.3).to(0, .3, 16.5, 3.3, 2.3).to(0, 0, 18.6, 1.4, 1.1).to(0, -.1, 18.9, .05, .05).smooth(3).build());
            for (int s : S) {
                head.add(Loft.ellipsoid(1.7 * s, 2.3, 16.6, 1.1, .9, 1.3, C));
                head.add(Loft.ellipsoid(4.6 * s, 3.2, 3.6, 1.0, 1.5, 1.8, EYE));
                head.add(Tube.of().uv(B).seg(8).to(2.6 * s, 4.6, 7.4, .5).to(5.2 * s, 5.8, 4.6, 1.2, .9).to(6.8 * s, 6.6, .5, 1, .7).to(8.8 * s, 8.2, -3.5, .05).smooth(3).build());
                // Galhada
                head.add(Tube.of().uv(D).seg(8).to(2.6 * s, 5, -1, 1.3).to(3.8 * s, 9, -5, 1.15).to(5.4 * s, 13, -10, .9).to(5.0 * s, 18, -13, .1).smooth(4).build());
                head.add(Tube.of().uv(D).seg(8).to(4.4 * s, 10.5, -6.8, .85).to(7.6 * s, 13.5, -6.4, .6).to(9.0 * s, 17, -7.5, .06).smooth(4).build());
                head.add(Tube.of().uv(D).seg(8).to(5.2 * s, 13, -10, .7).to(8.2 * s, 15.5, -12.5, .45).to(9.6 * s, 19, -15, .05).smooth(4).build());
                head.add(Tube.of().uv(A).seg(6).to(5.6 * s, 2, -3, 1.2, .5).to(10.5 * s, 4, -6.5, 1.7, .4).to(14 * s, 4.2, -11, .05).smooth(4).build());
                for (int i = 0; i < 4; i++) head.add(Tube.of().uv(G).seg(6).to((2.6 - i * .12) * s, -1.2, 16 - i * 2.4, .5).to((2.6 - i * .12) * s, -3.0 + i * .25, 16 - i * 2.4, .04).build());
                Part w = head.child(3 * s, .6, 15.5);
                w.add(Tube.of().uv(B).seg(6).to(0, 0, 0, .55).to(5 * s, 1.5, 3, .5).to(10 * s, -1, -2, .42).to(13 * s, 1.8, -10, .34).to(12 * s, -1.5, -18, .24).to(15 * s, .8, -26, .04).smooth(5).build());
                whiskers[s < 0 ? 0 : 1] = w;
            }
            jaw = head.child(0, -2.4, 1);
            jaw.add(Tube.of().uv(C).seg(12).to(0, 0, -3, 3.6, 1.5).to(0, -1, 3, 3.6, 1.5).to(0, -1.1, 9, 2.9, 1.2).to(0, -.7, 13.6, 2.2, 1.0).to(0, -.5, 15.4, .05).smooth(3).build());
            jaw.add(Tube.of().uv(E).seg(8).to(0, .4, 0, 1.6, .5).to(0, .3, 7, 1.5, .4).to(0, .9, 12.5, .3, .1).smooth(3).build());
            for (int i = -2; i <= 2; i++) jaw.add(Tube.of().uv(A).seg(6).to(i * .8, -1.6, 9 - Math.abs(i), .9, .5).to(i * 1.3, -6, 7, .8, .4).to(i * 1.7, -10 + Math.abs(i), 3, .04).smooth(3).build());
            for (int s : S) for (int i = 0; i < 3; i++) jaw.add(Tube.of().uv(G).seg(6).to((2.2 - i * .1) * s, -.4, 12 - i * 2.6, .4).to((2.2 - i * .1) * s, 1.3, 12 - i * 2.6, .04).build());
            manes = head.child(0, 0, -5);
            for (int ring = 0; ring < 2; ring++) for (int i = 0; i < 13; i++) {
                double a = Math.PI * 2 * i / 13 + ring * .24, x = Math.cos(a), y = Math.sin(a), l = 1 + .25 * Math.sin(i * 2.7);
                manes.add(Tube.of().uv(A).seg(6).to(x * 4.4, y * 4.4, 2 - ring * 3, 1.5, .8).to(x * 8.2 * l, y * 8 * l, -3 - ring * 3, 1.9, .7).to(x * 9 * l, y * 8.5 * l, -10 - ring * 4, 1.4, .5).to(x * 7 * l, y * 7 * l, -17 - ring * 5, .05).smooth(3).build());
            }
            legL = leg(1); legR = leg(-1); foreL = leg(1); foreR = leg(-1);
        }

        private Part leg(int s) {
            Part p = new Part(0, 0, 0);
            p.lift = .5f;
            p.add(Tube.of().uv(BODY).seg(10).to(3 * s, 0, 0, 2.6).to(7.5 * s, -2, -2, 2.3).to(9.5 * s, -6, -4.5, 1.6).to(9 * s, -10.5, -1.5, 1.2).smooth(3).build());
            for (int i = -1; i <= 1; i++) p.add(Tube.of().uv(D).seg(6).to(9 * s + i * .8, -10.4, -1, .85).to(9 * s + i * 2.3, -11.6, 2.5, .7).to(9 * s + i * 2.8, -13.6, 4.3, .04).smooth(3).build());
            p.add(Tube.of().uv(D).seg(6).to(9 * s, -10.4, -2, .7).to(9 * s, -12, -4.5, .5).to(9 * s, -13.6, -5, .04).smooth(3).build());
            for (int i = 0; i < 4; i++) p.add(Tube.of().uv(A).seg(6).to(9.5 * s, -5 - i, -5.4, .8, .4).to(11.5 * s, -4 - i, -10, .7, .3).to(12.5 * s, -2.5 - i, -14.5, .04).smooth(3).build());
            return p;
        }
    }

    static final class Queen {
        final Part head = new Part(0, 0, 0), jawL, jawR;
        final Part seg = new Part(0, 0, 0), legL, legR, tail = new Part(0, 0, 0);

        Queen() {
            head.lift = .4f;
            head.add(Tube.of().uv(BODY).seg(16).to(0, 0, -6, 5.5, 4.5).to(0, .8, -1, 7.6, 5.6).to(0, .6, 5, 6.6, 4.6).to(0, 0, 8.6, 3.8, 2.6).to(0, 0, 9.4, .05).smooth(3).build());
            for (int s : S) {
                double[][] eyes = {{2.6, 3.2, 7.0, 1.5}, {4.9, 2.8, 5.2, 1.1}, {1.2, 4.9, 5.0, .8}, {3.6, 5.0, 3.2, .7}};
                for (double[] e : eyes) head.add(Loft.ellipsoid(e[0] * s, e[1], e[2], e[3], e[3], e[3], EYE));
                head.add(Tube.of().uv(D).seg(6).to(2.2 * s, 5, 4, .6).to(5 * s, 11, 8, .5).to(10 * s, 14, 7, .35).to(15 * s, 12, 2, .05).smooth(4).build());
                head.add(Tube.of().uv(B).seg(8).to(3.4 * s, 5.2, -1, 1.3).to(5 * s, 9.5, -3, .9).to(4.2 * s, 13, -7, .05).smooth(3).build());
            }
            // Coroa: o que restou do jarro onde foi criada
            for (int i = 0; i < 7; i++) { double a = (i - 3) * .42; head.add(Tube.of().uv(G).seg(6).to(Math.sin(a) * 5, 5, -1 + Math.cos(a) * 2, .9, .4).to(Math.sin(a) * 6, 8.5 - Math.abs(i - 3) * .6, -1.5 + Math.cos(a) * 2, .05).build()); }
            jawL = jaw(1); jawR = jaw(-1);
            seg.lift = .4f;
            seg.add(Loft.of().uv(BODY).seg(18).pow(2.3).ring(5.2, .01, .01).ring(4.8, 4, 3.4).ring(2.6, 7.2, 5.6).ring(0, 7.8, 5.8).ring(-2, 6, 4.8).ring(-3, .01, .01).build());
            seg.add(Loft.ellipsoid(0, -1.6, 0, 5.6, 2.4, 4.6, C));
            for (int s : S) seg.add(Tube.of().uv(B).seg(6).to(3.4 * s, 4.2, 0, 1).to(5 * s, 7.4, -2.6, .05).build());
            legL = leg(1); legR = leg(-1);
            tail.lift = .4f;
            tail.add(Loft.ellipsoid(0, 0, 0, 5, 4, 5, BODY));
            for (int s : S) tail.add(Tube.of().uv(D).seg(8).to(2.4 * s, 0, -3, 1.4).to(6 * s, 3, -9, 1.1).to(4 * s, 7, -15, .05).smooth(4).build());
        }
        private Part jaw(int s) {
            Part j = head.child(3.4 * s, -1.4, 7);
            j.add(Tube.of().uv(D).seg(8).to(0, 0, 0, 1.6).to(3.4 * s, -.4, 4, 1.3).to(2 * s, -1, 8.6, .8).to(-1.6 * s, -1.2, 10.4, .05).smooth(4).build());
            return j;
        }
        private Part leg(int s) {
            Part p = seg.child(6 * s, -.6, 0);
            p.add(Tube.of().uv(D).seg(7).to(0, 0, 0, 1.1).to(6 * s, 4, 0, .95).to(11.5 * s, .5, .4, .7).to(14 * s, -8.6, .8, .06).smooth(3).build());
            return p;
        }
    }

    static final class Lion {
        final Part root = new Part(0, 0, 0), body, head, jaw, tail, mane;
        final Part[] legs = new Part[4], shins = new Part[4];

        Lion() {
            root.lift = .5f;
            body = root.child(0, 17, 0);
            body.add(Tube.of().uv(BODY).seg(16).to(0, 0, -14.5, .1).to(0, .4, -13.5, 4.4, 4.6).to(0, .4, -8, 5.8, 6.0).to(0, -.2, 0, 5.8, 6.3).to(0, .6, 7, 6.6, 7.2).to(0, 1.4, 12, 5.2, 5.8).to(0, 2.4, 15, 3.6, 4).smooth(3).build());
            head = body.child(0, 6, 14);
            head.add(Tube.of().uv(BODY).seg(14).to(0, 0, -4, 4.2, 4.2).to(0, .6, 1, 5.2, 4.9).to(0, 0, 5, 4.2, 3.6).to(0, -1.2, 8.4, 3.2, 2.5).to(0, -1.4, 10.6, 2.6, 1.9).to(0, -1.4, 11.2, .05).smooth(3).build());
            head.add(Loft.ellipsoid(0, .1, 10.7, 1.5, .95, .9, D));
            for (int s : S) {
                head.add(Loft.ellipsoid(1.5 * s, -2, 9.4, 1.8, 1.4, 1.9, C));
                head.add(Loft.ellipsoid(2.7 * s, 1.5, 5.9, .95, 1.0, .7, EYE));
                head.add(Tube.of().uv(B).seg(6).to(1.4 * s, 2.6, 6.6, .4).to(2.9 * s, 3.2, 6.2, .75, .5).to(4.6 * s, 2.8, 4.2, .1).smooth(3).build());
                head.add(Loft.ellipsoid(4 * s, 5, -.6, 1.7, 1.8, .8, A));
                head.add(Tube.of().uv(G).seg(6).to(1.7 * s, -2.6, 9.8, .5).to(1.7 * s, -5.2, 10, .04).build());
            }
            jaw = head.child(0, -2.6, 3);
            jaw.add(Tube.of().uv(C).seg(10).to(0, 0, -1, 2.8, 1.2).to(0, -.6, 3, 2.7, 1.2).to(0, -.5, 6.2, 1.8, .9).to(0, -.4, 6.9, .05).smooth(3).build());
            for (int s : S) jaw.add(Tube.of().uv(G).seg(6).to(1.2 * s, 0, 5.6, .35).to(1.2 * s, 1.7, 5.8, .04).build());
            jaw.add(Tube.of().uv(B).seg(6).to(0, -1, 4, 1.2, .9).to(0, -5, 3, 1.1, .7).to(0, -8, 1, .05).smooth(3).build());
            // Juba em três camadas de mechas, com cachos dourados como nos leões guardiões
            mane = head.child(0, 0, -2);
            for (int ring = 0; ring < 3; ring++) for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2 * i / 16 + ring * .2, x = Math.cos(a), y = Math.sin(a), l = 1 + .16 * Math.sin(i * 3.1 + ring);
                double z = 2.2 - ring * 3.2, R = 7.4 + ring * 1.7;
                mane.add(Tube.of().uv(ring == 0 ? A : B).seg(6).to(x * 3.8, y * 3.9 + .4, z, 1.6, 1).to(x * R * l, y * R * l + .3, z - 1, 2, 1.1).to(x * (R + 2.2) * l, y * (R + 1.4) * l - .8, z - 5, 1.5, .8).to(x * (R + .6) * l, y * R * l - 2.4, z - 9, .05).smooth(3).build());
            }
            tail = body.child(0, 2, -13.5);
            tail.add(Tube.of().uv(BODY).seg(8).to(0, 0, 0, 1.4).to(0, 1, -5, 1).to(0, 5, -9, .85).to(0, 9, -9, .8).smooth(4).build());
            for (int i = 0; i < 6; i++) { double a = i * Math.PI / 3; tail.add(Tube.of().uv(B).seg(6).to(0, 8.4, -9, .9).to(Math.cos(a) * 2.4, 11.5, -9 + Math.sin(a) * 2.4, 1.2, .8).to(Math.cos(a) * 1, 16, -8 + Math.sin(a), .05).smooth(3).build()); }
            double[][] at = {{-4, -1, 8.5}, {4, -1, 8.5}, {-3.8, -1, -9.5}, {3.8, -1, -9.5}};
            for (int i = 0; i < 4; i++) {
                boolean hind = i > 1;
                legs[i] = body.child(at[i][0], at[i][1], at[i][2]);
                legs[i].add(Tube.of().uv(BODY).seg(10).to(0, 3, 0, 2, 2.6).to(0, -1, hind ? .6 : 0, 2.6, hind ? 3.8 : 3.1).to(0, -7.6, hind ? -.8 : 0, 1.8, 2).smooth(3).build());
                shins[i] = legs[i].child(0, -7.4, hind ? -.8 : 0);
                shins[i].add(Tube.of().uv(BODY).seg(10).to(0, .8, 0, 1.8, 1.9).to(0, -4, 0, 1.5, 1.6).to(0, -7.4, .2, 1.8, 1.9).smooth(3).build());
                shins[i].add(Loft.ellipsoid(0, -7.5, 1.1, 2.2, 1.3, 2.9, C));
                for (int k = -1; k <= 1; k++) shins[i].add(Tube.of().uv(D).seg(5).to(k * 1.2, -7.4, 3.2, .4).to(k * 1.3, -8.3, 4.7, .04).build());
            }
        }
    }

    /** Larva e rato compartilham um corpo baixo; o rato ganha cauda, orelhas e focinho. */
    static final class Small {
        final Part root = new Part(0, 0, 0), front, back, tail;
        final Part[] legs = new Part[6];

        Small(boolean rat) {
            root.lift = .5f;
            front = root.child(0, 3.4, 0);
            back = root.child(0, 3.4, 0);
            if (rat) {
                back.add(Tube.of().uv(BODY).seg(12).to(0, .2, 3, 2.2, 2.2).to(0, .8, -1, 3, 3.2).to(0, .3, -5, 3, 3).to(0, -.2, -7.4, 1.4, 1.4).to(0, -.2, -8, .05).smooth(3).build());
                front.add(Tube.of().uv(BODY).seg(12).to(0, .2, 1.4, 2, 2).to(0, .6, 4, 2.3, 2.2).to(0, 0, 7, 1.4, 1.2).to(0, -.3, 9, .5, .5).to(0, -.3, 9.4, .05).smooth(3).build());
                front.add(Loft.ellipsoid(0, -.1, 9.3, .5, .45, .45, E));
                for (int s : S) {
                    front.add(Loft.ellipsoid(1.8 * s, 2.9, 3.4, 1.4, 1.5, .4, E)); front.add(Loft.ellipsoid(1.4 * s, 1.0, 6.2, .55, .6, .5, EYE));
                    for (int i = 0; i < 3; i++) front.add(Tube.of().uv(G).seg(4).to(.7 * s, -.3, 8, .07).to(3.6 * s, .6 - i * .8, 7.4, .04).build());
                }
                for (int i = 0; i < 5; i++) back.add(Tube.of().uv(D).seg(5).to((i % 2 - .5) * 1.4, 2.8, 1 - i * 1.6, .7).to((i % 2 - .5) * 1.8, 5.2, -1 - i * 1.7, .04).build());
            } else {
                for (int i = 0; i < 5; i++) (i < 2 ? front : back).add(Loft.ellipsoid(0, -.6 + (i == 1 ? .4 : 0), 5 - i * 2.9, 2.9 - Math.abs(i - 1.5) * .35, 2.6 - Math.abs(i - 1.5) * .3, 2.1, i % 2 == 0 ? BODY : C));
                for (int s : S) {
                    front.add(Loft.ellipsoid(1.2 * s, .8, 6.6, .7, .7, .6, EYE));
                    front.add(Tube.of().uv(D).seg(6).to(1 * s, -1, 6.6, .5).to(2 * s, -1.4, 8.6, .4).to(.4 * s, -1.6, 9.8, .04).smooth(3).build());
                    front.add(Tube.of().uv(D).seg(5).to(1 * s, 1.6, 5.6, .25).to(2.6 * s, 5, 7, .04).build());
                    for (int i = 0; i < 4; i++) back.add(Tube.of().uv(B).seg(5).to(1 * s, 1.6, 2 - i * 2.6, .6).to(1.8 * s, 3.8, 1 - i * 2.6, .04).build());
                }
            }
            tail = back.child(0, 0, rat ? -7 : -7);
            if (rat) tail.add(Tube.of().uv(E).seg(6).to(0, 0, 0, .6).to(1, -.8, -4, .45).to(-1, .6, -8, .35).to(1.4, 2, -12, .04).smooth(5).build());
            else for (int s : S) tail.add(Tube.of().uv(D).seg(6).to(.8 * s, 0, 0, .5).to(2 * s, 2, -3, .04).build());
            for (int i = 0; i < 6; i++) {
                int s = i % 2 == 0 ? -1 : 1;
                legs[i] = root.child((rat ? 1.9 : 2.2) * s, 2.4, 4 - i / 2 * (rat ? 4.2 : 3.4));
                if (rat && i / 2 == 1) continue;
                legs[i].add(rat ? Tube.of().uv(BODY).seg(6).to(0, .6, 0, .9).to(.3 * s, -1.4, .2, .6).to(.3 * s, -2.2, 1.2, .5, .3).build()
                        : Tube.of().uv(D).seg(5).to(0, 0, 0, .45).to(2.2 * s, 1.2, 0, .4).to(3.6 * s, -2.3, .3, .04).smooth(3).build());
            }
        }
    }

    static final class Ghost {
        final Part root = new Part(0, 0, 0), head, hair, armL, armR, robe;

        Ghost() {
            root.lift = .7f;
            robe = root.child(0, 21, 0);
            robe.add(Loft.of().uv(BODY).seg(20).pow(2.5).ring(1.2, 1.4, 1.3).ring(.2, 3, 2).ring(-3, 3, 2.3).ring(-7, 2.6, 2.1).ring(-12, 3.6, 3, 0, -.6).ring(-17, 4.4, 3.4, 0, -1.8).ring(-21, 3.6, 2.4, 0, -3.6).ring(-24, 1.4, .8, 0, -5.6).build());
            head = robe.child(0, 2, .2);
            head.add(Loft.of().uv(A).seg(20).pow(3).ring(8.4, .01, .01).ring(8.2, 2.6, 2.5).ring(7, 3.8, 3.7).ring(4, 4, 3.8).ring(1.4, 3, 3.3).ring(0, .01, .01).build());
            for (int s : S) head.add(Loft.ellipsoid(1.6 * s, 3.8, 3.75, .8, .55, .3, EYE));
            head.add(Loft.ellipsoid(0, 1.6, 3.45, .8, .5, .25, D));
            hair = head.child(0, 4, 0);
            hair.add(Loft.of().uv(B).seg(20).pow(2.7).arc(-.33, .33).ring(5, .3, .3).ring(4.6, 2.6, 2.5).ring(3, 4.3, 4.2).ring(-4, 4.5, 4.3).ring(-14, 4.3, 3.6, 0, -.8).ring(-20, 2.6, 2, 0, -2).build());
            for (int i = 0; i < 9; i++) { double a = (i - 4) * .24; if (i == 5) continue; hair.add(Tube.of().uv(B).seg(6).to(Math.sin(a) * 1.4, 5.1, Math.cos(a) * 1.4, .9, .4).to(Math.sin(a) * 4.4, 2.8, Math.cos(a) * 4.3, .95, .35).to(Math.sin(a) * 4.6, -4, Math.cos(a) * 4.5, .8, .3).to(Math.sin(a) * 4.2, -10 - i % 3 * 2.5, Math.cos(a) * 4.4, .04).smooth(3).build()); }
            armL = arm(1); armR = arm(-1);
        }
        private Part arm(int s) {
            Part p = robe.child(2.9 * s, -.6, 0);
            p.add(Loft.of().uv(BODY).seg(12).pow(2.4).ring(1, .01, .01).ring(.6, 1.4, 1.5).ring(-5, 1.5, 1.8).ring(-10, 1.6, 3.8, 0, -1.4).build());
            p.add(Tube.of().uv(A).seg(8).to(0, -6, 0, .7).to(0, -11, .3, .6).to(0, -12.4, .6, .8, .5).build());
            for (int i = -1; i <= 1; i++) p.add(Tube.of().uv(A).seg(5).to(i * .5, -12.2, .6, .26).to(i * .8, -14.4, 1, .2).to(i * .8, -15.8, 1.8, .03).build());
            return p;
        }
    }
    private Beasts() {}
}
