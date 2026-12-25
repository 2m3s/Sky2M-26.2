package com.epic60869.sky2m.features.mining.extras;

import com.epic60869.sky2m.features.core.RepoPattern;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.core.Sky2MAlerts;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.core.Sky2MHuds;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.features.mining.dwarven.MiningEventsHud;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;

/**
 * Mining > Powder Tracker: the Mithril, Gemstone and Glacite powder you gained this session and per hour, read from
 * the sidebar's powder lines instead of chat, so every source counts. Only increases count (spending powder in the
 * Heart of the Mountain does not lower it). On top of that, like SkyHanni's Powder Tracker (hannibal002/SkyHanni,
 * LGPL-2.1): the treasure chests you lockpicked and per hour, what they gave (gemstones as Flawless-Fine-Flawed-Rough,
 * Robot Parts, Goblin Eggs, essence and the rest) and Enchanted Hard Stone compacted. Loot is only taken from inside a
 * chest's own reward message, so other indented chat lines (recipes and the like) never count. The clock only runs while powder or chests keep coming in: it pauses
 * after {@link #PAUSE_MS} without either.
 */
public final class PowderTrackerHud {
    /**
     * A powder line ("᠅ Mithril: 851,128", "- Mithril Powder: 851,128"): only padding symbols before the name, so event
     * and commission lines like "Tasty Mithril: 271" or "Royal Mines Mithril: 45%" never read as the powder balance.
     */
    private static final RepoPattern POWDER = RepoPattern.of("mining.extras.PowderTrackerHud.POWDER",
        "^[^\\p{L}\\p{N}]*(Mithril|Gemstone|Glacite)(?: Powder)?: ([\\d,]+)(?![\\d,/%.])");
    private static final RepoPattern PICKED = RepoPattern.of("mining.extras.PowderTrackerHud.PICKED", "^\\s*CHEST LOCKPICKED\\s*$");
    private static final RepoPattern COMPACTED = RepoPattern.of("mining.extras.PowderTrackerHud.COMPACTED", "^\\s*COMPACT! You found an Enchanted Hard Stone!\\s*$");
    /** A chest reward line: four spaces, an optional icon (gemstones have one), the item and an optional " x3". */
    private static final RepoPattern REWARD = RepoPattern.of("mining.extras.PowderTrackerHud.REWARD", "^ {4}(?:[^\\w\\s] )?([A-Za-z0-9][\\w ',-]*?)(?: x([\\d,]+))?\\s*$");
    private static final RepoPattern GEMSTONE = RepoPattern.of("mining.extras.PowderTrackerHud.GEMSTONE", "^(Rough|Flawed|Fine|Flawless) (\\w+) Gemstone$");
    private static final long PAUSE_MS = 60_000;
    /** Reward lines count for at most this long after "CHEST LOCKPICKED". */
    private static final long REWARD_WINDOW_MS = 3_000;
    /** The ▬ line that closes the chest's reward message. */
    private static final RepoPattern WRAPPER = RepoPattern.of("mining.extras.PowderTrackerHud.WRAPPER", "^▬{10,}$");
    /** The lines a chest's reward message is made of; anything else means it's over. */
    private static final RepoPattern INSIDE = RepoPattern.of("mining.extras.PowderTrackerHud.INSIDE",
        "^(?:\\s*|\\s*LOOT CHEST COLLECTED.*|\\s*REWARDS.*| {4}.+)$");
    /** With "Only When Grinding": the HUD hides this long after the last chest. */
    private static final long GRINDING_MS = 60_000;

    private enum Type {
        MITHRIL("Mithril", ChatFormatting.GREEN),
        GEMSTONE("Gemstone", ChatFormatting.LIGHT_PURPLE),
        GLACITE("Glacite", ChatFormatting.AQUA);

        final String label;
        final ChatFormatting colour;

        Type(String label, ChatFormatting colour) {
            this.label = label;
            this.colour = colour;
        }
    }

    /** Gemstone types in the order the HUD lists them, with Hypixel's colour. */
    private static final Map<String, ChatFormatting> GEMS = new LinkedHashMap<>();
    /** Robot Parts, for the "Robot Parts" total. */
    private static final List<String> ROBOT_PARTS = List.of("FTX 3070", "Electron Transmitter", "Robotron Reflector",
        "Superlite Motor", "Control Switch", "Synthetic Heart");
    /** Goblin Eggs, shown on one line in this order and colour. */
    private static final Map<String, ChatFormatting> EGGS = new LinkedHashMap<>();
    /** Every other reward the HUD knows, in its order and colour; unknown ones are listed after them in white. */
    private static final Map<String, ChatFormatting> ITEMS = new LinkedHashMap<>();

    static {
        GEMS.put("Ruby", ChatFormatting.RED);
        GEMS.put("Sapphire", ChatFormatting.AQUA);
        GEMS.put("Amber", ChatFormatting.GOLD);
        GEMS.put("Amethyst", ChatFormatting.DARK_PURPLE);
        GEMS.put("Jade", ChatFormatting.GREEN);
        GEMS.put("Topaz", ChatFormatting.YELLOW);
        EGGS.put("Blue Goblin Egg", ChatFormatting.DARK_AQUA);
        EGGS.put("Red Goblin Egg", ChatFormatting.RED);
        EGGS.put("Yellow Goblin Egg", ChatFormatting.YELLOW);
        EGGS.put("Green Goblin Egg", ChatFormatting.GREEN);
        EGGS.put("Goblin Egg", ChatFormatting.BLUE);
        for (String part : ROBOT_PARTS) ITEMS.put(part, ChatFormatting.BLUE);
        ITEMS.put("Diamond Essence", ChatFormatting.AQUA);
        ITEMS.put("Gold Essence", ChatFormatting.GOLD);
        ITEMS.put("Wishing Compass", ChatFormatting.GREEN);
        ITEMS.put("Sludge Juice", ChatFormatting.GREEN);
        ITEMS.put("Ascension Rope", ChatFormatting.BLUE);
        ITEMS.put("Treasurite", ChatFormatting.DARK_PURPLE);
        ITEMS.put("Jungle Heart", ChatFormatting.GOLD);
        ITEMS.put("Pickonimbus 2000", ChatFormatting.DARK_PURPLE);
        ITEMS.put("Yoggie", ChatFormatting.GREEN);
        ITEMS.put("Prehistoric Egg", ChatFormatting.WHITE);
        ITEMS.put("Oil Barrel", ChatFormatting.GREEN);
    }

    private static final long[] last = {-1, -1, -1};
    private static final long[] gained = new long[3];
    /** Chest loot this session by item name, in the order it first came. */
    private static final Map<String, Long> loot = new LinkedHashMap<>();
    private static long chests, hardStone;
    private static long activeMs, lastGain, lastTick, lastChest;
    /** True from "CHEST LOCKPICKED" to the end of that chest's reward message. */
    private static boolean inChest;
    private static int ticks;

    private PowderTrackerHud() {}

    private static MiningExtrasConfig.PowderTracker config() {
        Sky2MConfig c = Sky2MConfig.current();
        return c == null ? null : c.mining.powderTracker;
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            long now = System.currentTimeMillis();
            long delta = lastTick == 0 ? 0 : Math.min(1_000L, now - lastTick);
            lastTick = now;
            MiningExtrasConfig.PowderTracker c = config();
            if (c == null || !c.enabled || mc.player == null || !Sky2MLocation.inMiningIsland()) {
                if (mc.player == null || !Sky2MLocation.onSkyblock()) java.util.Arrays.fill(last, -1);
                return;
            }
            if (lastGain > 0 && now - lastGain < PAUSE_MS) activeMs += delta;
            if (++ticks % 10 == 0) read(now);
        });
        Sky2MChat.onChat(message -> onChat(message.text()));
        Sky2MLocation.onAreaChange(area -> java.util.Arrays.fill(last, -1));
        Sky2MHuds.setting("powder_tracker", () -> config() != null && config().enabled);
        Sky2MHuds.register("powder_tracker", "Powder Tracker", PowderTrackerHud::visible, PowderTrackerHud::lines,
            List.of(line(Type.MITHRIL, 12_480, 31_200), line(Type.GEMSTONE, 8_315, 20_800),
                count("Chests", ChatFormatting.LIGHT_PURPLE, 42, 310L),
                gemLine("Ruby", 0, 2, 15, 30),
                Component.literal("Robot Parts: ").withStyle(ChatFormatting.BLUE).append(Component.literal("6").withStyle(ChatFormatting.WHITE))),
            8, 200);
    }

    private static boolean visible() {
        MiningExtrasConfig.PowderTracker c = config();
        if (c == null || !c.enabled || !Sky2MLocation.inMiningIsland()) return false;
        return !c.onlyWhenGrinding || (lastChest > 0 && System.currentTimeMillis() - lastChest < GRINDING_MS);
    }

    private static void onChat(String text) {
        MiningExtrasConfig.PowderTracker c = config();
        if (c == null || !c.enabled || !Sky2MLocation.inMiningIsland()) return;
        long now = System.currentTimeMillis();
        if (PICKED.matcher(text).matches()) {
            chests++;
            lastChest = now;
            lastGain = now;
            inChest = true;
            return;
        }
        if (COMPACTED.matcher(text).matches()) {
            hardStone++;
            lastGain = now;
            return;
        }
        if (!inChest) return;
        if (now - lastChest > REWARD_WINDOW_MS || !insideChest(text)) {
            inChest = false;
            return;
        }
        Map.Entry<String, Long> reward = reward(text);
        if (reward == null) return;
        loot.merge(reward.getKey(), reward.getValue(), Long::sum);
        lastGain = now;
    }

    /** Whether a chat line can still be part of a chest's reward message (not its closing ▬ line). Public for the game test. */
    public static boolean insideChest(String line) {
        return !WRAPPER.matcher(line).matches() && INSIDE.matcher(line).matches();
    }

    /**
     * The item and amount of a treasure chest reward line ("    Treasurite x2", "    ❂ Rough Ruby Gemstone x12"), or
     * null for anything else. Powder lines are left out: the sidebar already counts them. Public for the game test.
     */
    public static Map.Entry<String, Long> reward(String line) {
        Matcher m = REWARD.matcher(line);
        if (!m.matches()) return null;
        String name = m.group(1).trim();
        if (name.isEmpty() || name.endsWith(" Powder")) return null;
        long amount = 1;
        if (m.group(2) != null) {
            try {
                amount = Long.parseLong(m.group(2).replace(",", ""));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return new AbstractMap.SimpleImmutableEntry<>(name, amount);
    }

    /**
     * Rough-equivalent gemstones written as {Flawless, Fine, Flawed, Rough}: 1 Flawed = 80 Rough, 1 Fine = 80 Flawed,
     * 1 Flawless = 80 Fine. Public for the game test.
     */
    public static long[] convertGems(long rough) {
        long flawless = rough / 512_000;
        rough %= 512_000;
        long fine = rough / 6_400;
        rough %= 6_400;
        long flawed = rough / 80;
        return new long[]{flawless, fine, flawed, rough % 80};
    }

    /** The powder the sidebar and tab list show now, {Mithril, Gemstone, Glacite}; -1 where none is shown. */
    public static long[] shownPowder() {
        List<String> all = new ArrayList<>(Sky2MLocation.scoreboard());
        all.addAll(Sky2MLocation.teamLines());
        long[] seen = {-1, -1, -1};
        for (String line : all) {
            Matcher m = POWDER.matcher(line);
            while (m.find()) {
                Type type = switch (m.group(1)) {
                    case "Mithril" -> Type.MITHRIL;
                    case "Gemstone" -> Type.GEMSTONE;
                    default -> Type.GLACITE;
                };
                try {
                    if (seen[type.ordinal()] < 0) seen[type.ordinal()] = Long.parseLong(m.group(2).replace(",", ""));
                } catch (NumberFormatException ignored) {}
            }
        }
        return seen;
    }

    private static void read(long now) {
        long[] seen = shownPowder();
        for (Type type : Type.values()) {
            int i = type.ordinal();
            if (seen[i] < 0) continue;
            if (last[i] >= 0 && seen[i] > last[i]) {
                gained[i] += seen[i] - last[i];
                lastGain = now;
            }
            last[i] = seen[i];
        }
    }

    private static long rate(double amount) {
        double hours = activeMs / 3_600_000.0;
        return hours < 1.0 / 3600 ? 0 : Math.round(amount / hours);
    }

    private static Component line(Type type, long amount, long perHour) {
        MiningExtrasConfig.PowderTracker c = config();
        var out = Component.literal(type.label + ": ").withStyle(type.colour)
            .append(Component.literal(String.format(Locale.US, "%,d", amount)).withStyle(ChatFormatting.WHITE));
        if (c == null || c.perHour) {
            out.append(Component.literal(String.format(Locale.US, " (%,d/h)", perHour)).withStyle(ChatFormatting.GRAY));
        }
        return out;
    }

    /** "Chests: 42 (310/h)"; perHour null leaves the rate out. */
    private static Component count(String label, ChatFormatting colour, long amount, Long perHour) {
        MiningExtrasConfig.PowderTracker c = config();
        var out = Component.literal(label + ": ").withStyle(colour)
            .append(Component.literal(String.format(Locale.US, "%,d", amount)).withStyle(ChatFormatting.WHITE));
        if (perHour != null && (c == null || c.perHour)) {
            out.append(Component.literal(String.format(Locale.US, " (%,d/h)", perHour)).withStyle(ChatFormatting.GRAY));
        }
        return out;
    }

    /** "Ruby: 0-2-15-30" (Flawless-Fine-Flawed-Rough). */
    private static Component gemLine(String gem, long flawless, long fine, long flawed, long rough) {
        return Component.literal(gem + ": ").withStyle(GEMS.getOrDefault(gem, ChatFormatting.WHITE))
            .append(Component.literal(String.valueOf(flawless)).withStyle(ChatFormatting.DARK_PURPLE))
            .append(Component.literal("-").withStyle(ChatFormatting.GRAY))
            .append(Component.literal(String.valueOf(fine)).withStyle(ChatFormatting.BLUE))
            .append(Component.literal("-").withStyle(ChatFormatting.GRAY))
            .append(Component.literal(String.valueOf(flawed)).withStyle(ChatFormatting.GREEN))
            .append(Component.literal("-").withStyle(ChatFormatting.GRAY))
            .append(Component.literal(String.valueOf(rough)).withStyle(ChatFormatting.WHITE));
    }

    private static List<Component> lines() {
        MiningExtrasConfig.PowderTracker c = config();
        List<Component> out = new ArrayList<>();
        out.add(Component.literal("Powder Tracker").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        if (c == null) return out;
        String event = MiningEventsHud.here();
        if (c.showDoublePowder && "2x Powder".equals(event)) {
            long left = MiningEventsHud.hereLeftMs() / 1000;
            out.add(Component.literal("2x Powder: ").withStyle(ChatFormatting.AQUA)
                .append(Component.literal("Active!").withStyle(ChatFormatting.GREEN))
                .append(Component.literal(left > 0 ? " (" + com.epic60869.sky2m.features.core.Sky2MTime.seconds(left) + ")" : "").withStyle(ChatFormatting.GRAY)));
        }
        int before = out.size();
        for (Type type : Type.values()) {
            long amount = gained[type.ordinal()];
            if (amount == 0 && c.onlyGained) continue;
            out.add(line(type, amount, rate(amount)));
        }
        if (c.showChests && chests > 0) out.add(count("Chests", ChatFormatting.LIGHT_PURPLE, chests, rate(chests)));
        if (c.showChests && hardStone > 0) out.add(count("Hard Stone Compacted", ChatFormatting.WHITE, hardStone, rate(hardStone)));
        if (c.showLoot) addLoot(out);
        if (out.size() == before) out.add(Component.literal("Nothing gained yet").withStyle(ChatFormatting.GRAY));
        else if (activeMs > 0) {
            out.add(com.epic60869.sky2m.features.core.Sky2MTime.line("Uptime", activeMs,
                lastGain <= 0 || System.currentTimeMillis() - lastGain >= PAUSE_MS));
        }
        return out;
    }

    private static void addLoot(List<Component> out) {
        Map<String, Long> roughByGem = new LinkedHashMap<>();
        Map<String, Long> rest = new LinkedHashMap<>();
        for (Map.Entry<String, Long> e : loot.entrySet()) {
            Matcher m = GEMSTONE.matcher(e.getKey());
            if (m.matches()) {
                long each = switch (m.group(1)) {
                    case "Flawed" -> 80;
                    case "Fine" -> 6_400;
                    case "Flawless" -> 512_000;
                    default -> 1;
                };
                roughByGem.merge(m.group(2), each * e.getValue(), Long::sum);
            } else {
                rest.put(e.getKey(), e.getValue());
            }
        }
        for (String gem : GEMS.keySet()) {
            Long rough = roughByGem.remove(gem);
            if (rough == null) continue;
            long[] g = convertGems(rough);
            out.add(gemLine(gem, g[0], g[1], g[2], g[3]));
        }
        for (Map.Entry<String, Long> e : roughByGem.entrySet()) {
            long[] g = convertGems(e.getValue());
            out.add(gemLine(e.getKey(), g[0], g[1], g[2], g[3]));
        }

        boolean anyEgg = false;
        MutableComponent eggs = Component.empty();
        for (Map.Entry<String, ChatFormatting> egg : EGGS.entrySet()) {
            long n = rest.getOrDefault(egg.getKey(), 0L);
            anyEgg |= n > 0;
            if (!eggs.getSiblings().isEmpty()) eggs.append(Component.literal("-").withStyle(ChatFormatting.GRAY));
            eggs.append(Component.literal(String.valueOf(n)).withStyle(egg.getValue()));
            rest.remove(egg.getKey());
        }
        if (anyEgg) out.add(Component.literal("Goblin Eggs: ").withStyle(ChatFormatting.BLUE).append(eggs));

        long parts = 0;
        for (String part : ROBOT_PARTS) parts += rest.getOrDefault(part, 0L);
        for (Map.Entry<String, ChatFormatting> item : ITEMS.entrySet()) {
            Long n = rest.remove(item.getKey());
            if (n != null) out.add(count(item.getKey(), item.getValue(), n, null));
            if (parts > 0 && item.getKey().equals(ROBOT_PARTS.get(ROBOT_PARTS.size() - 1))) {
                out.add(count("Robot Parts", ChatFormatting.BLUE, parts, null));
            }
        }
        for (Map.Entry<String, Long> e : rest.entrySet()) out.add(count(e.getKey(), ChatFormatting.WHITE, e.getValue(), null));
    }

    /** The powder (0 Mithril, 1 Gemstone, 2 Glacite) last read from the sidebar, or -1. */
    public static long current(int type) {
        return type < 0 || type > 2 ? -1 : last[type];
    }

    /** Powder per hour gained this session of a type (0 Mithril, 1 Gemstone, 2 Glacite), or 0 until there is enough data. */
    public static double perHour(int type) {
        if (type < 0 || type > 2) return 0;
        double hours = activeMs / 3_600_000.0;
        return hours < 1.0 / 60 ? 0 : gained[type] / hours;
    }

    /** The Reset button. */
    public static void reset() {
        java.util.Arrays.fill(gained, 0);
        loot.clear();
        chests = 0;
        hardStone = 0;
        inChest = false;
        lastChest = 0;
        activeMs = 0;
        lastGain = 0;
        Sky2MAlerts.chat(Component.literal("Powder Tracker reset.").withStyle(ChatFormatting.YELLOW));
    }
}
