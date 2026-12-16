package com.epic60869.sky2m.features.mining.extras;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.core.RepoPattern;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import com.epic60869.sky2m.mixin.chat.Sky2MChatComponentAccessor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

import com.google.gson.Gson;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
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
 * base amount, while 2x Powder, HOTM, the drill, Sky Mall, the Scatha pet and attribute shards are added on top.
 * <p>
 * SkyHanni adds those bonuses up from your HOTM, pet and shard levels. Sky2M doesn't track all of those, so it learns
 * the steady part (HOTM, drill, pet, shards) from the tab list instead: a chest that opened on its own is checked
 * against how much the tab list's powder went up, and the middle of the last few of those is kept per powder type.
 * 2x Powder and Sky Mall's +15% come and go, so they're divided out of what was learned and applied as they are now.
 * The line is posted straight away with the amount that gives; until a chest has been measured only 2x Powder and Sky
 * Mall are counted.
 */
public final class PowderChestChat {
    private static final RepoPattern WRAPPER = RepoPattern.of("mining.extras.PowderChestChat.WRAPPER", "^▬{64}$");
    private static final RepoPattern INSIDE = RepoPattern.of("mining.extras.PowderChestChat.INSIDE",
        "^(?:\\s*|\\s*CHEST LOCKPICKED.*|\\s*LOOT CHEST COLLECTED.*|\\s*REWARDS.*| {4}.+)$");
    /** A chest's own heading: blocks without one (mining events, raffles) are left as Hypixel sent them. */
    private static final RepoPattern CHEST = RepoPattern.of("mining.extras.PowderChestChat.CHEST",
        "^\\s*(?:CHEST LOCKPICKED|LOOT CHEST COLLECTED).*$");
    private static final RepoPattern REWARD = RepoPattern.of("mining.extras.PowderChestChat.REWARD", "^ {4}\\S.*$");
    private static final RepoPattern POWDER = RepoPattern.of("mining.extras.PowderChestChat.POWDER",
        "^ {4}(Mithril|Gemstone|Glacite) Powder(?: x([\\d,]+))?\\s*$");
    private static final RepoPattern RARE = RepoPattern.of("mining.extras.PowderChestChat.RARE",
        "^ {4}(?:\\S )?(?:Flawless \\w+ Gemstone|Pickonimbus 2000|Prehistoric Egg|Blue Goblin Egg)(?: x[\\d,]+)?\\s*$");
    private static final String[] NAMES = {"Mithril", "Gemstone", "Glacite"};
    private static final ChatFormatting[] COLOURS = {ChatFormatting.DARK_GREEN, ChatFormatting.LIGHT_PURPLE, ChatFormatting.AQUA};
    /** A block that never closes is let through after this; the tab list is watched this long after a chest. */
    private static final long BLOCK_MS = 2_000, WAIT_MS = 3_000;
    /** Tab list powder that went up this long before the message still counts for it. */
    private static final long EARLY_MS = 1_500;
    /** A chest is only measured when no other chest opened this close to it. */
    private static final long ALONE_MS = 4_000;
    private static final RepoPattern SKY_MALL = RepoPattern.of("mining.extras.PowderChestChat.SKY_MALL", "^New buff: (.+)$");
    private static final RepoPattern SKY_MALL_POWDER = RepoPattern.of("mining.extras.PowderChestChat.SKY_MALL_POWDER",
        "^Gain \\+(\\d+)% more Powder while mining\\.?$");

    private record Gain(long at, int type, long amount) {}

    /** A chest's message, kept a few seconds to learn the multiplier from the tab list. */
    private static final class Chest {
        final long closedAt = System.currentTimeMillis();
        final long[] base = new long[3];
        final List<Component> loot = new ArrayList<>();
        /** Rare loot as Hypixel coloured it in the reward message (a Common Prehistoric Egg is white). */
        final List<Component> rare = new ArrayList<>();
        /** 2x Powder times Sky Mall when it opened, divided out of what it teaches. */
        double passing = 1;
    }

    private static final List<Component> block = new ArrayList<>();
    private static boolean inBlock;
    /** The ▬ line just let into chat, in case the next line is a chest heading. */
    private static Component lastWrapper;
    private static long blockStart;
    private static final Deque<Chest> waiting = new ArrayDeque<>();
    /** Multipliers measured per powder type (2x Powder and Sky Mall taken out), newest last. */
    @SuppressWarnings("unchecked")
    private static final Deque<Double>[] samples = new Deque[]{new ArrayDeque<Double>(), new ArrayDeque<Double>(), new ArrayDeque<Double>()};
    private static final int SAMPLES = 5;
    /** Sky Mall's powder bonus right now (0.15), 0 for another buff or while unknown. */
    private static double skyMall;
    /** When Sky Mall's buff was last announced; it changes every SkyBlock day (20 minutes). */
    private static long skyMallAt;
    private static final long SKY_MALL_MS = 20 * 60_000;
    /** The learned multipliers and Sky Mall's buff are kept here, so a relaunch doesn't start from scratch. */
    private static Path file;
    private static final Gson GSON = new Gson();

    private record Saved(double[][] samples, double skyMall, long skyMallAt, double[] hotm) {}
    /**
     * Each powder's steady bonus as the Heart of the Mountain item in /hotm states it ("Gemstone Powder: 98,814" then
     * "(+29% more powder)"), as a multiplier with Sky Mall taken out, or 0 until /hotm has been opened. Saved, so it's
     * known straight after a relaunch. Used before anything learned from the tab list.
     */
    private static final double[] hotm = new double[3];
    private static final RepoPattern HOTM_POWDER = RepoPattern.of("mining.extras.PowderChestChat.HOTM_POWDER", "^(Mithril|Gemstone|Glacite) Powder: [\\d,]+$");
    private static final RepoPattern HOTM_MORE = RepoPattern.of("mining.extras.PowderChestChat.HOTM_MORE", "^\\(\\+(\\d+(?:\\.\\d+)?)% more powder\\)$");
    private static long lastHotmRead;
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

    public static void init(Path configDir) {
        file = configDir.resolve("sky2m").resolve("powder_multipliers.json");
        load();
        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> overlay || allow(message));
        com.epic60869.sky2m.features.core.Sky2MChat.onChat(message -> {
            Matcher buff = SKY_MALL.matcher(message.text().trim());
            if (!buff.matches()) return;
            Matcher powder = SKY_MALL_POWDER.matcher(buff.group(1).trim());
            skyMall = powder.matches() ? Integer.parseInt(powder.group(1)) / 100.0 : 0;
            skyMallAt = System.currentTimeMillis();
            save();
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> tick(mc));
    }

    private static boolean allow(Component message) {
        if (!active()) {
            lastWrapper = null;
            if (inBlock) flush();
            return true;
        }
        String raw = Sky2MLocation.strip(message.getString());
        boolean wrapper = WRAPPER.matcher(raw.trim()).matches();
        if (!inBlock) {
            // Other ▬ blocks (mining events, bestiary) go through untouched, so the other chat features still see them.
            if (wrapper) {
                lastWrapper = message;
                return true;
            }
            Component opener = lastWrapper;
            lastWrapper = null;
            if (opener == null || !CHEST.matcher(raw).matches()) return true;
            removeRecentBorder();
            block.add(opener);
            block.add(message);
            inBlock = true;
            blockStart = System.currentTimeMillis();
            return false;
        }
        if (wrapper) {
            block.add(message);
            inBlock = false;
            close();
            return false;
        }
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
        if (!isChest(lines)) {
            // A mining event or other ▬ block, not a chest: show it unchanged.
            lines.forEach(PowderChestChat::show);
            return;
        }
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
                    chest.rare.add(rareName(line, raw.trim()));
                    kept.add(line);
                } else if (!c.hideLoot) kept.add(line);
            } else if (!raw.isBlank()) kept.add(line);
        }
        chest.passing = passing();
        waiting.add(chest);
        if (c.compact) post(chest);
        else kept.forEach(PowderChestChat::show);
    }

    /**
     * A rare reward's name in the colour Hypixel gave it in the reward message (its rarity), from the first part of the
     * line with letters in it; dark purple only when the line has no colour at all. Public for the game test.
     */
    public static Component rareName(Component line, String name) {
        net.minecraft.network.chat.TextColor[] colour = {null};
        line.visit((style, text) -> {
            if (text.chars().anyMatch(Character::isLetterOrDigit)) {
                colour[0] = style.getColor();
                return java.util.Optional.of(Boolean.TRUE);
            }
            return java.util.Optional.empty();
        }, net.minecraft.network.chat.Style.EMPTY);
        MutableComponent out = Component.literal(name);
        return colour[0] != null ? out.withStyle(s -> s.withColor(colour[0])) : out.withStyle(ChatFormatting.DARK_PURPLE);
    }

    /** Takes the ▬ line that opened a chest message back out of the chat (it was let in before the heading came). */
    public static void removeRecentBorder() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui == null || mc.gui.hud == null) return;
        Sky2MChatComponentAccessor chat = (Sky2MChatComponentAccessor) mc.gui.hud.getChat();
        List<GuiMessage> all = chat.sky2m$allMessages();
        if (all.isEmpty()) return;
        GuiMessage line = all.get(0);
        if (mc.gui.hud.getGuiTicks() - line.addedTime() > 10) return;
        if (!WRAPPER.matcher(Sky2MLocation.strip(line.content().getString()).trim()).matches()) return;
        all.remove(0);
        chat.sky2m$refreshTrimmedMessages();
    }

    /** Whether a held ▬ block is a treasure chest's loot message. Public for the game test. */
    public static boolean isChest(List<Component> lines) {
        for (Component line : lines) {
            if (CHEST.matcher(Sky2MLocation.strip(line.getString())).matches()) return true;
        }
        return false;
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
        if (now - lastHotmRead > 500) {
            lastHotmRead = now;
            readHotm(mc);
        }
        if (inBlock && now - blockStart > BLOCK_MS) flush();
        if (mc.player == null || !Sky2MLocation.inMiningIsland()) {
            java.util.Arrays.fill(last, -1);
            gains.clear();
            waiting.clear();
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
        // Learn from chests once the tab list has had time to catch up; only one opened on its own says anything.
        while (!waiting.isEmpty() && now - waiting.peek().closedAt > WAIT_MS) {
            Chest chest = waiting.poll();
            boolean alone = chest.closedAt - previous >= ALONE_MS
                && waiting.stream().noneMatch(o -> o.closedAt - chest.closedAt < ALONE_MS);
            for (int i = 0; i < 3; i++) {
                if (chest.base[i] <= 0 || last[i] < 0) continue;
                long real = gained(chest, i, true);
                double ratio = real / (double) chest.base[i] / chest.passing;
                // Bonuses only add, and never more than a few times over: anything else is a mixed-up reading.
                if (alone && ratio >= 1 && ratio <= 6) {
                    samples[i].add(ratio);
                    while (samples[i].size() > SAMPLES) samples[i].poll();
                    save();
                }
            }
            previous = chest.closedAt;
        }
    }

    /** When the chest before this one closed, to skip measuring chests opened right after another. */
    private static long previous;

    /** Sky Mall's bonus, or 0 once its SkyBlock day is over and it wasn't announced again (a relaunch, say). */
    private static double skyMall() {
        return System.currentTimeMillis() - skyMallAt < SKY_MALL_MS ? skyMall : 0;
    }

    private static void load() {
        try {
            if (file == null || !Files.exists(file)) return;
            Saved read = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Saved.class);
            if (read == null) return;
            for (int i = 0; i < 3 && read.samples() != null && i < read.samples().length; i++) {
                if (read.samples()[i] == null) continue;
                for (double v : read.samples()[i]) if (v >= 1 && v <= 6) samples[i].add(v);
                while (samples[i].size() > SAMPLES) samples[i].poll();
            }
            skyMall = read.skyMall();
            skyMallAt = read.skyMallAt();
            if (read.hotm() != null) for (int i = 0; i < 3 && i < read.hotm().length; i++) if (read.hotm()[i] >= 1 && read.hotm()[i] <= 6) hotm[i] = read.hotm()[i];
        } catch (Exception ignored) {}
    }

    private static void save() {
        if (file == null) return;
        try {
            double[][] out = new double[3][];
            for (int i = 0; i < 3; i++) out[i] = samples[i].stream().mapToDouble(Double::doubleValue).toArray();
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(new Saved(out, skyMall, skyMallAt, hotm.clone())), StandardCharsets.UTF_8);
        } catch (Exception ignored) {}
    }

    /** While /hotm is open: reads each powder's "+N% more powder" off the Heart of the Mountain item. */
    private static void readHotm(Minecraft mc) {
        if (!(mc.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen)) return;
        if (!"Heart of the Mountain".equals(Sky2MLocation.strip(screen.getTitle().getString()).trim())) return;
        for (net.minecraft.world.inventory.Slot slot : screen.getMenu().slots) {
            net.minecraft.world.item.ItemStack stack = slot.getItem();
            if (stack.isEmpty() || !"Heart of the Mountain".equals(Sky2MLocation.strip(stack.getHoverName().getString()).trim())) continue;
            double[] read = hotmBonus(com.epic60869.sky2m.features.hunting.AttributeShards.lore(stack));
            boolean changed = false;
            for (int i = 0; i < 3; i++) {
                if (read[i] <= 0) continue;
                double steady = read[i] / (1 + skyMall());
                if (Math.abs(steady - hotm[i]) > 1e-6) {
                    hotm[i] = steady;
                    changed = true;
                }
            }
            if (changed) save();
            return;
        }
    }

    /** {Mithril, Gemstone, Glacite} multipliers from the Heart of the Mountain item's lore (1.29 for +29%), 0 if not listed. Public for the game test. */
    public static double[] hotmBonus(List<String> lore) {
        double[] out = new double[3];
        for (int i = 0; i + 1 < lore.size(); i++) {
            Matcher type = HOTM_POWDER.matcher(lore.get(i).trim());
            if (!type.matches()) continue;
            Matcher more = HOTM_MORE.matcher(lore.get(i + 1).trim());
            if (more.matches()) out[index(type.group(1))] = 1 + Double.parseDouble(more.group(1)) / 100;
        }
        return out;
    }

    /** 2x Powder and Sky Mall, the bonuses that come and go. */
    private static double passing() {
        double m = "2x Powder".equals(com.epic60869.sky2m.features.mining.dwarven.MiningEventsHud.here()) ? 2 : 1;
        return m * (1 + skyMall());
    }

    /** The middle of the measured multipliers for a powder type, or 1 before any chest was measured. */
    private static double learned(int type) {
        if (hotm[type] > 0) return hotm[type];
        if (samples[type].isEmpty()) return 1;
        List<Double> sorted = new ArrayList<>(samples[type]);
        sorted.sort(null);
        return sorted.get(sorted.size() / 2);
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

    private static void post(Chest chest) {
        MutableComponent line = Component.empty();
        boolean first = true;
        for (int i = 0; i < 3; i++) {
            if (chest.base[i] <= 0) continue;
            double multiplier = learned(i) * chest.passing;
            long real = Math.round(chest.base[i] * multiplier);
            if (!first) line.append(Component.literal(" | ").withStyle(ChatFormatting.DARK_GRAY));
            first = false;
            line.append(Component.literal(NAMES[i] + " Powder ").withStyle(COLOURS[i]))
                .append(Component.literal("x" + format(chest.base[i])).withStyle(ChatFormatting.DARK_GRAY));
            if (multiplier > 1.001) {
                line.append(Component.literal(" (").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(format(real)).withStyle(COLOURS[i]))
                    .append(Component.literal(")").withStyle(ChatFormatting.GRAY));
            }
        }
        for (Component rare : chest.rare) {
            if (!first) line.append(Component.literal(" | ").withStyle(ChatFormatting.DARK_GRAY));
            first = false;
            line.append(rare);
        }
        // A chest with no powder and nothing rare shows no line at all.
        if (first) return;
        MutableComponent hover = Component.literal("Chest loot").withStyle(ChatFormatting.GOLD);
        for (Component loot : chest.loot) hover.append(Component.literal("\n")).append(loot);
        hover.append(Component.literal("\n\nIn brackets: the powder you really got, with").withStyle(ChatFormatting.DARK_GRAY))
            .append(Component.literal("\nevery bonus: 2x Powder and Sky Mall as they are").withStyle(ChatFormatting.DARK_GRAY))
            .append(Component.literal("\nnow, the rest learned from earlier chests.").withStyle(ChatFormatting.DARK_GRAY));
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
