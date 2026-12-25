package com.epic60869.sky2m.features.dungeons;

import com.epic60869.sky2m.custom.RepoItems;
import com.epic60869.sky2m.features.combat.CombatFeatures;
import com.epic60869.sky2m.features.dungeons.ChestHistory.Chest;
import com.epic60869.sky2m.features.dungeons.ChestHistory.Drop;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * /s2 chesthistory: the reward chests you've opened (ChestHistory), filtered by floor, chest type and where they were
 * opened (end of a run or Croesus), with the totals at the top. The list shows each chest with its best item, or a
 * table per floor or per chest type; hover a chest for its contents and costs. In Run History's colours.
 */
public final class ChestHistoryScreen extends Screen {
    private static final int W = 420, ROW = 20, BG = 0xC0121722, EDGE = 0xFF3B465B, GOLD = 0xFFFFD35A, TEXT = 0xFF9AA5B8,
        BUTTON = 0xFF2A3345, BUTTON_HOVER = 0xFF3B5B8B, GREEN = 0xFF55FF55, RED = 0xFFFF5555;
    private static final String[] FLOORS = {"All", "F1", "F2", "F3", "F4", "F5", "F6", "F7", "M1", "M2", "M3", "M4", "M5", "M6", "M7"};
    private static final String[] TYPES = {"All", "Wood", "Gold", "Diamond", "Emerald", "Obsidian", "Bedrock"};
    private static final String[] SOURCES = {"All", "Run", "Croesus"};
    private static final String[] SORTS = {"Newest", "Best profit", "Worst profit"};
    private static final String[] VIEWS = {"Chests", "Per floor", "Per chest"};

    private int floor, type, source, sort, view;
    private int scroll;
    private final List<int[]> buttons = new ArrayList<>();
    private final List<Runnable> actions = new ArrayList<>();

    /** Recomputed when a filter changes, not every frame. */
    private List<Chest> shown = List.of();
    private Totals total = new Totals();
    private Map<String, Totals> byFloor = Map.of(), byType = Map.of();
    private final Map<Chest, ItemStack> icons = new HashMap<>();
    private final Map<Chest, List<Component>> tooltips = new HashMap<>();

    private static final class Totals {
        int opened;
        double spent, value, profit;

        void add(Chest chest) {
            opened++;
            spent += chest.cost;
            value += chest.value;
            profit += chest.profit;
        }
    }

    public ChestHistoryScreen() {
        super(Component.literal("Chest History"));
        refresh();
    }

    private void refresh() {
        List<Chest> out = new ArrayList<>();
        Totals t = new Totals();
        Map<String, Totals> floors = new LinkedHashMap<>(), types = new LinkedHashMap<>();
        for (String f : FLOORS) if (!f.equals("All")) floors.put(f, new Totals());
        for (String c : TYPES) if (!c.equals("All")) types.put(c, new Totals());
        for (Chest chest : ChestHistory.chests()) {
            if (floor != 0 && !FLOORS[floor].equals(chest.floor)) continue;
            if (type != 0 && !TYPES[type].equals(chest.type)) continue;
            if (source != 0 && !SOURCES[source].equals(chest.source)) continue;
            out.add(chest);
            t.add(chest);
            floors.computeIfAbsent(chest.floor == null ? "?" : chest.floor, k -> new Totals()).add(chest);
            types.computeIfAbsent(chest.type == null ? "?" : chest.type, k -> new Totals()).add(chest);
        }
        floors.values().removeIf(x -> x.opened == 0);
        types.values().removeIf(x -> x.opened == 0);
        if (sort == 1) out.sort(Comparator.comparingDouble((Chest c) -> c.profit).reversed());
        else if (sort == 2) out.sort(Comparator.comparingDouble((Chest c) -> c.profit));
        shown = out;
        total = t;
        byFloor = floors;
        byType = types;
        scroll = 0;
    }

    private ItemStack icon(Chest chest) {
        return icons.computeIfAbsent(chest, c -> {
            Drop top = c.items.stream().max(Comparator.comparingDouble(Drop::value)).orElse(null);
            // Items the repo doesn't know (essences, some books) would be a barrier: show a chest instead.
            if (top == null) return ItemStack.EMPTY;
            return RepoItems.displayName(top.id()) == null ? new ItemStack(net.minecraft.world.item.Items.CHEST) : RepoItems.itemStack(top.id());
        });
    }

    private List<Component> tooltip(Chest chest) {
        return tooltips.computeIfAbsent(chest, c -> {
            List<Component> lines = new ArrayList<>();
            lines.add(Component.literal((c.floor == null ? "?" : c.floor) + " " + c.type + " Chest").withStyle(ChatFormatting.GOLD));
            lines.add(Component.literal(c.date() + " (" + ("Croesus".equals(c.source) ? "Croesus" : "end of run") + ")").withStyle(ChatFormatting.DARK_GRAY));
            List<Drop> drops = new ArrayList<>(c.items);
            drops.sort(Comparator.comparingDouble(Drop::value).reversed());
            for (Drop d : drops) {
                String name = d.name() + (d.count() > 1 && !d.name().endsWith("x" + d.count()) ? " x" + d.count() : "");
                lines.add(Component.literal(name + " ").withStyle(ChatFormatting.WHITE)
                    .append(Component.literal(CombatFeatures.formatCoins(d.value())).withStyle(ChatFormatting.GOLD)));
            }
            lines.add(Component.literal("Coins: " + CombatFeatures.formatCoins(c.coins)).withStyle(ChatFormatting.GRAY));
            if (c.key) lines.add(Component.literal("Dungeon Chest Key: " + CombatFeatures.formatCoins(c.keyCost)).withStyle(ChatFormatting.GRAY));
            if (c.kismet) lines.add(Component.literal("Kismet Feather: " + CombatFeatures.formatCoins(c.kismetCost)).withStyle(ChatFormatting.GRAY));
            lines.add(Component.literal("Value " + CombatFeatures.formatCoins(c.value) + " - Cost " + CombatFeatures.formatCoins(c.cost) + " = ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(signed(c.profit)).withStyle(c.profit >= 0 ? ChatFormatting.GREEN : ChatFormatting.RED)));
            return lines;
        });
    }

    private int left() {
        return (width - W) / 2;
    }

    private int top() {
        return 30;
    }

    private int bottom() {
        return height - 20;
    }

    private void button(GuiGraphicsExtractor g, int x, int y, int w, int h, String label, boolean selected, int mouseX, int mouseY, Runnable action) {
        boolean over = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        g.fill(x, y, x + w, y + h, selected ? BUTTON_HOVER : over ? 0xFF33405A : BUTTON);
        g.outline(x, y, w, h, EDGE);
        g.centeredText(font, label, x + w / 2, y + (h - 8) / 2, selected ? GOLD : 0xFFFFFFFF);
        buttons.add(new int[]{x, y, w, h});
        actions.add(action);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        if (com.epic60869.sky2m.gui.Sky2MCards.on()) {
            renderCards(g, mouseX, mouseY, delta);
            return;
        }
        super.extractRenderState(g, mouseX, mouseY, delta);
        buttons.clear();
        actions.clear();
        int left = left(), top = top(), bottom = bottom();
        g.centeredText(font, "Chest Spending History", width / 2, 12, GOLD);
        g.fill(left, top, left + W, bottom, BG);
        g.outline(left, top, W, bottom - top, EDGE);

        // Filters: each button cycles through its options.
        int bw = (W - 8) / 5;
        button(g, left + 4, top + 4, bw - 2, 14, "Floor: " + FLOORS[floor], floor != 0, mouseX, mouseY, () -> {
            floor = (floor + 1) % FLOORS.length;
            refresh();
        });
        button(g, left + 4 + bw, top + 4, bw - 2, 14, "Chest: " + TYPES[type], type != 0, mouseX, mouseY, () -> {
            type = (type + 1) % TYPES.length;
            refresh();
        });
        button(g, left + 4 + bw * 2, top + 4, bw - 2, 14, "From: " + SOURCES[source], source != 0, mouseX, mouseY, () -> {
            source = (source + 1) % SOURCES.length;
            refresh();
        });
        button(g, left + 4 + bw * 3, top + 4, bw - 2, 14, SORTS[sort], sort != 0, mouseX, mouseY, () -> {
            sort = (sort + 1) % SORTS.length;
            refresh();
        });
        button(g, left + 4 + bw * 4, top + 4, bw - 2, 14, VIEWS[view], view != 0, mouseX, mouseY, () -> {
            view = (view + 1) % VIEWS.length;
            scroll = 0;
        });

        int y = top + 24;
        if (shown.isEmpty()) {
            boolean on = ChestHistory.enabled();
            g.centeredText(font, ChestHistory.chests().isEmpty()
                    ? on ? "No reward chests recorded yet. Open one at the end of a run or at Croesus!" : "Turn on Chest Spending History (Dungeon > Chest Profit)."
                    : "No chests match these filters.",
                width / 2, y + 30, TEXT);
            return;
        }
        // Totals for the filter.
        int x = left + 6;
        x = stat(g, x, y, "Opened ", String.valueOf(total.opened), 0xFFFFFFFF);
        x = stat(g, x, y, "Spent ", CombatFeatures.formatCoins(total.spent), RED);
        x = stat(g, x, y, "Value ", CombatFeatures.formatCoins(total.value), GOLD);
        x = stat(g, x, y, "Profit ", signed(total.profit), total.profit >= 0 ? GREEN : RED);
        double average = total.profit / total.opened;
        stat(g, x, y, "Avg ", signed(average), average >= 0 ? GREEN : RED);
        y += 14;

        if (view != 0) {
            table(g, left, y, view == 1 ? byFloor : byType, view == 1 ? "Floor" : "Chest");
            return;
        }
        int[] cols = {left + 26, left + 86, left + 116, left + 176, left + 246, left + 316};
        String[] heads = {"When", "Floor", "Chest", "Cost", "Value", "Profit"};
        for (int i = 0; i < heads.length; i++) g.text(font, heads[i], cols[i], y, GOLD, true);
        y += 12;
        int visible = Math.max(1, (bottom - y - 4) / ROW);
        scroll = Math.clamp(scroll, 0, Math.max(0, shown.size() - visible));
        Chest hovered = null;
        long now = System.currentTimeMillis();
        for (int i = scroll; i < shown.size() && i - scroll < visible; i++) {
            Chest chest = shown.get(i);
            int ry = y + (i - scroll) * ROW;
            boolean over = mouseX >= left + 2 && mouseX < left + W - 2 && mouseY >= ry && mouseY < ry + ROW;
            if (over) {
                g.fill(left + 1, ry, left + W - 1, ry + ROW, 0x20FFFFFF);
                hovered = chest;
            }
            ItemStack icon = icon(chest);
            if (!icon.isEmpty()) g.item(icon, left + 6, ry + 2);
            int ty = ry + 6;
            g.text(font, ago(now - chest.time), cols[0], ty, TEXT, true);
            g.text(font, chest.floor == null ? "?" : chest.floor, cols[1], ty, chest.floor != null && chest.floor.startsWith("M") ? RED : GREEN, true);
            g.text(font, chest.type + (chest.key ? " §bK" : "") + (chest.kismet ? " §dR" : ""), cols[2], ty, 0xFFFFFFFF, true);
            g.text(font, CombatFeatures.formatCoins(chest.cost), cols[3], ty, RED, true);
            g.text(font, CombatFeatures.formatCoins(chest.value), cols[4], ty, GOLD, true);
            g.text(font, signed(chest.profit), cols[5], ty, chest.profit >= 0 ? GREEN : RED, true);
        }
        if (shown.size() > visible) {
            int trackH = visible * ROW, thumb = Math.max(10, trackH * visible / shown.size());
            int thumbY = y + (trackH - thumb) * scroll / Math.max(1, shown.size() - visible);
            g.fill(left + W - 4, y, left + W - 2, y + trackH, 0xFF0C0F16);
            g.fill(left + W - 4, thumbY, left + W - 2, thumbY + thumb, EDGE);
        }
        if (hovered != null) g.setComponentTooltipForNextFrame(font, tooltip(hovered), mouseX, mouseY);
    }

    /** One row per floor or chest type: opened, spent, value, profit and average profit. */
    private void table(GuiGraphicsExtractor g, int left, int y, Map<String, Totals> rows, String label) {
        int[] cols = {left + 6, left + 76, left + 136, left + 206, left + 276, left + 346};
        String[] heads = {label, "Opened", "Spent", "Value", "Profit", "Avg"};
        for (int i = 0; i < heads.length; i++) g.text(font, heads[i], cols[i], y, GOLD, true);
        y += 12;
        List<Map.Entry<String, Totals>> entries = new ArrayList<>(rows.entrySet());
        int visible = Math.max(1, (bottom() - y - 4) / 12);
        scroll = Math.clamp(scroll, 0, Math.max(0, entries.size() - visible));
        for (int i = scroll; i < entries.size() && i - scroll < visible; i++) {
            Totals t = entries.get(i).getValue();
            double avg = t.profit / t.opened;
            g.text(font, entries.get(i).getKey(), cols[0], y, 0xFFFFFFFF, true);
            g.text(font, String.valueOf(t.opened), cols[1], y, 0xFFFFFFFF, true);
            g.text(font, CombatFeatures.formatCoins(t.spent), cols[2], y, RED, true);
            g.text(font, CombatFeatures.formatCoins(t.value), cols[3], y, GOLD, true);
            g.text(font, signed(t.profit), cols[4], y, t.profit >= 0 ? GREEN : RED, true);
            g.text(font, signed(avg), cols[5], y, avg >= 0 ? GREEN : RED, true);
            y += 12;
        }
    }

    // ----- Cards style (GUI > Menu Style) -----

    private final com.epic60869.sky2m.gui.Sky2MCardsPage page = new com.epic60869.sky2m.gui.Sky2MCardsPage();

    private static com.epic60869.sky2m.gui.Sky2MCardsPage.Tile tile(String label, String value, int colour) {
        return new com.epic60869.sky2m.gui.Sky2MCardsPage.Tile(label, value, colour);
    }

    private static String coloured(double value) {
        return (value >= 0 ? "§a" : "§c") + signed(value);
    }

    private void renderCards(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        page.begin(g, font, width, height, 640, mouseX, mouseY);
        page.title(g, "Chest History");
        page.close(g, this::onClose);
        page.copyButton(g, null);

        int x = page.pageX(), w = page.pageW(), rowY = page.y + com.epic60869.sky2m.gui.Sky2MCards.BAR_H + 7;
        int ty = page.tabs(g, x, rowY, x + w / 2, List.of(VIEWS), view, null, i -> view = i);
        // The filters, each cycling through its options, right of the views.
        String[] labels = {"Floor: " + FLOORS[floor], "Chest: " + TYPES[type], "From: " + SOURCES[source], SORTS[sort]};
        boolean[] set = {floor != 0, type != 0, source != 0, sort != 0};
        Runnable[] actions = {
            () -> { floor = (floor + 1) % FLOORS.length; refresh(); },
            () -> { type = (type + 1) % TYPES.length; refresh(); },
            () -> { source = (source + 1) % SOURCES.length; refresh(); },
            () -> { sort = (sort + 1) % SORTS.length; refresh(); }};
        int bx = x + w;
        for (int i = labels.length - 1; i >= 0; i--) {
            int bw = com.epic60869.sky2m.gui.Sky2MCards.buttonWidth(font, labels[i]);
            bx -= bw;
            page.button(g, labels[i], bx, rowY, bw, 16, set[i], actions[i]);
            bx -= 4;
        }

        int y = page.pageStart(g, ty + 8);
        if (shown.isEmpty()) {
            boolean on = ChestHistory.enabled();
            y = page.message(g, x, y, w, ChestHistory.chests().isEmpty()
                ? on ? "No reward chests recorded yet. Open one at the end of a run or at Croesus!" : "Turn on Chest Spending History (Dungeon > Chest Profit)."
                : "No chests match these filters.");
            page.pageEnd(g, y);
            super.extractRenderState(g, mouseX, mouseY, delta);
            page.finish(g);
            return;
        }
        double average = total.profit / total.opened;
        y = page.tiles(g, x, y, w, List.of(
            tile("Opened", String.format(java.util.Locale.US, "%,d", total.opened), com.epic60869.sky2m.gui.Sky2MCards.YELLOW),
            tile("Spent", "§c" + CombatFeatures.formatCoins(total.spent), com.epic60869.sky2m.gui.Sky2MCards.RED),
            tile("Value", CombatFeatures.formatCoins(total.value), com.epic60869.sky2m.gui.Sky2MCards.GOLD),
            tile("Profit", coloured(total.profit), com.epic60869.sky2m.gui.Sky2MCards.GOLD),
            tile("Per chest", coloured(average), com.epic60869.sky2m.gui.Sky2MCards.PINK)));

        // What the chests were worth, by floor (or by chest type when one floor is picked).
        Map<String, Totals> split = floor != 0 ? byType : byFloor;
        List<com.epic60869.sky2m.gui.Sky2MCardsPage.Slice> slices = new ArrayList<>();
        for (Map.Entry<String, Totals> e : split.entrySet()) {
            String name = floor != 0 ? e.getKey() + " Chest" : e.getKey();
            slices.add(new com.epic60869.sky2m.gui.Sky2MCardsPage.Slice(name + " §7" + e.getValue().opened, e.getValue().value, 0));
        }
        y = page.donutCard(g, x, y, w, floor != 0 ? "Value by chest" : "Value by floor", com.epic60869.sky2m.gui.Sky2MCardsPage.top(slices, 15),
            "Value", CombatFeatures.formatCoins(total.value), CombatFeatures::formatCoins);

        if (view != 0) {
            y = cardsTable(g, x, y, w, view == 1 ? byFloor : byType, view == 1 ? "Floor" : "Chest");
        } else {
            int rowH = ROW, cardH = com.epic60869.sky2m.gui.Sky2MCards.CARD_HEAD + 16 + shown.size() * rowH + 4;
            page.card(g, x, y, w, cardH, "Chests", "Hover a chest for what was in it");
            int inner = w - 40, c0 = x + 30;
            int[] cols = {c0, c0 + inner * 18 / 100, c0 + inner * 30 / 100, c0 + inner * 50 / 100, c0 + inner * 66 / 100, c0 + inner * 82 / 100};
            String[] heads = {"When", "Floor", "Chest", "Cost", "Value", "Profit"};
            int hy = y + com.epic60869.sky2m.gui.Sky2MCards.CARD_HEAD + 4;
            if (page.visible(hy, hy + 10)) for (int i = 0; i < heads.length; i++) g.text(font, heads[i], cols[i], hy, com.epic60869.sky2m.gui.Sky2MCards.DIM, false);
            int ry = hy + 12;
            long now = System.currentTimeMillis();
            for (int i = 0; i < shown.size(); i++, ry += rowH) {
                if (!page.visible(ry, ry + rowH)) continue;
                Chest chest = shown.get(i);
                boolean over = page.hover(x + 4, ry, x + w - 4, ry + rowH);
                page.rowBackground(g, x + 4, ry, x + w - 4, ry + rowH, i, over, false);
                ItemStack icon = icon(chest);
                if (!icon.isEmpty()) g.item(icon, x + 8, ry + 2);
                int ty2 = ry + 6;
                g.text(font, ago(now - chest.time), cols[0], ty2, com.epic60869.sky2m.gui.Sky2MCards.DIM, false);
                g.text(font, chest.floor == null ? "?" : chest.floor, cols[1], ty2, chest.floor != null && chest.floor.startsWith("M") ? RED : GREEN, false);
                g.text(font, chest.type + (chest.key ? " §bK" : "") + (chest.kismet ? " §dR" : ""), cols[2], ty2, 0xFFFFFFFF, false);
                g.text(font, CombatFeatures.formatCoins(chest.cost), cols[3], ty2, RED, false);
                g.text(font, CombatFeatures.formatCoins(chest.value), cols[4], ty2, com.epic60869.sky2m.gui.Sky2MCards.GOLD, false);
                g.text(font, signed(chest.profit), cols[5], ty2, chest.profit >= 0 ? GREEN : RED, false);
                if (over) page.tooltip(tooltip(chest));
            }
            y += cardH;
        }
        page.pageEnd(g, y);
        super.extractRenderState(g, mouseX, mouseY, delta);
        page.finish(g);
    }

    /** One row per floor or chest type: opened, spent, value, profit and average profit, in a card. */
    private int cardsTable(GuiGraphicsExtractor g, int x, int y, int w, Map<String, Totals> rows, String label) {
        int rowH = 12, cardH = com.epic60869.sky2m.gui.Sky2MCards.CARD_HEAD + 16 + rows.size() * rowH + 4;
        page.card(g, x, y, w, cardH, view == 1 ? "Per floor" : "Per chest", null);
        int inner = w - 20, c0 = x + 10;
        int[] cols = {c0, c0 + inner * 18 / 100, c0 + inner * 34 / 100, c0 + inner * 51 / 100, c0 + inner * 68 / 100, c0 + inner * 85 / 100};
        String[] heads = {label, "Opened", "Spent", "Value", "Profit", "Avg"};
        int hy = y + com.epic60869.sky2m.gui.Sky2MCards.CARD_HEAD + 4;
        if (page.visible(hy, hy + 10)) for (int i = 0; i < heads.length; i++) g.text(font, heads[i], cols[i], hy, com.epic60869.sky2m.gui.Sky2MCards.DIM, false);
        int ry = hy + 14, i = 0;
        for (Map.Entry<String, Totals> e : rows.entrySet()) {
            Totals t = e.getValue();
            double avg = t.profit / t.opened;
            if (page.visible(ry - 2, ry + rowH)) {
                page.rowBackground(g, x + 4, ry - 2, x + w - 4, ry + rowH - 2, i, false, false);
                g.text(font, e.getKey(), cols[0], ry, com.epic60869.sky2m.gui.Sky2MCards.YELLOW, false);
                g.text(font, String.valueOf(t.opened), cols[1], ry, 0xFFFFFFFF, false);
                g.text(font, CombatFeatures.formatCoins(t.spent), cols[2], ry, RED, false);
                g.text(font, CombatFeatures.formatCoins(t.value), cols[3], ry, com.epic60869.sky2m.gui.Sky2MCards.GOLD, false);
                g.text(font, signed(t.profit), cols[4], ry, t.profit >= 0 ? GREEN : RED, false);
                g.text(font, signed(avg), cols[5], ry, avg >= 0 ? GREEN : RED, false);
            }
            ry += rowH;
            i++;
        }
        return y + cardH;
    }

    private int stat(GuiGraphicsExtractor g, int x, int y, String label, String value, int colour) {
        g.text(font, label, x, y, TEXT, true);
        x += font.width(label);
        g.text(font, value, x, y, colour, true);
        return x + font.width(value) + 12;
    }

    static String signed(double value) {
        return (value < 0 ? "-" : "+") + CombatFeatures.formatCoins(Math.abs(value));
    }

    /** "5m ago", "3h ago", "2d ago". */
    private static String ago(long ms) {
        long minutes = Math.max(0, ms / 60_000);
        if (minutes < 60) return minutes + "m ago";
        if (minutes < 60 * 24) return minutes / 60 + "h ago";
        return minutes / (60 * 24) + "d ago";
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (com.epic60869.sky2m.gui.Sky2MCards.on()) return page.click(event) || super.mouseClicked(event, doubleClick);
        for (int i = 0; i < buttons.size(); i++) {
            int[] b = buttons.get(i);
            if (event.x() >= b[0] && event.x() < b[0] + b[2] && event.y() >= b[1] && event.y() < b[1] + b[3]) {
                actions.get(i).run();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (com.epic60869.sky2m.gui.Sky2MCards.on()) {
            page.scroll(scrollY);
            return true;
        }
        scroll = Math.max(0, scroll - (int) Math.signum(scrollY) * 3);
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
