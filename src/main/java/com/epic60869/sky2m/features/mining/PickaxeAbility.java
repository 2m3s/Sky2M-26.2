package com.epic60869.sky2m.features.mining;

import com.epic60869.sky2m.features.core.RepoPattern;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.misc.Sky2MTabWidgetManager;
import com.epic60869.sky2m.features.FeatureConfigs;
import com.epic60869.sky2m.features.core.Sky2MAlerts;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.core.Sky2MHuds;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pickaxe ability cooldown HUD (Mining Speed Boost, Pickobulus, ...), read from Hypixel's "Pickaxe Ability" tab list
 * widget like SkyHanni does: " Pickobulus: Available" or " Pickobulus: 1m 5s". Hypixel keeps that line up to date, so
 * it is always right whatever your Heart of the Mountain perks are. Turn the widget on in Hypixel's tab list settings.
 */
public final class PickaxeAbility {
    private static final RepoPattern LINE = RepoPattern.of("mining.PickaxeAbility.LINE", "^(?<ability>[A-Za-z' ]+?)\\s*:\\s*(?<value>.+)$");
    private static final RepoPattern MINUTES = RepoPattern.of("mining.PickaxeAbility.MINUTES", "(\\d+)\\s*m");
    private static final RepoPattern SECONDS = RepoPattern.of("mining.PickaxeAbility.SECONDS", "(\\d+(?:\\.\\d+)?)\\s*s");

    /** "You used your Maniac Miner Pickaxe Ability!" */
    private static final RepoPattern USED = RepoPattern.of("mining.PickaxeAbility.USED", "^You used your (?<ability>[A-Za-z' ]+?) Pickaxe Ability!$");
    /** "Your Maniac Miner has expired!" */
    private static final RepoPattern EXPIRED = RepoPattern.of("mining.PickaxeAbility.EXPIRED", "^Your (?<ability>[A-Za-z' ]+?) has expired!$");
    /** The mana part of the action bar: "243/243✎ Mana" (or the private-use mana glyph). */
    private static final RepoPattern MANA = RepoPattern.of("mining.PickaxeAbility.MANA", "([\\d,]+)/([\\d,]+)[✎\\uE003]");
    /** Maniac Miner spends this much mana per block broken. */
    public static final int MANIAC_MANA_PER_BLOCK = 20;
    /** The action bar's mana counts as current for this long after it was last seen. */
    private static final long MANA_FRESH_MS = 3_000;

    private static String ability = "";
    /** When the ability is ready (millis), or -1 when it already is. */
    private static long readyAt = -1;
    private static boolean onCooldown;
    private static boolean widgetFound;
    /** The tab widget's last cooldown text: the countdown only re-syncs when it changes. */
    private static String lastTabValue = "";
    /** Ability active until (millis), 0 when not active; the ability it is for. */
    private static long activeUntil, activeSince;
    private static String activeAbility = "";
    /** How long each ability really lasted the last time it expired (learned from chat), by name. */
    private static final java.util.Map<String, Long> learnedMs = new java.util.HashMap<>();
    private static long mana = -1, maxMana = -1, manaSeenAt;
    private static boolean outOfManaWarned;

    private PickaxeAbility() {}

    /** The mining islands: Gold Mine, Deep Caverns, the Golemforge (Mining Remastered), Dwarven Mines (with the Glacite Tunnels), Crystal Hollows, Mineshafts. */
    private static FeatureConfigs.Cooldowns cooldowns() {
        com.epic60869.sky2m.config.Sky2MConfig c = com.epic60869.sky2m.config.Sky2MConfig.current();
        return c == null ? null : c.inventory.cooldowns;
    }

    private static boolean inMiningArea() {
        String area = Sky2MLocation.area();
        return Sky2MLocation.inDwarvenMines() || Sky2MLocation.inCrystalHollows() || area.contains("Mineshaft")
            || area.equals("Gold Mine") || area.equals("Deep Caverns") || area.equals("Golemforge");
    }

    public static void init() {
        com.epic60869.sky2m.features.core.Sky2MHuds.setting("pickaxe_ability", () -> cooldowns() != null && cooldowns().pickaxeHud);
        Sky2MHuds.register("pickaxe_ability", "Pickaxe Ability",
            () -> cooldowns() != null && cooldowns().pickaxeHud && inMiningArea(),
            PickaxeAbility::lines,
            List.of(Component.literal("Mining Speed Boost: ").withStyle(ChatFormatting.GOLD).append(Component.literal("Ready").withStyle(ChatFormatting.GREEN))),
            8, 300);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            // The tab widget only changes about once a second.
            if (++ticks % 4 == 0) tick();
            checkMana();
        });
        Sky2MChat.onChat(message -> onChat(message.text(), System.currentTimeMillis()));
        Sky2MChat.onActionBar(message -> onActionBar(message.text(), System.currentTimeMillis()));
    }

    /** Use and expiry messages start and end the active timer, and teach how long the ability really lasts. Public for the game test. */
    public static void onChat(String text, long now) {
        Matcher m = USED.matcher(text);
        if (m.matches()) {
            activeAbility = m.group("ability").trim();
            activeSince = now;
            activeUntil = now + durationMs(activeAbility);
            outOfManaWarned = false;
            return;
        }
        m = EXPIRED.matcher(text);
        if (m.matches() && m.group("ability").trim().equals(activeAbility) && activeSince > 0) {
            long lasted = now - activeSince;
            if (lasted >= 2_000 && lasted <= 120_000) learnedMs.put(activeAbility, lasted);
            activeUntil = 0;
            activeSince = 0;
        }
    }

    /** Reads your mana from the action bar. Public for the game test. */
    public static void onActionBar(String text, long now) {
        Matcher m = MANA.matcher(text);
        if (!m.find()) return;
        try {
            mana = Long.parseLong(m.group(1).replace(",", ""));
            maxMana = Long.parseLong(m.group(2).replace(",", ""));
            manaSeenAt = now;
        } catch (NumberFormatException ignored) {}
    }

    /**
     * How long an ability stays active: what it lasted the last time it expired (so your level counts), else the
     * wiki's level 3 time. 0 for instant abilities (Pickobulus).
     */
    public static long durationMs(String name) {
        Long learned = learnedMs.get(name);
        if (learned != null) return learned;
        return switch (name) {
            case "Mining Speed Boost" -> 20_000;
            case "Maniac Miner" -> 35_000;
            case "Tunnel Vision" -> 30_000;
            case "Gemstone Infusion", "Sheer Force" -> 30_000;
            default -> 0;
        };
    }

    /** Milliseconds the ability has left active, or 0. */
    public static long activeLeftMs(long now) {
        return activeUntil > now ? activeUntil - now : 0;
    }

    /** Maniac Miner: a title once while it's active and your mana can't pay for another block. */
    private static void checkMana() {
        FeatureConfigs.Cooldowns c = cooldowns();
        long now = System.currentTimeMillis();
        if (c == null || !c.maniacMinerOutOfMana || !"Maniac Miner".equals(activeAbility) || activeLeftMs(now) <= 0) return;
        if (outOfManaWarned || mana < 0 || now - manaSeenAt > MANA_FRESH_MS || mana >= MANIAC_MANA_PER_BLOCK) return;
        outOfManaWarned = true;
        Sky2MAlerts.title(Component.literal("OUT OF MANA").withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD),
            Component.literal("Maniac Miner can't take any more").withStyle(ChatFormatting.GRAY));
    }

    /**
     * The countdown the HUD keeps, after the tab widget changed to {@code tabLeftMs}: kept as it is when it still shows
     * the same whole second as the tab (rounded either way), else set to the tab's. Public for the game test.
     */
    public static long resync(long predictedLeftMs, long tabLeftMs) {
        if (predictedLeftMs > 0) {
            long tabSec = Math.round(tabLeftMs / 1000.0);
            long floor = predictedLeftMs / 1000;
            long ceil = (predictedLeftMs + 999) / 1000;
            if (tabSec == floor || tabSec == ceil) return predictedLeftMs;
        }
        return tabLeftMs;
    }

    private static int ticks;

    private static void tick() {
        if (!Sky2MLocation.onSkyblock()) return;
        Sky2MTabWidgetManager.Widget widget = Sky2MTabWidgetManager.get("Pickaxe Ability");
        List<String> texts = new ArrayList<>();
        if (widget.detail() != null) texts.add(widget.detail().getString());
        for (Component line : widget.lines()) texts.add(line.getString());
        widgetFound = !widget.lines().isEmpty() || (widget.detail() != null && !widget.detail().getString().isBlank());

        for (String raw : texts) {
            String text = Sky2MLocation.strip(raw).trim();
            Matcher m = LINE.matcher(text);
            String name;
            String value;
            if (m.matches()) {
                name = m.group("ability").trim();
                value = m.group("value").trim();
            } else if (!text.isEmpty() && !ability.isEmpty()) {
                // "Pickaxe Ability: Pickobulus" in the header, time on its own line.
                name = ability;
                value = text;
            } else {
                if (!text.isEmpty()) ability = text;
                continue;
            }
            if (name.isEmpty()) continue;
            if (!name.equals(ability)) lastTabValue = "";
            ability = name;
            long left = parseMillis(value);
            boolean wasOnCooldown = onCooldown;
            if (left > 0) {
                // Keep counting down between tab updates; only take the tab's time when it changed and doesn't match.
                long now = System.currentTimeMillis();
                if (!onCooldown) {
                    readyAt = now + left;
                } else if (!value.equals(lastTabValue) || readyAt <= now) {
                    readyAt = now + resync(readyAt - now, left);
                }
                onCooldown = true;
                lastTabValue = value;
            } else if (isReady(value)) {
                lastTabValue = value;
                onCooldown = false;
                readyAt = -1;
                if (wasOnCooldown) alert();
            }
            return;
        }
    }

    private static boolean isReady(String value) {
        String v = value.toLowerCase(Locale.ROOT);
        return v.contains("available") || v.contains("ready");
    }

    /** "1m 5s", "45s", "12.3s" -> milliseconds; 0 when there's no time in it. */
    private static long parseMillis(String value) {
        long ms = 0;
        Matcher m = MINUTES.matcher(value);
        if (m.find()) ms += Long.parseLong(m.group(1)) * 60_000L;
        m = SECONDS.matcher(value);
        if (m.find()) ms += (long) (Double.parseDouble(m.group(1)) * 1000);
        return ms;
    }

    private static void alert() {
        FeatureConfigs.Cooldowns c = cooldowns();
        if (c != null && c.readySound && inMiningArea()) Sky2MAlerts.ding();
        if (c != null && c.pickaxeTitle && inMiningArea()) {
            Sky2MAlerts.title(Component.literal(ability + " Ready!").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD), Component.empty());
        }
    }

    private static List<Component> lines() {
        if (!widgetFound || ability.isEmpty()) {
            return List.of(Component.literal("Pickaxe Ability: ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal("turn on its tab list widget").withStyle(ChatFormatting.GRAY)));
        }
        FeatureConfigs.Cooldowns c = cooldowns();
        long now = System.currentTimeMillis();
        long left = readyAt - now;
        long active = activeAbility.equals(ability) ? activeLeftMs(now) : 0;
        var line = Component.literal(ability + ": ").withStyle(ChatFormatting.GOLD);
        if (active > 0 && (c == null || c.pickaxeActiveTimer)) {
            line.append(Component.literal(String.format(Locale.US, "Active %.1fs", active / 1000.0)).withStyle(ChatFormatting.AQUA));
            if (onCooldown && left > 0) {
                line.append(Component.literal(String.format(Locale.US, " (%.1fs)", left / 1000.0)).withStyle(ChatFormatting.GRAY));
            }
        } else if (!onCooldown || left <= 0) {
            line.append(Component.literal("Ready").withStyle(ChatFormatting.GREEN));
        } else {
            line.append(Component.literal(String.format(Locale.US, "%.1fs", left / 1000.0)).withStyle(ChatFormatting.RED));
        }
        List<Component> out = new ArrayList<>();
        out.add(line);
        if ("Maniac Miner".equals(ability) && (c == null || c.maniacMinerMana)) out.add(manaLine(now));
        return out;
    }

    /** "Mana: 243/243 (12 blocks)": always shown with Maniac Miner, grey when the action bar stopped showing it. */
    private static Component manaLine(long now) {
        var out = Component.literal("Mana: ").withStyle(ChatFormatting.AQUA);
        if (mana < 0) return out.append(Component.literal("unknown").withStyle(ChatFormatting.GRAY));
        boolean fresh = now - manaSeenAt <= MANA_FRESH_MS;
        long blocks = mana / MANIAC_MANA_PER_BLOCK;
        out.append(Component.literal(String.format(Locale.US, "%,d/%,d", mana, maxMana))
            .withStyle(fresh ? ChatFormatting.WHITE : ChatFormatting.GRAY));
        out.append(Component.literal(String.format(Locale.US, " (%,d block%s)", blocks, blocks == 1 ? "" : "s"))
            .withStyle(!fresh ? ChatFormatting.DARK_GRAY : blocks == 0 ? ChatFormatting.RED : ChatFormatting.GRAY));
        return out;
    }
}
