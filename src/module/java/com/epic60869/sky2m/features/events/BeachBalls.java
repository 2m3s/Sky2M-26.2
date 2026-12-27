package com.epic60869.sky2m.features.events;

import com.epic60869.sky2m.custom.util.ChromaColours;
import com.epic60869.sky2m.features.combat.extra.CombatExtras;
import com.epic60869.sky2m.features.core.RepoPattern;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.core.Sky2MHuds;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.features.core.Sky2MWorldRender;
import com.epic60869.sky2m.features.helditem.HeldItemTransforms;
import com.epic60869.sky2m.sb.utils.render.primitive.PrimitiveCollector;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Year of the Seal Beach Balls, ported from SkyHanni's BeachBallCatchHelper and BeachBallTracker
 * (https://github.com/hannibal002/SkyHanni, features/event/yearoftheseal/, LGPL-2.1): a line along the path a thrown
 * Bouncy Beach Ball took and where it is heading, the spot under it where you catch it with a bounce counter, and a
 * tracker of the balls used and the Fishy Treats they earned.
 */
public final class BeachBalls {
    private static final String HUD = "events_beach_ball_tracker";
    private static final String TRACKER_KEY = "beachBallTracker";
    /** Texture hash of the normal Bouncy Beach Ball skull (SkyHanni-REPO Skulls.json, NORMAL_BEACH_BALL). */
    private static final String NORMAL_BALL_HASH = "2adf9d71367cd6e505fb48caaa5acdcdff2a09f66c488daf04d045ee0bf528e1";
    private static final Set<String> BALL_ITEMS = Set.of("BOUNCY_BEACH_BALL", "GIANT_BOUNCY_BEACH_BALL");
    private static final float[] DEFAULT_LINE = {1f, 0f, 196 / 255f};
    private static final long ACTIVE_GAP_MS = 5 * 60_000L;

    private static final RepoPattern NORMAL_RESULT = RepoPattern.of("events.BeachBalls.NORMAL_RESULT",
        ".*You kept the Bouncy Beach Ball in the air for \\d+ bounces and earned (?<treats>\\d+) Fishy Treat.*");
    private static final RepoPattern GIANT_RESULT = RepoPattern.of("events.BeachBalls.GIANT_RESULT",
        ".*The Giant Bouncy Beach Ball was kept in the air for \\d+ bounces and \\d+ unique players have participated, rewarding you with (?<treats>\\d+) extra Fishy Treats.*");
    private static final RepoPattern START = RepoPattern.of("events.BeachBalls.START",
        ".*BOUNCE BONANZA(?: EX)?! Keep the (?:Giant )?Bouncy Beach Ball in the air .*");

    private static final Map<Integer, Predictor> predictors = new HashMap<>();
    private static long lastActivity;
    private static int ticks;

    private BeachBalls() {}

    private static EventsConfig.YearOfTheSeal config() {
        EventsConfig c = EventsFeatures.config();
        return c == null ? null : c.yearOfTheSeal;
    }

    private static boolean inHub() {
        return Sky2MLocation.onSkyblock() && Sky2MLocation.areaIs("Hub");
    }

    static void init() {
        Sky2MChat.onChat(message -> onChat(message.text().trim()));
        ClientTickEvents.END_CLIENT_TICK.register(BeachBalls::tick);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, mc) -> predictors.clear());
        Sky2MWorldRender.register(BeachBalls::render);
        Sky2MHuds.register(HUD, "Beach Ball Tracker", () -> {
            EventsConfig.YearOfTheSeal c = config();
            if (c == null || !c.tracker || !inHub()) return false;
            return holdingBall() || System.currentTimeMillis() - lastActivity < c.hideAfterInactivity * 60_000L;
        }, BeachBalls::trackerLines, List.of(
            Component.literal("Beach Ball Tracker").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
            Component.literal("12x ").withStyle(ChatFormatting.YELLOW).append(Component.literal("Beach Balls").withStyle(ChatFormatting.WHITE)),
            Component.literal("140 ").withStyle(ChatFormatting.YELLOW).append(Component.literal("Fishy Treats").withStyle(ChatFormatting.LIGHT_PURPLE)),
            Component.literal("11.7 ").withStyle(ChatFormatting.YELLOW).append(Component.literal("Treats per Ball").withStyle(ChatFormatting.GRAY)),
            Component.literal("420 ").withStyle(ChatFormatting.YELLOW).append(Component.literal("Treats per Hour").withStyle(ChatFormatting.GRAY))), 10, 170);
        Sky2MHuds.setSettingsSearch(HUD, "Beach Ball Tracker");
        Sky2MHuds.setting(HUD, () -> config() != null && config().tracker);
    }

    // ------------------------------------------------------------------------------------------------ tracker

    static void onChat(String text) {
        EventsConfig.YearOfTheSeal c = config();
        if (c == null || !c.tracker) return;
        if (START.matcher(text).matches()) {
            markActivity();
            return;
        }
        Matcher normal = NORMAL_RESULT.matcher(text);
        Matcher giant = GIANT_RESULT.matcher(text);
        boolean isNormal = normal.matches();
        if (!isNormal && !giant.matches()) return;
        long treats = parse((isNormal ? normal : giant).group("treats"));
        markActivity();
        add(isNormal ? "normal" : "giant", 1);
        add("treats", treats);
        EventsFeatures.save();
    }

    private static void markActivity() {
        long now = System.currentTimeMillis();
        if (lastActivity > 0 && now - lastActivity < ACTIVE_GAP_MS) add("activeMs", now - lastActivity);
        lastActivity = now;
    }

    private static boolean holdingBall() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return false;
        String id = HeldItemTransforms.itemId(mc.player.getMainHandItem());
        return id != null && BALL_ITEMS.contains(id);
    }

    public static List<Component> trackerLines() {
        long normal = count("normal"), giant = count("giant"), treats = count("treats"), activeMs = count("activeMs");
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal("Beach Ball Tracker").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        if (normal > 0) lines.add(line(EventsFeatures.grouped(normal) + "x ", "Beach Balls", ChatFormatting.WHITE));
        if (giant > 0) lines.add(line(EventsFeatures.grouped(giant) + "x ", "Giant Beach Balls", ChatFormatting.WHITE));
        lines.add(line(EventsFeatures.grouped(treats) + " ", "Fishy Treats", ChatFormatting.LIGHT_PURPLE));
        if (normal + giant > 0) {
            lines.add(line(String.format(Locale.US, "%.1f ", treats / (double) (normal + giant)), "Treats per Ball", ChatFormatting.GRAY));
        }
        if (activeMs > 0) {
            lines.add(line(EventsFeatures.grouped(Math.round(treats / (activeMs / 3_600_000.0))) + " ", "Treats per Hour", ChatFormatting.GRAY));
        }
        return lines;
    }

    private static Component line(String value, String label, ChatFormatting colour) {
        return Component.literal(value).withStyle(ChatFormatting.YELLOW).append(Component.literal(label).withStyle(colour));
    }

    static void resetTracker() {
        EventsFeatures.remove(TRACKER_KEY);
        EventsFeatures.save();
        lastActivity = 0;
        EventsFeatures.say(Component.literal("Reset the Beach Ball Tracker.").withStyle(ChatFormatting.GREEN));
    }

    private static void add(String key, long amount) {
        EventsFeatures.object(TRACKER_KEY).addProperty(key, count(key) + amount);
    }

    private static long count(String key) {
        JsonElement e = EventsFeatures.object(TRACKER_KEY).get(key);
        try {
            return e == null ? 0 : e.getAsLong();
        } catch (Exception ex) {
            return 0;
        }
    }

    private static long parse(String number) {
        try {
            return Long.parseLong(number.replace(",", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // ------------------------------------------------------------------------------------------------ catch helper

    private static void tick(Minecraft mc) {
        EventsConfig.YearOfTheSeal c = config();
        if (c == null || !c.beachBallLine || mc.level == null || mc.player == null || !inHub()) {
            predictors.clear();
            return;
        }
        Vec3 player = mc.player.position();
        long now = System.currentTimeMillis();
        predictors.entrySet().removeIf(entry -> {
            Entity e = mc.level.getEntity(entry.getKey());
            if (e == null || e.isRemoved()) return true;
            entry.getValue().newData(e.position(), player, now);
            return false;
        });
        // A ball's skull is set a moment after it spawns, so new stands are looked at a few times a second.
        if (++ticks % 4 != 0) return;
        for (Entity e : mc.level.getEntities((Entity) null, mc.player.getBoundingBox().inflate(40), x -> x instanceof ArmorStand)) {
            if (predictors.containsKey(e.getId())) continue;
            if (NORMAL_BALL_HASH.equals(CombatExtras.headHash((ArmorStand) e))) {
                predictors.put(e.getId(), new Predictor(e.position(), player, now));
            }
        }
    }

    private static void render(PrimitiveCollector collector) {
        EventsConfig.YearOfTheSeal c = config();
        Minecraft mc = Minecraft.getInstance();
        if (c == null || !c.beachBallLine || predictors.isEmpty() || mc.level == null || mc.player == null) return;
        float[] colour = ChromaColours.rgb(c.lineColour, DEFAULT_LINE);
        float[] darker = {colour[0] * 0.7f, colour[1] * 0.7f, colour[2] * 0.7f};
        float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
        Vec3 player = mc.player.getPosition(partial).add(0, 1, 0);
        for (Map.Entry<Integer, Predictor> entry : predictors.entrySet()) {
            Predictor p = entry.getValue();
            if (p.prePath.size() >= 2) collector.submitLinesFromPoints(p.prePath.toArray(Vec3[]::new), darker, 1f, 4f, false);
            if (p.predictedPath.size() >= 2) collector.submitLinesFromPoints(p.predictedPath.toArray(Vec3[]::new), colour, 1f, 4f, false);
            if (!c.landingSpot) continue;
            Entity ball = mc.level.getEntity(entry.getKey());
            if (ball == null) continue;
            Vec3 at = ball.getPosition(partial);
            Vec3 spot = new Vec3(at.x, player.y, at.z);
            double distance = spot.distanceTo(player);
            float[] rgb = distance < 0.3 ? new float[]{0f, 1f, 0f} : distance < 0.9 ? new float[]{1f, 0.78f, 0f} : new float[]{1f, 0f, 0f};
            collector.submitFilledBox(new AABB(spot.x - 0.3, spot.y - 0.3, spot.z - 0.3, spot.x + 0.3, spot.y + 0.3, spot.z + 0.3), rgb, 0.4f, false);
            collector.submitText(Component.literal(bounceText(p.bounces)), spot.add(0, 0.7, 0), true);
        }
    }

    /** "12 - GOOD!" in the colour of how well the ball is going, like the end-of-game rating. */
    public static String bounceText(int bounces) {
        String colour, quality;
        if (bounces <= 1) { colour = "§c"; quality = null; }
        else if (bounces <= 5) { colour = "§f"; quality = "DECENT"; }
        else if (bounces <= 15) { colour = "§a"; quality = "GOOD"; }
        else if (bounces <= 25) { colour = "§5"; quality = "AMAZING"; }
        else if (bounces <= 39) { colour = "§6"; quality = "IMPRESSIVE"; }
        else { colour = "§d"; quality = "INSANE"; }
        return colour + "§l" + bounces + (quality == null ? "" : " §8- " + colour + "§l" + quality + "!");
    }

    /**
     * Follows one ball: the path since it last left your head, and where it will come back down to that height, from
     * three parabolas fitted to its last positions (SkyHanni's SmallPoly, AveragePoly and SpreadPoly), weighted 1:2:1.
     */
    static final class Predictor {
        private final List<Vec3> data = new ArrayList<>();
        private int startIndex;
        private double minY;
        List<Vec3> predictedPath = List.of();
        List<Vec3> prePath = List.of();
        private int updated;
        private Vec3 lastPosition;
        private boolean positive = true;
        private long lastChange;
        int bounces;

        Predictor(Vec3 start, Vec3 player, long now) {
            lastPosition = start;
            newData(start, player, now);
        }

        void newData(Vec3 position, Vec3 player, long now) {
            updateDirection(position, now);
            data.add(position);
            if (position.distanceTo(player) < 2.1) {
                startIndex = data.size() - 1;
                minY = position.y;
            }
            prePath = List.copyOf(data.subList(startIndex, data.size() - 1));
            predictedPath = predictedPath.isEmpty() ? predictedPath : predictedPath.subList(1, predictedPath.size());
            // The path is refitted every 4 ticks so it doesn't flicker.
            if (++updated < 4) return;
            predictedPath = predict();
            updated = 0;
        }

        /** The landing point of the current prediction, or null. */
        Vec3 landing() {
            return predictedPath.isEmpty() ? null : predictedPath.get(predictedPath.size() - 1);
        }

        private void updateDirection(Vec3 position, long now) {
            if (lastPosition.distanceTo(position) < 0.3) return;
            if (now - lastChange < 800) return;
            boolean up = position.y - lastPosition.y > 0;
            if (up && !positive) {
                bounces++;
                lastChange = now;
            }
            positive = up;
            lastPosition = position;
        }

        private List<Vec3> predict() {
            int last = data.size() - 1;
            int present = last - startIndex;
            List<List<Vec3>> paths = new ArrayList<>();
            List<Integer> weights = new ArrayList<>();
            for (Model model : Model.values()) {
                if (model.minimum > present) continue;
                List<Vec3> path = model.predict(data, startIndex, last, minY);
                double y = path.get(path.size() - 1).y;
                if (!(minY - 1 < y && y < minY + 1)) continue;
                paths.add(path);
                weights.add(model.weight);
            }
            if (paths.isEmpty()) return List.of(data.get(last));
            double x = 0, z = 0, total = 0;
            for (int i = 0; i < paths.size(); i++) {
                Vec3 end = paths.get(i).get(paths.get(i).size() - 1);
                x += end.x * weights.get(i);
                z += end.z * weights.get(i);
                total += weights.get(i);
            }
            x /= total;
            z /= total;
            List<Vec3> best = paths.get(0);
            double bestDistance = Double.MAX_VALUE;
            for (List<Vec3> path : paths) {
                Vec3 end = path.get(path.size() - 1);
                double d = (end.x - x) * (end.x - x) + (end.z - z) * (end.z - z);
                if (d < bestDistance) {
                    bestDistance = d;
                    best = path;
                }
            }
            return best;
        }
    }

    /** SkyHanni's three parabola fits: which ticks they fit through, whether they smooth y, and how much they count. */
    private enum Model {
        SMALL(3, 1, false), AVERAGE(7, 2, true), SPREAD(5, 1, true);

        final int minimum, weight;
        final boolean smooth;

        Model(int minimum, int weight, boolean smooth) {
            this.minimum = minimum;
            this.weight = weight;
            this.smooth = smooth;
        }

        List<Vec3> predict(List<Vec3> given, int start, int current, double minY) {
            int t1, t2, t3;
            switch (this) {
                case SMALL -> { t1 = current; t2 = current - 1; t3 = current - 2; }
                case AVERAGE -> { t1 = current - 1; t2 = current - 3; t3 = current - 5; }
                default -> { t1 = current - 1; t2 = (current - start) / 2 + start; t3 = start + 1; }
            }
            double y1 = y(given, t1), y2 = y(given, t2), y3 = y(given, t3);
            double a = ((y3 - y1) * (t2 - t1) + (y2 - y1) * (t1 - t3))
                / ((double) (t3 * t3 - t1 * t1) * (t2 - t1) + (double) (t2 * t2 - t1 * t1) * (t1 - t3));
            double b = ((y2 - y1) - a * (t2 * t2 - t1 * t1)) / (t2 - t1);
            double c = y1 - b * t1 - a * t1 * t1;
            double dx, dz;
            if (this == AVERAGE) {
                dx = (given.get(current).x - given.get(current - 3).x) / 3;
                dz = (given.get(current).z - given.get(current - 3).z) / 3;
            } else {
                dx = given.get(current).x - given.get(current - 1).x;
                dz = given.get(current).z - given.get(current - 1).z;
            }
            List<Vec3> path = new ArrayList<>();
            Vec3 previous = given.get(t1);
            path.add(previous);
            for (int t = current + 1; t <= current + 300; t++) {
                double y = a * t * t + b * t + c;
                previous = new Vec3(previous.x + dx, y, previous.z + dz);
                path.add(previous);
                if (!(y > minY)) break;
            }
            return path;
        }

        private double y(List<Vec3> given, int t) {
            if (!smooth) return given.get(t).y;
            return (given.get(t - 1).y + given.get(t).y + given.get(t + 1).y) / 3;
        }
    }

    // ------------------------------------------------------------------------------------------------ tests

    /** Feeds a ball's positions (one per tick) through the predictor: its predicted landing point and bounce count. */
    public static Object[] testPredict(List<Vec3> positions, Vec3 player) {
        Predictor p = new Predictor(positions.get(0), player, 0);
        for (int i = 1; i < positions.size(); i++) p.newData(positions.get(i), player, i * 50L);
        return new Object[]{p.landing(), p.bounces};
    }

    public static JsonObject testTracker() {
        return EventsFeatures.object(TRACKER_KEY);
    }
}
