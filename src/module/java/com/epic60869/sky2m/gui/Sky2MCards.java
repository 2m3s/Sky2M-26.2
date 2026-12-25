package com.epic60869.sky2m.gui;

import com.epic60869.sky2m.config.Sky2MConfig;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * The "Cards" menu style (GUI > Menu Style): a flat dark window with a top bar (back, title, arrows, buttons and a
 * close ✕), a pill-shaped tab bar with the open tab in blue, a row of stat tiles with a coloured label over each value,
 * and titled cards holding label/value rows, lists and a donut chart. The menus that offer it draw with these when the
 * setting is Cards, and with {@link Sky2MGuiStyle} (the /s2 settings' look) when it is Classic.
 */
public final class Sky2MCards {
    private Sky2MCards() {}

    public enum Style {
        CLASSIC("Classic"), CARDS("Cards");

        private final String label;

        Style(String label) {
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /** Whether the menus that offer both styles draw as cards. */
    public static boolean on() {
        Sky2MConfig c = Sky2MConfig.current();
        return c != null && c.gui.menuStyle == Style.CARDS;
    }

    public static final int WINDOW = 0xF01C1C20, WINDOW_EDGE = 0xFF3C3C44, BAR = 0xFF26262C, LINE = 0xFF3A3A42;
    public static final int CARD = 0xFF222227, CARD_EDGE = 0xFF34343C, TILE = 0xFF2A2A30, TILE_HOVER = 0xFF33333A;
    public static final int BUTTON = 0xFF33333A, BUTTON_HOVER = 0xFF404048, BUTTON_EDGE = 0xFF55555E;
    public static final int BLUE = 0xFF2F6FE4, BLUE_EDGE = 0xFF5A8FF0;
    public static final int TEXT = 0xFFF0F0F0, DIM = 0xFFA8A8B0, FAINT = 0xFF6C6C74, TITLE = 0xFF55FFFF;
    public static final int ROW_ALT = 0x14FFFFFF, ROW_HOVER = 0x24FFFFFF;
    /** The tiles' and rows' label colours, in the order SBO-style trackers use them: gold, yellow, pink, red, aqua. */
    public static final int GOLD = 0xFFFFAA00, YELLOW = 0xFFFFFF55, PINK = 0xFFFF55FF, RED = 0xFFFF5555, AQUA = 0xFF55FFFF,
        GREEN = 0xFF55FF55, WHITE = 0xFFFFFFFF;
    /** Slice colours for a chart without its own colours. */
    public static final int[] SLICES = {0xFFFF55FF, 0xFFFFD040, 0xFFFFAA00, 0xFF55FFFF, 0xFF55FF55, 0xFFFF5555, 0xFFAA55FF,
        0xFF5599FF, 0xFFFFFFFF, 0xFFAAAAAA, 0xFF00AA88, 0xFFFF8855};

    /** Space the {@link #bar} takes at the top of the window. */
    public static final int BAR_H = 24;

    /** The window: a flat dark body with a soft border, and the top bar's strip. */
    public static void window(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x + 2, y + 2, x + w + 2, y + h + 2, 0x60000000);
        g.fill(x, y, x + w, y + h, WINDOW);
        g.fill(x + 1, y + 1, x + w - 1, y + BAR_H, BAR);
        g.fill(x + 1, y + BAR_H, x + w - 1, y + BAR_H + 1, LINE);
        g.outline(x, y, w, h, WINDOW_EDGE);
    }

    /** The bar's title, in aqua; returns the x after it. */
    public static int title(GuiGraphicsExtractor g, Font font, String text, int x, int y) {
        g.text(font, text, x, y + (BAR_H - 8) / 2, TITLE, true);
        return x + font.width(text);
    }

    /** A grey rounded-looking button; {@code chosen} fills it blue. */
    public static void button(GuiGraphicsExtractor g, Font font, String text, int x, int y, int w, int h, boolean hover, boolean chosen) {
        g.fill(x + 1, y, x + w - 1, y + h, chosen ? BLUE : hover ? BUTTON_HOVER : BUTTON);
        g.fill(x, y + 1, x + 1, y + h - 1, chosen ? BLUE : hover ? BUTTON_HOVER : BUTTON);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, chosen ? BLUE : hover ? BUTTON_HOVER : BUTTON);
        int edge = chosen ? BLUE_EDGE : hover ? 0xFF6A6A74 : BUTTON_EDGE;
        g.fill(x + 1, y, x + w - 1, y + 1, edge);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, edge);
        g.fill(x, y + 1, x + 1, y + h - 1, edge);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, edge);
        String fit = font.plainSubstrByWidth(text, w - 4);
        g.text(font, fit, x + (w - font.width(fit)) / 2, y + (h - 8) / 2, hover || chosen ? WHITE : TEXT, false);
    }

    public static int buttonWidth(Font font, String text) {
        return font.width(text) + 14;
    }

    /** The close ✕ at the bar's right end. */
    public static void close(GuiGraphicsExtractor g, Font font, int x, int y, boolean hover) {
        g.text(font, "✕", x, y + (BAR_H - 8) / 2, hover ? RED : TEXT, false);
    }

    /** The pill around a tab bar. */
    public static void pills(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFF202025);
        g.outline(x, y, w, h, 0xFF4A4A54);
    }

    /** One tab in a pill bar: blue and white when open, else light grey (white while hovered). */
    public static void pill(GuiGraphicsExtractor g, Font font, String text, int x, int y, int w, int h, boolean open, boolean hover, boolean muted) {
        if (open) {
            g.fill(x, y, x + w, y + h, BLUE);
            g.outline(x, y, w, h, BLUE_EDGE);
        } else if (hover) {
            g.fill(x, y, x + w, y + h, 0x20FFFFFF);
        }
        int colour = open ? WHITE : muted ? FAINT : hover ? WHITE : 0xFFD0D0D8;
        g.text(font, text, x + (w - font.width(text)) / 2, y + (h - 8) / 2, colour, false);
    }

    /** Height of a {@link #tile}. */
    public static final int TILE_H = 26;

    /** A stat tile: a small coloured label over a white value. */
    public static void tile(GuiGraphicsExtractor g, Font font, int x, int y, int w, String label, int labelColour, String value) {
        g.fill(x, y, x + w, y + TILE_H, TILE);
        g.fill(x, y + TILE_H - 1, x + w, y + TILE_H, 0x40000000);
        g.text(font, font.plainSubstrByWidth(label, w - 8), x + 5, y + 4, labelColour, false);
        g.text(font, font.plainSubstrByWidth(value, w - 8), x + 5, y + 15, WHITE, true);
    }

    /** Height a card's title takes, line under it included. */
    public static final int CARD_HEAD = 18;

    /** A card: a darker box with a white title and a line under it. */
    public static void card(GuiGraphicsExtractor g, Font font, int x, int y, int w, int h, String title) {
        g.fill(x, y, x + w, y + h, CARD);
        g.outline(x, y, w, h, CARD_EDGE);
        if (title == null) return;
        g.text(font, font.plainSubstrByWidth(title, w - 12), x + 7, y + 6, WHITE, true);
        g.fill(x + 6, y + CARD_HEAD - 1, x + w - 6, y + CARD_HEAD, LINE);
    }

    /** A label/value row: the label on the left in its colour, the value right-aligned in white. Returns the next row's y. */
    public static int row(GuiGraphicsExtractor g, Font font, int x, int y, int w, String label, int labelColour, String value) {
        int vw = font.width(value);
        g.text(font, font.plainSubstrByWidth(label, Math.max(0, w - vw - 8)), x, y, labelColour, false);
        g.text(font, value, x + w - vw, y, WHITE, false);
        return y + 11;
    }

    /**
     * A donut chart of {@code values} (only the positive ones count) in {@code colours}, starting at the top and going
     * clockwise, with {@code label} and {@code value} in the hole. Drawn in the screen's own pixels rather than the GUI's
     * (so it's smooth at any GUI scale), as runs of one colour along each pixel row, with the ring's edges and the lines
     * between slices blended over half a pixel so they don't look stepped.
     */
    public static void donut(GuiGraphicsExtractor g, Font font, int cx, int cy, int radius, double[] values, int[] colours,
                             String label, String value) {
        double total = 0;
        for (double v : values) if (v > 0) total += v;
        // The slices that show, each with where it ends (as a share of the circle) and its colour.
        int count = 0;
        for (double v : values) if (v > 0) count++;
        double[] ends = new double[count];
        int[] shown = new int[count];
        double sum = 0;
        for (int i = 0, k = 0; i < values.length; i++) {
            if (values[i] <= 0) continue;
            sum += values[i];
            ends[k] = sum / total;
            shown[k++] = colours[i % colours.length];
        }
        double scale = Math.max(1, net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScale());
        double outer = radius * scale, inner = outer * 0.62;
        int r = (int) Math.ceil(outer);
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().scale((float) (1 / scale), (float) (1 / scale));
        for (int dy = -r; dy < r; dy++) {
            int runStart = 0, runColour = 0;
            boolean inRun = false;
            for (int dx = -r; dx <= r; dx++) {
                int colour = 0;
                if (dx < r) {
                    double px = dx + 0.5, py = dy + 0.5, d = Math.sqrt(px * px + py * py);
                    double cover = Math.min(Math.min(1, outer - d + 0.5), Math.min(1, d - inner + 0.5));
                    if (cover > 0) {
                        int base;
                        if (count == 0) base = 0xFF3A3A42;
                        else {
                            double turn = (Math.atan2(px, -py) / (2 * Math.PI) + 1) % 1;
                            int k = 0;
                            while (k < count - 1 && turn >= ends[k]) k++;
                            base = shown[k];
                            if (count > 1) {
                                // Within half a pixel of the line to the next slice: blend into it.
                                double toEnd = (ends[k] - turn) * 2 * Math.PI * d;
                                double fromStart = (turn - (k == 0 ? 0 : ends[k - 1])) * 2 * Math.PI * d;
                                if (toEnd < 0.5) base = mix(base, shown[(k + 1) % count], 0.5 - toEnd);
                                else if (fromStart < 0.5) base = mix(base, shown[(k + count - 1) % count], 0.5 - fromStart);
                            }
                        }
                        colour = cover >= 1 ? base : (base & 0x00FFFFFF) | ((int) Math.round(cover * 255) << 24);
                        if (colour >>> 24 == 0) colour = 0;
                    }
                }
                if (inRun && colour != runColour) {
                    g.fill(runStart, dy, dx, dy + 1, runColour);
                    inRun = false;
                }
                if (!inRun && colour != 0) {
                    inRun = true;
                    runStart = dx;
                    runColour = colour;
                }
            }
        }
        g.pose().popMatrix();
        g.centeredText(font, label, cx, cy - 10, DIM);
        g.pose().pushMatrix();
        g.pose().translate(cx, cy + 1);
        g.pose().scale(1.5f, 1.5f);
        g.text(font, value, -font.width(value) / 2, 0, WHITE, true);
        g.pose().popMatrix();
    }

    /** {@code a} moved {@code t} (0-1) of the way to {@code b}, channel by channel. */
    private static int mix(int a, int b, double t) {
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int ca = a >>> shift & 0xFF, cb = b >>> shift & 0xFF;
            out |= (int) Math.round(ca + (cb - ca) * t) << shift;
        }
        return out;
    }

    /** A small square key for a chart legend. */
    public static void key(GuiGraphicsExtractor g, int x, int y, int colour) {
        g.fill(x, y + 1, x + 6, y + 7, colour);
    }

    /** A thin scroll bar for a scrolling page; nothing when it all fits. */
    public static void scrollbar(GuiGraphicsExtractor g, int x, int top, int bottom, int scroll, int visible, int total) {
        if (total <= visible || bottom - top < 6) return;
        g.fill(x, top, x + 3, bottom, 0x30FFFFFF);
        int track = bottom - top;
        int thumb = Math.max(10, track * visible / total);
        int thumbY = top + (track - thumb) * scroll / Math.max(1, total - visible);
        g.fill(x, thumbY, x + 3, thumbY + thumb, 0xFFB0B0B8);
    }
}
