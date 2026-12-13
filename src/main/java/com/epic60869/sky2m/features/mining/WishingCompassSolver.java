// Ported from Skyblocker (https://github.com/SkyblockerMod/Skyblocker), WishingCompassSolver, licensed under LGPL-3.0.
package com.epic60869.sky2m.features.mining;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.FeatureConfigs;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.sim.util.SimItemIds;
import com.epic60869.sky2m.sim.util.TabText;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Mining > Wishing Compass Solver, after Skyblocker's: use a Wishing Compass in the Crystal Hollows, walk at least
 * {@link #DISTANCE_BETWEEN_USES} blocks and use it again in the same zone. Each use shoots a trail of happy villager
 * particles towards the zone's missing place; the two trails' directions are crossed and the place is marked as a
 * Crystal Hollows waypoint (Odawa or the Jungle Temple, King Yolkar or the Goblin Queen's Den, Mines of Divan, Lost
 * Precursor City, Khazad-dûm). Uses that would waste the compass (inside the Nucleus, too close to the first use, while
 * the trail is still coming) are cancelled with a message.
 */
public final class WishingCompassSolver {
    private enum State { NOT_STARTED, PROCESSING_FIRST_USE, WAITING_FOR_SECOND, PROCESSING_SECOND_USE }

    enum Zone { CRYSTAL_NUCLEUS, JUNGLE, MITHRIL_DEPOSITS, GOBLIN_HOLDOUT, PRECURSOR_REMNANTS, MAGMA_FIELDS }

    /** Checked in this order: the Nucleus sits inside the four quadrants. */
    private static final Map<Zone, AABB> ZONES = new LinkedHashMap<>();

    static {
        ZONES.put(Zone.CRYSTAL_NUCLEUS, new AABB(462, 63, 461, 564, 181, 565));
        ZONES.put(Zone.JUNGLE, new AABB(201, 63, 201, 513, 189, 513));
        ZONES.put(Zone.MITHRIL_DEPOSITS, new AABB(512, 63, 201, 824, 189, 513));
        ZONES.put(Zone.GOBLIN_HOLDOUT, new AABB(201, 63, 512, 513, 189, 824));
        ZONES.put(Zone.PRECURSOR_REMNANTS, new AABB(512, 63, 512, 824, 189, 824));
        ZONES.put(Zone.MAGMA_FIELDS, new AABB(201, 30, 201, 824, 64, 824));
    }

    private static final Vec3 JUNGLE_TEMPLE_DOOR_OFFSET = new Vec3(-57, 36, -21);
    /** Particles averaged into one trail's direction. */
    private static final int PARTICLES_PER_LINE = 25;
    /** Without a particle for this long, the trail is taken as lost. */
    private static final long PARTICLES_MAX_DELAY = 500;
    /** How far a particle may be from the last one and still be part of the trail. */
    private static final double PARTICLES_MAX_DISTANCE = 0.9;
    private static final double DISTANCE_BETWEEN_USES = 8;
    /** The trails count as crossing when they pass closer than this. */
    private static final double DISTANCE_TOLERANCE = 5.0;

    private static State state = State.NOT_STARTED;
    private static Vec3 startOne = Vec3.ZERO, startTwo = Vec3.ZERO;
    private static Vec3 directionOne = Vec3.ZERO, directionTwo = Vec3.ZERO;
    private static int countOne, countTwo;
    private static long particleLastUpdate = System.currentTimeMillis();
    private static Vec3 particleLastPos = Vec3.ZERO;

    private WishingCompassSolver() {}

    private static boolean enabled() {
        Sky2MConfig c = Sky2MConfig.current();
        FeatureConfigs.MiningFeatures m = c == null ? null : c.mining.features;
        return m != null && m.wishingCompassSolver && Sky2MLocation.inCrystalHollows();
    }

    public static void init() {
        UseItemCallback.EVENT.register((player, level, hand) -> onUse(hand));
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> onUse(hand));
        ClientPlayConnectionEvents.JOIN.register((handler, sender, mc) -> reset());
        Sky2MChat.onChat(message -> {
            if (Sky2MLocation.inCrystalHollows() && message.text().trim().equals("The Wishing Compass can't seem to locate anything!")) {
                state = State.NOT_STARTED;
            }
        });
    }

    private static void reset() {
        state = State.NOT_STARTED;
        startOne = startTwo = directionOne = directionTwo = particleLastPos = Vec3.ZERO;
        countOne = countTwo = 0;
        particleLastUpdate = System.currentTimeMillis();
    }

    // ---------------------------------------------------------------------------------------------------- compass use

    private static InteractionResult onUse(InteractionHand hand) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || !enabled()) return InteractionResult.PASS;
        ItemStack stack = mc.player.getItemInHand(hand);
        if (!"WISHING_COMPASS".equals(SimItemIds.skyblockId(stack))) return InteractionResult.PASS;
        return useCompass(mc) ? InteractionResult.FAIL : InteractionResult.PASS;
    }

    /** What a compass use does next; true cancels the use (it would only waste the compass). */
    private static boolean useCompass(Minecraft mc) {
        Vec3 eye = mc.player.getEyePosition();
        Zone zone = zoneOf(eye);
        switch (state) {
            case NOT_STARTED -> {
                if (zone == Zone.CRYSTAL_NUCLEUS) {
                    say("Use the Wishing Compass outside the Crystal Nucleus, it doesn't point anywhere useful from there.", ChatFormatting.YELLOW);
                    return true;
                }
                start(mc, State.PROCESSING_FIRST_USE);
            }
            case WAITING_FOR_SECOND -> {
                if (startOne.closerThan(eye, DISTANCE_BETWEEN_USES)) {
                    say("Move at least " + (int) DISTANCE_BETWEEN_USES + " blocks from where you used the first compass.", ChatFormatting.YELLOW);
                    return true;
                }
                if (zone != zoneOf(startOne)) {
                    say("You changed zone, so the first compass use doesn't count. Starting again from here.", ChatFormatting.YELLOW);
                    reset();
                    start(mc, State.PROCESSING_FIRST_USE);
                } else {
                    start(mc, State.PROCESSING_SECOND_USE);
                }
            }
            case PROCESSING_FIRST_USE, PROCESSING_SECOND_USE -> {
                if (System.currentTimeMillis() - particleLastUpdate < PARTICLES_MAX_DELAY) {
                    say("Wait for the compass trail to finish before using it again.", ChatFormatting.RED);
                    return true;
                }
                say("Couldn't read the last compass trail. Starting again from this use.", ChatFormatting.RED);
                reset();
                start(mc, State.PROCESSING_FIRST_USE);
            }
        }
        return false;
    }

    private static void start(Minecraft mc, State next) {
        // Eye height whether or not you are crouching: that is where the trail starts.
        Vec3 from = mc.player.position().add(0, 1.62, 0);
        if (next == State.PROCESSING_FIRST_USE) startOne = from;
        else startTwo = from;
        state = next;
        particleLastUpdate = System.currentTimeMillis();
        particleLastPos = from;
    }

    // ------------------------------------------------------------------------------------------------------ particles

    /** Every particle packet (Sky2MSlayerPacketsMixin). */
    public static void onParticle(ClientboundLevelParticlesPacket packet) {
        if (state != State.PROCESSING_FIRST_USE && state != State.PROCESSING_SECOND_USE) return;
        if (packet.getParticle().getType() != ParticleTypes.HAPPY_VILLAGER || !enabled()) return;
        Vec3 particle = new Vec3(packet.getX(), packet.getY(), packet.getZ());
        particleLastUpdate = System.currentTimeMillis();
        if (particle.distanceTo(particleLastPos) > PARTICLES_MAX_DISTANCE) return;
        particleLastPos = particle;
        if (state == State.PROCESSING_FIRST_USE) {
            directionOne = directionOne.add(particle.subtract(startOne).normalize().scale(1.0 / PARTICLES_PER_LINE));
            if (++countOne >= PARTICLES_PER_LINE) {
                state = State.WAITING_FOR_SECOND;
                say("Got the first direction. Move " + (int) DISTANCE_BETWEEN_USES + "+ blocks away (same zone) and use the compass again.", ChatFormatting.GREEN);
            }
        } else {
            directionTwo = directionTwo.add(particle.subtract(startTwo).normalize().scale(1.0 / PARTICLES_PER_LINE));
            if (++countTwo >= PARTICLES_PER_LINE) solveAndMark();
        }
    }

    private static void solveAndMark() {
        Minecraft mc = Minecraft.getInstance();
        Vec3 target = mc.player == null ? null : solve(startOne, startTwo, directionOne, directionTwo);
        if (mc.player != null && target == null) {
            say("The two compass trails didn't cross. Try again from two spots further apart.", ChatFormatting.RED);
        } else if (target != null) {
            Zone zone = zoneOf(startOne);
            String place = targetPlace(zone);
            if (!ZONES.get(zone).inflate(100, 0, 100).contains(target)) {
                place = "Unknown";
                say("The compass points too far outside your zone, so it's marked as Unknown.", ChatFormatting.RED);
            }
            if (place.equals("Jungle Temple")) target = target.add(JUNGLE_TEMPLE_DOOR_OFFSET);
            BlockPos pos = BlockPos.containing(target);
            say("Wishing Compass found " + place + ": " + pos.getX() + " " + pos.getY() + " " + pos.getZ(), ChatFormatting.GREEN);
            CrystalHollowsWaypoints.addSolved(place, pos);
        }
        reset();
    }

    /**
     * Where two trails cross: the point on the first trail closest to the second, when they pass within
     * {@link #DISTANCE_TOLERANCE}; null when they are parallel or too far apart.
     */
    static Vec3 solve(Vec3 startOne, Vec3 startTwo, Vec3 directionOne, Vec3 directionTwo) {
        if (directionOne.equals(directionTwo)) return null;
        Vec3 w = startOne.subtract(startTwo);
        double a = directionOne.dot(directionOne), b = directionOne.dot(directionTwo), c = directionTwo.dot(directionTwo);
        double d = directionOne.dot(w), e = directionTwo.dot(w);
        double denominator = a * c - b * b;
        if (Math.abs(denominator) < 1e-9) return null;
        double s = (b * e - c * d) / denominator;
        double t = (a * e - b * d) / denominator;
        Vec3 onOne = startOne.add(directionOne.scale(s));
        Vec3 onTwo = startTwo.add(directionTwo.scale(t));
        return onOne.distanceTo(onTwo) < DISTANCE_TOLERANCE ? onOne : null;
    }

    /** {@link #solve} for the game tests (another package). */
    public static Vec3 solveForTest(Vec3 startOne, Vec3 startTwo, Vec3 directionOne, Vec3 directionTwo) {
        return solve(startOne, startTwo, directionOne, directionTwo);
    }

    static Zone zoneOf(Vec3 pos) {
        for (Map.Entry<Zone, AABB> e : ZONES.entrySet()) if (e.getValue().contains(pos)) return e.getKey();
        return Zone.CRYSTAL_NUCLEUS;
    }

    // ----------------------------------------------------------------------------------------- which place it points to

    /** The Crystal Hollows waypoint name the compass points to from this zone. */
    private static String targetPlace(Zone zone) {
        if (zoneComplete(zone)) return "Unknown";
        return switch (zone) {
            case JUNGLE -> hasJungleKey() ? "Jungle Temple" : "Odawa";
            case MITHRIL_DEPOSITS -> "Mines of Divan";
            case GOBLIN_HOLDOUT -> kingsScent() ? "Goblin Queen's Den" : "King Yolkar";
            case PRECURSOR_REMNANTS -> "Lost Precursor City";
            case MAGMA_FIELDS -> "Khazad-dûm";
            default -> "Unknown";
        };
    }

    private static List<String> tabLines() {
        Minecraft mc = Minecraft.getInstance();
        List<String> out = new ArrayList<>();
        if (mc.getConnection() == null) return out;
        for (PlayerInfo info : mc.getConnection().getOnlinePlayers()) {
            String line = TabText.plain(info);
            if (line != null) out.add(Sky2MLocation.strip(line).trim());
        }
        return out;
    }

    /** Whether the zone's crystal is already placed (its place then no longer draws the compass). */
    private static boolean zoneComplete(Zone zone) {
        List<String> tab = tabLines();
        if (tab.stream().noneMatch(line -> line.equals("Crystals:"))) {
            say("Turn on the Crystals widget in /tab so the solver knows which crystals you have.", ChatFormatting.YELLOW);
            return false;
        }
        String crystal = switch (zone) {
            case JUNGLE -> "Amethyst";
            case MITHRIL_DEPOSITS -> "Jade";
            case GOBLIN_HOLDOUT -> "Amber";
            case PRECURSOR_REMNANTS -> "Sapphire";
            case MAGMA_FIELDS -> "Topaz";
            default -> null;
        };
        return crystal != null && tab.stream().noneMatch(line -> line.equals(crystal + ": ✖ Not Found"));
    }

    private static boolean kingsScent() {
        List<String> tab = tabLines();
        if (tab.stream().noneMatch(line -> line.startsWith("Active Effects:"))) {
            say("Turn on the Active Effects widget in /tab so the solver can tell King Yolkar from the Goblin Queen's Den.", ChatFormatting.YELLOW);
            return false;
        }
        return tab.stream().anyMatch(line -> line.startsWith("King's Scent"));
    }

    private static boolean hasJungleKey() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;
        for (ItemStack stack : mc.player.getInventory().getNonEquipmentItems()) {
            if ("JUNGLE_KEY".equals(SimItemIds.skyblockId(stack))) return true;
        }
        return false;
    }

    private static void say(String text, ChatFormatting colour) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.gui.hud.getChat().addClientSystemMessage(Compat.PREFIX.get().append(Component.literal(text).withStyle(colour)));
    }
}
