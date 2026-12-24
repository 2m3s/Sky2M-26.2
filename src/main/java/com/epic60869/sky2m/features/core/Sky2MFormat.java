package com.epic60869.sky2m.features.core;

import java.util.Locale;

/** Short coin formats shared by the HUDs and screens: 1.23B, 4.56M, 7.8k. */
public final class Sky2MFormat {
    private Sky2MFormat() {}

    /** 1.23B / 4.56M / 7.8k / 999 with the given suffixes (a null billions suffix stops at millions). Negatives aren't shortened. */
    public static String compact(double value, String billions, String millions, String thousands) {
        if (billions != null && value >= 1_000_000_000) return String.format(Locale.US, "%.2f", value / 1_000_000_000) + billions;
        if (value >= 1_000_000) return String.format(Locale.US, "%.2f", value / 1_000_000) + millions;
        if (value >= 1_000) return String.format(Locale.US, "%.1f", value / 1_000) + thousands;
        return String.format(Locale.US, "%.0f", value);
    }

    /** {@link #compact} of the size, with a leading "-" for negatives. */
    public static String signed(double value, String billions, String millions, String thousands) {
        return (value < 0 ? "-" : "") + compact(Math.abs(value), billions, millions, thousands);
    }

    /** -1.23B / 4.56M / -7.8k / 999. */
    public static String signed(double value) {
        return signed(value, "B", "M", "k");
    }
}
