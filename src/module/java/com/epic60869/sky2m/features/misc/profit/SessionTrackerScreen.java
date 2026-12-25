package com.epic60869.sky2m.features.misc.profit;

import com.epic60869.sky2m.gui.Sky2MCards;
import com.epic60869.sky2m.gui.Sky2MGuiStyle;
import com.epic60869.sky2m.custom.RepoItems;
import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.features.FeatureConfigs;
import com.epic60869.sky2m.features.tracker.DungeonDropTracker;
import com.epic60869.sky2m.features.tracker.TrackerDrops;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import com.epic60869.sky2m.features.mining.dwarven.NucleusTracker;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * /s2 session: one section per day, with a Total tab and a tab for every profit tracker (today, or a past day with the
 * arrows or the All Days list). The green profit at the top is worked out again with the latest prices every Price
 * Refresh seconds. The Total tab lists every tracker; click one to open its tab.
 *
 * <p>Drawn like the /s2 settings ({@link Sky2MGuiStyle}), the same as /s2 leaderboard and /s2 collections: a header bar
 * with the title, a toolbar with the views and tracker tabs as category-style entries and MoulConfig buttons, and the
 * day's numbers in a panel's sunken box. Every clickable thing is recorded where it was drawn, so clicks hit what's seen.
 */
public final class SessionTrackerScreen extends Screen {
    private static final int ROW = 14, DROP_ROW = 18, GOLD = 0xFFFFD35A, GREEN = 0xFF55FF55, RED = 0xFFFF5555;
    /** Secondary text, between the settings' grey and dark grey (as in /s2 collections). */
    private static final int GREY = 0xFF808080;
    /**
     * The tabs: every profit tracker (shown after Total), then Dungeons (from /s2 tracker's chests), then Kuudra (its
     * Free and Paid chests), then Crystal Nucleus bundles, then Total. The three after the trackers are the chest tabs.
     */
    private static final int DUNGEON_TAB = SessionTracker.ACTIVITIES.length, KUUDRA_TAB = DUNGEON_TAB + 1,
        NUCLEUS_TAB = KUUDRA_TAB + 1, TOTAL = NUCLEUS_TAB + 1;

    private static boolean chestTab(int t) {
        return t == DUNGEON_TAB || t == KUUDRA_TAB || t == NUCLEUS_TAB;
    }

    /** -1 is this session, 0 the last game's, and so on. */
    private int index;
    private int tab = TOTAL;
    private int scroll;
    private boolean confirmDelete;
    private boolean showDays;

    /** A clickable thing drawn this frame. */
    private record Hit(int x0, int y0, int x1, int y1, Runnable action) {}

    private final List<Hit> hits = new ArrayList<>();
    /** What right-clicking does where it's drawn: a drop's row cycles its price source. */
    private final List<Hit> rightHits = new ArrayList<>();
    /** The Price Source the drops were last priced by (what an item's Default means). */
    private FeatureConfigs.ProfitPriceSource priceSource = FeatureConfigs.ProfitPriceSource.INSTANT_SELL;

    /** The profit and item values, worked out again every Price Refresh seconds. */
    private long pricedAt;
    private final double[] profits = new double[TOTAL];
    private final boolean[] unknown = new boolean[TOTAL];
    private final List<List<Item>> items = new ArrayList<>();
    private final Map<Integer, Double> dayProfits = new java.util.HashMap<>();
    /** A chest tab's day: its chests' loot and costs, how many, the first one's time and the time spent (0 if unknown). */
    private record ChestDay(TrackerDrops.Day day, int chests, long first, long ms) {}

    /** The shown day's dungeon and Kuudra chests, read with the prices (by tab - DUNGEON_TAB). */
    private final ChestDay[] chestDays = {
        new ChestDay(new TrackerDrops.Day(SessionTracker.DUNGEONS, List.of(), 0, 0), 0, 0, 0),
        new ChestDay(new TrackerDrops.Day(SessionTracker.KUUDRA, List.of(), 0, 0), 0, 0, 0),
        new ChestDay(new TrackerDrops.Day(SessionTracker.NUCLEUS, List.of(), 0, 0), 0, 0, 0)};

    private ChestDay chest(int t) {
        return chestDays[t - DUNGEON_TAB];
    }

    private static net.minecraft.ChatFormatting tabColour(int t) {
        return t == DUNGEON_TAB ? SessionTracker.DUNGEON_COLOUR : t == KUUDRA_TAB ? SessionTracker.KUUDRA_COLOUR
            : t == NUCLEUS_TAB ? SessionTracker.NUCLEUS_COLOUR : SessionTracker.colour(SessionTracker.ACTIVITIES[t]);
    }

    private record Item(String id, String name, long amount, double value) {}

    private SessionTrackerScreen(int index) {
        super(Component.literal("Session Tracker"));
        this.index = index;
        tab = busiestTab();
    }

    public static int open(int index) {
        Compat.queueOpenScreen(new SessionTrackerScreen(index));
        return 1;
    }

    private SessionTracker.Session session() {
        return SessionTracker.session(index);
    }

    private boolean live() {
        return index < 0;
    }

    /** The activity you did most, or Total if you did more than one (or none). */
    private int busiestTab() {
        SessionTracker.Session s = session();
        int found = -1;
        for (int i = 0; i < TOTAL; i++) {
            if (!(i == DUNGEON_TAB ? s.hasDungeons() : i == KUUDRA_TAB ? s.hasKuudra() : i == NUCLEUS_TAB ? s.hasNucleus() : s.has(SessionTracker.ACTIVITIES[i]))) continue;
            if (found >= 0) return TOTAL;
            found = i;
        }
        return found < 0 ? TOTAL : found;
    }

    /** Whether this tab's activity was done on the shown day, from what the last reprice read. */
    private boolean done(SessionTracker.Session s, int t) {
        return chestTab(t) ? chest(t).chests() > 0 : s.has(SessionTracker.ACTIVITIES[t]);
    }

    /** How long this tab's activity went on for on the shown day. */
    private long timeOf(SessionTracker.Session s, int t) {
        if (chestTab(t)) return chest(t).ms();
        ProfitTracker.Stats stats = s.get(SessionTracker.ACTIVITIES[t]);
        return stats == null ? 0 : stats.activeMs;
    }

    private void reprice(boolean force) {
        FeatureConfigs.SessionTrackerSettings c = SessionTracker.config();
        long every = (c == null ? 30 : Math.clamp(c.priceRefreshSeconds, 5, 300)) * 1000L;
        long now = System.currentTimeMillis();
        if (!force && now - pricedAt < every && items.size() == TOTAL) return;
        pricedAt = now;
        dayProfits.clear();
        FeatureConfigs.ProfitPriceSource source = c == null || c.priceSource == null ? FeatureConfigs.ProfitPriceSource.INSTANT_SELL : c.priceSource;
        priceSource = source;
        items.clear();
        SessionTracker.Session s = session();
        for (int i = 0; i < DUNGEON_TAB; i++) {
            ProfitTracker.Preset preset = SessionTracker.ACTIVITIES[i];
            ProfitTracker.Stats stats = s.get(preset);
            boolean[] u = {false};
            profits[i] = SessionTracker.profit(preset, stats, u);
            unknown[i] = u[0];
            List<Item> list = new ArrayList<>();
            if (stats != null) {
                for (Map.Entry<String, Long> e : stats.items.entrySet()) {
                    double unit = ProfitItemPrices.price(e.getKey(), source);
                    list.add(new Item(e.getKey(), ProfitTrackerHud.name(e.getKey()), e.getValue(), unit > 0 ? unit * e.getValue() : -1));
                }
            }
            list.sort(Comparator.comparingDouble(Item::value).reversed());
            items.add(list);
        }
        // Dungeon chests keep the worth they had when claimed, as in /s2 tracker, so these aren't priced again.
        // Kuudra chests too: worth what the Kuudra chest profit panel said when each was opened.
        chestDays[0] = new ChestDay(s.dungeons(), s.dungeonChests(), s.firstChest(), s.dungeonMs());
        chestDays[1] = new ChestDay(s.kuudra(), s.kuudraChests(), s.firstKuudraChest(), 0);
        for (int t = DUNGEON_TAB; t <= KUUDRA_TAB; t++) {
            TrackerDrops.Day day = chest(t).day();
            profits[t] = day.profit();
            unknown[t] = false;
            List<Item> loot = new ArrayList<>();
            for (DungeonDropTracker.Row row : DungeonDropTracker.rows(day.drops(), null, "")) {
                loot.add(new Item(row.id(), row.name(), row.count(), row.value() > 0 ? row.value() : -1));
            }
            items.add(loot);
        }
        // Crystal Nucleus bundles you picked up, rarest first, priced now.
        List<Item> bundle = new ArrayList<>();
        List<Map.Entry<String, Long>> bundleLoot = new ArrayList<>(s.nucleusLoot.entrySet());
        bundleLoot.removeIf(e -> e.getKey().equals(NucleusTracker.HOTM_EXP));
        bundleLoot.sort(NucleusTracker.RAREST_FIRST);
        for (Map.Entry<String, Long> e : bundleLoot) {
            String id = NucleusTracker.itemId(e.getKey());
            double unit = id == null ? 0 : ProfitItemPrices.price(id, source);
            bundle.add(new Item(id == null ? "" : id, NucleusTracker.colour(e.getKey()).toString() + e.getKey(),
                e.getValue(), unit > 0 ? unit * e.getValue() : -1));
        }
        items.add(bundle);
        double worth = s.nucleusProfit(source);
        chestDays[2] = new ChestDay(new TrackerDrops.Day(SessionTracker.NUCLEUS, List.of(), worth, 0), (int) s.nucleusRuns, s.nucleusFirst, 0);
        profits[NUCLEUS_TAB] = worth;
        unknown[NUCLEUS_TAB] = false;
    }

    private double shownProfit() {
        if (tab < TOTAL) return profits[tab];
        double total = 0;
        for (double p : profits) total += p;
        return total;
    }

    private double dayProfit(int dayIndex, SessionTracker.Session session) {
        return dayProfits.computeIfAbsent(dayIndex, ignored -> SessionTracker.profit(session));
    }

    private void go(int newIndex) {
        index = newIndex;
        scroll = 0;
        confirmDelete = false;
        tab = busiestTab();
        reprice(true);
    }

    /** Opens a day from the All Days list or its bar on the chart, on its Total tab. */
    private void openDay(int dayIndex) {
        index = dayIndex;
        showDays = false;
        scroll = 0;
        tab = TOTAL;
        reprice(true);
    }

    // ----- Layout -----

    private int left() { return 10; }
    private int top() { return 10; }
    private int panelWidth() { return width - 20; }
    private int panelHeight() { return height - 20; }
    private int toolbarTop() { return top() + 29; }
    private int toolbarRow() { return toolbarTop() + 4; }
    /** One row for the views, the day and the buttons; under it (on a day) the tracker tabs, as many rows as they need. */
    private int toolbarHeight() { return 24 + (showDays ? 0 : 18 * (tabLayout()[TOTAL][1] + 1)); }
    private int contentTop() { return toolbarTop() + toolbarHeight() + 4; }
    /** The sunken box the day or the list sits in; on a day, under the big profit. */
    private int insetLeft() { return left() + 9; }
    private int insetRight() { return left() + panelWidth() - 9; }
    private int insetTop() { return contentTop() + (showDays ? 16 : 28); }
    private int insetBottom() { return top() + panelHeight() - 10; }
    /** List rows span these x's (the scroll bar is right of them). */
    private int rowLeft() { return insetLeft() + 3; }
    private int rowRight() { return insetRight() - 12; }

    /** Tab {@code pos} 0 is Total, then the trackers in order. */
    private static int tabAt(int pos) {
        return pos == 0 ? TOTAL : pos - 1;
    }

    private static String tabLabel(int t) {
        if (t == TOTAL) return "Total";
        return t == DUNGEON_TAB ? SessionTracker.DUNGEONS : t == KUUDRA_TAB ? SessionTracker.KUUDRA
            : t == NUCLEUS_TAB ? SessionTracker.NUCLEUS : SessionTracker.name(SessionTracker.ACTIVITIES[t]);
    }

    /**
     * Where each tracker tab goes ({x, row}, by position), wrapping onto another row when the screen is too narrow for
     * all 12 on one, so none is cut off at a large GUI scale.
     */
    private int[][] tabLayout() {
        int[][] out = new int[TOTAL + 1][];
        int x0 = left() + 12, right = left() + panelWidth() - 12, x = x0, row = 0;
        for (int pos = 0; pos <= TOTAL; pos++) {
            int w = font.width(tabLabel(tabAt(pos)));
            if (x > x0 && x + w > right) {
                x = x0;
                row++;
            }
            out[pos] = new int[]{x, row};
            x += w + 10;
        }
        return out;
    }

    // ----- Drawing -----

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        reprice(false);
        if (com.epic60869.sky2m.gui.Sky2MCards.on()) {
            hits.clear();
            rightHits.clear();
            copyTip = false;
            renderCards(g, mouseX, mouseY);
            super.extractRenderState(g, mouseX, mouseY, delta);
            if (copyTip) g.setComponentTooltipForNextFrame(font, List.of(Component.literal("Copy this menu as a picture"),
                Component.literal("§7Paste it into Discord. Shift-click to copy it as text.")), mouseX, mouseY);
            return;
        }
        Sky2MGuiStyle.backdrop(g, width, height);
        Sky2MGuiStyle.panel(g, left(), top(), panelWidth(), panelHeight(), true);
        Sky2MGuiStyle.header(g, font, left() + 4, top() + 5, panelWidth() - 9, Sky2MGuiStyle.title("Session"));
        hits.clear();
        rightHits.clear();
        drawToolbar(g, mouseX, mouseY);

        Sky2MGuiStyle.panel(g, left() + 4, contentTop(), panelWidth() - 9, insetBottom() + 5 - contentTop(), false);
        if (showDays) {
            // The hint sits where the settings put a category's description.
            g.text(font, font.plainSubstrByWidth("Click a day (or its bar) to open its total and tracker breakdown.",
                insetRight() - insetLeft() - 2), insetLeft() + 1, contentTop() + 5, Sky2MGuiStyle.DESCRIPTION, true);
            Sky2MGuiStyle.inset(g, insetLeft(), insetTop(), insetRight(), insetBottom());
            drawDays(g, mouseX, mouseY);
        } else {
            drawDay(g, mouseX, mouseY);
        }
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    /**
     * The views (this day, or every day) as category-style entries, then the day with the arrows (older to the right)
     * and Copy/Delete as MoulConfig buttons; on a day, the tracker tabs below.
     */
    private void drawToolbar(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        Sky2MGuiStyle.panel(g, left() + 4, toolbarTop(), panelWidth() - 9, toolbarHeight(), false);
        int x = left() + 12;
        x += entry(g, "Day", x, toolbarRow(), !showDays, mouseX, mouseY, () -> {
            showDays = false;
            scroll = 0;
        }) + 12;
        x += entry(g, "All Days", x, toolbarRow(), showDays, mouseX, mouseY, () -> {
            showDays = true;
            scroll = 0;
        }) + 12;
        if (showDays) {
            int days = SessionTracker.pastSessions() + 1;
            String count = days + (days == 1 ? " day" : " days");
            g.text(font, count, left() + panelWidth() - 12 - font.width(count), toolbarRow() + 4, GREY, false);
            return;
        }

        // Copy this day (or this tracker) as text, to paste in Discord; Delete (twice) a past day.
        int right = left() + panelWidth() - 10;
        if (!live()) {
            int bw = Sky2MGuiStyle.buttonWidth(font, "Delete");
            right -= bw;
            button(g, confirmDelete ? "Sure?" : "Delete", right, toolbarRow(), bw, mouseX, mouseY, () -> {
                if (!confirmDelete) {
                    confirmDelete = true;
                    return;
                }
                SessionTracker.delete(index);
                go(Math.min(index, SessionTracker.pastSessions() - 1));
            });
            right -= 4;
        }
        boolean justCopied = System.currentTimeMillis() - copiedAt < 2_000L;
        int bw = Sky2MGuiStyle.buttonWidth(font, "Copied!");
        right -= bw;
        button(g, justCopied ? "Copied!" : "Copy", right, toolbarRow(), bw, mouseX, mouseY, () -> {
            minecraft.keyboardHandler.setClipboard(exportText());
            copiedAt = System.currentTimeMillis();
        });

        // Which day: this one, or a past one with the arrows (older to the right).
        x += 8;
        g.fill(x - 10, toolbarRow() + 2, x - 9, toolbarRow() + 14, Sky2MGuiStyle.LINE);
        SessionTracker.Session s = session();
        int last = SessionTracker.pastSessions() - 1;
        if (index > -1) button(g, "◀", x, toolbarRow(), 16, mouseX, mouseY, () -> go(index - 1));
        x += 20;
        String which = live() ? "Today · " + SessionTracker.date(s.started)
            : SessionTracker.date(s.started) + " · Day " + (index + 1) + "/" + (last + 1);
        which = font.plainSubstrByWidth(which, Math.max(0, right - 26 - x));
        g.text(font, which, x, toolbarRow() + 4, Sky2MGuiStyle.TEXT, false);
        x += font.width(which) + 4;
        if (index < last && x + 16 <= right - 4) button(g, "▶", x, toolbarRow(), 16, mouseX, mouseY, () -> go(index + 1));

        int[][] layout = tabLayout();
        for (int pos = 0; pos <= TOTAL; pos++) {
            int t = tabAt(pos);
            entry(g, tabLabel(t), layout[pos][0], toolbarRow() + 18 * (layout[pos][1] + 1), tab == t, mouseX, mouseY, () -> {
                tab = t;
                scroll = 0;
            });
        }
    }

    /** A category-style toolbar entry, clickable; returns its width. */
    private int entry(GuiGraphicsExtractor g, String text, int x, int y, boolean selected, int mouseX, int mouseY, Runnable action) {
        int w = font.width(text);
        Hit hit = new Hit(x - 3, y, x + w + 3, y + 16, action);
        hits.add(hit);
        return Sky2MGuiStyle.category(g, font, text, x, y + 4, selected, inside(hit, mouseX, mouseY));
    }

    private void button(GuiGraphicsExtractor g, String text, int x, int y, int w, int mouseX, int mouseY, Runnable action) {
        Hit hit = new Hit(x, y, x + w, y + 16, action);
        hits.add(hit);
        Sky2MGuiStyle.button(g, font, text, x, y, w, 16, inside(hit, mouseX, mouseY));
    }

    private static boolean inside(Hit hit, double x, double y) {
        return x >= hit.x0() && x < hit.x1() && y >= hit.y0() && y < hit.y1();
    }

    // ----- All days -----

    private static final int CHART_DAYS = 30, CHART_H = 64;

    /** The 30-day chart, then every day as a row (today first) with its profit; click either to open the day. */
    private void drawDays(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int rowY = drawChart(g, insetLeft() + 6, insetTop() + 5, insetRight() - 6 - (insetLeft() + 6), mouseX, mouseY) + 8;
        int visible = Math.max(1, (insetBottom() - 2 - rowY) / ROW);
        int count = SessionTracker.pastSessions() + 1;
        scroll = Math.clamp(scroll, 0, Math.max(0, count - visible));
        for (int row = 0; row < visible && row + scroll < count; row++) {
            int dayIndex = row + scroll == 0 ? -1 : row + scroll - 1;
            SessionTracker.Session daySession = SessionTracker.session(dayIndex);
            int ry = rowY + row * ROW;
            Hit hit = new Hit(rowLeft(), ry, rowRight(), ry + ROW, () -> openDay(dayIndex));
            hits.add(hit);
            if (inside(hit, mouseX, mouseY)) g.fill(rowLeft(), ry, rowRight(), ry + ROW, Sky2MGuiStyle.ROW_HOVER);
            else if ((row + scroll) % 2 == 1) g.fill(rowLeft(), ry, rowRight(), ry + ROW, Sky2MGuiStyle.ROW);
            double value = dayProfit(dayIndex, daySession);
            String profit = signed(value);
            int profitX = rowRight() - 4 - font.width(profit);
            String when = dayIndex < 0 ? "Today" : SessionTracker.date(daySession.started);
            g.text(font, font.plainSubstrByWidth(when, Math.max(0, profitX - rowLeft() - 10)), rowLeft() + 3, ry + 3,
                dayIndex < 0 ? Sky2MGuiStyle.SELECTED : Sky2MGuiStyle.TEXT, false);
            g.text(font, profit, profitX, ry + 3, value >= 0 ? GREEN : RED, false);
        }
        Sky2MGuiStyle.scrollbar(g, insetRight() - 10, rowY, insetBottom() - 4, scroll, visible, count);
    }

    /**
     * The last 30 days' profit as bars (oldest on the left, today on the right), green or red, the best day in gold,
     * with the date and profit when hovered. Clicking a bar opens that day. Returns the y below the chart.
     */
    private int drawChart(GuiGraphicsExtractor g, int x0, int y, int w, int mouseX, int mouseY) {
        int days = Math.min(CHART_DAYS, SessionTracker.pastSessions() + 1);
        int base = y + CHART_H / 2;
        // The plot area in the settings' scroll bar track colour, edged like its panels (as /s2 collections' graph).
        g.fill(x0, y, x0 + w, y + CHART_H, 0xFF101010);
        g.outline(x0, y, w, CHART_H, 0xFF303036);
        g.fill(x0 + 1, base, x0 + w - 1, base + 1, Sky2MGuiStyle.LINE);
        if (days < 2) {
            g.centeredText(font, font.plainSubstrByWidth("Your daily profit shows here as a chart after a couple of days.", w - 8),
                x0 + w / 2, y + CHART_H / 2 - 12, GREY);
            return y + CHART_H;
        }
        double[] values = new double[days];
        double most = 1;
        int best = 0;
        for (int i = 0; i < days; i++) {
            int dayIndex = i == 0 ? -1 : i - 1; // i = 0 is today
            values[i] = dayProfit(dayIndex, SessionTracker.session(dayIndex));
            most = Math.max(most, Math.abs(values[i]));
            if (values[i] > values[best]) best = i;
        }
        int inner = w - 2, slot = Math.max(3, inner / CHART_DAYS);
        int hovered = -1;
        for (int i = 0; i < days; i++) {
            int bx = x0 + 1 + inner - (i + 1) * slot + 1;
            int h = (int) Math.round(Math.abs(values[i]) / most * (CHART_H / 2 - 4));
            int colour = i == best && values[i] > 0 ? GOLD : values[i] >= 0 ? 0xFF3FBF5F : 0xFFBF3F3F;
            int dayIndex = i == 0 ? -1 : i - 1;
            Hit hit = new Hit(bx, y, bx + slot - 1, y + CHART_H, () -> openDay(dayIndex));
            hits.add(hit);
            if (inside(hit, mouseX, mouseY)) {
                hovered = i;
                g.fill(bx - 1, y + 1, bx + slot - 1, y + CHART_H - 1, 0x20FFFFFF);
            }
            if (values[i] >= 0) g.fill(bx, base - h, bx + slot - 2, base, colour);
            else g.fill(bx, base + 1, bx + slot - 2, base + 1 + h, colour);
        }
        g.text(font, "Best: " + signed(values[best]), x0 + 4, y + 4, Sky2MGuiStyle.DESCRIPTION, false);
        if (hovered >= 0) {
            int dayIndex = hovered == 0 ? -1 : hovered - 1;
            String when = dayIndex < 0 ? "Today" : SessionTracker.date(SessionTracker.session(dayIndex).started);
            String text = when + ": " + signed(values[hovered]);
            g.text(font, text, x0 + w - 4 - font.width(text), y + 4, Sky2MGuiStyle.TEXT, false);
        }
        return y + CHART_H;
    }

    // ----- One day -----

    /** The day's (or tracker's) profit big at the top, then Total or one tracker in the sunken box. */
    private void drawDay(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        SessionTracker.Session s = session();
        // The profit, big and green, kept up to date with the prices.
        double profit = shownProfit();
        String profitText = (profit >= 0 ? "+" : "-") + ProfitTrackerHud.coins(Math.abs(profit));
        g.pose().pushMatrix();
        g.pose().translate(insetLeft() + 1, contentTop() + 6);
        g.pose().scale(2f, 2f);
        g.text(font, profitText, 0, 0, profit >= 0 ? GREEN : RED, true);
        g.pose().popMatrix();
        boolean anyUnknown = tab < TOTAL ? unknown[tab] : anyUnknown();
        long ago = (System.currentTimeMillis() - pricedAt) / 1000;
        int descX = insetLeft() + 1 + font.width(profitText) * 2 + 10, descY = contentTop() + 10;
        String desc = font.plainSubstrByWidth((anyUnknown ? "Known profit" : "Profit") + " · prices updated " + ago + "s ago",
            Math.max(0, insetRight() - 2 - descX));
        g.text(font, desc, descX, descY, Sky2MGuiStyle.DESCRIPTION, true);
        String hint = !s.hasAny() ? "" : tab == TOTAL ? "Click an activity for its drops."
            : tab == NUCLEUS_TAB ? "" : chestTab(tab) ? chest(tab).chests() > 0 ? "Loot is worth what it was when claimed." : ""
            : s.has(SessionTracker.ACTIVITIES[tab]) && !items.get(tab).isEmpty() ? "Click a drop to change its amount or remove it." : "";
        // The hint goes on the right when there's room for it next to the description.
        if (!hint.isEmpty() && descX + font.width(desc) + 12 + font.width(hint) <= insetRight() - 2) {
            g.text(font, hint, insetRight() - 2 - font.width(hint), descY, GREY, false);
        }
        Sky2MGuiStyle.inset(g, insetLeft(), insetTop(), insetRight(), insetBottom());

        if (!s.hasAny()) {
            message(g, SessionTracker.on() ? "No profit tracked for this day yet."
                : "Turn on the Session Tracker (Misc > Profit Trackers > Session Tracker).");
        } else if (tab == TOTAL) {
            total(g, mouseX, mouseY);
        } else if (chestTab(tab)) {
            chestTabView(g, mouseX, mouseY);
        } else {
            activity(g, SessionTracker.ACTIVITIES[tab], mouseX, mouseY);
        }
    }

    /** A grey line in the middle of the sunken box, wrapped when it's narrow. */
    private void message(GuiGraphicsExtractor g, String text) {
        int y = insetTop() + 20;
        for (var line : font.split(Component.literal(text), insetRight() - insetLeft() - 16)) {
            g.text(font, line, (insetLeft() + insetRight() - font.width(line)) / 2, y, GREY, false);
            y += 10;
        }
    }

    private int[] totalColumns() {
        int x = insetLeft() + 6;
        int w = rowRight() - 2 - x;
        return new int[]{x, x + w * 32 / 100, x + w * 56 / 100, x + w * 76 / 100};
    }

    /** Total: the day's numbers, then every activity as a row (click one for its tab). */
    private void total(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        SessionTracker.Session s = session();
        int x = insetLeft() + 6, half = (insetLeft() + insetRight()) / 2, y = insetTop() + 5;
        long playtime = s.playtime();
        double profit = shownProfit();
        stat(g, x, y, half - 6 - x, "Date", SessionTracker.date(s.firstActiveAny()) + " at " + SessionTracker.time(s.firstActiveAny()));
        stat(g, half, y, insetRight() - 6 - half, "Total profit", signed(profit));
        y += 11;
        stat(g, x, y, half - 6 - x, "Total playtime", SessionTracker.duration(playtime));
        stat(g, half, y, insetRight() - 6 - half, "Profit per hour", playtime < 60_000 ? "-" : signed(profit * 3_600_000.0 / playtime));
        y += 14;
        g.fill(rowLeft(), y, insetRight() - 3, y + 1, Sky2MGuiStyle.LINE);
        y += 5;

        int[] c = totalColumns();
        String[] heads = {"Activity", "Started", "Playtime", "Profit"};
        for (int i = 0; i < heads.length; i++) g.text(font, heads[i], c[i], y, Sky2MGuiStyle.HEADING, false);
        g.fill(rowLeft(), y + 10, rowRight(), y + 11, Sky2MGuiStyle.LINE);
        int rowsTop = y + 13;
        int visible = Math.max(1, (insetBottom() - 2 - rowsTop) / ROW);
        scroll = Math.clamp(scroll, 0, Math.max(0, TOTAL - visible));
        for (int i = scroll; i < TOTAL && i < scroll + visible; i++) {
            ProfitTracker.Preset preset = chestTab(i) ? null : SessionTracker.ACTIVITIES[i];
            int ry = rowsTop + (i - scroll) * ROW;
            boolean has = done(s, i);
            boolean over = false;
            if (has) {
                int t = i;
                Hit hit = new Hit(rowLeft(), ry, rowRight(), ry + ROW, () -> {
                    tab = t;
                    scroll = 0;
                });
                hits.add(hit);
                over = inside(hit, mouseX, mouseY);
            }
            if (over) g.fill(rowLeft(), ry, rowRight(), ry + ROW, Sky2MGuiStyle.ROW_HOVER);
            else if (i % 2 == 1) g.fill(rowLeft(), ry, rowRight(), ry + ROW, Sky2MGuiStyle.ROW);
            int ty = ry + 3;
            int colour = 0xFF000000 | net.minecraft.network.chat.TextColor.fromLegacyFormat(tabColour(i)).getValue();
            String status = preset != null && live() && SessionTracker.running(preset) ? " §a●" : "";
            g.text(font, fit(tabLabel(i) + status, c, 0), c[0], ty, has ? colour : Sky2MGuiStyle.MUTED, false);
            if (has) {
                long first = preset == null ? chest(i).first() : s.firstActive(preset);
                String started = SessionTracker.date(first).replaceFirst(" \\d{4}$", "") + " " + SessionTracker.time(first);
                g.text(font, fit(started, c, 1), c[1], ty, Sky2MGuiStyle.TEXT_DIM, false);
                g.text(font, fit(SessionTracker.duration(timeOf(s, i)), c, 2), c[2], ty, Sky2MGuiStyle.TEXT_DIM, false);
                g.text(font, fit(signed(profits[i]), c, 3), c[3], ty, profits[i] >= 0 ? GREEN : RED, false);
            } else {
                g.text(font, "-", c[1], ty, Sky2MGuiStyle.MUTED, false);
            }
        }
        Sky2MGuiStyle.scrollbar(g, insetRight() - 10, rowsTop, insetBottom() - 4, scroll, visible, TOTAL);
    }

    /** {@code text} cut to column {@code i}'s width, so a narrow screen doesn't run columns into each other. */
    private String fit(String text, int[] c, int i) {
        int end = i + 1 < c.length ? c[i + 1] - 4 : rowRight() - 2;
        return font.plainSubstrByWidth(text, Math.max(0, end - c[i]));
    }

    /** One activity: when, how long, its numbers and its drops. */
    private void activity(GuiGraphicsExtractor g, ProfitTracker.Preset preset, int mouseX, int mouseY) {
        SessionTracker.Session s = session();
        ProfitTracker.Stats stats = s.get(preset);
        if (!s.has(preset)) {
            message(g, "No " + SessionTracker.name(preset) + " this session.");
            return;
        }
        int x = insetLeft() + 6, half = (insetLeft() + insetRight()) / 2, y = insetTop() + 5;
        int lw = half - 6 - x, rw = insetRight() - 6 - half;
        int ly = y;
        ly = stat(g, x, ly, lw, "Date", SessionTracker.date(s.firstActive(preset)));
        ly = stat(g, x, ly, lw, "Started", SessionTracker.time(s.firstActive(preset)));
        ly = stat(g, x, ly, lw, "Playtime", SessionTracker.duration(stats.activeMs)
            + (live() ? SessionTracker.running(preset) ? " §a(active)" : " §7(paused)" : ""));
        int ry = y;
        ry = stat(g, half, ry, rw, "Profit per hour", stats.activeMs < 60_000 ? "-" : signed(profits[tab] * 3_600_000.0 / stats.activeMs));
        if (stats.actions > 0) ry = stat(g, half, ry, rw, preset.actionLabel, String.format(Locale.US, "%,d", stats.actions));
        if (stats.coins != 0) ry = stat(g, half, ry, rw, preset.coinLabel, "§6" + ProfitTrackerHud.coins(stats.coins));
        if (stats.kernels > 0) ry = stat(g, half, ry, rw, "Kernels", String.valueOf(stats.kernels));
        y = Math.max(ly, ry) + 3;
        g.fill(rowLeft(), y, insetRight() - 3, y + 1, Sky2MGuiStyle.LINE);
        y += 4;

        List<Item> list = items.get(tab);
        if (list.isEmpty()) {
            g.text(font, "No drops counted yet.", x, y + 4, GREY, false);
            return;
        }
        int visible = Math.max(1, (insetBottom() - 2 - y) / DROP_ROW);
        scroll = Math.clamp(scroll, 0, Math.max(0, list.size() - visible));
        int amountX = x + (rowRight() - x) * 58 / 100;
        for (int i = scroll; i < list.size() && i - scroll < visible; i++) {
            Item item = list.get(i);
            int iy = y + (i - scroll) * DROP_ROW;
            // Click a drop to change how many there are or remove it (this day only), or its price; right-click it to
            // cycle its price source.
            Hit hit = new Hit(rowLeft(), iy, rowRight(), iy + DROP_ROW, () -> minecraft.gui.setScreen(new ProfitItemEditScreen(this,
                item.id(), item.amount(), List.of(stats), priceSource, "Amounts change on this day of /s2 session.", () -> {
                    SessionTracker.markDirty();
                    reprice(true);
                })));
            hits.add(hit);
            rightHits.add(new Hit(hit.x0(), hit.y0(), hit.x1(), hit.y1(), () -> {
                ProfitItemPrices.cycle(item.id(), 1, priceSource);
                reprice(true);
            }));
            if (inside(hit, mouseX, mouseY)) g.fill(rowLeft(), iy, rowRight(), iy + DROP_ROW, Sky2MGuiStyle.ROW_HOVER);
            else if (i % 2 == 1) g.fill(rowLeft(), iy, rowRight(), iy + DROP_ROW, Sky2MGuiStyle.ROW);
            g.item(RepoItems.itemStack(item.id()), x, iy + 1);
            String value = (item.value() < 0 ? "§8Unknown" : "§6" + ProfitTrackerHud.coins(item.value())) + ProfitItemPrices.tag(item.id(), priceSource);
            int valueX = rowRight() - 4 - font.width(value);
            String amount = "§7x" + String.format(Locale.US, "%,d", item.amount());
            int amountAt = Math.min(amountX, valueX - 8 - font.width(amount));
            g.text(font, font.plainSubstrByWidth(item.name(), Math.max(0, amountAt - x - 26)), x + 20, iy + 5, Sky2MGuiStyle.TEXT, false);
            g.text(font, amount, amountAt, iy + 5, Sky2MGuiStyle.TEXT, false);
            g.text(font, value, valueX, iy + 5, Sky2MGuiStyle.TEXT, false);
        }
        Sky2MGuiStyle.scrollbar(g, insetRight() - 10, y, insetBottom() - 4, scroll, visible, list.size());
    }

    /** Dungeons or Kuudra: the day's chests, their worth and cost, and the loot. Loot can't be edited here, as it's the chest logs'. */
    private void chestTabView(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        ChestDay cd = chest(tab);
        if (cd.chests() == 0) {
            message(g, tab == NUCLEUS_TAB ? "No Crystal Nucleus bundles picked up this day." : tab == KUUDRA_TAB ? "No Kuudra chests opened this day." : DungeonDropTracker.on() ? "No dungeon chests opened this day."
                : "Turn on Drop Tracker (Misc > Profit Trackers > Drop Tracker, Profit per Hour & RNG List) to count dungeon chests.");
            return;
        }
        int x = insetLeft() + 6, half = (insetLeft() + insetRight()) / 2, y = insetTop() + 5;
        int lw = half - 6 - x, rw = insetRight() - 6 - half;
        int ly = y;
        ly = stat(g, x, ly, lw, "Date", SessionTracker.date(cd.first()));
        boolean nucleus = tab == NUCLEUS_TAB;
        ly = stat(g, x, ly, lw, nucleus ? "First run" : "First chest", SessionTracker.time(cd.first()));
        ly = stat(g, x, ly, lw, nucleus ? "Runs" : "Chests", String.format(Locale.US, "%,d", cd.chests()));
        int ry = y;
        ry = stat(g, half, ry, rw, "Profit per hour", cd.ms() < 60_000 ? "-" : signed(cd.day().profit() * 3_600_000.0 / cd.ms()));
        ry = stat(g, half, ry, rw, "Run time", cd.ms() > 0 ? SessionTracker.duration(cd.ms()) : "-");
        ry = stat(g, half, ry, rw, nucleus ? "Loot" : "Loot / costs", "§6" + ProfitTrackerHud.coins(cd.day().worth()) + " §7/ §c" + ProfitTrackerHud.coins(cd.day().costs()));
        y = Math.max(ly, ry) + 3;
        g.fill(rowLeft(), y, insetRight() - 3, y + 1, Sky2MGuiStyle.LINE);
        y += 4;

        List<Item> list = items.get(tab);
        int visible = Math.max(1, (insetBottom() - 2 - y) / DROP_ROW);
        scroll = Math.clamp(scroll, 0, Math.max(0, list.size() - visible));
        int amountX = x + (rowRight() - x) * 58 / 100;
        for (int i = scroll; i < list.size() && i - scroll < visible; i++) {
            Item item = list.get(i);
            int iy = y + (i - scroll) * DROP_ROW;
            if (i % 2 == 1) g.fill(rowLeft(), iy, rowRight(), iy + DROP_ROW, Sky2MGuiStyle.ROW);
            if (!item.id().isEmpty()) g.item(RepoItems.itemStack(item.id()), x, iy + 1);
            String value = item.value() < 0 ? "§8-" : "§6" + ProfitTrackerHud.coins(item.value());
            int valueX = rowRight() - 4 - font.width(value);
            String amount = "§7x" + String.format(Locale.US, "%,d", item.amount());
            int amountAt = Math.min(amountX, valueX - 8 - font.width(amount));
            g.text(font, font.plainSubstrByWidth(item.name(), Math.max(0, amountAt - x - 26)), x + 20, iy + 5, Sky2MGuiStyle.TEXT, false);
            g.text(font, amount, amountAt, iy + 5, Sky2MGuiStyle.TEXT, false);
            g.text(font, value, valueX, iy + 5, Sky2MGuiStyle.TEXT, false);
        }
        Sky2MGuiStyle.scrollbar(g, insetRight() - 10, y, insetBottom() - 4, scroll, visible, list.size());
    }

    private long copiedAt;
    /** The Cards style's Copy: what it last did, whether the click had Shift held, and whether it's hovered. */
    private String copyState;
    private boolean shiftClick, copyTip;

    /**
     * The shown day as plain text for Discord: the date, total profit, profit per hour and playtime, then each tracker
     * with its profit and its top drops (just that tracker's when its tab is open).
     */
    private String exportText() {
        SessionTracker.Session s = session();
        StringBuilder out = new StringBuilder();
        out.append("**Sky2M profit · ").append(live() ? "Today, " : "").append(SessionTracker.date(s.firstActiveAny())).append("**\n");
        long playtime = s.playtime();
        double total = 0;
        for (double p : profits) total += p;
        double shown = tab < TOTAL ? profits[tab] : total;
        long time = tab < TOTAL ? timeOf(s, tab) : playtime;
        out.append(tabLabel(tab)).append(": ").append(plain(shown));
        if (time >= 60_000) out.append(" (").append(plain(shown * 3_600_000.0 / time)).append("/h, ").append(SessionTracker.duration(time)).append(')');
        out.append('\n');
        for (int i = 0; i < TOTAL; i++) {
            if (tab < TOTAL && i != tab) continue;
            if (!done(s, i)) continue;
            if (tab == TOTAL) out.append("• ").append(tabLabel(i)).append(": ").append(plain(profits[i]))
                .append(" (").append(SessionTracker.duration(timeOf(s, i))).append(")\n");
            List<Item> list = items.size() > i ? items.get(i) : List.of();
            int shownItems = 0;
            for (Item item : list) {
                if (shownItems++ >= (tab == TOTAL ? 3 : 15)) break;
                String name = net.minecraft.ChatFormatting.stripFormatting(item.name());
                out.append(tab == TOTAL ? "    " : "• ").append(name).append(" x").append(String.format(Locale.US, "%,d", item.amount()));
                if (item.value() >= 0) out.append(" = ").append(ProfitTrackerHud.coins(item.value()));
                out.append('\n');
            }
        }
        return out.toString().trim();
    }

    private static String plain(double value) {
        return (value >= 0 ? "+" : "-") + ProfitTrackerHud.coins(Math.abs(value));
    }

    private boolean anyUnknown() {
        for (boolean value : unknown) if (value) return true;
        return false;
    }

    private static String signed(double value) {
        return (value >= 0 ? "§a+" : "§c-") + ProfitTrackerHud.coins(Math.abs(value));
    }

    /** "Label: value", the value cut to {@code w} with the label; returns the next line's y. */
    private int stat(GuiGraphicsExtractor g, int x, int y, int w, String label, String value) {
        String head = label + ": ";
        g.text(font, head, x, y, Sky2MGuiStyle.DESCRIPTION, false);
        g.text(font, font.plainSubstrByWidth(value, Math.max(0, w - font.width(head))), x + font.width(head), y, Sky2MGuiStyle.TEXT, false);
        return y + 11;
    }

    // ----- Cards style (GUI > Menu Style) -----

    /** The page's height last frame, for clamping the scroll; the content area's top and bottom. */
    private int pageHeight, cardsTop, cardsBottom;

    /** Records a click in the scrolling page, cut to what's visible of it; returns it (null when it's scrolled away). */
    private Hit pageHit(int x0, int y0, int x1, int y1, Runnable action, List<Hit> into) {
        if (y1 <= cardsTop || y0 >= cardsBottom) return null;
        Hit hit = new Hit(x0, Math.max(y0, cardsTop), x1, Math.min(y1, cardsBottom), action);
        into.add(hit);
        return hit;
    }

    private int activityColour(int t) {
        Integer rgb = net.minecraft.network.chat.TextColor.fromLegacyFormat(tabColour(t)).getValue();
        return 0xFF000000 | rgb;
    }

    private void renderCards(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        int l = left(), t = top(), w = panelWidth(), h = panelHeight();
        g.fill(0, 0, width, height, 0x90000000);
        Sky2MCards.window(g, l, t, w, h);

        // The bar: title, the day with its arrows, Copy (and Delete on a past day), the close cross.
        int barY = t + (Sky2MCards.BAR_H - 16) / 2;
        int x = Sky2MCards.title(g, font, "Session", l + 8, t) + 10;
        int right = l + w - 8;
        int cross = right - font.width("✕");
        Hit close = new Hit(cross - 3, t + 2, right + 3, t + Sky2MCards.BAR_H - 2, this::onClose);
        hits.add(close);
        Sky2MCards.close(g, font, cross, t, inside(close, mouseX, mouseY));
        right = cross - 10;
        if (!showDays) {
            if (!live()) {
                int bw = Sky2MCards.buttonWidth(font, "Sure?");
                right -= bw;
                cardButton(g, confirmDelete ? "Sure?" : "Delete", right, barY, bw, false, mouseX, mouseY, () -> {
                    if (!confirmDelete) {
                        confirmDelete = true;
                        return;
                    }
                    SessionTracker.delete(index);
                    go(Math.min(index, SessionTracker.pastSessions() - 1));
                });
                right -= 4;
            }
            // Copy puts a picture of the menu on the clipboard (for Discord); Shift-click copies it as text.
            boolean recent = copyState != null && System.currentTimeMillis() - copiedAt < 2_500L;
            int bw = Sky2MCards.buttonWidth(font, "Copying...");
            right -= bw;
            int cl = l, ct = t, cw = w, ch = h;
            cardButton(g, recent ? copyState : "Copy", right, barY, bw, false, mouseX, mouseY, () -> {
                copiedAt = System.currentTimeMillis();
                if (shiftClick) {
                    minecraft.keyboardHandler.setClipboard(exportText());
                    copyState = "Copied text";
                    return;
                }
                copyState = "Copying...";
                com.epic60869.sky2m.gui.Sky2MCopyImage.copy(cl, ct, cw, ch, error -> {
                    copyState = error == null ? "Copied!" : "Failed";
                    copiedAt = System.currentTimeMillis();
                    if (error != null) com.epic60869.sky2m.features.core.Sky2MAlerts.chat(Component.literal("Couldn't copy the menu: " + error + ".")
                        .withStyle(net.minecraft.ChatFormatting.RED));
                });
            });
            if (mouseX >= right && mouseX < right + bw && mouseY >= barY && mouseY < barY + 16) copyTip = true;

            SessionTracker.Session s = session();
            int last = SessionTracker.pastSessions() - 1;
            cardButton(g, "‹", x, barY, 16, false, mouseX, mouseY, index > -1 ? () -> go(index - 1) : null);
            x += 20;
            String which = live() ? "Today · " + SessionTracker.date(s.started)
                : SessionTracker.date(s.started) + " · Day " + (index + 1) + "/" + (last + 1);
            which = font.plainSubstrByWidth(which, Math.max(0, right - 30 - x));
            g.text(font, which, x, t + (Sky2MCards.BAR_H - 8) / 2, Sky2MCards.TEXT, false);
            x += font.width(which) + 4;
            if (x + 16 <= right - 4) cardButton(g, "›", x, barY, 16, false, mouseX, mouseY, index < last ? () -> go(index + 1) : null);
        } else {
            int days = SessionTracker.pastSessions() + 1;
            g.text(font, days + (days == 1 ? " day" : " days"), x, t + (Sky2MCards.BAR_H - 8) / 2, Sky2MCards.DIM, false);
        }

        // The tabs: Total, the activities done that day, then All Days.
        int pillY = t + Sky2MCards.BAR_H + 7, pillH = 16;
        List<int[]> pills = new ArrayList<>();
        SessionTracker.Session s = session();
        List<Integer> shown = new ArrayList<>();
        shown.add(TOTAL);
        for (int i = 0; i < TOTAL; i++) if (done(s, i)) shown.add(i);
        shown.add(-1);
        int px = l + 10, py = pillY, rowStart = px, maxRight = l + w - 10;
        int[] widths = new int[shown.size()];
        for (int i = 0; i < shown.size(); i++) {
            int tabId = shown.get(i);
            widths[i] = font.width(tabId == -1 ? "All Days" : tabLabel(tabId)) + 16;
            if (px > rowStart && px + widths[i] + 4 > maxRight) {
                px = rowStart;
                py += pillH + 6;
            }
            pills.add(new int[]{px, py});
            px += widths[i];
        }
        // One pill per row of tabs, around them.
        int rowY = -1, rowX0 = 0, rowX1 = 0;
        for (int i = 0; i <= pills.size(); i++) {
            if (i == pills.size() || pills.get(i)[1] != rowY) {
                if (rowY >= 0) Sky2MCards.pills(g, rowX0 - 2, rowY - 2, rowX1 - rowX0 + 4, pillH + 4);
                if (i == pills.size()) break;
                rowY = pills.get(i)[1];
                rowX0 = pills.get(i)[0];
            }
            rowX1 = pills.get(i)[0] + widths[i];
        }
        for (int i = 0; i < shown.size(); i++) {
            int tabId = shown.get(i);
            boolean open = tabId == -1 ? showDays : !showDays && tab == tabId;
            Hit hit = new Hit(pills.get(i)[0], pills.get(i)[1], pills.get(i)[0] + widths[i], pills.get(i)[1] + pillH, () -> {
                if (tabId == -1) showDays = true;
                else {
                    showDays = false;
                    tab = tabId;
                }
                scroll = 0;
            });
            hits.add(hit);
            Sky2MCards.pill(g, font, tabId == -1 ? "All Days" : tabLabel(tabId), hit.x0(), hit.y0(), widths[i], pillH, open,
                inside(hit, mouseX, mouseY), false);
        }

        // The page, which scrolls as a whole.
        cardsTop = py + pillH + 8;
        cardsBottom = t + h - 6;
        int visible = cardsBottom - cardsTop;
        scroll = Math.clamp(scroll, 0, Math.max(0, pageHeight - visible));
        g.enableScissor(l + 1, cardsTop, l + w - 1, cardsBottom);
        int y0 = cardsTop - scroll;
        int end;
        if (showDays) end = cardsDays(g, l + 10, y0, w - 24, mouseX, mouseY);
        else if (!s.hasAny()) {
            Sky2MCards.card(g, font, l + 10, y0, w - 24, 40, null);
            g.centeredText(font, SessionTracker.on() ? "No profit tracked for this day yet."
                : "Turn on the Session Tracker (Misc > Profit Trackers > Session Tracker).", l + w / 2, y0 + 16, Sky2MCards.DIM);
            end = y0 + 40;
        } else if (tab == TOTAL) end = cardsTotal(g, l + 10, y0, w - 24, mouseX, mouseY);
        else end = cardsActivity(g, l + 10, y0, w - 24, mouseX, mouseY);
        g.disableScissor();
        pageHeight = end + 4 - y0;
        Sky2MCards.scrollbar(g, l + w - 8, cardsTop, cardsBottom, scroll, visible, pageHeight);
    }

    private void cardButton(GuiGraphicsExtractor g, String text, int x, int y, int w, boolean chosen, int mouseX, int mouseY, Runnable action) {
        Hit hit = new Hit(x, y, x + w, y + 16, action == null ? () -> {} : action);
        if (action != null) hits.add(hit);
        Sky2MCards.button(g, font, action == null ? "§8" + text : text, x, y, w, 16, action != null && inside(hit, mouseX, mouseY), chosen);
    }

    /** A row of stat tiles across {@code w}; returns the y under it. */
    private int tiles(GuiGraphicsExtractor g, int x, int y, int w, String[][] tiles) {
        int gap = 4, n = tiles.length, tw = (w - gap * (n - 1)) / n;
        for (int i = 0; i < n; i++) {
            Sky2MCards.tile(g, font, x + i * (tw + gap), y, i == n - 1 ? w - i * (tw + gap) : tw, tiles[i][0], Integer.parseUnsignedInt(tiles[i][2], 16), tiles[i][1]);
        }
        return y + Sky2MCards.TILE_H + 6;
    }

    private static String[] tile(String label, String value, int colour) {
        return new String[]{label, value, Integer.toHexString(colour)};
    }

    private static String perHour(double profit, long ms) {
        return ms < 60_000 ? "-" : signed(profit * 3_600_000.0 / ms) + "§f/h";
    }

    /** A slice of a profit chart: its name (with colour codes), what it's worth and its key colour. */
    private record Slice(String name, double value, int colour) {}

    /**
     * "Where the profit came from": a donut of the slices with the total in the middle, and a legend of each slice
     * with its share and worth, in two columns when there's room. Returns the y under the card.
     */
    private int profitCard(GuiGraphicsExtractor g, int x, int y, int w, List<Slice> slices, String middle) {
        double total = 0;
        for (Slice sl : slices) if (sl.value() > 0) total += sl.value();
        List<Slice> legend = new ArrayList<>();
        for (Slice sl : slices) if (sl.value() > 0) legend.add(sl);
        int radius = 34, legendX = x + 14 + radius * 2 + 16, legendW = x + w - 8 - legendX;
        int columns = legendW >= 330 && legend.size() > 6 ? 2 : 1, perColumn = (legend.size() + columns - 1) / columns;
        int cardH = Sky2MCards.CARD_HEAD + Math.max(radius * 2 + 12, perColumn * 10 + 12);
        Sky2MCards.card(g, font, x, y, w, cardH, "Where the profit came from");
        int top = y + Sky2MCards.CARD_HEAD + 6;
        double[] values = new double[legend.size()];
        int[] colours = new int[Math.max(1, legend.size())];
        for (int i = 0; i < legend.size(); i++) {
            values[i] = legend.get(i).value();
            colours[i] = legend.get(i).colour();
        }
        Sky2MCards.donut(g, font, x + 14 + radius, top + radius, radius, values, colours, "Total Profit", middle);
        if (legend.isEmpty()) {
            g.text(font, "Nothing with a price yet.", legendX, top + 4, Sky2MCards.DIM, false);
            return y + cardH + 6;
        }
        int colW = legendW / columns;
        for (int i = 0; i < legend.size(); i++) {
            Slice sl = legend.get(i);
            int cx = legendX + (i / perColumn) * colW, cy = top + (i % perColumn) * 10;
            String value = ProfitTrackerHud.coins(sl.value());
            String share = String.format(Locale.US, "%.2f%%", sl.value() * 100 / total);
            int valueX = cx + colW - 10 - font.width(value), shareX = cx + colW - 10 - 44 - font.width(share);
            Sky2MCards.key(g, cx, cy, sl.colour());
            g.text(font, font.plainSubstrByWidth(sl.name(), Math.max(0, shareX - cx - 14)), cx + 10, cy, Sky2MCards.TEXT, false);
            g.text(font, share, shareX, cy, Sky2MCards.AQUA, false);
            g.text(font, value, valueX, cy, Sky2MCards.GOLD, false);
        }
        return y + cardH + 6;
    }

    /** Total: the day's tiles, where the profit came from by activity, and every activity done (click for its tab). */
    private int cardsTotal(GuiGraphicsExtractor g, int x, int y, int w, int mouseX, int mouseY) {
        SessionTracker.Session s = session();
        long playtime = s.playtime();
        double profit = shownProfit();
        int doneCount = 0;
        for (int i = 0; i < TOTAL; i++) if (done(s, i)) doneCount++;
        y = tiles(g, x, y, w, new String[][]{
            tile("Playtime", com.epic60869.sky2m.features.core.Sky2MTime.duration(playtime), Sky2MCards.YELLOW),
            tile("Total Profit", signed(profit), Sky2MCards.GOLD),
            tile("Profit/h", perHour(profit, playtime), Sky2MCards.GOLD),
            tile("Activities", String.valueOf(doneCount), Sky2MCards.PINK),
            tile("Started", SessionTracker.time(s.firstActiveAny()), Sky2MCards.AQUA)});

        List<Slice> slices = new ArrayList<>();
        for (int i = 0; i < TOTAL; i++) if (done(s, i)) slices.add(new Slice("§" + colourCode(i) + tabLabel(i), profits[i], activityColour(i)));
        slices.sort(Comparator.comparingDouble(Slice::value).reversed());
        y = profitCard(g, x, y, w, slices, ProfitTrackerHud.coins(Math.max(0, profit)));
        g.text(font, "/h is per hour of playtime." + (anyUnknown() ? " Some drops have no price yet." : ""), x + 2, y, Sky2MCards.FAINT, false);
        y += 14;

        // The activities, as rows of a card.
        List<Integer> rows = new ArrayList<>();
        for (int i = 0; i < TOTAL; i++) if (done(s, i)) rows.add(i);
        int cardH = Sky2MCards.CARD_HEAD + 16 + rows.size() * ROW + 4;
        Sky2MCards.card(g, font, x, y, w, cardH, "Activities");
        String hint = "Click one for its drops";
        g.text(font, hint, x + w - 8 - font.width(hint), y + 6, Sky2MCards.FAINT, false);
        int c0 = x + 10, inner = w - 20;
        int[] c = {c0, c0 + inner * 36 / 100, c0 + inner * 58 / 100, c0 + inner * 78 / 100};
        int hy = y + Sky2MCards.CARD_HEAD + 4;
        String[] heads = {"Activity", "Started", "Playtime", "Profit"};
        for (int i = 0; i < heads.length; i++) g.text(font, heads[i], c[i], hy, Sky2MCards.DIM, false);
        int ry = hy + 12;
        for (int n = 0; n < rows.size(); n++) {
            int i = rows.get(n);
            Hit hit = pageHit(x + 4, ry - 3, x + w - 4, ry + ROW - 3, () -> {
                tab = i;
                scroll = 0;
            }, hits);
            if (hit != null && inside(hit, mouseX, mouseY)) g.fill(x + 4, ry - 3, x + w - 4, ry + ROW - 3, Sky2MCards.ROW_HOVER);
            else if (n % 2 == 1) g.fill(x + 4, ry - 3, x + w - 4, ry + ROW - 3, Sky2MCards.ROW_ALT);
            ProfitTracker.Preset preset = chestTab(i) ? null : SessionTracker.ACTIVITIES[i];
            String status = preset != null && live() && SessionTracker.running(preset) ? " §a●" : "";
            long first = preset == null ? chest(i).first() : s.firstActive(preset);
            g.text(font, fit(tabLabel(i) + status, c, 0), c[0], ry, activityColour(i), false);
            g.text(font, fit(SessionTracker.time(first), c, 1), c[1], ry, Sky2MCards.TEXT, false);
            g.text(font, fit(com.epic60869.sky2m.features.core.Sky2MTime.duration(timeOf(s, i)), c, 2), c[2], ry, Sky2MCards.TEXT, false);
            g.text(font, fit(signed(profits[i]), c, 3), c[3], ry, Sky2MCards.TEXT, false);
            ry += ROW;
        }
        return y + cardH;
    }

    private char colourCode(int t) {
        return tabColour(t).toString().charAt(1);
    }

    /** One activity (or Dungeons): its tiles, where its profit came from by drop, and its drops. */
    private int cardsActivity(GuiGraphicsExtractor g, int x, int y, int w, int mouseX, int mouseY) {
        SessionTracker.Session s = session();
        boolean dungeon = chestTab(tab);
        ProfitTracker.Preset preset = dungeon ? null : SessionTracker.ACTIVITIES[tab];
        ProfitTracker.Stats stats = dungeon ? null : s.get(preset);
        long ms = timeOf(s, tab);
        if (tab == NUCLEUS_TAB) {
            y = tiles(g, x, y, w, new String[][]{
                tile("Runs", String.format(Locale.US, "%,d", chest(tab).chests()), Sky2MCards.PINK),
                tile("Profit", signed(profits[tab]), Sky2MCards.GOLD),
                tile("Per Run", signed(profits[tab] / Math.max(1, chest(tab).chests())), Sky2MCards.GOLD)});
        } else if (dungeon) {
            y = tiles(g, x, y, w, new String[][]{
                tile("Run time", ms > 0 ? com.epic60869.sky2m.features.core.Sky2MTime.duration(ms) : "-", Sky2MCards.YELLOW),
                tile("Profit", signed(profits[tab]), Sky2MCards.GOLD),
                tile("Profit/h", perHour(profits[tab], ms), Sky2MCards.GOLD),
                tile("Chests", String.format(Locale.US, "%,d", chest(tab).chests()), Sky2MCards.PINK),
                tile("Loot / Costs", "§6" + ProfitTrackerHud.coins(chest(tab).day().worth()) + " §7/ §c" + ProfitTrackerHud.coins(chest(tab).day().costs()), Sky2MCards.RED)});
        } else {
            List<String[]> list = new ArrayList<>();
            list.add(tile("Playtime", com.epic60869.sky2m.features.core.Sky2MTime.duration(ms)
                + (live() ? SessionTracker.running(preset) ? " §a●" : " §c(paused)" : ""), Sky2MCards.YELLOW));
            list.add(tile("Profit", signed(profits[tab]), Sky2MCards.GOLD));
            list.add(tile("Profit/h", perHour(profits[tab], ms), Sky2MCards.GOLD));
            if (stats.actions > 0) list.add(tile(preset.actionLabel, String.format(Locale.US, "%,d", stats.actions), Sky2MCards.PINK));
            if (stats.actions > 0 && ms >= 60_000) list.add(tile(preset.actionLabel + "/h", String.format(Locale.US, "%,d/h", Math.round(stats.actions * 3_600_000.0 / ms)), Sky2MCards.PINK));
            if (stats.coins != 0) list.add(tile(preset.coinLabel, "§6" + ProfitTrackerHud.coins(stats.coins), Sky2MCards.GOLD));
            if (stats.kernels > 0) list.add(tile("Kernels", String.valueOf(stats.kernels), Sky2MCards.GREEN));
            y = tiles(g, x, y, w, list.toArray(String[][]::new));
        }

        List<Item> drops = items.get(tab);
        List<Slice> slices = new ArrayList<>();
        double other = 0;
        for (int i = 0; i < drops.size(); i++) {
            Item item = drops.get(i);
            if (item.value() <= 0) continue;
            if (slices.size() < 15) slices.add(new Slice(item.name() + " §7" + compact(item.amount()), item.value(), Sky2MCards.SLICES[slices.size() % Sky2MCards.SLICES.length]));
            else other += item.value();
        }
        if (other > 0) slices.add(new Slice("§7Other", other, 0xFF707078));
        y = profitCard(g, x, y, w, slices, ProfitTrackerHud.coins(Math.max(0, profits[tab])));

        int cardH = Sky2MCards.CARD_HEAD + 6 + Math.max(1, drops.size()) * DROP_ROW + 4;
        Sky2MCards.card(g, font, x, y, w, cardH, dungeon ? "Loot" : "Drops");
        String hint = tab == NUCLEUS_TAB ? "Bundles you picked up" : dungeon ? "Worth what it was when claimed" : "Click to edit · right-click to change price";
        g.text(font, font.plainSubstrByWidth(hint, w / 2), x + w - 8 - font.width(font.plainSubstrByWidth(hint, w / 2)), y + 6, Sky2MCards.FAINT, false);
        int iy = y + Sky2MCards.CARD_HEAD + 4;
        if (drops.isEmpty()) g.text(font, "No drops counted yet.", x + 10, iy + 5, Sky2MCards.DIM, false);
        int ix = x + 8, rowR = x + w - 6, amountX = ix + (rowR - ix) * 60 / 100;
        for (int i = 0; i < drops.size(); i++, iy += DROP_ROW) {
            Item item = drops.get(i);
            if (iy + DROP_ROW < cardsTop || iy > cardsBottom) continue;
            Hit hit = null;
            if (!dungeon) {
                hit = pageHit(x + 4, iy, x + w - 4, iy + DROP_ROW, () -> minecraft.gui.setScreen(new ProfitItemEditScreen(this,
                    item.id(), item.amount(), List.of(stats), priceSource, "Amounts change on this day of /s2 session.", () -> {
                        SessionTracker.markDirty();
                        reprice(true);
                    })), hits);
                pageHit(x + 4, iy, x + w - 4, iy + DROP_ROW, () -> {
                    ProfitItemPrices.cycle(item.id(), 1, priceSource);
                    reprice(true);
                }, rightHits);
            }
            if (hit != null && inside(hit, mouseX, mouseY)) g.fill(x + 4, iy, x + w - 4, iy + DROP_ROW, Sky2MCards.ROW_HOVER);
            else if (i % 2 == 1) g.fill(x + 4, iy, x + w - 4, iy + DROP_ROW, Sky2MCards.ROW_ALT);
            if (!item.id().isEmpty()) g.item(RepoItems.itemStack(item.id()), ix, iy + 1);
            String value = (item.value() < 0 ? "§8Unknown" : "§6" + ProfitTrackerHud.coins(item.value()))
                + (dungeon ? "" : ProfitItemPrices.tag(item.id(), priceSource));
            int valueX = rowR - 4 - font.width(value);
            String amount = "§7x" + String.format(Locale.US, "%,d", item.amount());
            int amountAt = Math.min(amountX, valueX - 8 - font.width(amount));
            g.text(font, font.plainSubstrByWidth(item.name(), Math.max(0, amountAt - ix - 26)), ix + 20, iy + 5, Sky2MCards.TEXT, false);
            g.text(font, amount, amountAt, iy + 5, Sky2MCards.TEXT, false);
            g.text(font, value, valueX, iy + 5, Sky2MCards.TEXT, false);
        }
        return y + cardH;
    }

    /** "2.0k", "187.2k", "13" for a drop's amount in the legend. */
    private static String compact(long amount) {
        if (amount < 1_000) return String.valueOf(amount);
        if (amount < 1_000_000) return String.format(Locale.US, "%.1fk", amount / 1_000.0);
        return String.format(Locale.US, "%.1fm", amount / 1_000_000.0);
    }

    /** All Days: tiles over every day, the 30-day chart, then each day as a row (click to open it). */
    private int cardsDays(GuiGraphicsExtractor g, int x, int y, int w, int mouseX, int mouseY) {
        int count = SessionTracker.pastSessions() + 1;
        double sum = 0, best = Double.NEGATIVE_INFINITY;
        int bestIndex = -1;
        for (int n = 0; n < count; n++) {
            int dayIndex = n == 0 ? -1 : n - 1;
            double value = dayProfit(dayIndex, SessionTracker.session(dayIndex));
            sum += value;
            if (value > best) {
                best = value;
                bestIndex = dayIndex;
            }
        }
        y = tiles(g, x, y, w, new String[][]{
            tile("Days", String.valueOf(count), Sky2MCards.YELLOW),
            tile("Total Profit", signed(sum), Sky2MCards.GOLD),
            tile("Per Day", signed(sum / count), Sky2MCards.GOLD),
            tile("Best Day", bestIndex < 0 ? "Today" : SessionTracker.date(SessionTracker.session(bestIndex).started), Sky2MCards.PINK)});

        int chartH = Sky2MCards.CARD_HEAD + CHART_H + 12;
        Sky2MCards.card(g, font, x, y, w, chartH, "Last 30 days");
        int chartTop = y + Sky2MCards.CARD_HEAD + 6;
        if (chartTop + CHART_H > cardsTop && chartTop < cardsBottom) drawChart(g, x + 8, chartTop, w - 16, mouseX, mouseY);
        y += chartH + 6;

        int cardH = Sky2MCards.CARD_HEAD + 6 + count * ROW + 4;
        Sky2MCards.card(g, font, x, y, w, cardH, "Days");
        String hint = "Click a day to open it";
        g.text(font, hint, x + w - 8 - font.width(hint), y + 6, Sky2MCards.FAINT, false);
        int ry = y + Sky2MCards.CARD_HEAD + 6;
        for (int n = 0; n < count; n++, ry += ROW) {
            if (ry + ROW < cardsTop || ry > cardsBottom) continue;
            int dayIndex = n == 0 ? -1 : n - 1;
            SessionTracker.Session day = SessionTracker.session(dayIndex);
            Hit hit = pageHit(x + 4, ry - 3, x + w - 4, ry + ROW - 3, () -> openDay(dayIndex), hits);
            if (hit != null && inside(hit, mouseX, mouseY)) g.fill(x + 4, ry - 3, x + w - 4, ry + ROW - 3, Sky2MCards.ROW_HOVER);
            else if (n % 2 == 1) g.fill(x + 4, ry - 3, x + w - 4, ry + ROW - 3, Sky2MCards.ROW_ALT);
            String when = dayIndex < 0 ? "Today" : SessionTracker.date(day.started);
            g.text(font, when, x + 10, ry, dayIndex < 0 ? Sky2MCards.AQUA : Sky2MCards.YELLOW, false);
            String time = com.epic60869.sky2m.features.core.Sky2MTime.duration(day.playtime());
            g.text(font, time, x + w / 2 - font.width(time) / 2, ry, Sky2MCards.DIM, false);
            String profit = signed(dayProfit(dayIndex, day));
            g.text(font, profit, x + w - 10 - font.width(profit), ry, Sky2MCards.TEXT, false);
        }
        return y + cardH;
    }

    // ----- Input -----

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        shiftClick = event.hasShiftDown();
        if (super.mouseClicked(event, doubleClick)) return true;
        if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            for (Hit hit : List.copyOf(rightHits)) {
                if (inside(hit, event.x(), event.y())) {
                    Sky2MGuiStyle.click();
                    hit.action().run();
                    return true;
                }
            }
            return false;
        }
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        // Tabs, buttons, bars and rows, where they were drawn last frame.
        for (Hit hit : List.copyOf(hits)) {
            if (inside(hit, event.x(), event.y())) {
                Sky2MGuiStyle.click();
                hit.action().run();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Math.max(0, scroll - (int) Math.signum(scrollY) * (com.epic60869.sky2m.gui.Sky2MCards.on() ? 24 : 3));
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
