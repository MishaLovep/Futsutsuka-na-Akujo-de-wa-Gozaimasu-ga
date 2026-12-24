package br.akujo.rpg;

import br.akujo.core.Cultivator;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.ArrayList;
import java.util.List;

public class RpgData {
    public static final int MAX_LEVEL = 60;
    public static final Codec<RpgData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.optionalFieldOf("level", 1).forGetter(d -> d.level), Codec.INT.optionalFieldOf("xp", 0).forGetter(d -> d.xp),
            Codec.INT.optionalFieldOf("points", 1).forGetter(d -> d.points), Codec.STRING.listOf().optionalFieldOf("nodes", List.of()).forGetter(d -> d.nodes)
    ).apply(i, RpgData::new));
    public static final AttachmentType<RpgData> TYPE = AttachmentRegistry.<RpgData>builder().persistent(CODEC).copyOnDeath()
            .initializer(() -> new RpgData(1, 0, 1, List.of())).buildAndRegister(AkujoRpg.id("rpg"));

    public int level, xp, points;
    public final List<String> nodes;

    private RpgData(int l, int x, int p, List<String> n) { level = l; xp = x; points = p; nodes = new ArrayList<>(n); }

    public static RpgData of(ServerPlayer p) { return p.getAttachedOrCreate(TYPE); }
    public static int needed(int level) { return 40 + level * 22; }

    public void addXp(ServerPlayer p, int n) {
        if (n <= 0 || level >= MAX_LEVEL) return;
        xp += n;
        while (level < MAX_LEVEL && xp >= needed(level)) {
            xp -= needed(level);
            level++; points++;
            p.sendSystemMessage(Component.translatable("msg.akujo.level_up", level).withColor(0xFFD66A));
            p.level().playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 0.8f);
            p.setHealth(p.getMaxHealth());
        }
        if (level >= MAX_LEVEL) xp = 0;
        sync(p);
    }

    public void unlock(ServerPlayer p, String id) {
        Tree.Node n = Tree.NODES.get(id);
        if (n == null || nodes.contains(id) || points < n.cost() || level < n.level()) return;
        if (!n.parents().isEmpty() && n.parents().stream().noneMatch(nodes::contains)) return;
        points -= n.cost();
        nodes.add(id);
        if (n.spell() != null) Cultivator.learn(p, n.spell());
        apply(p);
        p.level().playSound(null, p.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 0.8f, 1.2f);
        sync(p);
    }

    /** Devolve todos os pontos. As artes já aprendidas continuam, pois também podem ter vindo de pergaminhos. */
    public boolean reset(ServerPlayer p) {
        if (nodes.isEmpty()) return false;
        for (String id : nodes) {
            Tree.Node n = Tree.NODES.get(id);
            if (n == null) continue;
            // Artes são gratuitas de reaprender, então o custo delas não volta.
            if (n.spell() == null) points += n.cost();
            if (n.attr() != null && p.getAttribute(n.attr()) != null) p.getAttribute(n.attr()).removeModifier(AkujoRpg.id(id));
        }
        nodes.removeIf(id -> { Tree.Node n = Tree.NODES.get(id); return n == null || n.spell() == null; });
        if (p.getHealth() > p.getMaxHealth()) p.setHealth(p.getMaxHealth());
        sync(p);
        return true;
    }

    public void apply(ServerPlayer p) {
        for (String id : nodes) {
            Tree.Node n = Tree.NODES.get(id);
            if (n == null || n.attr() == null) continue;
            var a = p.getAttribute(n.attr());
            if (a != null) a.addOrReplacePermanentModifier(new AttributeModifier(AkujoRpg.id(id), n.amount(), n.op()));
        }
    }

    public void sync(ServerPlayer p) { ServerPlayNetworking.send(p, new RpgPackets.State(level, xp, points, List.copyOf(nodes))); }
}
