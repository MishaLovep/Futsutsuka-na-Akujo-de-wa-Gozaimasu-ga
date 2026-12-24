package br.akujo.mounts.client;

import br.akujo.core.client.Beast;
import br.akujo.core.client.anim.Moves;
import br.akujo.core.client.Beast.Now;
import br.akujo.core.mesh.Rig;
import br.akujo.mounts.AkujoMounts;
import br.akujo.mounts.Mount;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.util.Mth;

public class AkujoMountsClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        AkujoMounts.TYPES.forEach((k, t) -> EntityRendererRegistry.register(t, c -> new Beast<>(c, AkujoMounts.id(k.id()), k == Mount.Kind.SNOW_WOLF ? 1.12f : 1.1f, .8f, k.flies() ? AkujoMountsClient::crane : AkujoMountsClient::ground)));
    }

    private static void feeding(Rig r, Mount e, Now n) {
        float p = Moves.progress(e, n.dt());
        if (p < 0) return;
        float k = Moves.hold(p, .23f, .79f);
        if ("eat".equals(Moves.name(e))) {
            r.get("neck").turn(.27 * k, 0, 0);
            r.get("head").turn((.24 + .08 * Mth.sin(p * 25)) * k, 0, 0);
            r.get("jaw").turn((.2 + .18 * Mth.sin(p * 25)) * k, 0, 0);
        } else if ("respond".equals(Moves.name(e))) {
            r.get("head").turn(.14 * k, 0, .12 * k);
            r.get("tail").turn(0, n.sin(.45, 0) * .38 * k, 0);
        }
    }

    /** Empinar, pastar, abanar a cauda e o voo da crina no galope. */
    private static void ground(Rig r, Mount e, Now n) {
        feeding(r, e, n);
        r.get("saddle").visible = e.isSaddled();
        Beast.alive(r, n, .45f); Beast.gait(r, n, .6f, .95f);
        float eat = e.getEatAnim(n.dt()), stand = e.getStandAnim(n.dt()), mouth = e.getMouthAnim(n.dt()), k = n.speed(), nod = Mth.sin(n.walk() * .6f) * k;
        boolean wolf = e.kind == Mount.Kind.SNOW_WOLF;
        if (wolf) { r.get("head").turn(.9 * eat + nod * .08, 0, 0); r.get("jaw").turn(.12 + mouth * .5 + Math.max(0, n.sin(.35, 0)) * .1, 0, 0); r.get("tail").turn(k * .5, n.sin(.25, 0) * .3, 0); }
        else {
            r.get("neck").turn(n.pitch() * .3 + 1.35 * eat - .25 * stand + nod * .1 + k * .22 + n.sin(.05, 0) * .025, n.yaw() * .45, 0); r.get("head").turn(-.1 * eat + mouth * .15 + Mth.sin(n.t() * .6f) * .06 * eat - k * .1, 0, 0);
            r.get("tail").turn(.55 * k + Math.max(0, n.sin(.07, 0) - .8f) * 1.2, n.sin(.1, 0) * .3 + Math.max(0, n.sin(.031, 2) - .9f) * 6 * n.sin(.7, 0), 0); r.get("tail2").turn(.35 * k + n.sin(.08, -1) * .12, n.sin(.1, -.9) * .25, 0);
        }
        // Empinado
        r.get("root").turn(-.75 * stand, 0, 0); r.get("root").oy = 4 * stand; r.get("root").oz = -5 * stand;
        for (int s = 0; s < 2; s++) { String f = s == 0 ? "fl" : "fr", b = s == 0 ? "bl" : "br"; r.get("leg_" + f).turn((-.7 + n.sin(.5, s * 2) * .4) * stand, 0, 0); r.get("shin_" + f).turn(1.1 * stand, 0, 0); r.get("leg_" + b).turn(.72 * stand, 0, 0); }
        // Salto: patas recolhidas na subida e esticadas na queda
        if (!e.onGround() && !e.isInWater()) { float v = (float) Mth.clamp(e.getDeltaMovement().y * 1.6, -1, 1); for (String f : new String[]{"fl", "fr"}) { r.get("leg_" + f).turn(-.7 - v * .5, 0, 0); r.get("shin_" + f).turn(.9 + v * .5, 0, 0); } for (String b : new String[]{"bl", "br"}) r.get("leg_" + b).turn(.5 + v * .5, 0, 0); r.get("body").turn(-v * .22, 0, 0); }
        if (e.isInWater()) for (String q : new String[]{"fl", "fr", "bl", "br"}) r.get("leg_" + q).turn(n.sin(.3, q.hashCode()) * .5, 0, 0);
    }

    private static void crane(Rig r, Mount e, Now n) {
        feeding(r, e, n);
        r.get("saddle").visible = e.isSaddled();
        float eat = e.getEatAnim(n.dt()), k = n.speed(), fly = Moves.ease(e.flight(n.dt())), climb = (float) Mth.clamp(e.getDeltaMovement().y * 2, -1, 1);
        Beast.alive(r, n, .4f);
        for (int s = -1; s <= 1; s += 2) {
            String x = s > 0 ? "L" : "R", l = s > 0 ? "l" : "r";
            float f = n.sin(.35, 0), glide = .2f + .8f * Moves.ease((climb + .35f) / .42f);
            r.get("wing" + x).turn(0, -1.15 * (1-fly) * s,
                    Mth.lerp(fly, -1.05f, .12f + f*.62f*glide) * s);
            r.get("tip" + x).turn(0, Mth.lerp(fly, -.5f, -.12f)*s,
                    Mth.lerp(fly, -.35f, n.sin(.35,-.95)*.55f*glide)*s);
            float phase = n.walk()*.7f + (s > 0 ? 0 : Mth.PI);
            float lift = Math.max(0, Mth.sin(phase)) * k;
            r.get("leg_b" + l).turn(Mth.lerp(fly, -Mth.cos(phase)*k*.8f, 1.35f), 0, 0);
            r.get("shin_b" + l).turn(Mth.lerp(fly, lift*1.1f, .15f), 0, 0);
        }
        r.get("root").oy = Mth.lerp(fly, Math.abs(Mth.sin(n.walk()*.7f))*k, n.sin(.35,2.4)*-1.8f-3);
        r.get("body").turn(-fly*climb*.4,0,0);
        float nod = Mth.sin(n.walk()*1.4f)*k*.12f + n.sin(.045,0)*.05f;
        r.get("neck").turn(Mth.lerp(fly, 1.5f*eat+nod, .75f), n.yaw()*.4, 0);
        r.get("neck2").turn(Mth.lerp(fly, .5f*eat-n.sin(.045,0)*.06f, .35f), n.yaw()*.3, 0);
        r.get("head").turn(Mth.lerp(fly, .2f*eat, -.75f+climb*.3f), 0, 0);
        r.get("jaw").turn(e.getMouthAnim(n.dt())*.4,0,0);
        r.get("tail").turn(-fly * .2 + n.sin(.08, 0) * .06, 0, 0);
    }
}
