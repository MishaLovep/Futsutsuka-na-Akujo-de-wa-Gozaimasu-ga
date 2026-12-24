package br.akujo.core.mixin.client;

import br.akujo.core.client.anim.Moves;
import br.akujo.core.client.anim.PlayerAnim;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Em primeira pessoa, cada tipo de ferramenta golpeia de um jeito. */
@Mixin(ItemInHandRenderer.class)
abstract class ItemInHandRendererMixin {
    @Inject(method = "applyItemArmAttackTransform", at = @At("HEAD"), cancellable = true)
    private void akujo$swing(PoseStack ps, HumanoidArm arm, float t, CallbackInfo ci) {
        var p = Minecraft.getInstance().player;
        if (p == null || p.getMainArm() != arm) return;
        PlayerAnim.count(p, t);
        float mv = Moves.progress(p, Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));
        if (mv >= 0 && t <= 0) { // colher, plantar e regar: a mão desce até a planta
            String n = Moves.name(p); float h = Moves.hold(mv, .3f, .7f);
            if (n.equals("harvest") || n.equals("plant")) { ps.translate(0, -.32 * h, -.25 * h); ps.mulPose(Axis.XP.rotationDegrees(-38 * h)); }
            else if (n.equals("water")) { ps.mulPose(Axis.XP.rotationDegrees(-30 * h)); ps.mulPose(Axis.ZP.rotationDegrees(Mth.sin(mv * 9) * 10 * h)); }
        }
        ItemStack s = p.getMainHandItem();
        if (t <= 0 || !(PlayerAnim.heavy(s) || s.getItem() instanceof SwordItem)) return;
        int i = arm == HumanoidArm.RIGHT ? 1 : -1;
        if (s.getItem() instanceof SwordItem) {
            float k = Mth.sin(Mth.sqrt(t) * Mth.PI), c = Mth.sin(t * t * Mth.PI);
            switch (PlayerAnim.combo(p) % 3) {
                case 0 -> { ps.mulPose(Axis.YP.rotationDegrees(i * (45 - c * 20))); ps.mulPose(Axis.ZP.rotationDegrees(i * k * -34)); ps.mulPose(Axis.XP.rotationDegrees(k * -88)); ps.mulPose(Axis.YP.rotationDegrees(i * -45)); }
                case 1 -> { ps.translate(-i * .28 * k, .05 * k, 0); ps.mulPose(Axis.YP.rotationDegrees(i * 62 * k)); ps.mulPose(Axis.ZP.rotationDegrees(i * 72 * k)); ps.mulPose(Axis.XP.rotationDegrees(-42 * k)); }
                default -> { float up = 1 - Moves.ease(t / .6f); ps.translate(0, -.35 * up * k + .12 * k, -.1 * k); ps.mulPose(Axis.XP.rotationDegrees(38 * up * k - 46 * (1 - up) * k)); ps.mulPose(Axis.ZP.rotationDegrees(i * -18 * k)); }
            }
        } else {
            float up = Moves.ease(t / .38f) * (1 - Moves.ease((t - .38f) / .2f)), hit = Moves.ease((t - .38f) / .2f) * (1 - Moves.ease((t - .66f) / .34f));
            boolean axe = s.getItem() instanceof AxeItem;
            ps.translate(axe ? i * .08 * up : 0, .16 * up - .1 * hit, .12 * up - .2 * hit);
            if (axe) { ps.mulPose(Axis.ZP.rotationDegrees(i * (-26 * up + 34 * hit))); ps.mulPose(Axis.YP.rotationDegrees(i * (-22 * up + 30 * hit))); }
            ps.mulPose(Axis.XP.rotationDegrees(42 * up - 78 * hit));
        }
        ci.cancel();
    }
}
