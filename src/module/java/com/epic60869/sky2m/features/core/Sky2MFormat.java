package com.epic60869.sky2m.features.core;

import java.util.Locale;

/** Number formats shared by the HUDs and screens: short coins (1.23B, 4.56M, 7.8k) and roman numerals. */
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

    /** 1994 -> "MCMXCIV"; 0 and negatives give "". */
    public static String roman(int number) {
        int[] values = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] numerals = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            while (number >= values[i]) {
                out.append(numerals[i]);
                number -= values[i];
            }
        }
        return out.toString();
    }
}
