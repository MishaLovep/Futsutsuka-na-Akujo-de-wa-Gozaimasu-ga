package br.akujo.gates.client;

import br.akujo.gates.Gates;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.util.HttpUtil;

/** Conversa com o e4mc, que faz a ligação entre as casas. Sem ele, o mundo abre só na rede local. */
public final class Link {
    public enum State { CLOSED, OPENING, OPEN, LOCAL }
    public static final boolean HAS = FabricLoader.getInstance().isModLoaded("e4mc");
    private static volatile String address = "", trouble = ""; private static long since;

    public static boolean published() { var s = Minecraft.getInstance().getSingleplayerServer(); return s != null && s.isPublished(); }
    public static String address() { return address; }
    public static String trouble() { return trouble; }
    public static int seconds() { return (int) ((System.currentTimeMillis() - since) / 1000); }
    public static State state() { return !published() || Gates.closed ? State.CLOSED : !address.isEmpty() ? State.OPEN : !HAS || !trouble.isEmpty() ? State.LOCAL : State.OPENING; }
    static void reset() { address = trouble = ""; }

    /** Verdadeiro quando a mensagem do chat era o e4mc falando conosco. */
    public static boolean heard(Component c) {
        if (!(c.getContents() instanceof TranslatableContents t) || !t.getKey().startsWith("text.e4mc_minecraft.")) return false;
        switch (t.getKey().substring(20)) {
            case "domainAssigned" -> { Object a = t.getArgs().length > 0 ? t.getArgs()[0] : ""; String s = a instanceof Component k ? click(k) : a.toString(); if (Gates.closed) return true; address = s; trouble = ""; GatesClient.opened(); return true; }
            case "error" -> { address = ""; trouble = cause(); GatesClient.failed(); return true; }
            case "closeServer", "serverAlreadyClosed" -> { address = ""; return true; }
            default -> { return false; }
        }
    }
    private static String click(Component k) { var e = k.getStyle().getClickEvent(); return e != null && !e.getValue().isBlank() ? e.getValue() : k.getString(); }
    private static String cause() {
        try { Object s = Class.forName("link.e4mc.E4mcClient").getField("session").get(null); Throwable t = (Throwable) s.getClass().getField("failureCause").get(s); while (t.getCause() != null && t.getCause() != t) t = t.getCause(); return t.getClass().getSimpleName(); }
        catch (Throwable e) { return "?"; }
    }

    public static void open() {
        Minecraft mc = Minecraft.getInstance(); var s = mc.getSingleplayerServer(); if (s == null) return; since = System.currentTimeMillis(); address = trouble = ""; Gates.closed = false;
        boolean cmd = Gates.book.commands, pvp = Gates.book.pvp; s.execute(() -> s.setPvpAllowed(pvp));
        if (s.isPublished()) { s.execute(() -> s.getPlayerList().setAllowCommandsForAllPlayers(cmd)); if (HAS) command("e4mc restart"); }
        else if (!s.publishServer(s.getWorldData().getGameType(), cmd, HttpUtil.getAvailablePort())) trouble = "LAN";
        mc.updateTitle();
    }
    public static void retry() { since = System.currentTimeMillis(); address = trouble = ""; if (HAS) command("e4mc restart"); }
    public static void close() { var s = Minecraft.getInstance().getSingleplayerServer(); if (s == null) return; if (HAS) command("e4mc stop"); s.execute(() -> Gates.close(s)); Gates.closed = true; address = trouble = ""; }
    private static void command(String c) { var s = Minecraft.getInstance().getSingleplayerServer(); s.execute(() -> s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), c)); }
    private Link() {}
}
