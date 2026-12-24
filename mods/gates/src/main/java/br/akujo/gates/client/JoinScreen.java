package br.akujo.gates.client;

import br.akujo.core.client.Theme;
import br.akujo.core.client.Ui;
import br.akujo.gates.Code;
import br.akujo.gates.Gates;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** A tela de quem visita: digita ou cola o código do amigo. */
public class JoinScreen extends Screen {
    private static String last = "";
    private final Screen back; private int left, top, w, h; private EditBox box; private Ui.Btn go;
    public JoinScreen(Screen b) { super(Component.translatable("gate.akujo.join")); back = b; }

    @Override protected void init() {
        w = Math.min(width - 12, 380); h = Math.min(height - 16, 190); left = (width - w) / 2; top = (height - h) / 2; Theme t = Theme.mine(); int x = left + 146, bw = w - 156;
        String was = box == null ? last : box.getValue(); box = new EditBox(font, x + 1, top + 78, bw - 60, 18, Component.translatable("gate.akujo.code")); box.setMaxLength(140); box.setHint(Component.translatable("gate.akujo.code").withColor(0x908090)); box.setValue(was); box.setResponder(s -> go.off(Code.address(s).isEmpty())); addRenderableWidget(box);
        addRenderableWidget(new Ui.Btn(x + bw - 56, top + 78, 56, 18, Component.translatable("gate.akujo.paste"), t, () -> { box.setValue(minecraft.keyboardHandler.getClipboard().strip()); box.moveCursorToStart(false); }));
        addRenderableWidget(go = new Ui.Btn(x, top + 102, bw, 22, Component.translatable("gate.akujo.enter"), t, this::enter).off(Code.address(was).isEmpty()));
        addRenderableWidget(new Ui.Btn(left + 10, top + h - 28, 126, 18, Component.translatable("gui.back"), t, this::onClose)); setInitialFocus(box);
    }
    private void enter() {
        String a = Code.address(box.getValue()); if (a.isEmpty()) return; last = box.getValue().strip();
        ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(a), new ServerData(Component.translatable("gate.akujo.friend_world").getString(), a, ServerData.Type.OTHER), false, null);
    }
    @Override public boolean keyPressed(int k, int s, int m) { if ((k == GLFW.GLFW_KEY_ENTER || k == GLFW.GLFW_KEY_KP_ENTER) && box.isFocused()) { enter(); return true; } return super.keyPressed(k, s, m); }
    @Override public void onClose() { minecraft.setScreen(back); }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float dt) {
        if (minecraft.level == null) { Ui.scene(g, Theme.mine(), 0, 0, width, height, 1, .5f); g.fill(0, 0, width, height, 0x50000000); Ui.petals(g, Theme.mine(), width, height, 26, .8f); } else super.renderTransparentBackground(g);
        Theme t = Theme.mine(); Ui.panel(g, left, top, w, h, t); GateScreen.gate(g, t, left + 10, top + 20, 126, h - 54, Code.address(box.getValue()).isEmpty() ? .12f : .7f); Ui.plate(g, title, left + w / 2, top - 5, t);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float dt) {
        super.render(g, mx, my, dt); Theme t = Theme.mine(); int x = left + 146, bw = w - 156;
        Ui.wrap(g, Component.translatable("gate.akujo.join_intro"), x, top + 22, bw, t.text); Ui.wrap(g, Component.translatable("gate.akujo.join_note", Gates.VERSION), x, top + 132, bw, t.muted);
    }
}
