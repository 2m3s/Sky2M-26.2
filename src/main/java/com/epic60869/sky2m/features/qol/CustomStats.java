package com.epic60869.sky2m.features.qol;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.core.RepoPattern;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.core.Sky2MHuds;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.features.skills.SkillProgress;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import java.util.regex.Matcher;

/**
 * Custom Stats (GUI > Custom Stats): your health, defense and mana from the action bar, each on its own HUD you move in
 * /s2 gui. A stat that's turned on is taken out of the action bar, so it only shows where you put it. Speed is the
 * separate Speed HUD ({@link com.epic60869.sky2m.features.misc.visual.SpeedDisplay}).
 */
public final class CustomStats {
    // Hypixel draws the stat icons with its own glyphs, so the icon after each number can be any character: match the
    // numbers and words, like SkyHanni does. Health is the first a/b that isn't mana, drill fuel or skill XP.
    private static final RepoPattern HEALTH = RepoPattern.of("qol.CustomStats.HEALTH",
        "(?<![\\d,(])([\\d,]+)/([\\d,]+)[^\\s\\d,/()]{0,2}(?:\\+[\\d,]+[^\\s\\d,/()]{0,2})?(?![^\\s]*\\s*(?:Mana|Drill Fuel))");
    private static final RepoPattern DEFENSE = RepoPattern.of("qol.CustomStats.DEFENSE", "([\\d,]+)[^\\s\\d,]{0,2} Defense");
    private static final RepoPattern MANA = RepoPattern.of("qol.CustomStats.MANA", "([\\d,]+)/([\\d,]+)[^\\s\\d,/]{0,2} Mana");
    private static final RepoPattern OVERFLOW = RepoPattern.of("qol.CustomStats.OVERFLOW", "([\\d,]+)ʬ");

    /** The last values seen, as the action bar wrote them; empty until one is seen. */
    private static String health = "", defense = "", mana = "", overflow = "";
    /** The same parts with the action bar's own colours and icon glyphs, for the HUDs. */
    private static Component healthLine = Component.empty(), defenseLine = Component.empty(), manaLine = Component.empty();

    private CustomStats() {}

    private static QolConfigs.CustomStats config() {
        Sky2MConfig c = Sky2MConfig.current();
        return c == null ? null : c.gui.statusBars;
    }

    public static void init() {
        Sky2MChat.onActionBar(message -> {
            if (Sky2MLocation.onSkyblock()) read(message.component(), message.text());
        });
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {
            QolConfigs.CustomStats c = config();
            if (!overlay || c == null || !Sky2MLocation.onSkyblock()) return message;
            return hide(message, c);
        });
        register("health", "Health", () -> config().healthStat, () -> healthLine, "§c1,250/1,250❤");
        register("defense", "Defense", () -> config().defenseStat, () -> defenseLine, "§a640❈ Defense");
        register("mana", "Mana", () -> config().manaStat, () -> manaLine, "§b800/800✎ Mana §3200ʬ");
    }

    /** Remembers the stats in an action bar ({@code text} is it without colour codes). Public for the game tests. */
    public static void read(Component message, String text) {
        Matcher m = HEALTH.matcher(text);
        if (m.find()) {
            health = m.group();
            healthLine = keepText(message, health);
        }
        m = DEFENSE.matcher(text);
        if (m.find()) {
            defense = m.group();
            defenseLine = keepText(message, defense);
        }
        m = MANA.matcher(text);
        if (m.find()) {
            mana = m.group();
            Matcher o = OVERFLOW.matcher(text);
            overflow = o.find() ? o.group() : "";
            MutableComponent line = keepText(message, mana).copy();
            if (!overflow.isEmpty()) line.append(Component.literal(" ")).append(keepText(message, overflow));
            manaLine = line;
        }
    }

    /** Only {@code text} (matched ignoring colour codes) out of the message, keeping each part's style and font. */
    static Component keepText(Component message, String text) {
        List<String> values = new ArrayList<>();
        List<Style> styles = new ArrayList<>();
        StringBuilder all = new StringBuilder();
        message.visit((style, value) -> {
            if (!value.isEmpty()) {
                values.add(value);
                styles.add(style);
                all.append(value);
            }
            return java.util.Optional.empty();
        }, Style.EMPTY);
        StringBuilder stripped = new StringBuilder();
        List<Integer> rawIndex = new ArrayList<>();
        for (int i = 0; i < all.length(); i++) {
            if (all.charAt(i) == '§' && i + 1 < all.length()) {
                i++;
                continue;
            }
            stripped.append(all.charAt(i));
            rawIndex.add(i);
        }
        int at = stripped.indexOf(text);
        if (at < 0) return Component.literal(text);
        int start = rawIndex.get(at), end = rawIndex.get(at + text.length() - 1) + 1;
        // Keep a colour code right in front, so the first part keeps its colour.
        if (start > 1 && all.charAt(start - 2) == '§') start -= 2;
        MutableComponent out = Component.empty();
        int offset = 0;
        for (int r = 0; r < values.size(); r++) {
            String value = values.get(r);
            int runStart = Math.max(offset, start), runEnd = Math.min(offset + value.length(), end);
            if (runStart < runEnd) out.append(Component.literal(all.substring(runStart, runEnd)).setStyle(styles.get(r)));
            offset += value.length();
        }
        return out;
    }

    /** The action bar without the stats that are turned on (mana takes its overflow with it). Public for the game tests. */
    public static Component hide(Component message, QolConfigs.CustomStats c) {
        String plain = Sky2MLocation.strip(message.getString());
        Component result = message;
        for (RepoPattern pattern : new RepoPattern[] {HEALTH, DEFENSE, MANA, OVERFLOW}) {
            boolean on = pattern == HEALTH ? c.healthStat : pattern == DEFENSE ? c.defenseStat : c.manaStat;
            if (!on) continue;
            Matcher m = pattern.matcher(plain);
            if (m.find()) result = SkillProgress.removeText(result, m.group());
        }
        return result;
    }

    /** What a stat's HUD shows ("health", "defense" or "mana"), with colour codes. Public for the game tests. */
    public static String text(String stat) {
        return switch (stat) {
            case "health" -> health;
            case "defense" -> defense;
            case "mana" -> mana + (overflow.isEmpty() ? "" : " " + overflow);
            default -> "";
        };
    }

    private static void register(String id, String name, BooleanSupplier statOn, Supplier<Component> line, String preview) {
        String hudId = "custom_stat_" + id;
        BooleanSupplier turnedOn = () -> config() != null && statOn.getAsBoolean();
        Sky2MHuds.setting(hudId, turnedOn);
        Sky2MHuds.setSettingsSearch(hudId, "Custom Stats");
        int y = switch (id) {
            case "health" -> 200;
            case "defense" -> 212;
            default -> 224;
        };
        Sky2MHuds.register(hudId, name, () -> turnedOn.getAsBoolean() && Sky2MLocation.onSkyblock(), () -> {
            Component text = line.get();
            return text.getString().isEmpty() ? List.of() : List.of(text);
        }, List.of(Component.literal(preview)), 20, y);
    }
}
