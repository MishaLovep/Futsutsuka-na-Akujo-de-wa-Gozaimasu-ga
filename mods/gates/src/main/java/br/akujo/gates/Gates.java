package br.akujo.gates;

import br.akujo.gates.mixin.LoginAccessor;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.LoginPacketSender;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerLoginConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerLoginNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerLoginPacketListenerImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/** Quem pode entrar: só quem tem este modpack, na mesma versão, e com a licença de quem abriu o mundo. */
public class Gates implements ModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("Akujo Portões");
    public static ResourceLocation id(String p) { return ResourceLocation.fromNamespaceAndPath("akujo_gates", p); }
    public static final ResourceLocation HELLO = id("hello"), HOLD = id("hold");
    public static String VERSION = FabricLoader.getInstance().getModContainer("akujo_gates").map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("?");
    private static final int PATIENCE = 90 * 20;

    /** Alguém esperando do lado de fora. */
    public static final class Knock {
        public final GameProfile who; final ServerLoginPacketListenerImpl line; final LoginPacketSender out; final CompletableFuture<Void> pass; int age;
        Knock(GameProfile w, ServerLoginPacketListenerImpl l, LoginPacketSender o, CompletableFuture<Void> p) { who = w; line = l; out = o; pass = p; }
        public int seconds() { return Math.max(0, (PATIENCE - age) / 20); }
    }
    public static final Map<UUID, Knock> KNOCKS = new ConcurrentHashMap<>();
    /** Recusados há pouco: não batem de novo por um minuto. */
    private static final Map<UUID, Long> REFUSED = new ConcurrentHashMap<>();
    /** Fechado à mão: o jogo não sabe desfazer a abertura, então a porta recusa todo mundo. */
    public static volatile boolean closed;

    /** Guardado em config/akujo_portoes.json. */
    public static final class Book { public boolean ask = true, pvp, commands; public Map<String, String> friends = new TreeMap<>(); }
    public static Book book = new Book();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("akujo_portoes.json"); }
    private static void load() {
        try { if (Files.exists(file())) { Book b = GSON.fromJson(Files.readString(file()), Book.class); if (b != null) { if (b.friends == null) b.friends = new TreeMap<>(); book = b; } } }
        catch (Exception e) { LOG.warn("Não li {}", file(), e); }
    }
    public static synchronized void save() { try { Files.createDirectories(file().getParent()); Files.writeString(file(), GSON.toJson(book)); } catch (Exception e) { LOG.warn("Não gravei {}", file(), e); } }
    private static synchronized boolean friend(UUID u) { return book.friends.containsKey(u.toString()); }
    public static synchronized void forget(UUID u) { book.friends.remove(u.toString()); save(); }

    @Override public void onInitialize() {
        load();
        ServerLoginConnectionEvents.QUERY_START.register((h, srv, out, sync) -> {
            LoginAccessor a = (LoginAccessor) h; if (a.akujo$connection().isMemoryConnection()) return;
            CompletableFuture<Void> pass = new CompletableFuture<>(); sync.waitFor(pass); WAITING.put(h, pass);
            FriendlyByteBuf b = PacketByteBufs.create(); b.writeUtf(VERSION); out.sendPacket(HELLO, b);
        });
        ServerLoginNetworking.registerGlobalReceiver(HELLO, (srv, h, understood, buf, sync, out) -> {
            String v = understood && buf.isReadable() ? buf.readUtf(64) : "";
            srv.execute(() -> greet(srv, h, v, (LoginPacketSender) out));
        });
        ServerLoginNetworking.registerGlobalReceiver(HOLD, (srv, h, understood, buf, sync, out) -> {});
        ServerLoginConnectionEvents.DISCONNECT.register((h, srv) -> { WAITING.remove(h); KNOCKS.values().removeIf(k -> k.line == h); });
        ServerTickEvents.END_SERVER_TICK.register(Gates::tick);
        ServerLifecycleEvents.SERVER_STARTING.register(s -> reset()); ServerLifecycleEvents.SERVER_STOPPED.register(s -> reset());
        CommandRegistrationCallback.EVENT.register((d, r, e) -> { if (e == Commands.CommandSelection.DEDICATED) return;
            d.register(Commands.literal("akujo_portoes").requires(Gates::owner)
                .then(Commands.literal("abrir").then(Commands.argument("nome", StringArgumentType.word()).executes(c -> answer(StringArgumentType.getString(c, "nome"), true))))
                .then(Commands.literal("recusar").then(Commands.argument("nome", StringArgumentType.word()).executes(c -> answer(StringArgumentType.getString(c, "nome"), false)))));
        });
    }
    private static final Map<ServerLoginPacketListenerImpl, CompletableFuture<Void>> WAITING = new ConcurrentHashMap<>();
    private static void reset() { KNOCKS.clear(); REFUSED.clear(); WAITING.clear(); closed = false; }
    private static boolean owner(CommandSourceStack s) { return s.getServer() != null && !s.getServer().isDedicatedServer() && s.getEntity() instanceof ServerPlayer p && s.getServer().isSingleplayerOwner(p.getGameProfile()); }

    private static void greet(MinecraftServer srv, ServerLoginPacketListenerImpl h, String version, LoginPacketSender out) {
        CompletableFuture<Void> pass = WAITING.get(h); GameProfile who = ((LoginAccessor) h).akujo$profile(); if (pass == null || who == null) return;
        if (version.isEmpty()) { h.disconnect(Component.literal("Este mundo só abre para quem tem o modpack Futsutsuka na Akujo " + VERSION + ".\nThis world needs the Futsutsuka na Akujo modpack " + VERSION + ".")); return; }
        if (!version.equals(VERSION)) { h.disconnect(Component.translatable("gate.akujo.version", VERSION, version)); return; }
        if (srv.isDedicatedServer()) { admit(h, pass); return; }
        if (closed) { h.disconnect(Component.translatable("gate.akujo.closed")); return; }
        if (!book.ask || friend(who.getId())) { admit(h, pass); return; }
        Long r = REFUSED.get(who.getId()); if (r != null && System.currentTimeMillis() - r < 60_000) { h.disconnect(Component.translatable("gate.akujo.refused")); return; }
        Knock old = KNOCKS.put(who.getId(), new Knock(who, h, out, pass)); if (old != null && old.line != h) old.line.disconnect(Component.translatable("gate.akujo.again"));
        LOG.info("{} bate à porta", who.getName()); ServerPlayer host = host(srv);
        if (host != null) host.sendSystemMessage(Component.translatable("gate.akujo.knock_chat", who.getName()).append(" ").append(link("gate.akujo.let_in", 0x8AE08A, "abrir", who)).append(" ").append(link("gate.akujo.turn_away", 0xF09080, "recusar", who)));
    }
    private static Component link(String key, int color, String act, GameProfile who) { return Component.translatable(key).withStyle(s -> s.withColor(color).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/akujo_portoes " + act + " " + who.getName()))); }
    private static void admit(ServerLoginPacketListenerImpl h, CompletableFuture<Void> pass) { WAITING.remove(h); pass.complete(null); }
    public static ServerPlayer host(MinecraftServer s) { for (ServerPlayer p : s.getPlayerList().getPlayers()) if (s.isSingleplayerOwner(p.getGameProfile())) return p; return null; }

    private static int answer(String name, boolean yes) { for (Knock k : List.copyOf(KNOCKS.values())) if (k.who.getName().equalsIgnoreCase(name)) { answer(k, yes); return 1; } return 0; }
    /** Sempre no servidor. Quem entra uma vez não precisa bater de novo. */
    public static void answer(Knock k, boolean yes) {
        if (!KNOCKS.remove(k.who.getId(), k)) return;
        if (yes) { synchronized (Gates.class) { book.friends.put(k.who.getId().toString(), k.who.getName()); } save(); admit(k.line, k.pass); }
        else { REFUSED.put(k.who.getId(), System.currentTimeMillis()); k.line.disconnect(Component.translatable("gate.akujo.refused")); }
    }
    /** Fecha a porta e se despede das visitas. */
    public static void close(MinecraftServer s) {
        closed = true; for (Knock k : List.copyOf(KNOCKS.values())) { KNOCKS.remove(k.who.getId()); k.line.disconnect(Component.translatable("gate.akujo.closed")); }
        for (ServerPlayer p : List.copyOf(s.getPlayerList().getPlayers())) if (!s.isSingleplayerOwner(p.getGameProfile())) p.connection.disconnect(Component.translatable("gate.akujo.closed"));
    }

    private static void tick(MinecraftServer s) {
        for (Knock k : List.copyOf(KNOCKS.values())) {
            ((LoginAccessor) k.line).akujo$tick(0);
            if (++k.age >= PATIENCE) { KNOCKS.remove(k.who.getId(), k); k.line.disconnect(Component.translatable("gate.akujo.no_answer")); }
            else if (k.age % 80 == 1) { ServerPlayer h = host(s); FriendlyByteBuf b = PacketByteBufs.create(); b.writeUtf(h == null ? "" : h.getGameProfile().getName()); k.out.sendPacket(HOLD, b); }
        }
    }
}
