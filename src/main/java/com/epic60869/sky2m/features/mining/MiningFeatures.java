package com.epic60869.sky2m.features.mining;

import com.epic60869.sky2m.features.core.RepoTable;

import com.epic60869.sky2m.features.core.RepoPattern;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.FeatureConfigs;
import com.epic60869.sky2m.features.core.Sky2MAlerts;
import com.epic60869.sky2m.features.core.Sky2MHuds;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import java.util.regex.Matcher;

/** Crystal Hollows map, Mines of Divan tools alert and mineshaft timer. */
public final class MiningFeatures {
    private static final List<Supplier<Map<BlockPos, Component>>> MAP_MARKER_SOURCES = new CopyOnWriteArrayList<>();

    /** Adds a source of map-only markers. Return an empty map when the source is inactive. */
    public static void registerCrystalHollowsMapMarkers(Supplier<Map<BlockPos, Component>> source) {
        MAP_MARKER_SOURCES.add(source);
    }

    static Map<BlockPos, Component> crystalHollowsMapMarkers() {
        Map<BlockPos, Component> markers = new LinkedHashMap<>();
        for (var source : MAP_MARKER_SOURCES) markers.putAll(source.get());
        return markers;
    }
    private static final Set<String> DIVAN_TOOLS = RepoTable.set("mining.MiningFeatures.DIVAN_TOOLS", Set.of("Scavenged Diamond Axe", "Scavenged Golden Hammer", "Scavenged Emerald Hammer", "Scavenged Lapis Sword"));
    private static final Set<String> STRUCTURES = RepoTable.set("mining.MiningFeatures.STRUCTURES", Set.of("Mines of Divan", "Lost Precursor City", "Jungle Temple", "Goblin Queen's Den", "Khazad-dûm", "Fairy Grotto", "Dragon's Lair", "Crystal Nucleus"));
    // Cold pattern from SkyHanni's repo (MIT). Freezing happens at -100 cold.
    private static final RepoPattern COLD = RepoPattern.of("mining.MiningFeatures.COLD", "Cold: (?<cold>-?\\d+)❄");

    // Crystal Hollows playable area in world coordinates.
    private static final double MIN = 202, MAX = 824;
    private static final int MAP_SIZE = 150;

    private static final Map<String, double[]> FOUND_STRUCTURES = new LinkedHashMap<>();
    private static final Deque<long[]> COLD_SAMPLES = new ArrayDeque<>();
    private static boolean divanAlerted;
    private static long mineshaftEntered;
    private static int cold;
    private static int ticks;

    private MiningFeatures() {}

    private static FeatureConfigs.MiningFeatures config() {
        Sky2MConfig c = Sky2MConfig.current();
        return c == null ? null : c.mining.features;
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (++ticks % 10 == 0) tick(mc);
        });
        Sky2MLocation.onAreaChange(area -> {
            if (area.equals("Crystal Hollows")) {
                FOUND_STRUCTURES.clear(); // every visit is a new lobby
                divanAlerted = false;
            }
            if (area.equals("Mineshaft")) {
                mineshaftEntered = System.currentTimeMillis();
                COLD_SAMPLES.clear();
            } else {
                mineshaftEntered = 0;
            }
        });

        Sky2MHuds.registerCustom("ch_map", "Crystal Hollows Map",
            () -> config() != null && config().crystalHollowsMap,
            new CrystalHollowsMap(), 8, 480);
        com.epic60869.sky2m.features.core.Sky2MHuds.setting("mineshaft", () -> config() != null && config().mineshaftTimer);
        Sky2MHuds.register("mineshaft", "Mineshaft Timer",
            () -> config() != null && config().mineshaftTimer && mineshaftEntered > 0,
            MiningFeatures::mineshaftLines,
            List.of(kv("Mineshaft: ", "3:12"), kv("Cold: ", "-24❄"), kv("Freeze in: ", "~5:40")),
            150, 480);
    }

    private static Component kv(String key, String value) {
        return Component.literal(key).withStyle(ChatFormatting.GRAY).append(Component.literal(value).withStyle(ChatFormatting.AQUA));
    }

    private static void tick(Minecraft mc) {
        if (mc.player == null) return;
        FeatureConfigs.MiningFeatures config = config();
        if (config == null) return;

        if (Sky2MLocation.inCrystalHollows()) {
            String location = Sky2MLocation.location();
            if (STRUCTURES.contains(location) && !FOUND_STRUCTURES.containsKey(location)) {
                FOUND_STRUCTURES.put(location, new double[]{mc.player.getX(), mc.player.getZ()});
            }
            // Once per set: putting the tools away (storage, Ender Chest) re-arms it for the next four.
            boolean allTools = config.divanToolsAlert && hasAllDivanTools(mc);
            if (!allTools) divanAlerted = false;
            if (allTools && !divanAlerted) {
                divanAlerted = true;
                Sky2MAlerts.title(Component.literal("ALL 4 TOOLS!").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD),
                    Component.literal("Place them for the Jade Crystal").withStyle(ChatFormatting.WHITE));
            }
        }

        if (mineshaftEntered > 0) {
            String coldValue = null;
            for (String line : Sky2MLocation.scoreboard()) {
                Matcher m = COLD.matcher(line);
                if (m.find()) coldValue = m.group("cold");
            }
            if (coldValue != null) {
                cold = Integer.parseInt(coldValue);
                COLD_SAMPLES.addLast(new long[]{System.currentTimeMillis(), cold});
                while (COLD_SAMPLES.size() > 1 && System.currentTimeMillis() - COLD_SAMPLES.peekFirst()[0] > 60_000) COLD_SAMPLES.removeFirst();
            }
        }
    }

    private static boolean hasAllDivanTools(Minecraft mc) {
        int found = 0;
        for (String tool : DIVAN_TOOLS) {
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack stack = mc.player.getInventory().getItem(i);
                if (!stack.isEmpty() && com.epic60869.sky2m.custom.util.Compat.realName(stack).getString().contains(tool)) {
                    found++;
                    break;
                }
            }
        }
        return found == DIVAN_TOOLS.size();
    }

    private static List<Component> mineshaftLines() {
        long seconds = (System.currentTimeMillis() - mineshaftEntered) / 1000;
        String freeze = "-";
        if (COLD_SAMPLES.size() >= 2) {
            long[] first = COLD_SAMPLES.peekFirst();
            long[] last = COLD_SAMPLES.peekLast();
            double perSecond = (first[1] - last[1]) / Math.max(1.0, (last[0] - first[0]) / 1000.0); // cold goes negative
            if (perSecond > 0) {
                long left = (long) ((100 + cold) / perSecond);
                freeze = "~" + com.epic60869.sky2m.features.core.Sky2MTime.seconds(left);
            }
        }
        return List.of(
            com.epic60869.sky2m.features.core.Sky2MTime.line("Mineshaft", seconds * 1000, false),
            kv("Cold: ", cold + "❄"),
            kv("Freeze in: ", freeze));
    }

    /** Which way to turn to face a place dx/dz blocks away, as one of eight arrows (up = straight ahead). */
    public static String mapArrow(double dx, double dz, float yaw) {
        double bearing = Math.toDegrees(Math.atan2(-dx, dz)); // Minecraft yaw of the direction to the place
        double relative = ((bearing - yaw) % 360 + 540) % 360 - 180;
        String[] arrows = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};
        return arrows[Math.floorMod(Math.round(relative / 45.0), 8)];
    }

    /**
     * Top-down Crystal Hollows map: the four zones, the nucleus, you, and every structure and NPC found this lobby: the
     * ones you walked into, plus what the Crystal Hollows waypoints know (Wishing Compass, chat coordinates, NPCs).
     */
    private static final class CrystalHollowsMap implements Sky2MHuds.CustomHud {
        private static final int LIST_MAX = 8, LINE = 10;
        /** The markers drawn this frame (Sky2M Personal can hide some), for the place list under the map. */
        private static final List<Marker> SHOWN = new java.util.ArrayList<>();
        /** Label boxes placed this frame, so names don't print over each other. */
        private static final List<int[]> PLACED = new java.util.ArrayList<>();
        private static int listLines;

        @Override
        public int width() { return MAP_SIZE; }

        @Override
        public int height() {
            return MAP_SIZE + (listOn() && listLines > 0 ? 2 + listLines * LINE : 0);
        }

        private static boolean listOn() {
            return config() != null && config().crystalHollowsMapList;
        }

        @Override
        public boolean visible() {
            return Sky2MLocation.inCrystalHollows();
        }

        @Override
        public void render(GuiGraphicsExtractor g, boolean preview) {
            int half = MAP_SIZE / 2;
            // Dark, muted zones so the markers and their names stand out on top.
            g.fill(-1, -1, MAP_SIZE + 1, MAP_SIZE + 1, 0xE0000000);
            g.fill(0, 0, half, half, 0xD0173D1A);            // Jungle (north-west)
            g.fill(half, 0, MAP_SIZE, half, 0xD0003A33);     // Mithril Deposits (north-east)
            g.fill(0, half, half, MAP_SIZE, 0xD05A2400);     // Goblin Holdout (south-west)
            g.fill(half, half, MAP_SIZE, MAP_SIZE, 0xD0281656); // Precursor Remnants (south-east)
            int nucleus = MAP_SIZE / 11;
            g.fill(half - nucleus, half - nucleus, half + nucleus, half + nucleus, 0xD0665610);
            var font = Minecraft.getInstance().font;
            zoneName(g, font, "Jungle", 2, half - 7);
            zoneName(g, font, "Mithril", MAP_SIZE - 2 - (int) (font.width("Mithril") * 0.6f), half - 7);
            zoneName(g, font, "Goblin", 2, half + 2);
            zoneName(g, font, "Precursor", MAP_SIZE - 2 - (int) (font.width("Precursor") * 0.6f), half + 2);

            SHOWN.clear();
            PLACED.clear();
            PLACED.add(new int[]{0, 0, font.width("Crystal Hollows") + 4, 11}); // the title
            for (Marker m : markers(font)) marker(g, font, m.name(), m.worldX(), m.worldZ(), m.colour());

            var player = Minecraft.getInstance().player;
            if (player != null && (!preview || Sky2MLocation.inCrystalHollows())) {
                int colour = player.getY() < 64 ? 0xFFFF5555 : 0xFFFFFFFF; // red when down in the Magma Fields
                playerArrow(g, toMap(player.getX()), toMap(player.getZ()), player.getYRot(), colour);
            }
            g.text(font, "Crystal Hollows", 2, 2, 0xFFFFFFFF, true);
            if (listOn()) placeList(g, font, player, preview);
        }

        private static void zoneName(GuiGraphicsExtractor g, net.minecraft.client.gui.Font font, String name, int x, int y) {
            g.pose().pushMatrix();
            g.pose().translate(x, y);
            g.pose().scale(0.6f, 0.6f);
            g.text(font, name, 0, 0, 0x80FFFFFF, false);
            g.pose().popMatrix();
        }

        /** You, as an arrow pointing the way you face (like the dungeon map's heads). */
        private static void playerArrow(GuiGraphicsExtractor g, int x, int z, float yaw, int colour) {
            g.pose().pushMatrix();
            g.pose().translate(x, z);
            g.pose().rotate((float) Math.toRadians(yaw + 180f));
            // Outline, then the arrow: rows getting wider from the tip (pointing up) to the base.
            for (int pass = 0; pass < 2; pass++) {
                int c = pass == 0 ? 0xFF000000 : colour;
                int grow = pass == 0 ? 1 : 0;
                for (int row = 0; row < 7; row++) {
                    int w = row / 2 + 1;
                    int y = row - 4;
                    g.fill(-w - grow, y - grow, w + grow, y + 1 + grow, c);
                }
            }
            g.pose().popMatrix();
        }

        /** The places drawn on the map, nearest first, with how far and which way they are. */
        private static void placeList(GuiGraphicsExtractor g, net.minecraft.client.gui.Font font, net.minecraft.world.entity.player.Player player, boolean preview) {
            List<Marker> places = new java.util.ArrayList<>(SHOWN);
            if (places.isEmpty() && preview) {
                places.add(new Marker("Mines of Divan", 340, 340, 0xFF55FF55));
                places.add(new Marker("Jungle Temple", 300, 420, 0xFFAA00AA));
            }
            double px = player == null ? 513 : player.getX(), pz = player == null ? 513 : player.getZ();
            float yaw = player == null ? 0 : player.getYRot();
            places.sort(java.util.Comparator.comparingDouble(m -> Math.hypot(m.worldX() - px, m.worldZ() - pz)));
            listLines = Math.min(LIST_MAX, places.size());
            int y = MAP_SIZE + 2;
            if (listLines > 0) g.fill(-1, MAP_SIZE + 1, MAP_SIZE + 1, MAP_SIZE + 2 + listLines * LINE, 0xA0000000);
            for (int i = 0; i < listLines; i++) {
                Marker m = places.get(i);
                double dx = m.worldX() - px, dz = m.worldZ() - pz;
                String right = Math.round(Math.hypot(dx, dz)) + "m " + mapArrow(dx, dz, yaw);
                int rightWidth = font.width(right);
                String name = font.plainSubstrByWidth(m.name(), MAP_SIZE - rightWidth - 8);
                g.text(font, name, 2, y + 1, m.colour(), true);
                g.text(font, right, MAP_SIZE - 2 - rightWidth, y + 1, 0xFFFFFF55, true);
                y += LINE;
            }
        }


        /** A place on the map. */
        private record Marker(String name, double worldX, double worldZ, int colour) {}

        /** A marker's name laid out and measured once, as the map draws every frame. */
        private record Label(net.minecraft.util.FormattedCharSequence text, int width) {}

        private static final Map<String, Label> LABELS = new java.util.HashMap<>();

        private static List<Marker> markers = List.of();
        private static long markersTick = Long.MIN_VALUE;

        /** The markers, gathered once a game tick (the map draws every frame): add-on markers first, then waypoints, then structures. */
        private static List<Marker> markers(net.minecraft.client.gui.Font font) {
            var level = Minecraft.getInstance().level;
            long tick = level == null ? 0 : level.getGameTime();
            if (tick == markersTick) return markers;
            markersTick = tick;
            List<Marker> out = new java.util.ArrayList<>();
            java.util.Set<String> drawn = new java.util.HashSet<>();
            crystalHollowsMapMarkers().forEach((pos, text) -> {
                String label = text.getString();
                var colour = text.getStyle().getColor();
                out.add(new Marker(label, pos.getX(), pos.getZ(), colour == null ? 0xFFFFFFFF : 0xFF000000 | colour.getValue()));
                drawn.add(label);
            });
            CrystalHollowsWaypoints.forEachPlace((label, colour, pos) -> {
                if (drawn.add(label)) out.add(new Marker(label, pos.getX(), pos.getZ(), 0xFF000000 | colour));
            });
            for (var entry : FOUND_STRUCTURES.entrySet()) {
                if (drawn.add(entry.getKey())) out.add(new Marker(entry.getKey(), entry.getValue()[0], entry.getValue()[1], 0xFFFFFFFF));
            }
            markers = out;
            return out;
        }

        /**
         * A dot with its name beside it, on whichever side keeps the name inside the map. Keep this signature: Sky2M
         * Personal's HollowsMapMarkerMixin hooks it by name and arguments to hide markers.
         */
        private static void marker(GuiGraphicsExtractor g, net.minecraft.client.gui.Font font, String label, double worldX, double worldZ, int colour) {
            int x = toMap(worldX);
            int z = toMap(worldZ);
            g.fill(x - 3, z - 3, x + 3, z + 3, 0xFF000000);
            g.fill(x - 2, z - 2, x + 2, z + 2, colour);
            SHOWN.add(new Marker(label, worldX, worldZ, colour));
            if (LABELS.size() > 256) LABELS.clear();
            Label text = LABELS.computeIfAbsent(label, l -> new Label(net.minecraft.network.chat.Component.literal(l).getVisualOrderText(), font.width(l)));
            float scale = 0.75f;
            int width = Math.round(text.width() * scale) + 2;
            int height = 8;
            int tx = x + 4 + width > MAP_SIZE ? x - 4 - width : x + 4;
            int tz = Math.max(0, Math.min(MAP_SIZE - height, z - height / 2));
            // Move the name down (then up) past names already drawn, so close places stay readable.
            int base = tz;
            for (int step : new int[]{1, -1, 2, -2, 3, -3}) {
                if (!overlaps(tx, tz, width, height)) break;
                tz = Math.max(0, Math.min(MAP_SIZE - height, base + step * height));
            }
            PLACED.add(new int[]{tx, tz, tx + width, tz + height});
            g.fill(tx, tz, tx + width, tz + height, 0xC0000000);
            g.pose().pushMatrix();
            g.pose().translate(tx + 1, tz + 1);
            g.pose().scale(scale, scale);
            g.text(font, text.text(), 0, 0, colour, false);
            g.pose().popMatrix();
        }

        private static boolean overlaps(int x, int y, int w, int h) {
            for (int[] r : PLACED) if (x < r[2] && x + w > r[0] && y < r[3] && y + h > r[1]) return true;
            return false;
        }

        private static int toMap(double coordinate) {
            double t = (coordinate - MIN) / (MAX - MIN);
            return (int) Math.round(Math.max(0, Math.min(1, t)) * MAP_SIZE);
        }
    }
}
