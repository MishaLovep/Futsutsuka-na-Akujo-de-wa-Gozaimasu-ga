package br.akujo.devtest;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.List;

/** Roteiro: "world flat|normal seed", "cmd ...", "wait n", "shot nome", "talk entidade", "click x y", "use", "key id", "close", "quit". */
public class DevTest implements ClientModInitializer {
    private final ArrayDeque<String> steps = new ArrayDeque<>();
    private int wait;

    @Override public void onInitializeClient() {
        String f = System.getProperty("akujo.script", "");
        if (f.isEmpty()) return;
        try { for (String l : Files.readAllLines(Path.of(f))) if (!l.isBlank() && !l.startsWith("#")) steps.add(l.trim()); }
        catch (Exception e) { throw new RuntimeException(e); }
        ClientTickEvents.END_CLIENT_TICK.register(mc -> { try { tick(mc); } catch (Exception e) { e.printStackTrace(); mc.stop(); } });
    }

    private static net.minecraft.core.BlockPos last = net.minecraft.core.BlockPos.ZERO;

    private void expect(Minecraft mc, String[] q) {
        var srv = mc.getSingleplayerServer();
        srv.execute(() -> {
            var p = srv.getPlayerList().getPlayers().getFirst();
            var bonds = br.akujo.bonds.Bonds.of(p);
            String got; boolean ok;
            var reg = net.minecraft.core.registries.BuiltInRegistries.ITEM;
            switch (q[0]) {
                case "affection" -> { int v = bonds.with(q[1]).affection; got = "" + v; ok = v >= Integer.parseInt(q[2]) && (q.length < 4 || v <= Integer.parseInt(q[3])); }
                case "active" -> { got = bonds.active.toString(); ok = bonds.active.containsKey(q[1]) == Boolean.parseBoolean(q[2]); }
                case "done" -> { got = bonds.done.toString(); ok = bonds.done.containsKey(q[1]); }
                case "refused" -> { got = bonds.refused.toString(); ok = bonds.refused.containsKey(q[1]); }
                case "progress" -> { int v = bonds.active.getOrDefault(q[1], -1); got = "" + v; ok = v == Integer.parseInt(q[2]); }
                case "item" -> { int n = p.getInventory().countItem(reg.get(net.minecraft.resources.ResourceLocation.parse(q[1]))); got = "" + n; ok = n >= Integer.parseInt(q[2]) && (q.length < 4 || n <= Integer.parseInt(q[3])); }
                case "rpg" -> { var d = br.akujo.rpg.RpgData.of(p); got = d.level + "/" + d.xp + "/" + d.points + d.nodes; ok = d.level * 10000 + d.xp >= Integer.parseInt(q[1]) && (q.length < 3 || d.nodes.contains(q[2])); }
                case "qi" -> { float v = br.akujo.core.Cultivator.of(p).qi; got = "" + v; ok = v >= Float.parseFloat(q[1]) && v <= Float.parseFloat(q[2]); }
                case "spell" -> { got = br.akujo.core.Cultivator.of(p).spells.toString(); ok = got.contains(q[1]); }
                case "job" -> { var d = br.akujo.jobs.JobData.of(p); got = d.active + " " + d.xp + " " + d.levels + " c" + d.cents; ok = d.active.contains(q[1]) && d.xp.getOrDefault(q[1], 0) >= Integer.parseInt(q[2]); }
                case "block" -> { got = p.level().getBlockState(new net.minecraft.core.BlockPos(Integer.parseInt(q[1]), Integer.parseInt(q[2]), Integer.parseInt(q[3]))).toString(); ok = got.contains(q[4]); }
                case "effect" -> { got = p.getActiveEffects().toString(); ok = got.contains(q[1]) == Boolean.parseBoolean(q[2]); }
                case "count" -> { long n = p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(90), e -> net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals(q[1])).size(); got = "" + n; ok = n >= Integer.parseInt(q[2]) && (q.length < 4 || n <= Integer.parseInt(q[3])); }
                default -> { got = "?"; ok = false; }
            }
            System.out.println("[expect] " + (ok ? "OK    " : "FALHA ") + String.join(" ", q) + " => " + got);
        });
    }

    private void tick(Minecraft mc) {
        if (wait > 0) { wait--; return; }
        if (mc.getOverlay() != null || steps.isEmpty()) return;
        String s = steps.peek();
        String[] a = s.split(" ", 2);
        if (!a[0].equals("world") && !a[0].equals("wait") && !a[0].equals("shot") && !a[0].equals("quit") && mc.player == null) return;
        steps.poll();
        System.out.println("[devtest] " + s);
        switch (a[0]) {
            case "world" -> {
                if (!(mc.screen instanceof TitleScreen)) mc.setScreen(new TitleScreen());
                String[] w = a[1].split(" ");
                GameRules r = new GameRules();
                r.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
                r.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, null);
                r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
                var set = new LevelSettings("dev" + System.currentTimeMillis(), GameType.CREATIVE, false, Difficulty.NORMAL, true, r, WorldDataConfiguration.DEFAULT);
                mc.createWorldOpenFlows().createFreshLevel(set.levelName(), set, new WorldOptions(Long.parseLong(w[1]), true, false),
                        reg -> reg.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(w[0].equals("flat") ? WorldPresets.FLAT : WorldPresets.NORMAL).value().createWorldDimensions(), mc.screen);
                wait = 40;
            }
            case "cmd" -> {
                var srv = mc.getSingleplayerServer();
                srv.execute(() -> {
                    var p = srv.getPlayerList().getPlayers().getFirst();
                    srv.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), a[1]);
                });
                wait = 2;
            }
            case "wait" -> wait = Integer.parseInt(a[1]);
            case "shot" -> Screenshot.grab(mc.gameDirectory, a[1] + ".png", mc.getMainRenderTarget(), c -> {});
            case "hud" -> mc.options.hideGui = a[1].equals("off");
            case "talk" -> {
                List<LivingEntity> l = mc.level.getEntitiesOfClass(LivingEntity.class, mc.player.getBoundingBox().inflate(12), e -> e != mc.player && (net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals(a[1])));
                l.sort(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(mc.player)));
                if (l.isEmpty()) System.out.println("[devtest] FALHA: ninguém para conversar: " + a[1]);
                else mc.gameMode.interact(mc.player, l.getFirst(), net.minecraft.world.InteractionHand.MAIN_HAND);
            }
            case "use" -> mc.gameMode.useItem(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND);
            case "useblock" -> {
                String[] p = a[1].split(" ");
                var b = new net.minecraft.core.BlockPos(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]));
                mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(b.getCenter(), net.minecraft.core.Direction.UP, b, false));
            }
            case "key" -> net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.getKey(a[1]));
            case "press" -> { // aperta o n-ésimo botão da tela
                var bs = mc.screen.children().stream().filter(c -> c instanceof net.minecraft.client.gui.components.AbstractButton).toList();
                int i = Integer.parseInt(a[1]);
                if (i < bs.size()) ((net.minecraft.client.gui.components.AbstractButton) bs.get(i)).onPress(); else System.out.println("[devtest] FALHA: sem botão " + i);
            }
            case "click" -> { String[] p = a[1].split(" "); mc.screen.mouseClicked(Double.parseDouble(p[0]), Double.parseDouble(p[1]), 0); }
            case "close" -> { if (mc.screen != null) mc.screen.onClose(); }
            case "expect" -> expect(mc, a[1].split(" "));
            case "locate" -> mc.getSingleplayerServer().execute(() -> { // registra onde a semente pôs cada construção
                var l = mc.getSingleplayerServer().overworld();
                var reg = l.registryAccess().registryOrThrow(Registries.STRUCTURE);
                for (String n : a[1].split(" ")) {
                    long t = System.currentTimeMillis();
                    var h = reg.getHolder(net.minecraft.resources.ResourceKey.create(Registries.STRUCTURE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("akujo_structures", n))).orElseThrow();
                    var r = l.getChunkSource().getGenerator().findNearestMapStructure(l, net.minecraft.core.HolderSet.direct(h), net.minecraft.core.BlockPos.ZERO, 60, false);
                    System.out.println("[locate] " + n + " " + (r == null ? "nada" : r.getFirst().getX() + " " + r.getFirst().getZ()) + " (" + (System.currentTimeMillis() - t) + " ms)");
                    if (r != null) last = r.getFirst();
                }
            });
            case "goto" -> mc.getSingleplayerServer().execute(() -> { // vai à última construção localizada
                String[] o = a[1].split(" ");
                var l = mc.getSingleplayerServer().overworld();
                int x = last.getX() + 8 + Integer.parseInt(o[0]), z = last.getZ() + 8 + Integer.parseInt(o[2]);
                l.getChunk(last);
                int y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, last.getX() + 8, last.getZ() + 8) + Integer.parseInt(o[1]);
                mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst().teleportTo(l, x, y, z, Float.parseFloat(o[3]), Float.parseFloat(o[4]));
            });
            case "quit" -> mc.stop();
            default -> System.out.println("[devtest] ? " + s);
        }
    }
}
