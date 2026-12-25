package com.epic60869.sky2m.features.mining.dwarven;

import com.epic60869.sky2m.features.core.RepoTable;

import com.epic60869.sky2m.features.core.RepoPattern;

import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.core.Sky2MAlerts;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.features.core.Sky2MWorldRender;
import com.epic60869.sky2m.features.core.SkyHanniRepo;
import com.epic60869.sky2m.sb.utils.render.primitive.PrimitiveCollector;
import com.google.gson.JsonElement;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Mines of Divan Metal Detector solver, ported from SkyHanni's MetalDetectorSolver (hannibal002/SkyHanni, LGPL-2.1).
 * The treasure chests sit at fixed offsets from the barrier block next to the Jade crystal (the offsets are SkyHanni's
 * MetalDetectorChests repo constant); the detector's "TREASURE: 79.2m" action bar tells how far you are from the chest,
 * which narrows the possible offsets down until one is left. The middle is also found from the four "Keeper of ..."
 * name tags, as Skyblocker does (hysky/Skyblocker, LGPL-3.0), which works from anywhere in the Mines, and three chest
 * spots Skyblocker knows that SkyHanni's list is missing are added.
 */
public final class MetalDetectorSolver {
    private static final RepoPattern TREASURE = RepoPattern.of("mining.dwarven.MetalDetectorSolver.TREASURE", "TREASURE: ([\\d,.]+)m");
    private static final RepoPattern FOUND = RepoPattern.of("mining.dwarven.MetalDetectorSolver.FOUND", "^You found .* with your Metal Detector!$");
    private static final Set<String> TOOLS = RepoTable.set("mining.dwarven.MetalDetectorSolver.TOOLS", Set.of("DWARVEN_LAPIS_SWORD", "DWARVEN_EMERALD_HAMMER", "DWARVEN_GOLD_HAMMER", "DWARVEN_DIAMOND_AXE"));

    private static final Pattern KEEPER = Pattern.compile("Keeper of (Diamond|Lapis|Emerald|Gold)");
    /** From a Keeper's name tag to the base barrier: Skyblocker's keeper offset to the middle, plus (5, 17, 5). */
    private static final java.util.Map<String, int[]> KEEPER_TO_BASE = java.util.Map.of(
        "Diamond", new int[]{38, 17, 8}, "Lapis", new int[]{-28, 17, 2}, "Emerald", new int[]{2, 17, 38}, "Gold", new int[]{8, 17, -28});
    /** Chest spots in Skyblocker's list but not SkyHanni's, in SkyHanni's (negated, from the base) form. */
    private static final List<int[]> EXTRA_OFFSETS = List.of(new int[]{46, 37, -17}, new int[]{-18, 39, -21}, new int[]{37, 38, 45});

    private static volatile List<int[]> offsets = List.of();
    private static final List<BlockPos> predicted = new CopyOnWriteArrayList<>();
    private static BlockPos base;
    private static BlockPos ignore;
    private static long lastSearchedForBase;
    private static long lastTreasureFound;
    private static Vec3 lastPlayerPos;
    private static boolean playedPling;
    /**
     * The chest spots every reading so far fits (null before the first one). Each reading taken standing still narrows
     * it, wherever you stand, so it doesn't start again from scratch at each spot.
     */
    private static java.util.Set<BlockPos> candidates;
    /** Where you were last tick, and for how many ticks you've stayed there (a reading taken mid-step is off). */
    private static Vec3 lastTickPos;
    private static int stillTicks;
    private static boolean saidNoFit;
    /** Ticks standing still before a reading counts: the action bar is worked out from where the server last saw you. */
    private static final int STILL_TICKS = 5;
    /** Why the solver last skipped a TREASURE reading, so it's said once, not on every action bar. */
    private static String lastSkipReason = "";
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    private MetalDetectorSolver() {}

    public static void init() {
        SkyHanniRepo.load("MetalDetectorChests", json -> {
            List<int[]> list = new ArrayList<>();
            for (JsonElement e : json.getAsJsonArray("locations")) {
                String[] p = e.getAsString().split(":");
                if (p.length == 3) list.add(new int[]{Integer.parseInt(p[0].trim()), Integer.parseInt(p[1].trim()), Integer.parseInt(p[2].trim())});
            }
            for (int[] extra : EXTRA_OFFSETS) {
                if (list.stream().noneMatch(o -> java.util.Arrays.equals(o, extra))) list.add(extra);
            }
            offsets = list;
        });
        Sky2MChat.onActionBar(message -> onActionBar(message.text()));
        Sky2MChat.onChat(message -> onChat(message.text().trim()));
        Sky2MLocation.onAreaChange(area -> reset());
        ClientTickEvents.END_CLIENT_TICK.register(mc -> tick());
        Sky2MWorldRender.register(MetalDetectorSolver::render);
    }

    private static void reset() {
        base = null;
        lastSearchedForBase = 0;
        predicted.clear();
        candidates = null;
        saidNoFit = false;
        ignore = null;
        lastPlayerPos = null;
        playedPling = false;
        lastTreasureFound = 0;
        lastSkipReason = "";
    }

    private static boolean enabled() {
        DwarvenConfig.Solvers c = DwarvenMining.solvers();
        return c != null && c.metalDetector && Sky2MLocation.inCrystalHollows() && inMinesOfDivan();
    }

    /**
     * The sidebar's location, or any sidebar line naming the Mines: the sidebar now shows the island ("⏣ Crystal
     * Hollows") above the zone (a map pin, then "Mines of Divan"), so the zone isn't always the line read as the location.
     */
    public static boolean inMinesOfDivan() {
        if ("Mines of Divan".equals(Sky2MLocation.location())) return true;
        for (String line : Sky2MLocation.scoreboard()) {
            if (line.endsWith("Mines of Divan")) return true;
        }
        return false;
    }

    private static boolean hasAllTools(Minecraft mc) {
        Set<String> found = new java.util.HashSet<>();
        for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack.isEmpty()) continue;
            String id = Compat.neuName(stack);
            if (TOOLS.contains(id)) found.add(id);
        }
        return found.size() == TOOLS.size();
    }

    private static void onActionBar(String text) {
        if (!text.contains("TREASURE:")) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        DwarvenConfig.Solvers c = DwarvenMining.solvers();
        if (c == null || !c.metalDetector) return;
        // The Metal Detector is in use: when the solver won't run, say why once instead of doing nothing.
        if (!enabled()) {
            skipped("not in the Mines of Divan (area \"" + Sky2MLocation.area() + "\", location \"" + Sky2MLocation.location() + "\")", false);
            return;
        }
        if (offsets.isEmpty()) {
            skipped("the chest locations haven't loaded", false);
            return;
        }
        if (c.metalDetectorStopWhenAllTools && hasAllTools(mc)) {
            skipped("you carry all four Scavenged tools", true);
            return;
        }
        lastSkipReason = "";
        if (predicted.size() == 1) return;
        if (stillTicks < STILL_TICKS) return; // mid-step: the reading is for where the server last saw you
        Vec3 player = mc.player.position();
        if (lastPlayerPos == null || !lastPlayerPos.equals(player)) {
            lastPlayerPos = player;
            playedPling = false;
        }
        Matcher m = TREASURE.matcher(text);
        if (!m.find()) return;
        double distance;
        try {
            distance = Double.parseDouble(m.group(1).replace(",", ""));
        } catch (NumberFormatException e) {
            return;
        }
        boolean searched = base == null && findBase(mc);
        if (base == null) {
            if (searched) {
                say("Couldn't find the middle of the Mines of Divan yet. Walk towards the Jade Crystal.", ChatFormatting.YELLOW);
            }
            return;
        }

        java.util.Set<BlockPos> matches = new java.util.LinkedHashSet<>();
        for (int[] o : offsets) {
            BlockPos loc = base.offset(-o[0], -o[1], -o[2]);
            if (loc.equals(ignore)) continue; // the chest you just dug up
            double d = player.distanceTo(new Vec3(loc.getX(), loc.getY() + 1, loc.getZ()));
            if (Math.round(d * 10) / 10.0 == distance) matches.add(loc);
        }
        if (matches.isEmpty()) {
            // Keep showing what earlier readings found: one odd reading shouldn't wipe it.
            if ((candidates == null || candidates.isEmpty()) && !saidNoFit) {
                saidNoFit = true;
                say("No chest fits this reading. Stand still for a moment somewhere else.", ChatFormatting.YELLOW);
            }
            return;
        }
        saidNoFit = false;
        // Narrow down with every reading; if none of the old spots fit any more, it's a new treasure.
        java.util.Set<BlockPos> next = new java.util.LinkedHashSet<>(matches);
        if (candidates != null) {
            next.retainAll(candidates);
            if (next.isEmpty()) next = new java.util.LinkedHashSet<>(matches);
        }
        if (next.equals(candidates)) return;
        boolean first = candidates == null || candidates.isEmpty();
        candidates = next;
        predicted.clear();
        predicted.addAll(next);
        if (first && !playedPling && c.metalDetectorSound) {
            Sky2MAlerts.ding();
            playedPling = true;
        }
        if (predicted.size() == 1) {
            say("Found the treasure chest.", ChatFormatting.GREEN);
        } else {
            say(predicted.size() + " spots fit. Stop for a moment a few blocks away to narrow it down.", ChatFormatting.YELLOW);
        }
    }

    private static void onChat(String text) {
        if (!enabled() || !FOUND.matcher(text).matches()) return;
        playedPling = false;
        predicted.clear();
        candidates = null;
        lastTreasureFound = System.currentTimeMillis();
    }

    private static void tick() {
        if (!enabled()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        Vec3 now = mc.player.position();
        stillTicks = lastTickPos != null && now.distanceToSqr(lastTickPos) < 1.0E-6 ? stillTicks + 1 : 0;
        lastTickPos = now;
        if (predicted.size() == 1) {
            BlockPos p = predicted.get(0);
            if (mc.player.position().distanceToSqr(p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5) <= 25) {
                ignore = p;
                predicted.clear();
                candidates = null;
            }
        } else if (predicted.isEmpty() && ignore != null
            && mc.player.position().distanceToSqr(ignore.getX() + 0.5, ignore.getY() + 0.5, ignore.getZ() + 0.5) > 100) {
            ignore = null;
        }
    }

    /**
     * Finds the base barrier from a Keeper's name tag, or else the quartz stairs with a barrier 13 blocks above and then
     * the barrier with the highest x, y and z next to it.
     */
    private static boolean findBase(Minecraft mc) {
        for (net.minecraft.world.entity.decoration.ArmorStand stand : mc.level.getEntitiesOfClass(
                net.minecraft.world.entity.decoration.ArmorStand.class, mc.player.getBoundingBox().inflate(200), net.minecraft.world.entity.Entity::hasCustomName)) {
            Matcher keeper = KEEPER.matcher(stand.getName().getString());
            if (!keeper.find()) continue;
            int[] o = KEEPER_TO_BASE.get(keeper.group(1));
            base = stand.blockPosition().offset(o[0], o[1], o[2]);
            return true;
        }
        long now = System.currentTimeMillis();
        if (now - lastSearchedForBase < 15_000) return false;
        lastSearchedForBase = now;
        BlockPos origin = mc.player.blockPosition();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos above = new BlockPos.MutableBlockPos();
        for (int i = -50; i < 50; i++) {
            for (int j = 30; j >= -30; j--) {
                for (int k = -50; k < 50; k++) {
                    pos.set(origin.getX() + i, origin.getY() + j, origin.getZ() + k);
                    if (!mc.level.getBlockState(pos).is(Blocks.QUARTZ_STAIRS)) continue;
                    above.set(pos.getX(), pos.getY() + 13, pos.getZ());
                    if (mc.level.getBlockState(above).is(Blocks.BARRIER)) {
                        base = highestBarrier(mc, above.immutable());
                        return true;
                    }
                }
            }
        }
        return true;
    }

    private static BlockPos highestBarrier(Minecraft mc, BlockPos start) {
        BlockPos current = start;
        boolean changed = true;
        while (changed) {
            changed = false;
            // One step at a time, each from where the last one ended (as SkyHanni does).
            if (mc.level.getBlockState(current.east()).is(Blocks.BARRIER)) { current = current.east(); changed = true; }
            if (mc.level.getBlockState(current.above()).is(Blocks.BARRIER)) { current = current.above(); changed = true; }
            if (mc.level.getBlockState(current.south()).is(Blocks.BARRIER)) { current = current.south(); changed = true; }
        }
        return current;
    }

    private static void render(PrimitiveCollector collector) {
        if (!enabled() || predicted.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        float[] gold = {1f, 0.67f, 0f};
        float[] red = {1f, 0.2f, 0.2f};
        float[] white = {1f, 1f, 1f};
        BlockPos nearest = null;
        for (BlockPos p : predicted) {
            if (nearest == null || mc.player.distanceToSqr(Vec3.atCenterOf(p)) < mc.player.distanceToSqr(Vec3.atCenterOf(nearest))) nearest = p;
        }
        for (BlockPos p : predicted) {
            collector.submitOutlinedBox(p, gold, 3f, true);
            collector.submitFilledBoxWithBeaconBeam(p, red, 0.4f, true);
            if (p.equals(nearest)) collector.submitLineFromCursor(Vec3.atCenterOf(p), white, 1f, 3f);
            double d = mc.player.position().distanceTo(Vec3.atCenterOf(p));
            collector.submitText(Component.literal(String.format(Locale.US, "Treasure: %.1fm", d)).withStyle(ChatFormatting.YELLOW),
                Vec3.atCenterOf(p).add(0, 1.2, 0), 1.5f, true);
        }
    }

    /** Logs why the solver isn't running (once per reason); in chat too when it's a setting you can change. */
    private static void skipped(String reason, boolean tellPlayer) {
        if (reason.equals(lastSkipReason)) return;
        lastSkipReason = reason;
        LOGGER.info("[Sky2M] Metal Detector Solver skipped: {}", reason);
        if (tellPlayer) {
            say("Metal Detector Solver is off while " + reason + " (Mining > Dwarven Mines Solvers > Stop When You Have All Tools).", ChatFormatting.YELLOW);
        }
    }

    private static void say(String text, ChatFormatting colour) {
        Sky2MAlerts.chat(Component.literal(text).withStyle(colour));
    }
}
