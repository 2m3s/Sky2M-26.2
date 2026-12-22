package com.epic60869.sky2m.features.misc.profit;

import com.epic60869.sky2m.price.Sky2MPriceTooltip;
import com.epic60869.sky2m.custom.RepoItems;
import com.epic60869.sky2m.features.FeatureConfigs;
import com.epic60869.sky2m.features.core.Sky2MHuds;
import com.epic60869.sky2m.features.sbc.SbcItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The Profit Tracker HUD as Skysoft draws it (features/profit/ProfitTrackerRenderable.kt, ProfitTrackerHud.kt and
 * utils/gui/Overlay*Style.kt, LGPL-3.0): a bold yellow title, item rows with a small icon, the name in its rarity colour,
 * "x<amount>" (bright green for a moment when it changes) and the value in gold on the right, then grey labels with
 * right-aligned values (gold coins, red costs, green or red profit, yellow actions, aqua uptime). With a menu open it's
 * drawn over the menu with clickable Display Mode, Price Source and Reset (with Cancel / Confirm) lines, and its items
 * scroll.
 */
final class ProfitTrackerHud {
    private static final int TITLE_HEIGHT = 12;
    private static final int ROW_HEIGHT = 11;
    private static final int ITEM_ROW_HEIGHT = 13;
    private static final int ITEM_TEXT_Y = 2;
    private static final float ICON_SCALE = 0.75f;
    private static final int ICON_TEXT_OFFSET = 14;
    private static final int VALUE_GAP = 8;
    private static final int QUANTITY_GAP = 4;
    private static final int PADDING = 5;
    private static final int MINIMUM_WIDTH = 145;
    private static final int MAXIMUM_NAME_LENGTH = 20;
    private static final int BACKGROUND = 0xB0101010;
    private static final int OUTLINE = 0x80505050;
    private static final int CONTROL_HOVER = 0x20FFFFFF;
    static final String KERNEL_ITEM = "ENCHANTMENT_FEAST_1";
    static final int KERNELS_PER_ITEM = 25;
    private static final ThreadLocal<DecimalFormat> SHORT = ThreadLocal.withInitial(() -> new DecimalFormat("#,##0.#", DecimalFormatSymbols.getInstance(Locale.US)));

    enum Control { PERIOD, PRICE_SOURCE, RESET, CANCEL, CONFIRM, ITEM, ADD }

    /** A line of the tracker: Skysoft's ProfitLine. */
    private record Row(String left, String middle, String right, ItemStack icon, int height, int textY, Control control,
                       Control secondary, boolean centered, String leading, int reservedWidth, int leftColumnWidth, String itemId) {
        static Row text(String left, String right) {
            return new Row(left, null, right, null, ROW_HEIGHT, 0, null, null, false, null, 0, textWidth(left), null);
        }

        int leadingWidth() {
            return leading == null ? 0 : (reservedWidth > 0 ? reservedWidth : textWidth(leading));
        }

        int contentOffset() {
            return leadingWidth() + (leading == null ? 0 : QUANTITY_GAP);
        }

        int width() {
            int middleWidth = middle == null ? 0 : (reservedWidth > 0 ? reservedWidth : textWidth(middle)) + QUANTITY_GAP;
            return contentOffset() + (icon == null ? 0 : ICON_TEXT_OFFSET) + leftColumnWidth + middleWidth
                + (right == null ? 0 : textWidth(right) + VALUE_GAP);
        }
    }

    private record Area(Control control, int x, int y, int w, int h, String itemId) {
        boolean contains(double px, double py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    private static final Map<ProfitTracker.Preset, Integer> scroll = new EnumMap<>(ProfitTracker.Preset.class);
    private static final Map<ProfitTracker.Preset, Integer> widths = new EnumMap<>(ProfitTracker.Preset.class);
    private static long resetPendingUntil;
    /** Where the in-menu tracker was last drawn (screen space) and its controls, for clicks and scrolling. */
    private static final List<Area> areas = new ArrayList<>();
    private static int[] bounds;
    private static ProfitTracker.Preset boundsPreset;

    private ProfitTrackerHud() {}

    static void init() {
        // Where the shared HUD starts: a turned-on tracker's old position, else any tracker's.
        List<String> old = new ArrayList<>();
        for (ProfitTracker.Preset preset : ProfitTracker.Preset.values()) if (ProfitTracker.enabled(preset)) old.add(ProfitTracker.oldHudId(preset));
        for (ProfitTracker.Preset preset : ProfitTracker.Preset.values()) old.add(ProfitTracker.oldHudId(preset));
        Sky2MHuds.inheritPlacement(ProfitTracker.HUD_ID, old);
        Sky2MHuds.registerCustom(ProfitTracker.HUD_ID, "Profit Tracker", ProfitTrackerHud::anyEnabled,
            new Sky2MHuds.CustomHud() {
                @Override
                public int width() {
                    ProfitTracker.Preset preset = hudPreset();
                    return preset == null ? 1 : layoutWidth(preset, rows(preset, false));
                }

                @Override
                public int height() {
                    ProfitTracker.Preset preset = hudPreset();
                    return preset == null ? 1 : layoutHeight(preset, rows(preset, false));
                }

                @Override
                public boolean visible() {
                    return ProfitTracker.shownPreset() != null && !ProfitTracker.containerOpen();
                }

                @Override
                public void render(GuiGraphicsExtractor graphics, boolean preview) {
                    ProfitTracker.Preset preset = hudPreset();
                    if (preset != null) draw(graphics, preset, rows(preset, false), null, null);
                }
            }, 8, 150);
        ProfitTracker.registerScreenHooks();
    }

    private static boolean anyEnabled() {
        for (ProfitTracker.Preset preset : ProfitTracker.Preset.values()) if (ProfitTracker.enabled(preset)) return true;
        return false;
    }

    /** The tracker the shared HUD shows: what you're doing, else (in /s2 gui) the first one turned on. */
    private static ProfitTracker.Preset hudPreset() {
        ProfitTracker.Preset shown = ProfitTracker.shownPreset();
        if (shown != null) return shown;
        for (ProfitTracker.Preset preset : ProfitTracker.Preset.values()) if (ProfitTracker.enabled(preset)) return preset;
        return null;
    }

    // ------------------------------------------------------------------------------------------------ rows

    private static FeatureConfigs.ProfitTrackerSettings config(ProfitTracker.Preset preset) {
        return ProfitTracker.config(preset);
    }

    private static ProfitTracker.Period period(ProfitTracker.Preset preset) {
        FeatureConfigs.ProfitTrackerSettings c = config(preset);
        return c == null || c.period == null ? ProfitTracker.Period.SESSION : c.period;
    }

    private record Item(String id, String name, ItemStack stack, long amount, Double value) {}

    private static final Map<String, List<Row>> ROW_CACHE = new java.util.HashMap<>();
    private static int rowCacheTick = -1;

    /** The rows, built once per client tick per tracker (the HUD asks for its size and contents every frame). */
    private static List<Row> rows(ProfitTracker.Preset preset, boolean inventoryOpen) {
        int tick = ProfitTracker.tickCount();
        if (tick != rowCacheTick) {
            ROW_CACHE.clear();
            rowCacheTick = tick;
        }
        return ROW_CACHE.computeIfAbsent(preset.name() + inventoryOpen, k -> buildRows(preset, inventoryOpen));
    }

    /** Item names and icons by id: building them took a new item stack and two regexes per item every tick. */
    private static final Map<String, String> NAMES = new java.util.HashMap<>();
    private static final Map<String, ItemStack> STACKS = new java.util.HashMap<>();
    private static long itemCachesCleared;

    /** Forgets them once a minute, so a repo update or a renamed item shows up. */
    private static void refreshItemCaches() {
        long now = System.currentTimeMillis();
        if (now - itemCachesCleared < 60_000) return;
        itemCachesCleared = now;
        NAMES.clear();
        STACKS.clear();
    }

    private static List<Row> buildRows(ProfitTracker.Preset preset, boolean inventoryOpen) {
        FeatureConfigs.ProfitTrackerSettings c = config(preset);
        List<Row> rows = new ArrayList<>();
        if (c == null) return rows;
        ProfitTracker.Period period = period(preset);
        ProfitTracker.Stats stats = ProfitTracker.stats(preset, period);
        FeatureConfigs.ProfitPriceSource source = priceSource(c);

        List<Item> items = new ArrayList<>();
        refreshItemCaches();
        for (Map.Entry<String, Long> e : stats.items.entrySet()) {
            double unit = ProfitItemPrices.price(e.getKey(), source);
            String id = e.getKey();
            items.add(new Item(id, NAMES.computeIfAbsent(id, ProfitTrackerHud::name), STACKS.computeIfAbsent(id, RepoItems::itemStack),
                e.getValue(), unit > 0 ? unit * e.getValue() : null));
        }
        items.sort(Comparator.comparingDouble((Item i) -> i.value() == null ? -1 : i.value()).reversed());

        double kernel = 0;
        boolean kernelUnknown = false;
        if (preset == ProfitTracker.Preset.FARMING && stats.kernels > 0) {
            double book = ProfitItemPrices.price(KERNEL_ITEM, source);
            kernel = book * stats.kernels / KERNELS_PER_ITEM;
            kernelUnknown = book <= 0;
        }
        double revenue = stats.coins + kernel;
        boolean unknown = kernelUnknown;
        for (Item item : items) {
            if (item.value() == null) unknown = true;
            else revenue += item.value();
        }
        String profitLabel = unknown ? "Known Profit" : "Total Profit";
        double profit = revenue - stats.costs;

        int max = Math.clamp(c.settings.maximumItems, 1, 15);
        int offset = Math.clamp(scroll.getOrDefault(preset, 0), 0, Math.max(0, items.size() - max));
        scroll.put(preset, offset);
        List<Item> shown = items.subList(offset, Math.min(items.size(), offset + max));

        rows.add(new Row("§e§l" + preset.displayName + " Profit", null, null, null, TITLE_HEIGHT, 0, null, null, false, null, 0, textWidth("§e§l" + preset.displayName + " Profit"), null));
        if (shown.isEmpty()) {
            rows.add(Row.text("§7No tracked drops yet.", null));
        } else {
            boolean quantityLeft = c.details.quantityPosition == FeatureConfigs.ProfitQuantityPosition.LEFT;
            int nameColumn = 0;
            List<String> names = new ArrayList<>();
            for (Item item : shown) {
                String name = truncate(item.name());
                names.add(name);
                nameColumn = Math.max(nameColumn, textWidth(name));
            }
            for (int i = 0; i < shown.size(); i++) {
                Item item = shown.get(i);
                String name = names.get(i);
                boolean highlighted = c.details.highlightChanges && ProfitTracker.HIGHLIGHTS.containsKey(preset.name() + ":" + item.id());
                String count = "§7x" + (highlighted ? "§a§l" : "") + String.format(Locale.US, "%,d", item.amount());
                int countWidth = textWidth("§7x§a§l" + String.format(Locale.US, "%,d", item.amount()));
                String value = (item.value() == null ? "§8Unknown" : "§6" + coins(item.value())) + ProfitItemPrices.tag(item.id(), source);
                rows.add(new Row(name, quantityLeft ? null : count, value, c.details.showItemIcons ? item.stack() : null,
                    ITEM_ROW_HEIGHT, ITEM_TEXT_Y, inventoryOpen ? Control.ITEM : null, null, false, quantityLeft ? count : null, countWidth,
                    quantityLeft ? textWidth(name) : nameColumn, item.id()));
            }
        }
        int below = items.size() - offset - shown.size();
        if (below > 0) rows.add(centered("§7" + below + " more..."));
        else if (offset > 0) rows.add(centered("§7" + offset + " above..."));

        double hours = stats.activeMs / 3_600_000d;
        double perHour = hours > 0 ? profit / hours : 0;
        List<FeatureConfigs.ProfitSummaryLine> lines = c.details.summaryLines == null ? List.of() : c.details.summaryLines;
        for (FeatureConfigs.ProfitSummaryLine line : lines.stream().distinct().toList()) {
            if (line == null) continue;
            switch (line) {
                case COINS -> {
                    if (stats.coins > 0) rows.add(Row.text("§7" + preset.coinLabel, "§6" + coins(stats.coins)));
                }
                case KERNEL_PROFIT -> {
                    if (preset == ProfitTracker.Preset.FARMING && stats.kernels > 0) rows.add(Row.text("§7Kernel Profit", kernelUnknown ? "§8Unknown" : "§6" + coins(kernel)));
                }
                case QUEST_COSTS -> {
                    if (stats.costs > 0) rows.add(Row.text("§7Quest Costs", "§c-" + coins(stats.costs)));
                }
                case TOTAL_PROFIT -> rows.add(Row.text("§7" + profitLabel, (profit >= 0 ? "§a" : "§c") + signed(profit)));
                case PROFIT_PER_HOUR -> rows.add(Row.text("§7" + (profitLabel.equals("Total Profit") ? "Profit/h" : profitLabel + "/h"),
                    (perHour >= 0 ? "§a" : "§c") + signed(perHour)));
                case ACTIONS -> rows.add(Row.text("§7" + preset.actionLabel, "§e" + String.format(Locale.US, "%,d", stats.actions)));
                case UPTIME -> rows.add(Row.text("§7Uptime", "§b" + uptime(stats.activeMs)
                    + (ProfitTracker.paused(preset, System.currentTimeMillis()) ? " §c(paused)" : "")));
                case PACE -> {
                    // Always this session's pace, whichever period the tracker shows.
                    if (!preset.slayer()) break;
                    ProfitTracker.Stats session = ProfitTracker.stats(preset, ProfitTracker.Period.SESSION);
                    String pace = SlayerPace.line(preset, session, period == ProfitTracker.Period.SESSION ? profit : profit(session, source));
                    if (pace != null) rows.add(Row.text(pace, null));
                }
            }
        }
        if (c.settings.goalMillions > 0) {
            double goal = c.settings.goalMillions * 1_000_000d;
            double share = Math.max(0, Math.min(1, profit / goal));
            int filled = (int) Math.round(share * 10);
            rows.add(Row.text("§7Goal " + "§a" + "|".repeat(filled) + "§8" + "|".repeat(10 - filled),
                (share >= 1 ? "§a§l" : "§e") + coins(Math.max(0, profit)) + "§7/" + coins(goal) + " §8(" + Math.round(share * 100) + "%)"));
            goalReached(preset, period, profit, goal);
        }
        if (inventoryOpen) {
            rows.add(control("§7Display Mode §a§l[" + period.label + "]", Control.PERIOD));
            rows.add(control("§7Price Source §e§l[" + source + "]", Control.PRICE_SOURCE));
            rows.add(control("§a[+ Add Item]", Control.ADD));
            if (System.currentTimeMillis() < resetPendingUntil) {
                rows.add(new Row("§c[Cancel]", null, "§a[Confirm]", null, ROW_HEIGHT, 0, Control.CANCEL, Control.CONFIRM, false, null, 0, textWidth("§c[Cancel]"), null));
            } else {
                rows.add(control("§c[Reset " + period.label + "]", Control.RESET));
            }
        }
        return rows;
    }

    /** The tracker's Price Source, which items left on Default are priced by. */
    private static FeatureConfigs.ProfitPriceSource priceSource(FeatureConfigs.ProfitTrackerSettings c) {
        return c.settings.priceSource == null ? FeatureConfigs.ProfitPriceSource.INSTANT_SELL : c.settings.priceSource;
    }

    /** Says once per tracker and period (a new one each day for Today) when its goal is reached. */
    private static final java.util.Set<String> GOALS_SAID = new java.util.HashSet<>();

    private static void goalReached(ProfitTracker.Preset preset, ProfitTracker.Period period, double profit, double goal) {
        String key = preset + ":" + period + ":" + (period == ProfitTracker.Period.TODAY ? java.time.LocalDate.now() : "") + ":" + (long) goal;
        if (profit < goal || !GOALS_SAID.add(key)) return;
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            if (mc.player == null) return;
            mc.gui.hud.getChat().addClientSystemMessage(Component.literal("[S2M] ").withStyle(ChatFormatting.LIGHT_PURPLE)
                .append(Component.literal(preset.displayName + " profit goal reached: " + coins(goal) + " (" + period.label + ")!")
                    .withStyle(ChatFormatting.GREEN)));
            com.epic60869.sky2m.features.core.Sky2MAlerts.title(Component.literal("GOAL REACHED").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD),
                Component.literal(preset.displayName + " " + coins(goal)).withStyle(ChatFormatting.GOLD));
        });
    }

    private static Row centered(String text) {
        return new Row(text, null, null, null, ROW_HEIGHT, 0, null, null, true, null, 0, textWidth(text), null);
    }

    private static Row control(String text, Control control) {
        return new Row(text, null, null, null, ROW_HEIGHT, 0, control, null, false, null, 0, textWidth(text), null);
    }

    /**
     * The item's name as Skysoft shows it: the repo's own coloured name (gemstones in their gem's colour), "Enchanted"
     * shortened to "Ench", without the resource pack glyphs some names start with. Its rarity colour if it has none.
     */
    static String name(String id) {
        // Books by their enchant and level ("Pyroclasm 6"), not "Enchanted Book" or the price id.
        String book = com.epic60869.sky2m.features.misc.items.EnchantParser.bookName(id);
        if (book != null) return book;
        String name = RepoItems.displayName(id);
        if (name == null) return RepoItems.tierColour(RepoItems.tier(id)) + id.replace('_', ' ');
        name = name.replaceAll("[\\x{E000}-\\x{F8FF}]", "").replaceAll("^((?:§.)*)\\s+", "$1").trim().replace("Enchanted ", "Ench ");
        if (!name.startsWith("§")) name = RepoItems.tierColour(RepoItems.tier(id)) + name;
        return name;
    }

    private static String truncate(String legacy) {
        String plain = ChatFormatting.stripFormatting(legacy);
        if (plain == null || plain.length() <= MAXIMUM_NAME_LENGTH) return legacy;
        return legacy.substring(0, legacy.length() - (plain.length() - MAXIMUM_NAME_LENGTH + 3)) + "...";
    }

    // ------------------------------------------------------------------------------------------------ layout

    private static boolean background(ProfitTracker.Preset preset) {
        FeatureConfigs.ProfitTrackerSettings c = config(preset);
        return c != null && c.details.showBackground;
    }

    private static int layoutWidth(ProfitTracker.Preset preset, List<Row> rows) {
        int padding = background(preset) ? PADDING : 0;
        int content = MINIMUM_WIDTH;
        for (Row row : rows) content = Math.max(content, row.width());
        int width = content + padding * 2;
        // Skysoft's ProfitTrackerWidthState: grows at once, shrinks only after it's been narrower for a while.
        int previous = widths.getOrDefault(preset, 0);
        if (width >= previous || Minecraft.getInstance().level == null || Minecraft.getInstance().level.getGameTime() % 100 == 0) {
            widths.put(preset, width);
            return width;
        }
        return previous;
    }

    private static int layoutHeight(ProfitTracker.Preset preset, List<Row> rows) {
        int padding = background(preset) ? PADDING : 0;
        int height = padding * 2;
        for (Row row : rows) height += row.height();
        return height;
    }

    /** Draws the tracker at (0, 0); with {@code mouseX} given, hovered controls light up. Returns the controls drawn. */
    private static List<Area> draw(GuiGraphicsExtractor g, ProfitTracker.Preset preset, List<Row> rows, Integer mouseX, Integer mouseY) {
        Font font = Minecraft.getInstance().font;
        int width = layoutWidth(preset, rows), height = layoutHeight(preset, rows);
        boolean background = background(preset);
        int padding = background ? PADDING : 0;
        if (background) {
            g.fill(0, 0, width, height, BACKGROUND);
            g.outline(0, 0, width, height, OUTLINE);
        }
        List<Area> drawn = new ArrayList<>();
        int y = padding;
        for (Row row : rows) {
            int rightWidth = row.right() == null ? 0 : textWidth(row.right());
            if (row.control() != null) {
                int primaryWidth = row.control() == Control.ITEM ? width - padding * 2 : row.secondary() == null ? row.width() : textWidth(row.left());
                Area area = new Area(row.control(), padding, y, primaryWidth, row.height(), row.itemId());
                drawn.add(area);
                if (mouseX != null && area.contains(mouseX, mouseY)) g.fill(area.x(), area.y(), area.x() + area.w(), area.y() + area.h(), CONTROL_HOVER);
            }
            if (row.secondary() != null) {
                Area area = new Area(row.secondary(), width - padding - rightWidth, y, rightWidth, row.height(), null);
                drawn.add(area);
                if (mouseX != null && area.contains(mouseX, mouseY)) g.fill(area.x(), area.y(), area.x() + area.w(), area.y() + area.h(), CONTROL_HOVER);
            }
            if (row.leading() != null) g.text(font, legacy(row.leading()), padding, y + row.textY(), 0xFFFFFFFF, true);
            if (row.icon() != null) {
                g.pose().pushMatrix();
                g.pose().translate(padding + row.contentOffset(), y);
                g.pose().scale(ICON_SCALE, ICON_SCALE);
                g.item(row.icon(), 0, 0);
                g.pose().popMatrix();
            }
            int textX = row.centered() ? (width - textWidth(row.left())) / 2
                : padding + row.contentOffset() + (row.icon() == null ? 0 : ICON_TEXT_OFFSET);
            g.text(font, legacy(row.left()), textX, y + row.textY(), 0xFFFFFFFF, true);
            if (row.middle() != null) g.text(font, legacy(row.middle()), textX + row.leftColumnWidth() + QUANTITY_GAP, y + row.textY(), 0xFFFFFFFF, true);
            if (row.right() != null) g.text(font, legacy(row.right()), width - padding - rightWidth, y + row.textY(), 0xFFFFFFFF, true);
            y += row.height();
        }
        return drawn;
    }

    // ------------------------------------------------------------------------------------------------ in menus

    static void renderInScreen(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        if (com.epic60869.sky2m.features.misc.storage.StorageOverlay.hidesOtherHuds()) return;
        areas.clear();
        bounds = null;
        ProfitTracker.Preset preset = ProfitTracker.shownPreset();
        Screen screen = Minecraft.getInstance().gui.screen();
        // Not over the Spirit Leap menu, which replaces the chest.
        if (preset == null || screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> c && com.epic60869.sky2m.features.dungeons.LeapMenu.isActive(c)) return;
        List<Row> rows = rows(preset, true);
        Sky2MHuds.Placement p = ProfitTracker.placement(preset);
        int w = layoutWidth(preset, rows), h = layoutHeight(preset, rows);
        int x = Sky2MHuds.mapX(p.x, Math.round(w * p.scale));
        int y = Sky2MHuds.mapY(p.y, Math.round(h * p.scale));
        int localX = Math.round((mouseX - x) / p.scale), localY = Math.round((mouseY - y) / p.scale);
        g.nextStratum();
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(p.scale, p.scale);
        for (Area area : draw(g, preset, rows, localX, localY)) {
            areas.add(new Area(area.control(), x + Math.round(area.x() * p.scale), y + Math.round(area.y() * p.scale),
                Math.round(area.w() * p.scale), Math.round(area.h() * p.scale), area.itemId()));
        }
        g.pose().popMatrix();
        bounds = new int[]{x, y, Math.round(w * p.scale), Math.round(h * p.scale)};
        boundsPreset = preset;
    }

    /**
     * A click on one of the tracker's controls; true if it was one (the menu doesn't get it). Right-clicking an item
     * cycles its own price source; any other right-click is left to the menu.
     */
    static boolean click(double mouseX, double mouseY, int button) {
        if (com.epic60869.sky2m.features.misc.storage.StorageOverlay.hidesOtherHuds()) return false;
        ProfitTracker.Preset preset = boundsPreset;
        if (preset == null || bounds == null) return false;
        FeatureConfigs.ProfitTrackerSettings c = config(preset);
        if (c == null) return false;
        for (Area area : areas) {
            if (!area.contains(mouseX, mouseY)) continue;
            if (button == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT) {
                if (area.control() != Control.ITEM || area.itemId() == null) return false;
                ProfitItemPrices.cycle(area.itemId(), 1, priceSource(c));
                com.epic60869.sky2m.gui.Sky2MGuiStyle.click();
                ROW_CACHE.clear();
                return true;
            }
            switch (area.control()) {
                case PERIOD -> c.period = ProfitTracker.Period.values()[(period(preset).ordinal() + 1) % ProfitTracker.Period.values().length];
                case PRICE_SOURCE -> {
                    FeatureConfigs.ProfitPriceSource[] sources = FeatureConfigs.ProfitPriceSource.values();
                    c.settings.priceSource = sources[(c.settings.priceSource.ordinal() + 1) % sources.length];
                }
                case RESET -> resetPendingUntil = System.currentTimeMillis() + 5_000L;
                case CANCEL -> resetPendingUntil = 0;
                case CONFIRM -> {
                    resetPendingUntil = 0;
                    ProfitTracker.reset(preset, period(preset));
                }
                case ITEM -> {
                    editItem(preset, area.itemId());
                    return true;
                }
                case ADD -> {
                    addItem(preset);
                    return true;
                }
            }
            ROW_CACHE.clear();
            com.epic60869.sky2m.config.Sky2MConfig.saveCurrent(com.epic60869.sky2m.config.Sky2MConfig.current());
            ProfitTracker.markDirty();
            return true;
        }
        return false;
    }

    /**
     * Clicking an item: the editor to set its amount or remove it. The change goes to every period (Session, Today and
     * Total, by the same difference) and today's /s2 session, so they stay in step.
     */
    private static void editItem(ProfitTracker.Preset preset, String id) {
        editItem(preset, id, Minecraft.getInstance().gui.screen());
    }

    /** [+ Add Item]: pick an item from your inventory (a drop the tracker missed), then its editor to set how many. */
    private static void addItem(ProfitTracker.Preset preset) {
        Screen parent = Minecraft.getInstance().gui.screen();
        com.epic60869.sky2m.gui.Sky2MGuiStyle.click();
        com.epic60869.sky2m.custom.util.Compat.queueOpenScreen(new ProfitItemAddScreen(parent, preset.displayName + " Tracker",
            id -> editItem(preset, id, parent)));
    }

    private static void editItem(ProfitTracker.Preset preset, String id, Screen parent) {
        if (id == null) return;
        ProfitTracker.Period shown = period(preset);
        List<ProfitTracker.Stats> targets = new ArrayList<>();
        targets.add(ProfitTracker.stats(preset, shown));
        for (ProfitTracker.Period p : ProfitTracker.Period.values()) if (p != shown) targets.add(ProfitTracker.stats(preset, p));
        SessionTracker.Session today = SessionTracker.session(-1);
        if (today != null) targets.add(today.get(preset));
        long amount = targets.getFirst().items.getOrDefault(id, 0L);
        FeatureConfigs.ProfitTrackerSettings c = config(preset);
        FeatureConfigs.ProfitPriceSource source = c == null ? FeatureConfigs.ProfitPriceSource.INSTANT_SELL : priceSource(c);
        com.epic60869.sky2m.custom.util.Compat.queueOpenScreen(new ProfitItemEditScreen(parent, id, amount, targets, source,
            "Changes apply to Session, Today, Total and /s2 session.", () -> {
                ROW_CACHE.clear();
                ProfitTracker.markDirty();
                SessionTracker.markDirty();
            }));
    }

    /** Scrolls the tracker's items when the mouse is over it; true if it did. */
    static boolean scroll(double mouseX, double mouseY, double amount) {
        if (com.epic60869.sky2m.features.misc.storage.StorageOverlay.hidesOtherHuds()) return false;
        ProfitTracker.Preset preset = boundsPreset;
        if (preset == null || bounds == null || amount == 0) return false;
        if (mouseX < bounds[0] || mouseX >= bounds[0] + bounds[2] || mouseY < bounds[1] || mouseY >= bounds[1] + bounds[3]) return false;
        scroll.merge(preset, amount < 0 ? 1 : -1, Integer::sum);
        ROW_CACHE.clear();
        if (scroll.get(preset) < 0) scroll.put(preset, 0);
        return true;
    }

    // ------------------------------------------------------------------------------------------------ text

    private static Component legacy(String text) {
        return SbcItems.cachedLegacy(text);
    }

    private static int textWidth(String text) {
        return SbcItems.legacyWidth(text);
    }

    /** Skysoft's coinFormat: 950, 12.3k, 4.5m, 1.2b. */
    static String coins(double value) {
        double abs = Math.abs(value);
        DecimalFormat format = SHORT.get();
        if (abs >= 1_000_000_000) return format.format(value / 1_000_000_000) + "b";
        if (abs >= 1_000_000) return format.format(value / 1_000_000) + "m";
        if (abs >= 1_000) return format.format(value / 1_000) + "k";
        return format.format(value);
    }

    /** A period's profit as the tracker works it out (coins and priced drops, minus costs), for the slayer Pace line. */
    private static double profit(ProfitTracker.Stats stats, FeatureConfigs.ProfitPriceSource source) {
        double revenue = stats.coins;
        for (Map.Entry<String, Long> e : stats.items.entrySet()) {
            double unit = ProfitItemPrices.price(e.getKey(), source);
            if (unit > 0) revenue += unit * e.getValue();
        }
        return revenue - stats.costs;
    }

    private static String signed(double value) {
        return (value >= 0 ? "+" : "-") + coins(Math.abs(value));
    }

    /** "1h 2m 3s", "2m 3s" or "3s". */
    private static String uptime(long ms) {
        return com.epic60869.sky2m.features.core.Sky2MTime.duration(ms);
    }
}
