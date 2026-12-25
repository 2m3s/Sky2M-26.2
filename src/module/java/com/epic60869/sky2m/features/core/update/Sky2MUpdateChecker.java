package com.epic60869.sky2m.features.core.update;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.core.update.CoreUpdater;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;

import java.net.URI;

/**
 * Hands the Update Channel and Update Notifications settings to the core's updater ({@link CoreUpdater}), which checks
 * GitHub, announces new builds in chat and installs them from the title screen without closing the game. Every push to
 * main is released as "Build <n>"; the Every Build channel follows GitHub's latest release, Stable the "stable" one.
 */
public final class Sky2MUpdateChecker {
    /** The Sky2M GitHub page for this Minecraft version, linked from the update message and the settings. */
    public static final String GITHUB_URL = "https://github.com/2m3s/Sky2M-26.2";

    private Sky2MUpdateChecker() {}

    /** The Sky2M server already announced this version: don't announce it again, but check GitHub for it now. */
    public static void markAnnounced(String version) {
        try {
            CoreUpdater.markAnnounced(Integer.parseInt(releaseBuild(version, version)));
        } catch (NumberFormatException ignored) {}
        CoreUpdater.checkNow();
    }

    public static void init() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            settings();
            CoreUpdater.checkNow();
        });
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && client.player.tickCount % 100 == 0) settings();
        });
        settings();
    }

    private static void settings() {
        Sky2MConfig c = Sky2MConfig.current();
        CoreUpdater.setNotifications(c == null || c.general.updateNotifications);
        CoreUpdater.setChannel(c != null && c.general.updateChannel == Sky2MConfig.General.UpdateChannel.STABLE);
    }

    /**
     * A release's build number: tag build-1185 gives "1185"; the stable release, from its name "Build 1185 (Stable)";
     * an old release, its version (v1.0.5 gives "1.0.5").
     */
    static String releaseBuild(String tag, String name) {
        if (tag.startsWith("build-")) return tag.substring("build-".length()).trim();
        if (tag.equalsIgnoreCase("stable")) {
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)").matcher(name == null ? "" : name);
            return m.find() ? m.group(1) : "";
        }
        return tag.replaceFirst("^[vV]", "").trim();
    }

    /** "GitHub Link" in blue and underlined, opening this version's Sky2M GitHub page. */
    public static Component githubLink() {
        return Component.literal("  ").append(Component.literal("GitHub Link").withStyle(Style.EMPTY.withColor(ChatFormatting.BLUE).withBold(false).withUnderlined(true)
            .withClickEvent(new ClickEvent.OpenUrl(URI.create(GITHUB_URL)))
            .withHoverEvent(new HoverEvent.ShowText(Component.literal("Open Sky2M for Minecraft " + GITHUB_URL.substring(GITHUB_URL.lastIndexOf('-') + 1) + " on GitHub")))));
    }

    /**
     * Compares versions like "1.2.10" and "1.2.9" number by number; a missing part counts as 0. A test build
     * ("test-1.3.9") is that version's number, just before its release.
     */
    static int compare(String a, String b) {
        String numberA = a.replaceFirst("^\\D+", ""), numberB = b.replaceFirst("^\\D+", "");
        int result = compareNumbers(numberA, numberB);
        if (result != 0) return result;
        return Boolean.compare(numberA.equals(a), numberB.equals(b));
    }

    private static int compareNumbers(String a, String b) {
        String[] x = a.split("[.\\-+]"), y = b.split("[.\\-+]");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int p = i < x.length ? number(x[i]) : 0;
            int q = i < y.length ? number(y[i]) : 0;
            if (p != q) return Integer.compare(p, q);
        }
        return 0;
    }

    private static int number(String part) {
        String digits = part.replaceAll("\\D.*$", "");
        return digits.isEmpty() ? 0 : Integer.parseInt(digits);
    }
}
