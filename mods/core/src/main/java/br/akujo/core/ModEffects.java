package br.akujo.core;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.List;

public final class ModEffects {
    private static class Effect extends MobEffect {
        Effect(MobEffectCategory c, int color) { super(c, color); }
    }

    /** Veneno de insetos: corrói a vida aos poucos e sufoca a recuperação de qi. */
    public static final Holder<MobEffect> KODOKU = reg("kodoku", new Effect(MobEffectCategory.HARMFUL, 0x5B1E6B) {
        @Override public boolean shouldApplyEffectTickThisTick(int t, int amp) { return t % Math.max(10, 50 >> amp) == 0; }
        @Override public boolean applyEffectTick(LivingEntity e, int amp) {
            if (e.getHealth() > 1f) e.hurt(e.damageSources().magic(), 1f);
            return true;
        }
    });
    /** Corpo frágil: menos vida e passos pesados. */
    public static final Holder<MobEffect> FRAILTY = reg("frailty", new Effect(MobEffectCategory.HARMFUL, 0xB9C4D8)
            .addAttributeModifier(Attributes.MAX_HEALTH, AkujoCore.id("frailty_health"), -4, AttributeModifier.Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.MOVEMENT_SPEED, AkujoCore.id("frailty_speed"), -0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    /** Mau agouro: ataques fracos e sorte ruim. */
    public static final Holder<MobEffect> ILL_OMEN = reg("ill_omen", new Effect(MobEffectCategory.HARMFUL, 0x6A2430)
            .addAttributeModifier(Attributes.LUCK, AkujoCore.id("omen_luck"), -2, AttributeModifier.Operation.ADD_VALUE)
            .addAttributeModifier(Attributes.ATTACK_DAMAGE, AkujoCore.id("omen_attack"), -0.25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    /** Pureza: enquanto dura, as maldições se desfazem. */
    public static final Holder<MobEffect> PURITY = reg("purity", new Effect(MobEffectCategory.BENEFICIAL, 0xFFE9A8) {
        @Override public boolean shouldApplyEffectTickThisTick(int t, int amp) { return t % 10 == 0; }
        @Override public boolean applyEffectTick(LivingEntity e, int amp) { purify(e); return true; }
    });

    public static final List<Holder<MobEffect>> CURSES = List.of(KODOKU, FRAILTY, ILL_OMEN);

    public static boolean purify(LivingEntity e) {
        boolean any = false;
        for (Holder<MobEffect> h : CURSES) any |= e.removeEffect(h);
        return any;
    }

    public static boolean isCursed(LivingEntity e) { return CURSES.stream().anyMatch(e::hasEffect); }

    private static Holder<MobEffect> reg(String id, MobEffect e) {
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, AkujoCore.id(id), e);
    }

    public static void init() {}
    private ModEffects() {}
}
