package com.epic60869.sky2m.features.qol;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.core.RepoPattern;
import com.epic60869.sky2m.features.core.Sky2MChat;
import com.epic60869.sky2m.features.core.Sky2MHuds;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import com.epic60869.sky2m.features.skills.SkillProgress;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.network.chat.Component;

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
    private static final RepoPattern HEALTH = RepoPattern.of("qol.StatusBars.HEALTH", "([\\d,]+)/([\\d,]+)❤(?:\\+[\\d,]+❤)?");
    private static final RepoPattern DEFENSE = RepoPattern.of("qol.StatusBars.DEFENSE", "([\\d,]+)❈ Defense");
    private static final RepoPattern MANA = RepoPattern.of("qol.StatusBars.MANA", "([\\d,]+)/([\\d,]+)✎ Mana");
    private static final RepoPattern OVERFLOW = RepoPattern.of("qol.StatusBars.OVERFLOW", "([\\d,]+)ʬ");

    /** The last values seen, as the action bar wrote them; empty until one is seen. */
    private static String health = "", defense = "", mana = "", overflow = "";

    private CustomStats() {}

    private static QolConfigs.CustomStats config() {
        Sky2MConfig c = Sky2MConfig.current();
        return c == null ? null : c.gui.statusBars;
    }

    public static void init() {
        Sky2MChat.onActionBar(message -> {
            if (Sky2MLocation.onSkyblock()) read(message.text());
        });
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> {
            QolConfigs.CustomStats c = config();
            if (!overlay || c == null || !Sky2MLocation.onSkyblock()) return message;
            return hide(message, c);
        });
        register("health", "Health", () -> config().healthStat, () -> health.isEmpty() ? "" : "§c" + health, "§c1,250/1,250❤");
        register("defense", "Defense", () -> config().defenseStat, () -> defense.isEmpty() ? "" : "§a" + defense, "§a640❈ Defense");
        register("mana", "Mana", () -> config().manaStat,
            () -> mana.isEmpty() ? "" : "§b" + mana + (overflow.isEmpty() ? "" : " §3" + overflow), "§b800/800✎ Mana §3200ʬ");
    }

    /** Remembers the stats in an action bar. Public for the game tests. */
    public static void read(String text) {
        Matcher m = HEALTH.matcher(text);
        if (m.find()) health = m.group();
        m = DEFENSE.matcher(text);
        if (m.find()) defense = m.group();
        m = MANA.matcher(text);
        if (m.find()) {
            mana = m.group();
            Matcher o = OVERFLOW.matcher(text);
            overflow = o.find() ? o.group() : "";
        }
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

    private static void register(String id, String name, BooleanSupplier statOn, Supplier<String> line, String preview) {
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
            String text = line.get();
            return text.isEmpty() ? List.of() : List.of(Component.literal(text));
        }, List.of(Component.literal(preview)), 20, y);
    }
}
