package com.epic60869.sky2m.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;

/**
 * One frame of a menu in the Cards style ({@link Sky2MCards}): the window with its top bar (back, title, buttons, the
 * close cross), pill tab rows, and a page under them that scrolls as a whole. It remembers where every clickable thing
 * was drawn, so a screen hands its clicks and scrolling to {@link #click} and {@link #scroll}. Keep one per screen and
 * call {@link #begin} at the start of each frame.
 */
public final class Sky2MCardsPage {
    /** A clickable thing drawn this frame; {@code right} runs on a right-click (may be null). */
    public record Hit(int x0, int y0, int x1, int y1, Runnable action, Runnable right) {}

    /** A stat tile: a coloured label over a value (colour codes allowed). */
    public record Tile(String label, String value, int colour) {}

    /** A slice of a donut chart: its name (colour codes allowed), what it's worth and its colour (0 = the next slice colour). */
    public record Slice(String name, double value, int colour) {}

    private final List<Hit> hits = new ArrayList<>();
    private Font font;
    private int mouseX, mouseY;
    /** The window. */
    public int x, y, w, h;
    private int barLeft, barRight;
    /** The page's scroll in pixels, kept between frames. */
    public int scroll;
    private int pageHeight, pageTop, pageBottom;
    private boolean inPage;
    private List<Component> tooltip;

    /**
     * Starts a frame: dims the world, draws the window ({@code maxW} wide at most, centred, the screen's height less a
     * margin) and forgets last frame's clicks.
     */
    public void begin(GuiGraphicsExtractor g, Font font, int screenW, int screenH, int maxW, int mouseX, int mouseY) {
        this.font = font;
        this.mouseX = mouseX;
        this.mouseY = mouseY;
        hits.clear();
        tooltip = null;
        w = Math.min(maxW, screenW - 20);
        h = screenH - 20;
        x = (screenW - w) / 2;
        y = 10;
        g.fill(0, 0, screenW, screenH, 0x90000000);
        Sky2MCards.window(g, x, y, w, h);
        barLeft = x + 8;
        barRight = x + w - 8;
    }

    private int barButtonY() {
        return y + (Sky2MCards.BAR_H - 16) / 2;
    }

    /** "‹ Back" at the bar's left, for a menu opened from another. */
    public void back(GuiGraphicsExtractor g, Runnable action) {
        barButton(g, "‹ Back", false, action);
        barLeft += 2;
    }

    /** The menu's name in aqua. */
    public void title(GuiGraphicsExtractor g, String text) {
        barLeft = Sky2MCards.title(g, font, text, barLeft, y) + 10;
    }

    /** Text after the title, cut to the room left in the bar. */
    public void barText(GuiGraphicsExtractor g, String text, int colour) {
        String fit = font.plainSubstrByWidth(text, Math.max(0, barRight - barLeft - 8));
        g.text(font, fit, barLeft, y + (Sky2MCards.BAR_H - 8) / 2, colour, false);
        barLeft += font.width(fit) + 8;
    }

    /** A button after the title; a null action greys it out. */
    public void barButton(GuiGraphicsExtractor g, String text, boolean chosen, Runnable action) {
        int bw = text.length() <= 2 ? 16 : Sky2MCards.buttonWidth(font, text);
        button(g, text, barLeft, barButtonY(), bw, 16, chosen, action);
        barLeft += bw + 4;
    }

    /** A button at the bar's right end (right to left, before the cross). */
    public void barRightButton(GuiGraphicsExtractor g, String text, boolean chosen, Runnable action) {
        int bw = Sky2MCards.buttonWidth(font, text);
        barRight -= bw;
        button(g, text, barRight, barButtonY(), bw, 16, chosen, action);
        barRight -= 4;
    }

    private long copiedAt;
    /** Whether the click being handled had Shift held. */
    private boolean shiftClick;
    private String copyState;

    /**
     * Copy at the bar's right end: copies the window as a picture, to paste into Discord. Shift-click runs
     * {@code shiftCopy} instead when it's given (a menu's old copy-as-text).
     */
    public void copyButton(GuiGraphicsExtractor g, Runnable shiftCopy) {
        boolean recent = copyState != null && System.currentTimeMillis() - copiedAt < 2_500L;
        String label = recent ? copyState : "Copy";
        int bw = Sky2MCards.buttonWidth(font, "Copying...");
        barRight -= bw;
        int wx = x, wy = y, ww = w, wh = h;
        Hit hit = button(g, label, barRight, barButtonY(), bw, 16, false, () -> {
            if (shiftCopy != null && shiftClick) {
                shiftCopy.run();
                copyState = "Copied text";
                copiedAt = System.currentTimeMillis();
                return;
            }
            copyState = "Copying...";
            copiedAt = System.currentTimeMillis();
            Sky2MCopyImage.copy(wx, wy, ww, wh, error -> {
                copyState = error == null ? "Copied!" : "Failed";
                copiedAt = System.currentTimeMillis();
                if (error != null) com.epic60869.sky2m.features.core.Sky2MAlerts.chat(Component.literal("Couldn't copy the menu: " + error + ".")
                    .withStyle(net.minecraft.ChatFormatting.RED));
            });
        });
        if (hover(hit)) tooltip(List.of(Component.literal("Copy this menu as a picture"),
            Component.literal(shiftCopy == null ? "§7Paste it into Discord." : "§7Paste it into Discord. Shift-click to copy it as text.")));
        barRight -= 4;
    }

    /** A search or number field at the bar's right end, {@code fieldW} wide. */
    public void barField(GuiGraphicsExtractor g, EditBox box, int fieldW) {
        barRight -= fieldW;
        field(g, box, barRight, barButtonY(), fieldW);
        barRight -= 6;
    }

    /** The close cross at the bar's right end; call it before the other right-side buttons. */
    public void close(GuiGraphicsExtractor g, Runnable action) {
        int cross = barRight - font.width("✕");
        Hit hit = add(new Hit(cross - 3, y + 2, barRight + 3, y + Sky2MCards.BAR_H - 2, action, null));
        Sky2MCards.close(g, font, cross, y, hover(hit));
        barRight = cross - 10;
    }

    /** A grey button (blue when {@code chosen}); a null action greys it out. Returns its hit (null when greyed). */
    public Hit button(GuiGraphicsExtractor g, String text, int bx, int by, int bw, int bh, boolean chosen, Runnable action) {
        Hit hit = action == null ? null : hit(bx, by, bx + bw, by + bh, action);
        Sky2MCards.button(g, font, action == null ? "§8" + text : text, bx, by, bw, bh, hit != null && hover(hit), chosen);
        return hit;
    }

    /**
     * An {@link EditBox} drawn as a Cards field at fx, fy ({@code fw} wide, 16 high): a dark box, blue-edged while
     * typing. Places the box inside it each frame (it should be unbordered).
     */
    public void field(GuiGraphicsExtractor g, EditBox box, int fx, int fy, int fw) {
        Sky2MGuiStyle.placeSearch(box, fx, fy, fw);
        box.setTextColor(Sky2MCards.TEXT);
        g.fill(fx, fy, fx + fw, fy + 16, 0xFF15151A);
        g.outline(fx, fy, fw, 16, box.isFocused() ? Sky2MCards.BLUE_EDGE : 0xFF4A4A54);
    }

    /** Whether a click lands on a field drawn with {@link #field} (or {@link #barField}). */
    public static boolean inField(EditBox box, double mx, double my) {
        return Sky2MGuiStyle.inField(box, mx, my);
    }

    /**
     * A row of pill tabs from x0 at row y, wrapping onto more rows within the window; {@code open} is the open one
     * (-1 for none) and {@code muted} greys a tab. Returns the y under the last row.
     */
    public int tabs(GuiGraphicsExtractor g, int x0, int rowY, int right, List<String> labels, int open, boolean[] muted, IntConsumer pick) {
        int pillH = 16, px = x0, py = rowY;
        int[][] at = new int[labels.size()][];
        int[] widths = new int[labels.size()];
        for (int i = 0; i < labels.size(); i++) {
            widths[i] = font.width(labels.get(i)) + 16;
            if (px > x0 && px + widths[i] + 4 > right) {
                px = x0;
                py += pillH + 6;
            }
            at[i] = new int[]{px, py};
            px += widths[i];
        }
        int rowStart = 0;
        for (int i = 1; i <= labels.size(); i++) {
            if (i == labels.size() || at[i][1] != at[rowStart][1]) {
                if (labels.isEmpty()) break;
                int x1 = at[i - 1][0] + widths[i - 1];
                Sky2MCards.pills(g, at[rowStart][0] - 2, at[rowStart][1] - 2, x1 - at[rowStart][0] + 4, pillH + 4);
                rowStart = i;
            }
        }
        for (int i = 0; i < labels.size(); i++) {
            int index = i;
            Hit hit = hit(at[i][0], at[i][1], at[i][0] + widths[i], at[i][1] + pillH, () -> {
                pick.accept(index);
                scroll = 0;
            });
            Sky2MCards.pill(g, font, labels.get(i), at[i][0], at[i][1], widths[i], pillH, i == open, hover(hit), muted != null && muted[i]);
        }
        return labels.isEmpty() ? rowY : py + pillH + 2;
    }

    /** The width {@link #tabs} needs for these labels on one row. */
    public int tabsWidth(List<String> labels) {
        int out = 0;
        for (String label : labels) out += font.width(label) + 16;
        return out;
    }

    /** Starts the scrolling page at {@code top}, down to the window's bottom; returns the y to draw its first line at. */
    public int pageStart(GuiGraphicsExtractor g, int top) {
        pageTop = top;
        pageBottom = y + h - 6;
        scroll = Math.clamp(scroll, 0, Math.max(0, pageHeight - (pageBottom - pageTop)));
        g.enableScissor(x + 1, pageTop, x + w - 1, pageBottom);
        inPage = true;
        return pageTop - scroll;
    }

    /** Ends the page; {@code end} is the y under the last thing drawn on it. */
    public void pageEnd(GuiGraphicsExtractor g, int end) {
        g.disableScissor();
        inPage = false;
        pageHeight = end + 4 - (pageTop - scroll);
        Sky2MCards.scrollbar(g, x + w - 8, pageTop, pageBottom, scroll, pageBottom - pageTop, pageHeight);
    }

    /** The page's left edge and width for cards. */
    public int pageX() {
        return x + 10;
    }

    public int pageW() {
        return w - 24;
    }

    /** Whether y0..y1 on the page can be seen (worth drawing). */
    public boolean visible(int y0, int y1) {
        return !inPage || y1 > pageTop && y0 < pageBottom;
    }

    /** Records a click; on the page it's cut to what's visible (and null when scrolled away). */
    public Hit hit(int x0, int y0, int x1, int y1, Runnable action) {
        return hit(x0, y0, x1, y1, action, null);
    }

    public Hit hit(int x0, int y0, int x1, int y1, Runnable action, Runnable right) {
        if (inPage) {
            if (y1 <= pageTop || y0 >= pageBottom) return null;
            y0 = Math.max(y0, pageTop);
            y1 = Math.min(y1, pageBottom);
        }
        return add(new Hit(x0, y0, x1, y1, action, right));
    }

    private Hit add(Hit hit) {
        hits.add(hit);
        return hit;
    }

    public boolean hover(Hit hit) {
        return hit != null && mouseX >= hit.x0() && mouseX < hit.x1() && mouseY >= hit.y0() && mouseY < hit.y1();
    }

    /** Whether the mouse is over x0..x1, y0..y1 (and, on the page, over its visible part). */
    public boolean hover(int x0, int y0, int x1, int y1) {
        if (inPage && (mouseY < pageTop || mouseY >= pageBottom)) return false;
        return mouseX >= x0 && mouseX < x1 && mouseY >= y0 && mouseY < y1;
    }

    /** A tooltip to draw at the end of the frame ({@link #finish}). */
    public void tooltip(List<Component> lines) {
        tooltip = lines;
    }

    /** Draws the tooltip set this frame, if any. Call after the screen's widgets. */
    public void finish(GuiGraphicsExtractor g) {
        if (tooltip != null) g.setComponentTooltipForNextFrame(font, tooltip, mouseX, mouseY);
    }

    /** Runs what was clicked; true when something was. */
    public boolean click(MouseButtonEvent event) {
        boolean right = event.button() == InputConstants.MOUSE_BUTTON_RIGHT;
        shiftClick = event.hasShiftDown();
        if (!right && event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        for (Hit hit : List.copyOf(hits)) {
            if (event.x() < hit.x0() || event.x() >= hit.x1() || event.y() < hit.y0() || event.y() >= hit.y1()) continue;
            Runnable action = right ? hit.right() : hit.action();
            if (action == null) continue;
            Sky2MGuiStyle.click();
            action.run();
            return true;
        }
        return false;
    }

    public void scroll(double amount) {
        scroll = Math.max(0, scroll - (int) Math.signum(amount) * 24);
    }

    // ----- Drawing helpers -----

    /** A row of tiles across {@code tw}; returns the y under it. */
    public int tiles(GuiGraphicsExtractor g, int tx, int ty, int tw, List<Tile> tiles) {
        if (tiles.isEmpty()) return ty;
        int gap = 4, n = tiles.size(), each = (tw - gap * (n - 1)) / n;
        if (visible(ty, ty + Sky2MCards.TILE_H)) {
            for (int i = 0; i < n; i++) {
                Tile t = tiles.get(i);
                Sky2MCards.tile(g, font, tx + i * (each + gap), ty, i == n - 1 ? tw - i * (each + gap) : each, t.label(), t.colour(), t.value());
            }
        }
        return ty + Sky2MCards.TILE_H + 6;
    }

    /**
     * A card with a donut of the slices (largest first is best; only positive ones count) with {@code middleLabel}
     * and {@code middle} in its hole, and a legend of each slice with its share and worth, in two columns when there's
     * room. Returns the y under the card.
     */
    public int donutCard(GuiGraphicsExtractor g, int cx, int cy, int cw, String title, List<Slice> slices,
                         String middleLabel, String middle, java.util.function.DoubleFunction<String> money) {
        List<Slice> legend = new ArrayList<>();
        double total = 0;
        for (Slice sl : slices) {
            if (sl.value() <= 0) continue;
            legend.add(sl);
            total += sl.value();
        }
        int radius = 34, legendX = cx + 14 + radius * 2 + 16, legendW = cx + cw - 8 - legendX;
        int columns = legendW >= 330 && legend.size() > 6 ? 2 : 1, perColumn = Math.max(1, (legend.size() + columns - 1) / columns);
        int cardH = Sky2MCards.CARD_HEAD + Math.max(radius * 2 + 12, perColumn * 10 + 12);
        if (!visible(cy, cy + cardH)) return cy + cardH + 6;
        Sky2MCards.card(g, font, cx, cy, cw, cardH, title);
        int top = cy + Sky2MCards.CARD_HEAD + 6;
        double[] values = new double[legend.size()];
        int[] colours = new int[Math.max(1, legend.size())];
        for (int i = 0; i < legend.size(); i++) {
            values[i] = legend.get(i).value();
            colours[i] = legend.get(i).colour() != 0 ? legend.get(i).colour() : Sky2MCards.SLICES[i % Sky2MCards.SLICES.length];
        }
        Sky2MCards.donut(g, font, cx + 14 + radius, top + radius, radius, values, colours, middleLabel, middle);
        if (legend.isEmpty()) {
            g.text(font, "Nothing with a price yet.", legendX, top + 4, Sky2MCards.DIM, false);
            return cy + cardH + 6;
        }
        int colW = legendW / columns;
        for (int i = 0; i < legend.size(); i++) {
            Slice sl = legend.get(i);
            int lx = legendX + (i / perColumn) * colW, ly = top + (i % perColumn) * 10;
            String value = money.apply(sl.value());
            String share = String.format(Locale.US, "%.2f%%", sl.value() * 100 / total);
            int valueX = lx + colW - 10 - font.width(value), shareX = lx + colW - 10 - 44 - font.width(share);
            Sky2MCards.key(g, lx, ly, colours[i]);
            g.text(font, font.plainSubstrByWidth(sl.name(), Math.max(0, shareX - lx - 14)), lx + 10, ly, Sky2MCards.TEXT, false);
            g.text(font, share, shareX, ly, Sky2MCards.AQUA, false);
            g.text(font, value, valueX, ly, Sky2MCards.GOLD, false);
        }
        return cy + cardH + 6;
    }

    /** The largest {@code most} slices as they are, the rest added up as a grey "Other". */
    public static List<Slice> top(List<Slice> slices, int most) {
        List<Slice> sorted = new ArrayList<>(slices);
        sorted.removeIf(s -> s.value() <= 0);
        sorted.sort((a, b) -> Double.compare(b.value(), a.value()));
        if (sorted.size() <= most) return sorted;
        double other = 0;
        for (int i = most; i < sorted.size(); i++) other += sorted.get(i).value();
        List<Slice> out = new ArrayList<>(sorted.subList(0, most));
        out.add(new Slice("§7Other", other, 0xFF707078));
        return out;
    }

    /** A card's title, plus a faint hint on its right. */
    public void card(GuiGraphicsExtractor g, int cx, int cy, int cw, int ch, String title, String hint) {
        if (!visible(cy, cy + ch)) return;
        Sky2MCards.card(g, font, cx, cy, cw, ch, title);
        if (hint != null && !hint.isEmpty()) {
            String fit = font.plainSubstrByWidth(hint, cw / 2);
            g.text(font, fit, cx + cw - 8 - font.width(fit), cy + 6, Sky2MCards.FAINT, false);
        }
    }

    /** A list row's striped or hovered background. */
    public void rowBackground(GuiGraphicsExtractor g, int rx0, int ry0, int rx1, int ry1, int index, boolean hovered, boolean selected) {
        if (selected) g.fill(rx0, ry0, rx1, ry1, 0x402F6FE4);
        else if (hovered) g.fill(rx0, ry0, rx1, ry1, Sky2MCards.ROW_HOVER);
        else if (index % 2 == 1) g.fill(rx0, ry0, rx1, ry1, Sky2MCards.ROW_ALT);
    }

    /** A message in the middle of a short card. Returns the y under it. */
    public int message(GuiGraphicsExtractor g, int cx, int cy, int cw, String text) {
        List<net.minecraft.util.FormattedCharSequence> lines = font.split(Component.literal(text), cw - 24);
        int ch = 20 + lines.size() * 10;
        Sky2MCards.card(g, font, cx, cy, cw, ch, null);
        int ly = cy + 10;
        for (var line : lines) {
            g.text(font, line, cx + (cw - font.width(line)) / 2, ly, Sky2MCards.DIM, false);
            ly += 10;
        }
        return cy + ch;
    }

    /** "2.0k", "187.2k", "13". */
    public static String compact(long amount) {
        if (amount < 1_000) return String.valueOf(amount);
        if (amount < 1_000_000) return String.format(Locale.US, "%.1fk", amount / 1_000.0);
        return String.format(Locale.US, "%.1fm", amount / 1_000_000.0);
    }

    public Font font() {
        return font;
    }
}
