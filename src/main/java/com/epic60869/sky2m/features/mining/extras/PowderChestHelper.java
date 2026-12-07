package com.epic60869.sky2m.features.mining.extras;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.core.RepoPattern;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.features.core.Sky2MWorldRender;
import com.epic60869.sky2m.sb.utils.render.primitive.PrimitiveCollector;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Mining > Powder Chests: the Crystal Hollows treasure chests you uncover, after SkyHanni's PowderChestTimer
 * (SkyHanniStudios/SkyHanni, LGPL-2.1). A chest that appears within {@link #MAX_DISTANCE} blocks is yours when
 * "You uncovered a treasure chest!" came within {@link #CHAT_WINDOW_MS} of it, or when no other player is within
 * {@link #NEAR_PLAYER} blocks. Each chest lives {@link #LIFETIME_MS}; it is dropped when the block stops being a chest,
 * its lid opens or the time runs out. Shown over it: the seconds left (green to red), an outline, a line from the
 * crosshair to the chest that despawns first, and the lockpick spot: the particles Hypixel puts on the chest's face.
 */
public final class PowderChestHelper {
    static final long LIFETIME_MS = 60_000;
    private static final double MAX_DISTANCE = 15;
    private static final double NEAR_PLAYER = 25;
    private static final long CHAT_WINDOW_MS = 1_500;
    /** How long a lockpick particle keeps marking the spot after the last one landed. */
    private static final long AIM_MS = 1_000;
    /** How far outside the chest block a particle still counts as on it. */
    private static final double PARTICLE_MARGIN = 0.3;
    private static final RepoPattern UNCOVERED = RepoPattern.of("mining.extras.PowderChestHelper.UNCOVERED",
        "^You uncovered a treasure chest!(?: \\(x\\d+\\))?$");

    private record Aim(Vec3 at, long time) {}

    /** Tracked chests and when they appeared, oldest first. */
    private static final Map<BlockPos, Long> chests = new LinkedHashMap<>();
    /** Chests that appeared before we knew they were ours, and when. */
    private static final Map<BlockPos, Long> pending = new LinkedHashMap<>();
    private static final Map<BlockPos, Aim> aims = new LinkedHashMap<>();
    private static long lastUncovered;

    private PowderChestHelper() {}

    private static MiningExtrasConfig.PowderChests config() {
        Sky2MConfig c = Sky2MConfig.current();
        return c == null ? null : c.mining.powderChests;
    }

    private static boolean active() {
        MiningExtrasConfig.PowderChests c = config();
        return c != null && c.enabled && Sky2MLocation.onSkyblock() && Sky2MLocation.inCrystalHollows();
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(PowderChestHelper::tick);
        Sky2MChat.onChat(message -> onChat(message.text()));
        Sky2MLocation.onAreaChange(area -> clear());
        Sky2MWorldRender.register(PowderChestHelper::render);
    }

    private static void clear() {
        chests.clear();
        pending.clear();
        aims.clear();
    }

    // ------------------------------------------------------------------------------------------------------ tracking

    private static void onChat(String text) {
        if (!active() || !UNCOVERED.matcher(text.trim()).matches()) return;
        long now = System.currentTimeMillis();
        lastUncovered = now;
        for (Iterator<Map.Entry<BlockPos, Long>> it = pending.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<BlockPos, Long> e = it.next();
            if (now - e.getValue() <= CHAT_WINDOW_MS) chests.putIfAbsent(e.getKey(), e.getValue());
            it.remove();
        }
    }

    /** A block update from the server (Sky2MMiningBlocksMixin), read before the client applies it. */
    public static void onBlockUpdate(BlockPos pos, BlockState state) {
        if (!active()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        boolean wasChest = mc.level.getBlockState(pos).is(Blocks.CHEST);
        boolean isChest = state.is(Blocks.CHEST);
        if (wasChest && !isChest) {
            forget(pos);
            return;
        }
        if (!isChest || wasChest) return;
        if (mc.player.position().distanceTo(Vec3.atCenterOf(pos)) > MAX_DISTANCE) return;
        BlockPos key = pos.immutable();
        long now = System.currentTimeMillis();
        if (now - lastUncovered <= CHAT_WINDOW_MS || !playersNearby(mc)) chests.put(key, now);
        else pending.put(key, now);
    }

    private static boolean playersNearby(Minecraft mc) {
        for (Player p : mc.level.players()) {
            if (p == mc.player || p.getUUID().version() != 4) continue; // Hypixel NPCs are version 2 UUIDs.
            if (p.distanceTo(mc.player) < NEAR_PLAYER) return true;
        }
        return false;
    }

    private static void forget(BlockPos pos) {
        chests.remove(pos);
        pending.remove(pos);
        aims.remove(pos);
    }

    private static void tick(Minecraft mc) {
        if (chests.isEmpty() && pending.isEmpty()) return;
        if (mc.level == null || !active()) {
            clear();
            return;
        }
        long now = System.currentTimeMillis();
        pending.values().removeIf(t -> now - t > CHAT_WINDOW_MS);
        for (Iterator<Map.Entry<BlockPos, Long>> it = chests.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<BlockPos, Long> e = it.next();
            BlockPos pos = e.getKey();
            boolean gone = now - e.getValue() > LIFETIME_MS
                || mc.level.isLoaded(pos) && !mc.level.getBlockState(pos).is(Blocks.CHEST)
                || mc.level.getBlockEntity(pos) instanceof LidBlockEntity lid && lid.getOpenNess(1f) > 0f;
            if (gone) {
                it.remove();
                aims.remove(pos);
            }
        }
    }

    /** Every particle packet (Sky2MSlayerPacketsMixin): one landing on a tracked chest is its lockpick spot. */
    public static void onParticle(ClientboundLevelParticlesPacket packet) {
        if (chests.isEmpty() || !active()) return;
        double x = packet.getX(), y = packet.getY(), z = packet.getZ();
        for (BlockPos pos : chests.keySet()) {
            if (onChest(pos, x, y, z)) {
                aims.put(pos, new Aim(new Vec3(x, y, z), System.currentTimeMillis()));
                return;
            }
        }
    }

    /** Whether a particle at x, y, z is on (or just outside) the chest at pos. */
    public static boolean onChest(BlockPos pos, double x, double y, double z) {
        return new AABB(pos).inflate(PARTICLE_MARGIN).contains(x, y, z);
    }

    /** The timer colour as 0xRRGGBB: green with the full minute left, through yellow, to red at 0. */
    public static int timerColour(long msLeft) {
        double ratio = Math.max(0, Math.min(1, msLeft / (double) LIFETIME_MS));
        int r = (int) Math.round(255 * Math.min(1, 2 * (1 - ratio)));
        int g = (int) Math.round(255 * Math.min(1, 2 * ratio));
        return r << 16 | g << 8;
    }

    // ----------------------------------------------------------------------------------------------------- rendering

    private static void render(PrimitiveCollector collector) {
        MiningExtrasConfig.PowderChests c = config();
        Minecraft mc = Minecraft.getInstance();
        if (c == null || !c.enabled || chests.isEmpty() || mc.player == null) return;
        long now = System.currentTimeMillis();
        BlockPos oldest = null;
        long oldestTime = Long.MAX_VALUE;
        for (Map.Entry<BlockPos, Long> e : chests.entrySet()) {
            BlockPos pos = e.getKey();
            long left = LIFETIME_MS - (now - e.getValue());
            if (left <= 0) continue;
            if (e.getValue() < oldestTime) {
                oldestTime = e.getValue();
                oldest = pos;
            }
            int rgb = timerColour(left);
            float[] colour = {(rgb >> 16 & 0xFF) / 255f, (rgb >> 8 & 0xFF) / 255f, (rgb & 0xFF) / 255f};
            if (c.highlight) collector.submitOutlinedBox(pos, colour, 3f, true);
            if (c.timer) {
                double above = pos.getY() <= mc.player.getY() ? 1.35 : -0.35;
                collector.submitText(Component.literal((left + 999) / 1000 + "s").withColor(rgb),
                    new Vec3(pos.getX() + 0.5, pos.getY() + above, pos.getZ() + 0.5), 1.5f, true);
            }
            Aim aim = aims.get(pos);
            if (c.aimHelper && aim != null && now - aim.time() <= AIM_MS) {
                collector.submitFilledBox(new AABB(aim.at(), aim.at()).inflate(0.1), new float[]{0f, 1f, 0f}, 0.8f, true);
            }
        }
        if (c.lineToOldest && oldest != null) {
            Aim aim = c.aimHelper ? aims.get(oldest) : null;
            Vec3 target = aim != null && now - aim.time() <= AIM_MS ? aim.at() : Vec3.atCenterOf(oldest);
            int rgb = timerColour(LIFETIME_MS - (now - oldestTime));
            collector.submitLineFromCursor(target, new float[]{(rgb >> 16 & 0xFF) / 255f, (rgb >> 8 & 0xFF) / 255f, 0f}, 1f, 3f);
        }
    }
}
