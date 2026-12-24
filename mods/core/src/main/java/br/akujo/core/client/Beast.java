package br.akujo.core.client;

import br.akujo.core.mesh.Acting;
import br.akujo.core.mesh.Part;
import br.akujo.core.mesh.Rig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** Desenha um {@link Rig} e entrega ao animador tudo o que ele precisa saber do momento. */
public class Beast<T extends LivingEntity> extends EntityRenderer<T> {
    @FunctionalInterface public interface Animator<T> { void pose(Rig r, T e, Now n); }

    /** t é o tempo em ticks; walk e speed vêm do passo; attack vai de 0 a 1 durante um golpe. */
    public record Now(float t, float walk, float speed, float yaw, float pitch, float attack, float age, float dt) {
        /** Sobe de 0 a 1 entre a e b, com as pontas suaves; mede a idade da ação atual. */
        public float ramp(float a, float b) { float x = Mth.clamp((age - a) / (b - a), 0, 1); return x * x * (3 - 2 * x); }
        /** Vai e volta: sobe de a até b, segura, e desce de c até d. */
        public float hump(float a, float b, float c, float d) { return ramp(a, b) * (1 - ramp(c, d)); }
        public float sin(double speed, double phase) { return Mth.sin((float) (t * speed + phase)); }
    }

    private final Rig rig;
    private final ResourceLocation tex;
    private final float scale;
    private final Animator<T> anim;

    public Beast(EntityRendererProvider.Context c, ResourceLocation id, float scale, float shadow, Animator<T> a) {
        super(c);
        rig = new Rig(id);
        tex = ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "textures/entity/" + id.getPath() + ".png");
        this.scale = scale; anim = a; shadowRadius = shadow;
    }

    @Override public ResourceLocation getTextureLocation(T e) { return tex; }
    protected int tint(T e) { return -1; }

    @Override public void render(T e, float yaw, float dt, PoseStack ps, MultiBufferSource buf, int light) {
        float body = Mth.rotLerp(dt, e.yBodyRotO, e.yBodyRot), age = e instanceof Acting b ? b.actionAge() + dt : 0;
        rig.reset();
        anim.pose(rig, e, new Now(e.tickCount + dt + e.getId() * 13, e.walkAnimation.position(dt), Math.min(1, e.walkAnimation.speed(dt)),
                Mth.clamp(Mth.wrapDegrees(Mth.rotLerp(dt, e.yHeadRotO, e.yHeadRot) - body), -65, 65) * Mth.DEG_TO_RAD, Mth.lerp(dt, e.xRotO, e.getXRot()) * Mth.DEG_TO_RAD, e.getAttackAnim(dt), age, dt));
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(-body));
        if (e.deathTime > 0) { float d = Math.min(1, (e.deathTime + dt) / 18f); d *= d; ps.translate(0, .15 * d, 0); ps.mulPose(Axis.ZP.rotationDegrees(d * 88)); }
        if (e.hurtTime > 0) { float h = Mth.sin((e.hurtTime - dt) / 10f * Mth.PI) * .06f; ps.mulPose(Axis.XP.rotation(-h)); }
        float s = scale * e.getAgeScale();
        ps.scale(s, s, s);
        var vc = buf.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(e)));
        for (Part p : rig.roots) p.render(ps, vc, light, LivingEntityRenderer.getOverlayCoords(e, 0), tint(e));
        ps.popPose();
        super.render(e, yaw, dt, ps, buf, light);
    }

    // ---------- Movimentos comuns

    /** Trote em diagonal que vira galope conforme a velocidade; os joelhos dobram na volta do passo. */
    public static void gait(Rig r, Now n, float stride, float swing) {
        float k = n.speed, gallop = Mth.clamp((k - .55f) / .4f, 0, 1);
        String[] id = {"fl", "fr", "bl", "br"};
        float[] trot = {0, Mth.PI, Mth.PI, 0}, run = {0, .7f, Mth.PI * .95f, Mth.PI * .95f + .7f};
        for (int i = 0; i < 4; i++) {
            float ph = n.walk * stride + Mth.lerp(gallop, trot[i], run[i]), w = Mth.cos(ph) * k * swing;
            r.get("leg_" + id[i]).turn(-w, 0, 0);
            float bend = Math.max(0, Mth.sin(ph)) * k * swing * 1.25f;
            r.get("shin_" + id[i]).turn(i < 2 ? bend : bend * .9f, 0, 0);
        }
        r.get("body").oy += Math.abs(Mth.sin(n.walk * stride)) * k * 1.1f;
        r.get("body").turn(Mth.sin(n.walk * stride) * .07f * gallop, 0, Mth.sin(n.walk * stride) * .025f * k);
    }

    /** Passo de duas pernas com joelhos, braços em contrapeso e o tronco inclinado na corrida. */
    public static void stride(Rig r, Now n, float freq, float swing) {
        float c = Mth.cos(n.walk * freq) * n.speed * swing, k = n.speed;
        r.get("legR").turn(-c, 0, 0); r.get("legL").turn(c, 0, 0);
        r.get("shinR").turn(Math.max(0, Mth.sin(n.walk * freq + .5f)) * k * swing * 1.2, 0, 0); r.get("shinL").turn(Math.max(0, -Mth.sin(n.walk * freq + .5f)) * k * swing * 1.2, 0, 0);
        r.get("armR").turn(c * .7, 0, 0); r.get("armL").turn(-c * .7, 0, 0);
        r.get("foreR").turn(-.18 - k * .4, 0, 0); r.get("foreL").turn(-.18 - k * .4, 0, 0);
        r.get("torso").turn(k * .12, Mth.sin(n.walk * freq) * k * .1, 0);
        r.get("hips").oy += Math.abs(Mth.sin(n.walk * freq)) * k * 1.1f;
    }

    /** Respiração, olhar e caudas: o que se mexe mesmo parado. */
    public static void alive(Rig r, Now n, float look) {
        float b = n.sin(.075, 0);
        r.get("torso").turn(b * .015, 0, 0); r.get("torso").sy *= 1 + b * .012f;
        r.get("head").turn(n.pitch * look, n.yaw * look, n.sin(.031, 1) * .03);
        r.get("armR").turn(0, 0, -.05 - b * .02); r.get("armL").turn(0, 0, .05 + b * .02);
        r.get("tail").turn(n.sin(.09, 0) * .12, n.sin(.06, 0) * .35 + Mth.sin(n.walk * .6f) * n.speed * .2, 0); r.get("tail2").turn(n.sin(.09, -1) * .14, n.sin(.06, -.8) * .35, 0);
        // Orelhas estremecem de vez em quando
        float tw = Math.max(0, n.sin(.047, 0) - .93f) * 9 * Mth.sin(n.t * 1.7f);
        r.get("earL").turn(0, 0, tw * .5); r.get("earR").turn(0, 0, -tw * .35);
        for (String h : new String[]{"hair", "lockL", "lockR", "mane"}) r.get(h).turn(n.speed * .16 + n.sin(.06, 1.3) * .03, 0, n.sin(.05, 0) * .025);
        if (r.has("dropL")) {
            float swing = Mth.sin(n.walk*.65f-.8f)*n.speed*.38f + n.sin(.097,0)*.09f;
            r.get("dropL").turn(.18*n.speed-n.pitch*.4,0,swing);
            r.get("dropR").turn(.18*n.speed-n.pitch*.4,0,swing*.85);
        }
        r.get("hair2").turn(n.speed * .14 + n.sin(.06, .4) * .05, 0, 0);
    }
}
