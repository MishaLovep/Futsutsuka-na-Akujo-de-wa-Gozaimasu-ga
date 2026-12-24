package br.akujo.core.mixin.client;

import br.akujo.core.AkujoCore;
import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** A tela original continua responsável pelos botões, foco, notificações e atalhos. */
@Mixin(TitleScreen.class)
abstract class TitleScreenMixin {
    @Shadow private SplashRenderer splash;
    @Unique private static final ResourceLocation AKUJO_SCENE = AkujoCore.id("textures/gui/palace.png");
    @Unique private static final ResourceLocation AKUJO_TITLE = AkujoCore.id("textures/gui/title.png");

    @Inject(method = "init", at = @At("TAIL"))
    private void akujo$init(CallbackInfo ci) { splash = null; }

    @Inject(method = "renderPanorama", at = @At("HEAD"), cancellable = true)
    private void akujo$palace(GuiGraphics g, float dt, CallbackInfo ci) {
        int w = g.guiWidth(), h = g.guiHeight();
        float scale = Math.max(w / 1672f, h / 941f);
        int sw = Math.round(w / scale), sh = Math.round(h / scale);
        g.blit(AKUJO_SCENE, 0, 0, w, h, (1672 - sw) * .75f, (941 - sh) * .45f, sw, sh, 1672, 941);
        g.fillGradient(0, 0, w, h, 0x5916082C, 0x0016082C);
        g.fillGradient(0, h - 42, w, h, 0, 0xD0150B20);
        Ui.petals(g, Theme.COURT, w, h, 24, .88f);
        ci.cancel();
    }

    @Redirect(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/LogoRenderer;renderLogo(Lnet/minecraft/client/gui/GuiGraphics;IF)V"))
    private void akujo$title(LogoRenderer renderer, GuiGraphics g, int width, float alpha) {
        int mid = width / 2, bottom = g.guiHeight() / 4 + 38;
        int size = Math.min(320, width - 12);
        RenderSystem.enableBlend();
        g.setColor(1, 1, 1, alpha);
        g.blit(AKUJO_TITLE, mid - size / 2, bottom - size / 4, size, size / 4, 0, 0, 1280, 320, 1280, 320);
        g.setColor(1, 1, 1, 1);
    }
}
