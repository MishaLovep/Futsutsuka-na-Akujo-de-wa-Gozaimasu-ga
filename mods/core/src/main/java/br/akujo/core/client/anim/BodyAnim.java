package br.akujo.core.client.anim;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.AmbientCreature;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.WeakHashMap;

/** Peso e elasticidade para todos os seres do jogo: respiração, balanço do passo, bote, tranco ao apanhar e amortecimento ao cair. */
public final class BodyAnim {
    private static final class Land { boolean ground = true; long sampled = -1; float speed; long at = -100; }
    private static final Map<LivingEntity, Land> LANDS = new WeakHashMap<>();

    public static void apply(LivingEntity e, PoseStack ps, float dt) {
        if (e instanceof ArmorStand || e instanceof Shulker || e.isDeadOrDying()) return;
        long now = e.level().getGameTime();
        Land l = LANDS.computeIfAbsent(e, k -> new Land());
        boolean g = e.onGround();
        if (l.sampled != now) {
            if (!g) l.speed = (float)Math.max(l.speed * .9, -e.getDeltaMovement().y);
            else if (!l.ground) l.at = now;
            l.ground = g;
            l.sampled = now;
        }
        float t = e.tickCount + dt + e.getId() * 7, walk = e.walkAnimation.position(dt), sp = Math.min(1, e.walkAnimation.speed(dt)), h = e.getBbHeight();
        boolean player = e instanceof Player;
        if (player) {
            String m = Moves.name(e);
            float p = Moves.progress(e, dt);
            if (p >= 0 && m.equals("roll")) { ps.translate(0, .55 * Mth.sin(p * Mth.PI), 0); ps.translate(0, .7, 0); ps.mulPose(Axis.XP.rotation(-Moves.ease(p) * Mth.TWO_PI)); ps.translate(0, -.7, 0); }
            if (((Player) e).isSprinting() && g) ps.translate(0, Math.abs(Mth.sin(walk * .6662f)) * .06 * sp, 0);
        } else if (!(e instanceof AmbientCreature)) {
            float br = Mth.sin(t * .09f) * .012f;
            ps.scale(1 - br * .5f, 1 + br, 1 - br * .5f);
            if (g) { ps.translate(0, Math.abs(Mth.sin(walk * .6662f)) * .035 * sp * Math.min(1.6, h), 0); ps.mulPose(Axis.ZP.rotation(Mth.sin(walk * .6662f) * .035f * sp)); ps.mulPose(Axis.XP.rotation(-.05f * sp)); }
            float p = Moves.progress(e, dt);
            String move = Moves.name(e);
            boolean eat = e.isUsingItem() && switch (e.getUseItem().getUseAnimation()) {
                case EAT, DRINK -> true;
                default -> false;
            };
            if (eat || p >= 0 && move.equals("eat")) {
                float k = eat ? Moves.ease(e.getTicksUsingItem() / 5f) : Moves.hold(p, .22f, .8f);
                ps.mulPose(Axis.XP.rotation(-k * (.09f + .035f * Mth.sin(t * .85f))));
            } else if (p >= 0 && move.equals("respond")) {
                float k = Moves.hold(p, .25f, .68f);
                ps.mulPose(Axis.ZP.rotation(.06f * k));
                ps.mulPose(Axis.XP.rotation(-.11f * k * Mth.sin(p * Mth.TWO_PI)));
            }
            float a = e.getAttackAnim(dt);
            if (a > 0) { float k = Mth.sin(a * Mth.PI); ps.translate(0, 0, -.16 * k); ps.mulPose(Axis.XP.rotation(-.16f * k)); }
        }
        if (e.hurtTime > 0) { float k = Mth.sin((e.hurtTime - dt) / 10f * Mth.PI); ps.mulPose(Axis.ZP.rotation(k * .11f * (e.getId() % 2 == 0 ? 1 : -1))); ps.mulPose(Axis.XP.rotation(k * .08f)); }
        float since = now - l.at + dt;
        if (since < 8 && l.speed > .3f) { float k = Math.min(.24f, l.speed * .24f) * Mth.sin((1 - since / 8) * Mth.PI) * (1 - since / 8); ps.scale(1 + k * .6f, 1 - k, 1 + k * .6f); } else if (since >= 8 && g) l.speed = 0;
    }
    private BodyAnim() {}
}
