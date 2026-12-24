package br.akujo.core.client.anim;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

import java.util.Map;
import java.util.WeakHashMap;

/** Movimentos do jogador em terceira pessoa, somados aos do jogo. */
public final class PlayerAnim {
    /** Conta os golpes de cada um para alternar o lado do corte. */
    private static final class Swings { float last; int n; float air, sprint, sampled = -1; }
    private static final Map<Player, Swings> SWINGS = new WeakHashMap<>();
    public static int combo(Player p) { Swings s = SWINGS.get(p); return s == null ? 0 : s.n; }

    public static boolean heavy(ItemStack s) { return s.getItem() instanceof DiggerItem || s.getItem() instanceof MaceItem; }

    /** Chamado uma vez por quadro, também em primeira pessoa. */
    public static void count(Player p, float attack) { Swings s = SWINGS.computeIfAbsent(p, k -> new Swings()); if (attack < s.last - .05f || s.last == 0 && attack > 0) s.n++; s.last = attack; }

    private static void turn(ModelPart p, float x, float y, float z) { p.xRot += x; p.yRot += y; p.zRot += z; }
    private static void to(ModelPart p, float k, float x, float y, float z) { p.xRot = Mth.lerp(k, p.xRot, x); p.yRot = Mth.lerp(k, p.yRot, y); p.zRot = Mth.lerp(k, p.zRot, z); }

    /** Inclina o tronco levando junto cabeça, braços e pernas. */
    private static void lean(HumanoidModel<?> m, float a) {
        m.body.xRot += a;
        float z = Mth.sin(a) * 12, y = (1 - Mth.cos(a)) * 12;
        for (ModelPart p : new ModelPart[]{m.head, m.body, m.rightArm, m.leftArm}) { p.y += y; p.z -= z; } // os pés ficam no chão
    }

    public static void apply(HumanoidModel<?> m, Player p, float walk, float speed, float age) {
        float dt = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true), atk = m.attackTime;
        if (Minecraft.getInstance().cameraEntity != p || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) count(p, atk);
        ItemStack held = p.getMainHandItem();
        boolean ground = p.onGround() || p.isPassenger() || p.isInWater(), upright = !p.isSwimming() && !p.isFallFlying() && !p.isSleeping() && !p.isPassenger();
        ModelPart R = m.rightArm, L = m.leftArm;
        if (upright) {
            // Parado: respira e troca o peso de perna
            float still = 1 - Math.min(1, speed * 3), b = Mth.sin(age * .07f);
            turn(R, 0, 0, (.03f + b * .02f) * still); turn(L, 0, 0, -(.03f + b * .02f) * still); m.body.yRot += Mth.sin(age * .021f) * .04f * still; m.head.zRot += Mth.sin(age * .017f) * .02f * still;
            // Corrida: tronco à frente e braços em contrapeso fechados junto ao corpo
            Swings s = SWINGS.computeIfAbsent(p, k -> new Swings());
            // Um jogador pode passar por várias camadas do renderizador no mesmo quadro.
            float elapsed = s.sampled < 0 ? 1 : Mth.clamp(age - s.sampled, 0, 6);
            s.sampled = age;
            float weight = 1 - (float)Math.exp(-elapsed * .48);
            s.sprint = Mth.lerp(weight, s.sprint, p.isSprinting() && ground && !p.isCrouching() ? 1 : 0);
            s.air = Mth.lerp(weight, s.air, ground || p.getAbilities().flying ? 0 : 1);
            float stride = Math.min(1, speed), c = Mth.cos(walk * .6662f);
            float run = stride * s.sprint;
            lean(m, .2f * run);
            m.head.xRot -= .04f * run;
            m.body.yRot += c * (.07f * stride + .06f * run);
            m.body.zRot += Mth.sin(walk * .6662f) * (.03f * stride + .01f * run);
            if (atk <= 0 && !p.isUsingItem() && s.sprint > .001f) {
                to(R, s.sprint, (-.55f - c * 1.05f)*stride, -.3f*stride, R.zRot);
                to(L, s.sprint, (-.55f + c * 1.05f)*stride, .3f*stride, L.zRot);
            }
            m.rightLeg.xRot *= 1 + .12f*s.sprint;
            m.leftLeg.xRot *= 1 + .12f*s.sprint;
            // No ar
            if (s.air > .02f && atk <= 0) { float v = (float) Mth.clamp(p.getDeltaMovement().y * 1.4, -1, .5), fall = Math.max(0, -v); turn(R, -.3f * s.air, 0, (.35f + fall * .9f) * s.air); turn(L, -.3f * s.air, 0, -(.35f + fall * .9f) * s.air); turn(m.rightLeg, -.45f * s.air, 0, .06f); turn(m.leftLeg, .3f * s.air, 0, -.06f); }
        }
        if (!p.isPassenger() && !p.isSleeping() && !p.isFallFlying() && atk <= 0) {
            float reach = Mth.sin(walk*.64f);
            if (p.onClimbable() && !p.isUsingItem()) {
                float beat = Mth.sin((float)(p.yo + (p.getY()-p.yo)*dt)*3.1f);
                to(R,.94f,-2.18f+.72f*beat,0,.13f);
                to(L,.94f,-2.18f-.72f*beat,0,-.13f);
                m.rightLeg.xRot=-.52f-.5f*beat;
                m.leftLeg.xRot=-.52f+.5f*beat;
                m.body.yRot = beat*.11f;
            } else if (p.isVisuallyCrawling() && !p.isInWater() && !p.isUsingItem()) {
                to(R,.95f,-2.76f+reach*.38f,0,.23f);
                to(L,.95f,-2.76f-reach*.38f,0,-.23f);
                m.rightLeg.xRot=-reach*.38f;
                m.leftLeg.xRot=reach*.38f;
                m.body.yRot=reach*.1f;
            } else if (p.isUsingItem() && upright) {
                var use = p.getUseItem().getUseAnimation();
                if (use == UseAnim.EAT || use == UseAnim.DRINK) {
                    boolean right = (p.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT)==p.getUsedItemHand().equals(net.minecraft.world.InteractionHand.MAIN_HAND);
                    float a=Moves.ease((p.getTicksUsingItem()+dt)/4f)*Moves.ease((p.getUseItemRemainingTicks()-dt)/4f);
                    float chew=Mth.sin(age*1.1f);
                    to(right?R:L,a,-1.46f+m.head.xRot*.45f+chew*.065f,m.head.yRot+(right?-.43f:.43f),0);
                    m.head.xRot+=a*(use==UseAnim.DRINK?-.34f:.13f+chew*.04f);
                }
            }
        }
        if (atk > 0 && upright) strike(m, held, atk, combo(p));
        float q = Moves.progress(p, dt);
        if (q >= 0) duel(m, Moves.name(p), q, Moves.age(p, dt), age);
        if (q >= 0) act(m, Moves.name(p), q, age);
    }

    /** Ferramentas pesadas descem com as duas mãos; lâminas cortam em diagonal, alternando os lados. */
    private static void strike(HumanoidModel<?> m, ItemStack held, float t, int n) {
        ModelPart R = m.rightArm, L = m.leftArm;
        if (heavy(held)) {
            float up = Moves.ease(t / .4f) * (1 - Moves.ease((t - .4f) / .22f)), hit = Moves.ease((t - .4f) / .22f) * (1 - Moves.ease((t - .72f) / .28f)), k = Math.max(up, hit);
            boolean axe = held.getItem() instanceof AxeItem;
            to(R, k, -2.6f * up - .75f * hit, axe ? -.5f * up + .5f * hit : -.25f, axe ? .45f * up : 0); to(L, k, -2.4f * up - .85f * hit, axe ? .2f * up + .9f * hit : .55f, axe ? .2f * up : 0);
            m.body.yRot = axe ? .4f * up - .45f * hit : 0; lean(m, -.12f * up + .32f * hit); m.head.xRot += .1f * hit;
        } else if (held.getItem() instanceof SwordItem) {
            int side = n % 3; float w = Moves.ease(t / .25f) * (1 - Moves.ease((t - .25f) / .3f)), c = Moves.ease((t - .2f) / .35f) * (1 - Moves.ease((t - .7f) / .3f)), k = Math.max(w, c);
            switch (side) {
                case 0 -> { to(R, k, -2.5f * w - .7f * c, .5f * w - .9f * c, .5f * w); m.body.yRot = .45f * w - .55f * c; }
                case 1 -> { to(R, k, -1.4f, -1.2f * w + .9f * c, .1f); m.body.yRot = -.55f * w + .6f * c; }
                default -> { to(R, k, .3f * w - 2.5f * c, -.4f * w + .2f * c, .2f); m.body.yRot = .3f * w - .2f * c; }
            }
            to(L, k * .7f, .35f, .2f, -.45f); lean(m, .18f * c);
        }
    }

    /** Guarda, golpe carregado e as reações do duelo. */
    private static void duel(HumanoidModel<?> m, String name, float p, float t, float age) {
        ModelPart R = m.rightArm, L = m.leftArm;
        switch (name) {
            case "guard" -> { float k = Moves.ease(t / 3); to(R, k, -1.25f, -.75f, -.35f); to(L, k, -1.35f, .55f, 0); lean(m, .1f * k); m.body.yRot += .12f * k; }
            case "parry" -> { float k = Moves.ease(p / .25f) * (1 - Moves.ease((p - .6f) / .4f)); to(R, 1, -1.25f - .9f * k, -.75f + 1.3f * k, -.35f); to(L, k, -.4f, .2f, -.5f); m.body.yRot += .5f * k; lean(m, -.12f * k); }
            case "charge" -> { float k = Moves.ease(t / 7), z = Mth.sin(age * 1.9f) * .02f * Math.min(1, t / 18); to(R, k, -2.75f + z, .55f, .45f); to(L, k, -2.3f + z, .75f, .2f); m.body.yRot += .45f * k; lean(m, -.1f * k); turn(m.rightLeg, .3f * k, 0, .08f); turn(m.leftLeg, -.35f * k, 0, -.08f); }
            case "heavy" -> { float c = Moves.ease(p / .35f), o = 1 - Moves.ease((p - .6f) / .4f); to(R, o, -2.75f + 2.45f * c, .55f - 1.1f * c, .45f - .45f * c); to(L, o, -2.3f + 1.7f * c, .75f, .2f); m.body.yRot += (.45f - 1.0f * c) * o; lean(m, .42f * c * o); turn(m.rightLeg, .4f * o, 0, 0); turn(m.leftLeg, -.55f * o, 0, 0); }
            case "broken" -> { float k = Moves.hold(p, .12f, .7f); lean(m, .3f * k); to(R, k, .35f, .2f, .7f); to(L, k, .35f, -.2f, -.7f); m.head.xRot += .45f * k; m.head.zRot += Mth.sin(age * .5f) * .12f * k; }
            default -> { }
        }
    }

    private static void act(HumanoidModel<?> m, String name, float p, float age) {
        ModelPart R = m.rightArm, L = m.leftArm;
        float h = Moves.hold(p, .3f, .7f);
        switch (name) {
            case "harvest", "plant" -> { // agacha, alcança o chão e recolhe
                float pull = name.equals("harvest") ? Moves.ease((p - .45f) / .25f) : 0;
                lean(m, .85f * h); m.head.xRot += .2f * h; to(R, h, -1.1f - .5f * pull, -.15f, 0); to(L, h, -1.0f - .35f * pull, .25f, 0);
                if (name.equals("plant")) R.xRot += Mth.sin(p * 25) * .12f * h;
            }
            case "water" -> { lean(m, .25f * h); to(R, h, -1.15f + Mth.sin(age * .35f) * .06f, Mth.sin(p * 9) * .25f, .1f); to(L, h * .6f, -.6f, .4f, 0); }
            case "bow" -> { lean(m, .75f * h); m.head.xRot = Mth.lerp(h, m.head.xRot, .5f); to(R, h, -.35f, -.35f, 0); to(L, h, -.35f, .35f, 0); }
            case "gift" -> { lean(m, .22f * h); to(R, h, -1.35f, -.3f, 0); to(L, h, -1.35f, .3f, 0); m.head.xRot += .15f * h; }
            case "hug" -> { to(R, h, -1.35f, -.75f, 0); to(L, h, -1.35f, .75f, 0); lean(m, .12f * h); m.head.zRot += .15f * h; }
            case "wave", "cheer" -> { to(R, h, -2.7f, 0, -.35f - Mth.sin(p * 22) * .25f); if (name.equals("cheer")) to(L, h, -2.7f, 0, .35f + Mth.sin(p * 22) * .25f); }
            case "cast" -> { float o = Moves.ease((p - .25f) / .2f) * h; to(R, h, -1.5f, .5f * (1 - o) - .1f, 0); to(L, h, -.9f + .5f * o, -.3f, -.2f); m.body.yRot += .35f * h * (1 - o * 1.6f); lean(m, .1f * o); }
            case "blade" -> { float c = Moves.ease((p - .15f) / .25f); to(R, h, -1.5f, 1.2f - 2.4f * c, 0); to(L, h, .6f, 0, -.5f); lean(m, .45f * h); m.body.yRot = .7f - 1.4f * c; m.rightLeg.xRot -= .8f * h; m.leftLeg.xRot += .8f * h; }
            case "onmyoji" -> { float o = Moves.ease((p - .35f) / .2f); to(R, h, -1.3f - 1.1f * o, -.5f + .6f * o, -.7f * o); to(L, h, -1.3f - 1.1f * o, .5f - .6f * o, .7f * o); m.head.xRot -= .3f * o * h; }
            case "healer" -> { to(R, h, -1.1f - Mth.sin(p * 6) * .4f, -.2f, .7f * h); to(L, h, -1.1f - Mth.sin(p * 6) * .4f, .2f, -.7f * h); m.head.xRot -= .35f * h; }
            case "guardian" -> { to(R, h, -1.25f, -.85f, 0); to(L, h, -1.25f, .85f, 0); lean(m, .2f * h); m.rightLeg.xRot -= .35f * h; m.leftLeg.xRot += .35f * h; m.rightLeg.zRot += .12f * h; m.leftLeg.zRot -= .12f * h; }
            case "roll", "shadow" -> { lean(m, .6f * h); to(R, h, -1.2f, -.5f, 0); to(L, h, -1.2f, .5f, 0); m.head.xRot += .6f * h; m.rightLeg.xRot = Mth.lerp(h, m.rightLeg.xRot, -1.4f); m.leftLeg.xRot = Mth.lerp(h, m.leftLeg.xRot, -1.2f); }
            default -> { }
        }
    }
    private PlayerAnim() {}
}
