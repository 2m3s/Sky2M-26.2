package com.epic60869.sky2m.features.mining.extras;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.core.RepoPattern;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

import java.text.NumberFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;

/**
 * Mining > Powder Chests' chat options, like SkyHanni's Powder Mining filter and Actual Gemstone Powder: the treasure
 * chest reward message (between its two ▬ lines) is held back, then shown with only the powder (and rare loot), or
 * squashed into one line. That line gives the powder you really got next to what the message says: Hypixel writes the
 * base amount, while 2x Powder, HOTM, Sky Mall and pet bonuses are added on top. The real amount is read from the tab
 * list's powder, which goes up just before or after the message, rather than rebuilt from every bonus.
 */
public final class PowderChestChat {
    private static final RepoPattern WRAPPER = RepoPattern.of("mining.extras.PowderChestChat.WRAPPER", "^▬{64}$");
    private static final RepoPattern INSIDE = RepoPattern.of("mining.extras.PowderChestChat.INSIDE",
        "^(?:\\s*|\\s*CHEST LOCKPICKED.*|\\s*LOOT CHEST COLLECTED.*|\\s*REWARDS.*| {4}.+)$");
    private static final RepoPattern REWARD = RepoPattern.of("mining.extras.PowderChestChat.REWARD", "^ {4}\\S.*$");
    private static final RepoPattern POWDER = RepoPattern.of("mining.extras.PowderChestChat.POWDER",
        "^ {4}(Mithril|Gemstone|Glacite) Powder(?: x([\\d,]+))?\\s*$");
    private static final RepoPattern RARE = RepoPattern.of("mining.extras.PowderChestChat.RARE",
        "^ {4}(?:\\S )?(?:Flawless \\w+ Gemstone|Pickonimbus 2000|Prehistoric Egg|Blue Goblin Egg)(?: x[\\d,]+)?\\s*$");
    private static final String[] NAMES = {"Mithril", "Gemstone", "Glacite"};
    private static final ChatFormatting[] COLOURS = {ChatFormatting.DARK_GREEN, ChatFormatting.LIGHT_PURPLE, ChatFormatting.AQUA};
    /** A block that never closes is let through after this; a summary waits this long for the tab list to catch up. */
    private static final long BLOCK_MS = 2_000, WAIT_MS = 3_000;
    /** Tab list powder that went up this long before the message still counts for it. */
    private static final long EARLY_MS = 1_500;

    private record Gain(long at, int type, long amount) {}

    /** A chest's message, waiting for the tab list to show its real powder. */
    private static final class Chest {
        final long closedAt = System.currentTimeMillis();
        final long[] base = new long[3];
        final List<Component> loot = new ArrayList<>();
        final List<String> rare = new ArrayList<>();
    }

    private static final List<Component> block = new ArrayList<>();
    private static boolean inBlock;
    private static long blockStart;
    private static final Deque<Chest> waiting = new ArrayDeque<>();
    private static final Deque<Gain> gains = new ArrayDeque<>();
    private static final long[] last = {-1, -1, -1};
    private static int ticks;

    private PowderChestChat() {}

    private static MiningExtrasConfig.PowderChests config() {
        Sky2MConfig c = Sky2MConfig.current();
        return c == null ? null : c.mining.powderChests;
    }

    /** True while this handles the chest reward message, so Chat > Spam Filters leaves it alone. */
    public static boolean active() {
        MiningExtrasConfig.PowderChests c = config();
        return c != null && (c.hideLoot || c.compact) && Sky2MLocation.inMiningIsland();
    }

    public static void init() {
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> overlay || allow(message));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> tick(mc));
    }

    private static boolean allow(Component message) {
        if (!active()) {
            if (inBlock) flush();
            return true;
        }
        String raw = Sky2MLocation.strip(message.getString());
        if (WRAPPER.matcher(raw.trim()).matches()) {
            block.add(message);
            if (!inBlock) {
                inBlock = true;
                blockStart = System.currentTimeMillis();
            } else {
                inBlock = false;
                close();
            }
            return false;
        }
        if (!inBlock) return true;
        if (INSIDE.matcher(raw).matches()) {
            block.add(message);
            return false;
        }
        // Something else came in the middle: let the held lines out as they were.
        flush();
        return true;
    }

    /** The reward block is complete: show what's kept now, or wait for the real powder for the compact line. */
    private static void close() {
        MiningExtrasConfig.PowderChests c = config();
        List<Component> lines = new ArrayList<>(block);
        block.clear();
        if (c == null) return;
        Chest chest = new Chest();
        List<Component> kept = new ArrayList<>();
        for (Component line : lines) {
            String raw = Sky2MLocation.strip(line.getString());
            Matcher powder = POWDER.matcher(raw);
            if (powder.matches()) {
                chest.base[index(powder.group(1))] += amount(powder.group(2));
                kept.add(line);
            } else if (REWARD.matcher(raw).matches()) {
                chest.loot.add(line);
                if (c.keepRare && RARE.matcher(raw).matches()) {
                    chest.rare.add(raw.trim());
                    kept.add(line);
                } else if (!c.hideLoot) kept.add(line);
            } else if (!raw.isBlank()) kept.add(line);
        }
        if (c.compact) waiting.add(chest);
        else kept.forEach(PowderChestChat::show);
    }

    /** Lets held lines out unchanged. */
    private static void flush() {
        inBlock = false;
        List<Component> lines = new ArrayList<>(block);
        block.clear();
        lines.forEach(PowderChestChat::show);
    }

    private static void tick(Minecraft mc) {
        long now = System.currentTimeMillis();
        if (inBlock && now - blockStart > BLOCK_MS) flush();
        if (mc.player == null || !Sky2MLocation.inMiningIsland()) {
            java.util.Arrays.fill(last, -1);
            gains.clear();
            while (!waiting.isEmpty()) post(waiting.poll(), false);
            return;
        }
        if (++ticks % 5 == 0) {
            long[] shown = PowderTrackerHud.shownPowder();
            for (int i = 0; i < 3; i++) {
                if (shown[i] < 0) continue;
                if (last[i] >= 0 && shown[i] > last[i]) gains.add(new Gain(now, i, shown[i] - last[i]));
                last[i] = shown[i];
            }
            while (!gains.isEmpty() && now - gains.peek().at() > 15_000) gains.poll();
        }
        Chest chest = waiting.peek();
        if (chest == null) return;
        boolean ready = true;
        for (int i = 0; i < 3; i++) {
            // Not read from the tab list yet counts as not caught up: wait (up to WAIT_MS) rather than show no real amount.
            if (chest.base[i] > 0 && (last[i] < 0 || gained(chest, i, false) < chest.base[i])) ready = false;
        }
        if (ready || now - chest.closedAt > WAIT_MS) post(waiting.poll(), true);
    }

    /** Tab list powder of {@code type} gained around this chest's message; {@code take} uses it up for the next chest. */
    private static long gained(Chest chest, int type, boolean take) {
        long sum = 0;
        var it = gains.iterator();
        while (it.hasNext()) {
            Gain g = it.next();
            if (g.type() != type || g.at() < chest.closedAt - EARLY_MS) continue;
            sum += g.amount();
            if (take) it.remove();
        }
        return sum;
    }

    private static void post(Chest chest, boolean measure) {
        MutableComponent line = Component.empty();
        boolean first = true;
        for (int i = 0; i < 3; i++) {
            if (chest.base[i] <= 0) continue;
            long real = measure && last[i] >= 0 ? gained(chest, i, true) : 0;
            if (!first) line.append(Component.literal(" | ").withStyle(ChatFormatting.DARK_GRAY));
            first = false;
            line.append(Component.literal(NAMES[i] + " Powder ").withStyle(COLOURS[i]))
                .append(Component.literal("x" + format(chest.base[i])).withStyle(ChatFormatting.DARK_GRAY));
            // Only a real amount at least the base one is believable: less means the tab list hadn't caught up.
            if (real >= chest.base[i]) {
                line.append(Component.literal(" (").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(format(real)).withStyle(COLOURS[i]))
                    .append(Component.literal(")").withStyle(ChatFormatting.GRAY));
            }
        }
        for (String rare : chest.rare) {
            if (!first) line.append(Component.literal(" | ").withStyle(ChatFormatting.DARK_GRAY));
            first = false;
            line.append(Component.literal(rare).withStyle(ChatFormatting.DARK_PURPLE));
        }
        // A chest with no powder and nothing rare shows no line at all.
        if (first) return;
        MutableComponent hover = Component.literal("Chest loot").withStyle(ChatFormatting.GOLD);
        for (Component loot : chest.loot) hover.append(Component.literal("\n")).append(loot);
        hover.append(Component.literal("\n\nIn brackets: the powder you really got,\nwith every bonus, from your tab list.").withStyle(ChatFormatting.DARK_GRAY));
        show(line.withStyle(style -> style.withHoverEvent(new HoverEvent.ShowText(hover))));
    }

    private static void show(Component line) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) mc.gui.hud.getChat().addClientSystemMessage(line);
    }

    private static int index(String name) {
        return switch (name) {
            case "Mithril" -> 0;
            case "Gemstone" -> 1;
            default -> 2;
        };
    }

    private static long amount(String text) {
        if (text == null) return 1;
        try {
            return Long.parseLong(text.replace(",", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static String format(long n) {
        return NumberFormat.getIntegerInstance(Locale.US).format(n);
    }

    /** The compact line's powder part for a message's lines, for the game test (no tab list: base amounts only). */
    public static String summaryForTest(List<String> lines, boolean hideLoot, boolean keepRare) {
        StringBuilder out = new StringBuilder();
        long[] base = new long[3];
        List<String> shown = new ArrayList<>();
        for (String raw : lines) {
            Matcher powder = POWDER.matcher(raw);
            if (powder.matches()) base[index(powder.group(1))] += amount(powder.group(2));
            else if (REWARD.matcher(raw).matches() && ((keepRare && RARE.matcher(raw).matches()) || !hideLoot)) shown.add(raw.trim());
        }
        for (int i = 0; i < 3; i++) if (base[i] > 0) out.append(NAMES[i]).append(' ').append(base[i]).append(';');
        for (String s : shown) out.append(s).append(';');
        return out.toString();
    }
}
