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

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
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
    /** A chest the world never showed as one is dropped after this (a block update we misread). */
    private static final long UNCONFIRMED_MS = 3_000;
    /** How long after "You uncovered a treasure chest!" the blocks around you are checked for it, and how far. */
    private static final long SCAN_MS = 2_000;
    private static final int SCAN_RADIUS = 6;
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
    /**
     * Tracked chests the world has shown as a chest at least once. The server's chest on the block you just broke can
     * wait in Minecraft's block-break prediction until the break is confirmed, so the world shows air there for a
     * moment: a chest is only dropped for not being a chest once it has been seen as one.
     */
    private static final Set<BlockPos> confirmed = new HashSet<>();
    /** Chests already around when "You uncovered a treasure chest!" came, which the scan after it must skip. */
    private static final Set<BlockPos> baseline = new HashSet<>();
    private static long lastUncovered;
    /** Until when the area around you is scanned for the chest the last "uncovered" message was about. */
    private static long scanUntil;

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
        com.epic60869.sky2m.features.core.Sky2MHuds.setting("powder_chest_timer", () -> config() != null && config().enabled && config().hud);
        com.epic60869.sky2m.features.core.Sky2MHuds.register("powder_chest_timer", "Powder Chest Timer",
            () -> active() && config().hud && !chests.isEmpty(), PowderChestHelper::hudLines,
            java.util.List.of(hudLine(42_000, 3)), 8, 170);
    }

    /** The HUD: the time left on the chest that despawns first, and how many chests are still waiting to be opened. */
    private static java.util.List<net.minecraft.network.chat.Component> hudLines() {
        if (chests.isEmpty()) return java.util.List.of();
        long now = System.currentTimeMillis();
        long first = chests.values().stream().mapToLong(Long::longValue).min().orElse(now);
        return java.util.List.of(hudLine(LIFETIME_MS - (now - first), chests.size()));
    }

    /** "Powder Chests: 42s (3 chests)", the seconds in the timer colour. Public for the game test. */
    public static net.minecraft.network.chat.Component hudLine(long msLeft, int count) {
        long seconds = Math.max(0, (msLeft + 999) / 1000);
        return net.minecraft.network.chat.Component.literal("Powder Chests: ").withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE)
            .append(net.minecraft.network.chat.Component.literal(seconds + "s").withColor(timerColour(msLeft)))
            .append(net.minecraft.network.chat.Component.literal(" (" + count + (count == 1 ? " chest)" : " chests)"))
                .withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    private static void clear() {
        chests.clear();
        pending.clear();
        aims.clear();
        confirmed.clear();
        baseline.clear();
        scanUntil = 0;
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
        // Backup for a missed block update: chests that show up around you in the next moment are this one.
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        baseline.clear();
        forEachChestNear(mc, pos -> {
            if (!chests.containsKey(pos)) baseline.add(pos);
        });
        scanUntil = now + SCAN_MS;
    }

    /** Every chest block within {@link #SCAN_RADIUS} of you. */
    private static void forEachChestNear(Minecraft mc, java.util.function.Consumer<BlockPos> action) {
        BlockPos centre = mc.player.blockPosition();
        for (BlockPos p : BlockPos.betweenClosed(centre.offset(-SCAN_RADIUS, -SCAN_RADIUS, -SCAN_RADIUS),
            centre.offset(SCAN_RADIUS, SCAN_RADIUS, SCAN_RADIUS))) {
            if (mc.level.getBlockState(p).is(Blocks.CHEST)) action.accept(p.immutable());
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
        // In the Mines of Divan a chest can also be the Metal Detector's treasure, which comes without that message.
        boolean byMessage = now - lastUncovered <= CHAT_WINDOW_MS;
        if (byMessage || (!playersNearby(mc) && !com.epic60869.sky2m.features.mining.dwarven.MetalDetectorSolver.inMinesOfDivan())) chests.put(key, now);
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
        confirmed.remove(pos);
    }

    private static void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        if (chests.isEmpty() && pending.isEmpty() && now > scanUntil) return;
        if (mc.level == null || mc.player == null || !active()) {
            clear();
            return;
        }
        pending.values().removeIf(t -> now - t > CHAT_WINDOW_MS);
        if (now <= scanUntil) {
            forEachChestNear(mc, pos -> {
                if (!baseline.contains(pos)) chests.putIfAbsent(pos, now);
            });
        }
        for (Iterator<Map.Entry<BlockPos, Long>> it = chests.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<BlockPos, Long> e = it.next();
            BlockPos pos = e.getKey();
            boolean loaded = mc.level.isLoaded(pos);
            boolean isChest = loaded && mc.level.getBlockState(pos).is(Blocks.CHEST);
            if (isChest) confirmed.add(pos);
            boolean notChest = loaded && !isChest && (confirmed.contains(pos) || now - e.getValue() > UNCONFIRMED_MS);
            boolean gone = now - e.getValue() > LIFETIME_MS || notChest
                || mc.level.getBlockEntity(pos) instanceof LidBlockEntity lid && lid.getOpenNess(1f) > 0f;
            if (gone) {
                it.remove();
                aims.remove(pos);
                confirmed.remove(pos);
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
