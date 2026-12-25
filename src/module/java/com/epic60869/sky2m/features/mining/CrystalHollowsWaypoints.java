package com.epic60869.sky2m.features.mining;

import com.epic60869.sky2m.features.core.RepoPattern;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.FeatureConfigs;
import com.epic60869.sky2m.features.core.Sky2MAlerts;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.features.core.Sky2MWorldRender;
import com.epic60869.sky2m.features.misc.chat.PartyCommands;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;

/**
 * Crystal Hollows waypoints, following Skyblocker's CrystalsLocationsManager (LGPL-3.0), without its waypoint
 * sharing server (Skyblocker's WebSocket at ws.hysky.de needs a token its own API issues to Skyblocker clients, so
 * Sky2M doesn't use it; finds are shared through party chat instead):
 * <ul>
 *     <li>Walking into Mines of Divan, Jungle Temple, Goblin Queen's Den, ... marks it at your position.</li>
 *     <li>NPC and crystal messages (e.g. "[NPC] King Yolkar:") move the waypoint to where you are.</li>
 *     <li>Coordinates in chat ("Divan 512 100 488") become waypoints; without a place name you get a menu to pick one.</li>
 *     <li>Optionally, NPC and boss nametags (King Yolkar, Odawa, Corleone, ...) mark their place as soon as they load.</li>
 *     <li>Optionally, places you find yourself are posted once per lobby in party chat in the format above.</li>
 *     <li>/s2 crystalwaypoints add|share|remove|clear.</li>
 * </ul>
 * Waypoints are per lobby and cleared when you leave.
 */
public final class CrystalHollowsWaypoints {
    private static final String SPACER = "                                ";

    enum Place {
        UNKNOWN("Unknown", 0xFFFFFF, null),
        JUNGLE_TEMPLE("Jungle Temple", 0xAA00AA, "[NPC] Kalhuiki Door Guardian:"),
        MINES_OF_DIVAN("Mines of Divan", 0x55FF55, SPACER + "Jade Crystal"),
        GOBLIN_QUEENS_DEN("Goblin Queen's Den", 0xFFAA00, SPACER + "Amber Crystal"),
        LOST_PRECURSOR_CITY("Lost Precursor City", 0x55FFFF, SPACER + "Sapphire Crystal"),
        KHAZAD_DUM("Khazad-dûm", 0xFFFF55, SPACER + "Topaz Crystal"),
        FAIRY_GROTTO("Fairy Grotto", 0xFF55FF, null),
        DRAGONS_LAIR("Dragon's Lair", 0xFFAA00, "[NPC] Golden Dragon:"),
        CORLEONE("Corleone", 0xFFFFFF, null),
        KING_YOLKAR("King Yolkar", 0xFF5555, "[NPC] King Yolkar:"),
        ODAWA("Odawa", 0xFF55FF, "[NPC] Odawa:"),
        KEY_GUARDIAN("Key Guardian", 0xAAAAAA, null),
        XALX("Xalx", 0x55FF55, "[NPC] Xalx:");

        final String label;
        final int colour;
        final String linkedMessage;

        Place(String label, int colour, String linkedMessage) {
            this.label = label;
            this.colour = colour;
            this.linkedMessage = linkedMessage;
        }

        static Place of(String name) {
            for (Place p : values()) if (p.label.equalsIgnoreCase(name.trim())) return p;
            return null;
        }
    }

    /** Skyblocker's coordinate pattern: three numbers with optional x/y/z and separators. */
    private static final RepoPattern COORDS = RepoPattern.of("mining.CrystalHollowsWaypoints.COORDS", "\\Dx?(\\d{3})(?=[, ]),? ?y?(\\d{2,3})(?=[, ]),? ?z?(\\d{3})\\D?(?!\\d)");
    private static final Map<Place, BlockPos> ACTIVE = new LinkedHashMap<>();
    private static final java.util.Set<Place> VERIFIED = java.util.EnumSet.noneOf(Place.class);
    /** Places already posted in party chat this lobby, so each is shared at most once. */
    private static final java.util.Set<Place> SHARED = java.util.EnumSet.noneOf(Place.class);
    /** Nametag text -> the place that NPC or mob stands at. */
    private static final Map<String, Place> NAMETAGS = Map.of(
        "Kalhuiki Door Guardian", Place.JUNGLE_TEMPLE,
        "King Yolkar", Place.KING_YOLKAR,
        "Odawa", Place.ODAWA,
        "Xalx", Place.XALX,
        "Corleone", Place.CORLEONE,
        "Key Guardian", Place.KEY_GUARDIAN);
    private static int ticks;

    private CrystalHollowsWaypoints() {}

    /** The places known in this lobby (label, colour, position), for the Crystal Hollows map. */
    static void forEachPlace(PlaceConsumer each) {
        for (Map.Entry<Place, BlockPos> e : ACTIVE.entrySet()) each.accept(e.getKey().label, e.getKey().colour, e.getValue());
    }

    interface PlaceConsumer {
        void accept(String label, int colour, BlockPos pos);
    }

    private static FeatureConfigs.MiningFeatures config() {
        Sky2MConfig c = Sky2MConfig.current();
        return c == null ? null : c.mining.features;
    }

    private static boolean enabled() {
        FeatureConfigs.MiningFeatures c = config();
        return c != null && c.crystalWaypoints && Sky2MLocation.inCrystalHollows();
    }

    public static void init() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, mc) -> {
            ACTIVE.clear();
            VERIFIED.clear();
            SHARED.clear();
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (++ticks % 40 != 0 || !enabled() || mc.player == null) return;
            Place here = Place.of(Sky2MLocation.location());
            if (here != null && here != Place.UNKNOWN && !ACTIVE.containsKey(here)) found(here, mc.player.blockPosition());
            if (config().crystalWaypointsNametags) scanNametags(mc);
        });
        Sky2MChat.onChat(message -> onChat(message.text()));
        Sky2MWorldRender.register(collector -> {
            if (!enabled()) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            Vec3 eyes = mc.player.getEyePosition();
            BlockPos nearest = config().crystalWaypointsLine ? nearest(eyes) : null;
            BlockPos hovered = hovered(eyes, mc.player.getLookAngle());
            for (var entry : ACTIVE.entrySet()) {
                Place place = entry.getKey();
                BlockPos pos = entry.getValue();
                float[] rgb = {(place.colour >> 16 & 255) / 255f, (place.colour >> 8 & 255) / 255f, (place.colour & 255) / 255f};
                collector.submitFilledBoxWithBeaconBeam(pos, rgb, 0.5f, true);
                // A wide, see-through column on top of the thin beam, so it shows up from across the Hollows.
                boolean hover = pos.equals(hovered);
                collector.submitOutlinedBox(pos, rgb, hover ? 6f : 4f, true);
                if (pos.equals(nearest)) collector.submitLineFromCursor(Vec3.atCenterOf(pos), rgb, 1f, 3f);
                double distance = eyes.distanceTo(Vec3.atCenterOf(pos));
                // Labels grow with distance (like Diana waypoints), so far places stay readable.
                // The one under your crosshair grows, and shows its coordinates.
                float scale = labelScale(distance) * (hover ? HOVER_SCALE : 1f);
                Vec3 label = Vec3.atCenterOf(pos).add(0, 1.5 + scale * 0.3, 0);
                // A wide, see-through column so far waypoints show up from across the Hollows. It starts above the
                // name (so it doesn't wash the text out) and isn't drawn close by, where you can already see it.
                if (distance > COLUMN_DISTANCE) {
                    double bottom = label.y + scale * 0.5;
                    collector.submitFilledBox(new AABB(pos.getX() - 0.5, bottom, pos.getZ() - 0.5, pos.getX() + 1.5, Math.max(bottom + 1, 256), pos.getZ() + 1.5), rgb, hover ? 0.35f : 0.18f, true);
                }
                collector.submitText(Component.literal(place.label).withColor(place.colour), label, scale, true);
                collector.submitText(Component.literal(Math.round(distance) + "m").withStyle(ChatFormatting.YELLOW), label.add(0, -0.3 * scale, 0), scale * 0.8f, true);
                if (hover) collector.submitText(Component.literal(pos.getX() + ", " + pos.getY() + ", " + pos.getZ()).withStyle(ChatFormatting.GRAY), label.add(0, -0.55 * scale, 0), scale * 0.6f, true);
            }
        });
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> {
            for (String root : Compat.COMMAND_ROOTS) {
                dispatcher.register(ClientCommands.literal(root).then(ClientCommands.literal("crystalwaypoints")
                    .then(ClientCommands.literal("add")
                        .executes(c -> {
                            var p = Minecraft.getInstance().player;
                            if (p != null) Sky2MAlerts.chat(placeMenu(p.blockPosition()));
                            return 1;
                        })
                        .then(ClientCommands.argument("x", IntegerArgumentType.integer())
                            .then(ClientCommands.argument("y", IntegerArgumentType.integer())
                                .then(ClientCommands.argument("z", IntegerArgumentType.integer())
                                    .then(ClientCommands.argument("place", StringArgumentType.greedyString())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(labels(), b))
                                        .executes(c -> {
                                            Place place = Place.of(StringArgumentType.getString(c, "place"));
                                            if (place == null) return say("Unknown place.", ChatFormatting.RED);
                                            add(place, new BlockPos(IntegerArgumentType.getInteger(c, "x"), IntegerArgumentType.getInteger(c, "y"), IntegerArgumentType.getInteger(c, "z")));
                                            return say("Added " + place.label + ".", ChatFormatting.GREEN);
                                        }))))))
                    .then(ClientCommands.literal("share").then(ClientCommands.argument("place", StringArgumentType.greedyString())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(ACTIVE.keySet().stream().map(p -> p.label).toList(), b))
                        .executes(c -> {
                            Place place = Place.of(StringArgumentType.getString(c, "place"));
                            BlockPos pos = place == null ? null : ACTIVE.get(place);
                            if (pos == null) return say("No waypoint for that place.", ChatFormatting.RED);
                            var connection = Minecraft.getInstance().getConnection();
                            if (connection != null) connection.sendCommand("pc " + place.label + ": " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ());
                            return 1;
                        })))
                    .then(ClientCommands.literal("remove").then(ClientCommands.argument("place", StringArgumentType.greedyString())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(ACTIVE.keySet().stream().map(p -> p.label).toList(), b))
                        .executes(c -> {
                            Place place = Place.of(StringArgumentType.getString(c, "place"));
                            if (place == null || ACTIVE.remove(place) == null) return say("No waypoint for that place.", ChatFormatting.RED);
                            VERIFIED.remove(place);
                            return say("Removed " + place.label + ".", ChatFormatting.GREEN);
                        })))
                    .then(ClientCommands.literal("clear").executes(c -> {
                        ACTIVE.clear();
                        VERIFIED.clear();
                        return say("Cleared Crystal Hollows waypoints.", ChatFormatting.GREEN);
                    }))));
            }
        });
    }

    /** World text scale for a waypoint this far away: 2 close up, growing to 10 far off. */
    public static float labelScale(double distance) {
        return (float) Math.max(2, Math.min(10, distance / 12));
    }

    /** Closer than this (blocks), waypoints don't get the wide column. */
    static final double COLUMN_DISTANCE = 24;
    /** How much bigger the waypoint under your crosshair gets. */
    static final float HOVER_SCALE = 1.6f;
    /** How close (in degrees) your crosshair has to be to a waypoint or its name to count as on it. */
    static final double HOVER_DEGREES = 4;

    /** Degrees between where you look and the direction to a point. */
    public static double lookAngle(Vec3 eyes, Vec3 look, Vec3 target) {
        Vec3 to = target.subtract(eyes);
        double length = to.length() * look.length();
        if (length < 1e-6) return 0;
        return Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, to.dot(look) / length))));
    }

    /** The waypoint your crosshair is on (its block or its name), the closest one to the crosshair if several are. */
    private static BlockPos hovered(Vec3 eyes, Vec3 look) {
        BlockPos best = null;
        double bestAngle = HOVER_DEGREES;
        for (BlockPos pos : ACTIVE.values()) {
            Vec3 centre = Vec3.atCenterOf(pos);
            float scale = labelScale(eyes.distanceTo(centre));
            double angle = Math.min(lookAngle(eyes, look, centre), lookAngle(eyes, look, centre.add(0, 1.5 + scale * 0.3, 0)));
            if (angle < bestAngle) {
                bestAngle = angle;
                best = pos;
            }
        }
        return best;
    }

    private static BlockPos nearest(Vec3 from) {
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : ACTIVE.values()) {
            double d = from.distanceToSqr(Vec3.atCenterOf(pos));
            if (d < bestDistance) {
                bestDistance = d;
                best = pos;
            }
        }
        return best;
    }

    private static java.util.List<String> labels() {
        return java.util.Arrays.stream(Place.values()).map(p -> p.label).toList();
    }

    private static void add(Place place, BlockPos pos) {
        // A known place close to an "Unknown" marker replaces it.
        BlockPos unknown = ACTIVE.get(Place.UNKNOWN);
        if (place != Place.UNKNOWN && unknown != null && unknown.distSqr(pos) < 50 * 50) ACTIVE.remove(Place.UNKNOWN);
        ACTIVE.put(place, pos.immutable());
    }

    /** A place the Wishing Compass Solver worked out, by its waypoint name ("Mines of Divan", "Unknown"...). */
    static void addSolved(String label, BlockPos pos) {
        Place place = Place.of(label);
        add(place == null ? Place.UNKNOWN : place, pos);
    }

    /** A place you found yourself (not one read from chat): mark it and, if enabled, tell your party. */
    private static void found(Place place, BlockPos pos) {
        add(place, pos);
        FeatureConfigs.MiningFeatures c = config();
        if (c == null || !c.crystalWaypointsPartyShare || PartyCommands.members().isEmpty() || !SHARED.add(place)) return;
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) connection.sendCommand("pc " + place.label + ": " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ());
    }

    /**
     * NPC and boss nametags load from much further away than you'd walk into the place, so they find King Yolkar,
     * Corleone and the rest early. Each place is only taken from a nametag once.
     */
    private static void scanNametags(Minecraft mc) {
        if (mc.level == null) return;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (!(entity instanceof ArmorStand stand) || !stand.hasCustomName()) continue;
            String name = Sky2MLocation.strip(stand.getCustomName().getString());
            for (var entry : NAMETAGS.entrySet()) {
                Place place = entry.getValue();
                if (!name.contains(entry.getKey()) || ACTIVE.containsKey(place)) continue;
                BlockPos pos = stand.blockPosition();
                if (inHollows(pos)) found(place, pos);
            }
        }
    }

    private static boolean inHollows(BlockPos pos) {
        return pos.getX() >= 202 && pos.getX() <= 823 && pos.getZ() >= 202 && pos.getZ() <= 823 && pos.getY() >= 31 && pos.getY() <= 188;
    }

    private static void onChat(String text) {
        if (!enabled()) return;
        Minecraft mc = Minecraft.getInstance();
        // NPC/crystal messages mean you're standing at that place: move its waypoint here (once per lobby).
        if (mc.player != null) {
            for (Place place : Place.values()) {
                if (place.linkedMessage == null) continue;
                // Crystal lines are indented; compare them trimmed.
                boolean matches = place.linkedMessage.startsWith(SPACER)
                    ? text.trim().equals(place.linkedMessage.trim())
                    : text.startsWith(place.linkedMessage);
                if (matches && VERIFIED.add(place)) {
                    found(place, mc.player.blockPosition());
                }
            }
        }
        FeatureConfigs.MiningFeatures c = config();
        if (c == null || !c.crystalWaypointsFromChat || !text.contains(":") || text.startsWith("[S2M]")) return;
        String said = text.split(":", 2)[1];
        Matcher m = COORDS.matcher(said);
        if (!m.find()) return;
        BlockPos pos = new BlockPos(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)));
        if (!inHollows(pos)) return;
        String lower = said.toLowerCase(Locale.ROOT);
        for (Place place : Place.values()) {
            if (place == Place.UNKNOWN) continue;
            for (String word : place.label.toLowerCase(Locale.ROOT).split(" ")) {
                if (word.length() > 2 && lower.contains(word)) {
                    if (!ACTIVE.containsKey(place)) add(place, pos);
                    return;
                }
            }
        }
        Sky2MAlerts.chat(placeMenu(pos));
    }

    /** "What's at x y z?" with a clickable button per place, like Skyblocker's location menu. */
    private static Component placeMenu(BlockPos pos) {
        String coords = pos.getX() + " " + pos.getY() + " " + pos.getZ();
        MutableComponent text = Component.literal("Crystal Hollows waypoint at " + coords + ": ").withStyle(ChatFormatting.AQUA);
        for (Place place : Place.values()) {
            String command = "/s2 crystalwaypoints add " + coords + " " + place.label;
            text.append(Component.literal("[" + place.label + "] ").withStyle(style -> style.withColor(place.colour)
                .withClickEvent(new ClickEvent.RunCommand(command))
                .withHoverEvent(new HoverEvent.ShowText(Component.literal("Mark as " + place.label)))));
        }
        return text;
    }

    private static int say(String text, ChatFormatting colour) {
        Sky2MAlerts.chat(Component.literal(text).withStyle(colour));
        return 1;
    }
}
