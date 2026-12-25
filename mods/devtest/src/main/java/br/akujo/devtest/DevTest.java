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
    private int tries; private int left = -1; private java.util.List<Long> frames;
    private int wait;

    @Override public void onInitializeClient() {
        String f = System.getProperty("akujo.script", "");
        if (f.isEmpty()) return;
        try { for (String l : Files.readAllLines(Path.of(f))) if (!l.isBlank() && !l.startsWith("#")) steps.add(l.trim()); }
        catch (Exception e) { throw new RuntimeException(e); }
        if (steps.remove("nobirth")) br.akujo.origins.AkujoOrigins.enabled = false;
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
                case "craft" -> { // craft <resultado>: monta a receita com o que está no inventário e entrega o item
                    var in = new java.util.ArrayList<net.minecraft.world.item.ItemStack>(); var r = srv.getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.parse(q[1])).orElseThrow().value();
                    for (var ing : r.getIngredients()) for (int i = 0; i < p.getInventory().getContainerSize(); i++) { var st = p.getInventory().getItem(i); if (ing.test(st)) { in.add(st.split(1)); break; } }
                    while (in.size() < 9) in.add(net.minecraft.world.item.ItemStack.EMPTY);
                    var ci = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, in); var found = srv.getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, ci, p.serverLevel());
                    var out = found.map(f -> f.value().assemble(ci, srv.registryAccess())).orElse(net.minecraft.world.item.ItemStack.EMPTY); got = in + " => " + out; ok = !out.isEmpty(); p.getInventory().setItem(0, out); }
                case "rpg" -> { var d = br.akujo.rpg.RpgData.of(p); got = d.level + "/" + d.xp + "/" + d.points + d.nodes; ok = d.level * 10000 + d.xp >= Integer.parseInt(q[1]) && (q.length < 3 || d.nodes.contains(q[2])); }
                case "qi" -> { float v = br.akujo.core.Cultivator.of(p).qi; got = "" + v; ok = v >= Float.parseFloat(q[1]) && v <= Float.parseFloat(q[2]); }
                case "spell" -> { got = br.akujo.core.Cultivator.of(p).spells.toString(); ok = got.contains(q[1]); }
                case "job" -> { var d = br.akujo.jobs.JobData.of(p); got = d.active + " " + d.xp + " " + d.levels + " c" + d.cents; ok = d.active.contains(q[1]) && d.xp.getOrDefault(q[1], 0) >= Integer.parseInt(q[2]); }
                case "block" -> { got = p.level().getBlockState(new net.minecraft.core.BlockPos(Integer.parseInt(q[1]), Integer.parseInt(q[2]), Integer.parseInt(q[3]))).toString(); ok = got.contains(q[4]); }
                case "effect" -> { got = p.getActiveEffects().toString(); ok = got.contains(q[1]) == Boolean.parseBoolean(q[2]); }
                case "mapsite" -> { got = br.akujo.map.Explored.of(p).sites.toString(); ok = got.contains(q[1]); }
                case "near" -> { var st = br.akujo.realm.Realm.active().sites.stream().filter(k -> k.id().equals(q[1])).findFirst().orElseThrow(); double v = Math.hypot(p.getX() - st.x(), p.getZ() - st.z()); got = "" + (int) v; ok = v < 60; }
                case "grid" -> { got = ""; for (int k = 1; k < 10 && p.containerMenu instanceof net.minecraft.world.inventory.CraftingMenu cm; k++) got += cm.getSlot(k).getItem().isEmpty() ? "." : "#"; ok = got.equals(q[1]); }
                case "origin" -> { var o = br.akujo.origins.Origin.of(p); long n = p.serverLevel().getEntitiesOfClass(br.akujo.characters.CourtNpc.class, p.getBoundingBox().inflate(40), e -> p.getUUID().equals(e.owner())).size(); got = o.clan + "/" + br.akujo.core.Cultivator.of(p).rank + " familia " + n + "/" + o.kin.size() + " " + o.kin + " renome " + o.renown; ok = n == o.kin.size() && (q.length < 2 || got.startsWith(q[1])); }
                case "stage" -> { var b = br.akujo.bonds.Bonds.of(p).with(q[1]); got = b.stage + " amor " + b.love + " afeto " + b.affection; ok = b.stage.equals(q.length > 2 ? q[2] : ""); }
                case "sheet" -> { var d = br.akujo.rpg.RpgData.of(p); got = d.level + " " + d.stats + " " + d.vocation + " livres " + d.free(); ok = got.contains(q[1]); }
                case "crop" -> { var b = p.serverLevel().getBlockState(new net.minecraft.core.BlockPos(Integer.parseInt(q[1]), Integer.parseInt(q[2]), Integer.parseInt(q[3]))); got = b.toString(); ok = got.contains(q[4]); }
                case "count" -> { long n = p.serverLevel().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(90), e -> net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals(q[1])).size(); got = "" + n; ok = n >= Integer.parseInt(q[2]) && (q.length < 4 || n <= Integer.parseInt(q[3])); }
                default -> { got = "?"; ok = false; }
            }
            System.out.println("[expect] " + (ok ? "OK    " : "FALHA ") + String.join(" ", q) + " => " + got);
        });
    }

    private void tick(Minecraft mc) {
        if (Bot.left > 0) { Bot.tick(mc); return; }
        if (wait > 0) { wait--; return; }
        if (mc.getOverlay() != null || steps.isEmpty()) return;
        String s = steps.peek();
        String[] a = s.split(" ", 2);
        if (!a[0].equals("world") && !a[0].equals("load") && !a[0].equals("wait") && !a[0].equals("shot") && !a[0].equals("quit") && !java.util.Set.of("join", "inworld", "until", "nobirth", "mark", "version", "says", "joinscreen").contains(a[0]) && mc.player == null) return;
        steps.poll();
        System.out.println("[devtest] " + s);
        switch (a[0]) {
            case "story" -> mc.setScreen(new br.akujo.origins.client.RebirthScreen(
                    new br.akujo.origins.AkujoOrigins.Story("gen","common",java.util.List.of())));
            case "walk" -> {
                String[] q=a[1].split(" ");
                var server=mc.getSingleplayerServer();
                server.execute(() -> {
                    var pl=server.getPlayerList().getPlayers().getFirst();
                    pl.serverLevel().getEntitiesOfClass(br.akujo.characters.CourtNpc.class,pl.getBoundingBox().inflate(18))
                            .stream().filter(e -> net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals(q[0]))
                            .forEach(e -> {e.setNoAi(false); e.getNavigation().moveTo(Double.parseDouble(q[1]),e.getY(),Double.parseDouble(q[2]),1.15);});
                });
            }
            case "nobirth" -> br.akujo.origins.AkujoOrigins.enabled = false;
            case "load" -> { mc.createWorldOpenFlows().openWorld(java.util.Objects.requireNonNull(new java.io.File(mc.gameDirectory, "saves").list())[0], () -> System.out.println("[devtest] ? mundo não abriu")); wait = 40; }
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
            case "bot" -> { String[] q = a[1].split(" "); Bot.begin(Integer.parseInt(q[0]), Float.parseFloat(q[1])); }
            case "audit" -> MeshAudit.all();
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
            case "survey" -> mc.getSingleplayerServer().execute(() -> { // desenha relevo e biomas sem gerar chunks
                try {
                    var l = mc.getSingleplayerServer().overworld(); var g = l.getChunkSource().getGenerator(); var rs = l.getChunkSource().randomState();
                    int n = 336, st = 8; var img = new java.awt.image.BufferedImage(n * 2, n, java.awt.image.BufferedImage.TYPE_INT_RGB); var re = br.akujo.realm.Realm.active(); long t = System.currentTimeMillis();
                    int[][] hc = new int[n][n]; java.util.TreeMap<String, Integer> count = new java.util.TreeMap<>();
                    for (int i = 0; i < n; i++) for (int j = 0; j < n; j++) {
                        int x = re.cx + (i - n / 2) * st, z = re.cz + (j - n / 2) * st;
                        if (i % 4 == 0 && j % 4 == 0) hc[i / 4][j / 4] = g.getBaseHeight(x, z, net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, l, rs);
                        int h = hc[i / 4][j / 4], v = Math.clamp((h - 40) * 2, 0, 255); img.setRGB(i, j, h <= 63 ? 40 << 16 | 90 << 8 | Math.max(120, 255 - (63 - h) * 8) : v << 16 | Math.min(255, v + 40) << 8 | v);
                        if (re.road(x, z) < 5) img.setRGB(i, j, 0xFFE040);
                        var b = g.getBiomeSource().getNoiseBiome(x >> 2, 20, z >> 2, rs.sampler()); String id = b.unwrapKey().get().location().getPath(); count.merge(id, 1, Integer::sum);
                        img.setRGB(n + i, j, b.value().getFoliageColor() ^ (id.hashCode() * 31 & 0x303030));
                    }
                    for (var s1 : re.sites) for (int a1 = -2; a1 <= 2; a1++) for (int b1 = -2; b1 <= 2; b1++) { int px = (s1.x() - re.cx) / st + n / 2 + a1, py = (s1.z() - re.cz) / st + n / 2 + b1; if (px >= 0 && px < n && py >= 0 && py < n) img.setRGB(px, py, 0xFF2020); }
                    for (var s1 : re.sites) { int mn = 999, mx = 0; for (int a1 = -1; a1 <= 1; a1++) for (int b1 = -1; b1 <= 1; b1++) { int h = g.getBaseHeight(s1.x() + a1 * s1.hx(), s1.z() + b1 * s1.hz(), net.minecraft.world.level.levelgen.Heightmap.Types.OCEAN_FLOOR_WG, l, rs); mn = Math.min(mn, h); mx = Math.max(mx, h); } System.out.println("[survey] " + s1.id() + " " + s1.x() + " " + s1.z() + " alturas " + mn + "-" + mx); }
                    System.out.println("[survey] ordem " + java.util.Arrays.toString(re.order) + " biomas " + count + " " + (System.currentTimeMillis() - t) + " ms");
                    new java.io.File("screenshots").mkdirs(); javax.imageio.ImageIO.write(img, "png", new java.io.File("screenshots/" + a[1] + ".png"));
                } catch (Exception e) { e.printStackTrace(); }
            });
            case "goto" -> mc.getSingleplayerServer().execute(() -> { // vai à última construção localizada
                String[] o = a[1].split(" ");
                var l = mc.getSingleplayerServer().overworld();
                int x = last.getX() + 8 + Integer.parseInt(o[0]), z = last.getZ() + 8 + Integer.parseInt(o[2]);
                l.getChunk(last);
                int y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, last.getX() + 8, last.getZ() + 8) + Integer.parseInt(o[1]);
                mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst().teleportTo(l, x, y, z, Float.parseFloat(o[3]), Float.parseFloat(o[4]));
            });
            case "shotsite" -> { // enquadra a frente de um lugar do reino e fotografa
                String[] q = a[1].split(" ");
                mc.getSingleplayerServer().execute(() -> {
                    var st = br.akujo.realm.Realm.active().sites.stream().filter(k -> k.id().equals(q[0])).findFirst().orElseThrow(); var l = mc.getSingleplayerServer().overworld(); var pl = mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
                    double[] f = st.local(st.hx() * .9, st.hz() + 20); double y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) f[0], (int) f[1]) + 17, dx = st.x() - f[0], dz = st.z() - f[1];
                    pl.teleportTo(l, f[0], y, f[1], (float) Math.toDegrees(Math.atan2(dz, dx)) - 90, 24);
                });
                steps.addFirst("shot " + q[1]); wait = 70;
            }
            case "look" -> { // look lugar xLocal alturaSobreOChao zLocal alvoX alvoZ inclinacao foto
                String[] q = a[1].split(" ");
                mc.getSingleplayerServer().execute(() -> {
                    var st = br.akujo.realm.Realm.active().sites.stream().filter(k -> k.id().equals(q[0])).findFirst().orElseThrow(); var l = mc.getSingleplayerServer().overworld(); var pl = mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
                    double[] f = st.local(Double.parseDouble(q[1]), Double.parseDouble(q[3])), t = st.local(Double.parseDouble(q[4]), Double.parseDouble(q[5]));
                    double y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) f[0], (int) f[1]) + Double.parseDouble(q[2]);
                    pl.teleportTo(l, f[0], y, f[1], (float) Math.toDegrees(Math.atan2(t[1] - f[1], t[0] - f[0])) - 90, Float.parseFloat(q[6]));
                });
                steps.addFirst("shot " + q[7]); steps.addFirst("settle 300"); wait = 12;
            }
            case "mapact" -> { String[] q = a[1].split(" "); net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new br.akujo.map.MapPackets.Action(q[0], q[1])); }
            case "show" -> { var cs = new br.akujo.recipes.client.CompendiumScreen(mc.screen); cs.show(new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(a[1]))), false); mc.setScreen(cs); }
            case "reveal" -> mc.getSingleplayerServer().execute(() -> { var e = br.akujo.map.Explored.of(mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst()); for (int i = 0; i < e.cells.length; i++) if (i / 11.5 < 60 || a.length > 1) e.cells[i] = -1; e.sites.clear(); br.akujo.realm.Realm.active().sites.forEach(k -> e.sites.add(k.id())); });
            case "scroll" -> { for (int i = 0; i < Math.abs(Integer.parseInt(a[1])); i++) mc.screen.mouseScrolled(320, 180, 0, Integer.parseInt(a[1])); }
            case "rpg" -> { String[] q = a[1].split(" "); net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new br.akujo.rpg.RpgPackets.Act(q[0], q.length > 1 ? q[1] : "", 0, 1)); }
            case "choose" -> { // espera a fala terminar e escolhe a primeira opção que contém o texto
                if (mc.screen == null) { System.out.println("[devtest] ? sem conversa: " + a[1]); break; }
                var b = mc.screen.children().stream().filter(c -> c instanceof net.minecraft.client.gui.components.AbstractButton x && x.getMessage().getString().contains(a[1])).findFirst();
                if (b.isPresent()) { tries = 0; ((net.minecraft.client.gui.components.AbstractButton) b.get()).onPress(); wait = 4; }
                else if (tries++ < 12) { mc.screen.mouseClicked(1, 1, 0); steps.addFirst(a[0] + " " + a[1]); wait = 4; }
                else { tries = 0; System.out.println("[devtest] ? sem opção: " + a[1]); mc.screen.children().forEach(c -> { if (c instanceof net.minecraft.client.gui.components.AbstractButton x) System.out.println("[devtest] ?   " + x.getMessage().getString()); }); }
            }
            case "mine" -> { String[] q = a[1].split(" "); mc.getSingleplayerServer().execute(() -> {
                var pl = mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst(); var b = new net.minecraft.core.BlockPos(Integer.parseInt(q[1]), Integer.parseInt(q[2]), Integer.parseInt(q[3]));
                pl.teleportTo(pl.serverLevel(), b.getX() + .5, b.getY() - 1, b.getZ() - 2.5, 0, 0); pl.getInventory().selected = Integer.parseInt(q[0]); pl.gameMode.destroyBlock(b); }); wait = 4; }
            case "settle" -> { // espera o terreno em volta estar pronto e desenhado, até o limite de ticks
                String[] q = a[1].split(" "); int left = Integer.parseInt(q[0]), ok = q.length > 1 ? Integer.parseInt(q[1]) : 0;
                boolean done = mc.player != null && mc.level != null && mc.level.getChunkSource().hasChunk(mc.player.getBlockX() >> 4, mc.player.getBlockZ() >> 4) && mc.levelRenderer.hasRenderedAllSections() && mc.level.getChunkSource().getLoadedChunksCount() > 60;
                ok = done ? ok + 1 : 0;
                if (left > 0 && ok < 8) { steps.addFirst("settle " + (left - 4) + " " + ok); wait = 4; } else System.out.println("[devtest] pronto, sobraram " + left);
            }
            case "useon" -> { // useon <slot> x y z : usa o item daquele espaço na face de cima do bloco
                String[] q = a[1].split(" "); mc.player.getInventory().selected = Integer.parseInt(q[0]); var b = new net.minecraft.core.BlockPos(Integer.parseInt(q[1]), Integer.parseInt(q[2]), Integer.parseInt(q[3]));
                mc.gameMode.useItemOn(mc.player, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(b).add(0, .4, 0), net.minecraft.core.Direction.UP, b, false)); wait = 3; }
            case "cam" -> mc.options.setCameraType(net.minecraft.client.CameraType.valueOf(a[1]));
            case "anim" -> { String[] q = a[1].split(" "); mc.getSingleplayerServer().execute(() -> { var pl = mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst(); if (q.length > 1) pl.serverLevel().getEntitiesOfClass(br.akujo.characters.CourtNpc.class, pl.getBoundingBox().inflate(12)).forEach(e -> br.akujo.core.net.Anims.play(e, q[0])); else br.akujo.core.net.Anims.play(pl, q[0]); }); }
            case "wear" -> { String[] q = a[1].split(" "); net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.send(new br.akujo.wardrobe.Wardrobe.Wear(new br.akujo.wardrobe.Look(q[0].equals("-") ? "" : q[0], Integer.parseInt(q[1]), q[2].equals("-") ? "" : q[2], Integer.parseInt(q[3]), q[4].equals("1")))); }
            case "worn" -> mc.getSingleplayerServer().execute(() -> System.out.println("[expect] VESTE " + br.akujo.wardrobe.Wardrobe.of(mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst())));
            case "pack" -> { try { Files.writeString(mc.gameDirectory.toPath().resolve("config/iris.properties"), "enableShaders=" + !a[1].equals("off") + "\nshaderPack=" + (a[1].equals("off") ? "" : a[1]) + "\n"); Class.forName("net.irisshaders.iris.Iris").getMethod("reload").invoke(null); } catch (Exception e) { throw new RuntimeException(e); } }
            case "fps" -> { String[] q = a[1].split(" "); if (frames == null) { frames = new java.util.ArrayList<>(); net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.END.register(c -> { if (left > 0) { frames.add(System.nanoTime()); left--; } }); }
                if (left < 0) { left = Integer.parseInt(q[0]) + 6; frames.clear(); } if (left > 0) { steps.addFirst(s); return; } left = -1;
                var d = new java.util.ArrayList<Double>(); for (int i = 6; i < frames.size(); i++) d.add((frames.get(i) - frames.get(i - 1)) / 1e6); java.util.Collections.sort(d); System.out.println("[expect] FPS " + (q.length > 1 ? q[1] : "") + " " + String.format("%.1f", d.get(d.size() / 2))); }
            case "noauth" -> mc.getSingleplayerServer().setUsesAuthentication(false); // só no teste: aqui não há contas
            case "port" -> { try { Files.writeString(Path.of(a[1]), "localhost:" + mc.getSingleplayerServer().getPort()); } catch (java.io.IOException e) { throw new RuntimeException(e); } }
            case "join" -> { // join <arquivo com o endereço>: espera o outro jogo abrir e digita o código na nossa tela
                String to; try { to = Files.exists(Path.of(a[1])) ? Files.readString(Path.of(a[1])).strip() : ""; } catch (java.io.IOException e) { to = ""; }
                if (to.isEmpty() || !(mc.screen instanceof TitleScreen) && !(mc.screen instanceof br.akujo.gates.client.JoinScreen)) { if (tries++ > 300) mc.stop(); steps.addFirst(s); wait = 10; return; }
                tries = 0; var j = new br.akujo.gates.client.JoinScreen(mc.screen); mc.setScreen(j); for (var w : j.children()) if (w instanceof net.minecraft.client.gui.components.EditBox b) b.setValue(to); j.keyPressed(257, 0, 0); }
            case "inworld" -> { if (mc.player == null || mc.level == null) { if (tries++ > 160) { System.out.println("[expect] FALHOU não entrou"); mc.stop(); } steps.addFirst(s); wait = 10; return; } tries = 0; System.out.println("[expect] OK entrou"); }
            case "until" -> { if (!Files.exists(Path.of(a[1])) && tries++ < 3000) { steps.addFirst(s); wait = 10; return; } tries = 0; }
            case "mark" -> { try { Files.writeString(Path.of(a[1]), "x"); } catch (java.io.IOException e) { throw new RuntimeException(e); } }
            case "gates" -> mc.setScreen(new br.akujo.gates.client.GateScreen(mc.screen));
            case "pause" -> mc.setScreen(new net.minecraft.client.gui.screens.PauseScreen(true));
            case "relay" -> mc.gui.getChat().addMessage(net.minecraft.network.chat.Component.translatable("text.e4mc_minecraft.domainAssigned", net.minecraft.network.chat.Component.literal(a[1]).withStyle(k -> k.withClickEvent(new net.minecraft.network.chat.ClickEvent(net.minecraft.network.chat.ClickEvent.Action.COPY_TO_CLIPBOARD, a[1])))).append(net.minecraft.network.chat.Component.literal(" (stop)")));
            case "who" -> { mc.level.players().forEach(p -> System.out.println("[expect] VEJO " + p.getGameProfile().getName() + " " + br.akujo.wardrobe.client.Looks.of(p) + " em " + p.blockPosition().toShortString())); System.out.println("[expect] TELA " + (mc.screen == null ? "nenhuma" : mc.screen.getClass().getSimpleName()) + " mundo " + mc.level.dimension().location() + " vida " + mc.player.getHealth()); }
            case "version" -> br.akujo.gates.Gates.VERSION = a[1];
            case "says" -> { if (!(mc.screen instanceof net.minecraft.client.gui.screens.DisconnectedScreen d)) { if (tries++ > 120) { System.out.println("[expect] FALHOU sem despedida"); tries = 0; return; } steps.addFirst(s); wait = 10; return; } tries = 0; System.out.println("[expect] AVISO " + d.getNarrationMessage().getString()); mc.setScreen(new TitleScreen()); }
            case "e4real" -> { try { // o próprio e4mc recebe a resposta que o servidor dele mandaria
                String q = "link.e4mc.QuiclimeSession"; Class<?> qs = Class.forName(q), c2 = Class.forName(q + "$2"), c21 = Class.forName(q + "$2$1"), ms = Class.forName(q + "$ControlMessageCodec$DomainAssignmentCompleteMessageClientbound"), cm = Class.forName(q + "$ControlMessageCodec$ControlMessage");
                Object ses = Class.forName("link.e4mc.E4mcClient").getField("session").get(null); var k2 = c2.getDeclaredConstructor(qs); k2.setAccessible(true); var k21 = c21.getDeclaredConstructor(c2); k21.setAccessible(true); var km = ms.getDeclaredConstructor(String.class); km.setAccessible(true);
                var m = c21.getDeclaredMethod("channelRead0", io.netty.channel.ChannelHandlerContext.class, cm); m.setAccessible(true); m.invoke(k21.newInstance(k2.newInstance(ses)), null, km.newInstance(a[1])); System.out.println("[expect] OK e4mc aceitou " + a[1]); } catch (ReflectiveOperationException e) { throw new RuntimeException(e); } }
            case "link" -> System.out.println("[expect] LIGACAO " + br.akujo.gates.client.Link.state() + " [" + br.akujo.gates.client.Link.address() + "] copiado [" + mc.keyboardHandler.getClipboard() + "]");
            case "joinscreen" -> mc.setScreen(new br.akujo.gates.client.JoinScreen(mc.screen));
            case "chat" -> mc.player.connection.sendChat(a[1]);
            case "tap" -> { var k = java.util.Arrays.stream(mc.options.keyMappings).filter(x -> x.getName().equals(a[1])).findFirst().orElseThrow(); net.minecraft.client.KeyMapping.click(net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.getBoundKeyOf(k)); }
            case "hit" -> { if (mc.hitResult instanceof net.minecraft.world.phys.EntityHitResult r) { mc.gameMode.attack(mc.player, r.getEntity()); mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND); } else System.out.println("[expect] INFO golpe no ar"); }
            case "mobs" -> mc.getSingleplayerServer().execute(() -> { var pl = mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst(); System.out.println("[expect] INFO vida " + pl.getHealth() + " perto " + pl.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, pl.getBoundingBox().inflate(40)).stream().map(b -> b.getType().toShortString() + " " + b.getHealth() + " @" + b.blockPosition().toShortString() + (b.isInLava() ? " LAVA" : "") + (b.isInWall() ? " PAREDE" : "") + (br.akujo.duel.Duel.open(b) ? " ABERTO" : "")).toList() + " olhar " + pl.getYRot() + " " + pl.getXRot()); });
            case "fx" -> { String[] q = a[1].split(" "); br.akujo.core.client.fx.FxRender.add(new br.akujo.core.net.Fx(Integer.parseInt(q[0]), -1, new net.minecraft.world.phys.Vec3(Double.parseDouble(q[1]), Double.parseDouble(q[2]), Double.parseDouble(q[3])), new net.minecraft.world.phys.Vec3(Double.parseDouble(q[4]), Double.parseDouble(q[5]), Double.parseDouble(q[6])), Integer.parseInt(q[7], 16), Float.parseFloat(q[8]), Integer.parseInt(q[9]), q.length > 10 ? Integer.parseInt(q[10]) : 7)); }
            case "swing" -> mc.player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            case "hold" -> { String[] q = a[1].split(" "); boolean on = q[1].equals("on"); (switch (q[0]) { case "forward" -> mc.options.keyUp; case "sprint" -> mc.options.keySprint; case "jump" -> mc.options.keyJump; case "use" -> mc.options.keyUse; case "shift" -> mc.options.keyShift; case "attack" -> mc.options.keyAttack; default -> java.util.Arrays.stream(mc.options.keyMappings).filter(k -> k.getName().equals(q[0])).findFirst().orElseThrow(); }).setDown(on); }
            case "stats" -> mc.getSingleplayerServer().execute(() -> { var pl = mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst(); System.out.println("[expect] INFO vida " + pl.getHealth() + " montado " + pl.getVehicle() + " y " + pl.getY() + " chefes " + pl.serverLevel().getEntitiesOfClass(br.akujo.bestiary.Boss.class, pl.getBoundingBox().inflate(60)).stream().map(b -> b.getType().toShortString() + " " + (int) b.getHealth() + " a" + b.action()).toList()); });
            case "mouse" -> { String[] q = a[1].split(" "); org.lwjgl.glfw.GLFW.glfwSetCursorPos(mc.getWindow().getWindow(), Double.parseDouble(q[0]), Double.parseDouble(q[1])); }
            case "quit" -> mc.stop();
            default -> System.out.println("[devtest] ? " + s);
        }
    }
}
