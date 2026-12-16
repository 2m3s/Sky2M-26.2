package com.epic60869.sky2m.features.core;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * One way to write a length of time across Sky2M's HUDs, the profit trackers' "1h 27m 49s": hours and minutes appear
 * once they're needed, seconds always. Timer lines use the profit trackers' colours too: a grey label, the time in aqua
 * and a red "(paused)".
 */
public final class Sky2MTime {
    private Sky2MTime() {}

    /** "49s", "27m 49s", "1h 27m 49s" (and "2d 3h 4m 5s" past a day). Negative times read as 0s. */
    public static String duration(long ms) {
        long seconds = Math.max(0, ms) / 1000;
        long days = seconds / 86_400, hours = seconds / 3600 % 24, minutes = seconds / 60 % 60;
        StringBuilder out = new StringBuilder();
        if (days > 0) out.append(days).append("d ");
        if (hours > 0 || days > 0) out.append(hours).append("h ");
        if (minutes > 0 || hours > 0 || days > 0) out.append(minutes).append("m ");
        return out.append(seconds % 60).append("s").toString();
    }

    /** The same, from whole seconds. */
    public static String seconds(long seconds) {
        return duration(seconds * 1000);
    }

    /** A timer line like the profit trackers': "Uptime: 1h 27m 49s", with " (paused)" in red when paused. */
    public static MutableComponent line(String label, long ms, boolean paused) {
        MutableComponent out = Component.literal(label + ": ").withStyle(ChatFormatting.GRAY)
            .append(Component.literal(duration(ms)).withStyle(ChatFormatting.AQUA));
        if (paused) out.append(Component.literal(" (paused)").withStyle(ChatFormatting.RED));
        return out;
    }
}
