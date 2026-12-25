package com.epic60869.sky2m.price;

import com.epic60869.sky2m.custom.RepoItems;
import com.epic60869.sky2m.gui.Sky2MGuiStyle;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * /s2 prep: type an activity ("Nucleus Runs") or any item ("Skeleton Key") with autofill, and an amount, and see what
 * you need, broken down like the Craft Helper: every item against what you own (inventory, storage and sacks), what
 * it's crafted from under the ones you're short of, and what the missing items cost to buy or to craft.
 */
public class Sky2MPrepScreen extends Screen {
    private static final int ROW = 12;
    private static final int SUGGESTIONS = 8;
    /** Kept while the game runs. */
    private static boolean showDone = true;
    private static String lastSearch = "";
    private static int lastAmount = 1;

    private final Screen parent;
    private final String initial;
    private EditBox searchBox, amountBox;

    private Sky2MPrep.Preset preset;
    private String itemId;
    private int amount = 1;

    private Sky2MCraftHelper.Plan plan;
    private boolean building;
    private int generation;
    private List<Sky2MCraftHelper.PlanRow> rows = List.of();
    private long rowsAt;

    private List<String> suggestions = List.of();
    private int selected;
    private boolean suggesting;
    private double scroll;
    private final List<Hit> hits = new ArrayList<>();

    private record Hit(int x, int y, int w, int h, Runnable action) {}

    public Sky2MPrepScreen(Screen parent, String what) {
        super(Component.literal("Prep"));
        this.parent = parent;
        this.initial = what == null ? "" : what.trim();
    }

    // ------------------------------------------------------------------------------------------------ layout

    private int panelW() {
        return Math.min(480, width - 20);
    }

    private int panelH() {
        return Math.max(190, Math.min(360, height - 12));
    }

    private int panelX() {
        return (width - panelW()) / 2;
    }

    private int panelY() {
        return Math.max(6, (height - panelH()) / 2);
    }

    private int amountW() {
        return 64;
    }

    private int listTop() {
        return panelY() + 60;
    }

    private int listBottom() {
        return panelY() + panelH() - 52;
    }

    @Override
    protected void init() {
        int x = panelX(), y = panelY(), w = panelW();
        searchBox = new EditBox(font, 0, 0, 10, 10, Component.empty());
        searchBox.setMaxLength(60);
        Sky2MGuiStyle.placeSearch(searchBox, x + 8, y + 26, w - 16 - amountW() - 8 - Sky2MGuiStyle.SEARCH_ICON);
        amountBox = new EditBox(font, 0, 0, 10, 10, Component.empty());
        amountBox.setMaxLength(7);
        Sky2MGuiStyle.placeSearch(amountBox, x + w - 8 - amountW(), y + 26, amountW());

        String startText = initial.isEmpty() ? lastSearch : initial;
        int startAmount = initial.isEmpty() ? lastAmount : 0;
        Object[] split = Sky2MPrep.split(startText);
        if ((int) split[1] > 0 && resolves((String) split[0])) {
            startText = (String) split[0];
            startAmount = (int) split[1];
        }
        searchBox.setValue(startText);
        amountBox.setValue(String.valueOf(Math.max(1, startAmount)));
        amount = Math.max(1, startAmount);
        searchBox.setResponder(this::onSearch);
        amountBox.setResponder(s -> {
            String digits = s.replaceAll("\\D", "");
            int value = digits.isEmpty() ? 1 : Math.max(1, (int) Math.min(9_999_999, Long.parseLong(digits)));
            if (value != amount) {
                amount = value;
                lastAmount = value;
                rebuild();
            }
        });
        addRenderableWidget(searchBox);
        addRenderableWidget(amountBox);
        setInitialFocus(searchBox);
        choose(startText);
        suggesting = preset == null && itemId == null;
        suggestions = Sky2MPrep.suggestions(startText, SUGGESTIONS);
    }

    private static boolean resolves(String text) {
        return Sky2MPrep.preset(text) != null || Sky2MRecipeCommand.knownItem(text) != null;
    }

    private void onSearch(String text) {
        lastSearch = text;
        // "Nucleus Runs 10" typed in one go: the number is the amount.
        Object[] split = Sky2MPrep.split(text);
        if ((int) split[1] > 0 && resolves((String) split[0])) {
            amountBox.setValue(String.valueOf(split[1]));
            text = (String) split[0];
        }
        suggestions = Sky2MPrep.suggestions(text, SUGGESTIONS);
        selected = 0;
        suggesting = true;
        choose(text);
    }

    /** Uses what {@code text} names, an activity before an item, when it names one. */
    private void choose(String text) {
        Sky2MPrep.Preset p = Sky2MPrep.preset(text);
        String id = p == null ? Sky2MRecipeCommand.knownItem(text) : null;
        if (p == null && id == null) return;
        if (p == preset && java.util.Objects.equals(id, itemId)) return;
        preset = p;
        itemId = id;
        scroll = 0;
        rebuild();
    }

    private void pick(String suggestion) {
        searchBox.setValue(suggestion);
        suggesting = false;
        setFocused(amountBox);
        amountBox.moveCursorToEnd(false);
    }

    private Map<String, Integer> wanted() {
        if (preset != null) return preset.forRuns(amount);
        if (itemId != null) return Map.of(itemId, amount);
        return Map.of();
    }

    private void rebuild() {
        int gen = ++generation;
        plan = null;
        rows = List.of();
        Map<String, Integer> wanted = wanted();
        building = !wanted.isEmpty();
        if (!building) return;
        CompletableFuture.supplyAsync(() -> Sky2MCraftHelper.plan(wanted)).thenAccept(built -> Minecraft.getInstance().execute(() -> {
            if (gen != generation) return;
            plan = built;
            building = false;
            rowsAt = 0;
        }));
    }

    /** The breakdown against what you own, worked out again every 2 seconds (your inventory and sacks change). */
    private List<Sky2MCraftHelper.PlanRow> rows() {
        long now = System.currentTimeMillis();
        if (plan != null && now - rowsAt > 2000) {
            rowsAt = now;
            try {
                rows = Sky2MCraftHelper.rows(plan);
            } catch (Exception e) {
                rows = List.of();
            }
        }
        return rows;
    }

    /** One of an item now, 0 if unknown. NEU ids use "-" where prices use ":". */
    static double price(String id) {
        double p = Sky2MPriceTooltip.unitPrice(id);
        if (p <= 0 && id.contains("-")) p = Sky2MPriceTooltip.unitPrice(id.replace('-', ':'));
        return Math.max(0, p);
    }

    /** The rows shown: nothing under an item you have enough of, and (with Show done off) not those items either. */
    private List<Sky2MCraftHelper.PlanRow> shown(List<Sky2MCraftHelper.PlanRow> all) {
        List<Sky2MCraftHelper.PlanRow> out = new ArrayList<>();
        int skipBelow = Integer.MAX_VALUE;
        for (Sky2MCraftHelper.PlanRow r : all) {
            if (r.depth() > skipBelow) continue;
            skipBelow = Integer.MAX_VALUE;
            if (r.done()) skipBelow = r.depth();
            if (r.need() <= 0 && r.depth() > 0) continue;
            if (r.done() && !showDone && r.depth() > 0) continue;
            out.add(r);
        }
        return out;
    }

    /** {buy the missing items, buy the missing base items and craft, whether some price is unknown}. Public for the game test. */
    public static double[] costs(List<Sky2MCraftHelper.PlanRow> all) {
        double buy = 0, craft = 0, unknown = 0;
        int skipBelow = Integer.MAX_VALUE;
        for (Sky2MCraftHelper.PlanRow r : all) {
            if (r.depth() > skipBelow) continue;
            skipBelow = Integer.MAX_VALUE;
            if (r.done()) {
                skipBelow = r.depth();
                continue;
            }
            int missing = r.need() - r.have();
            double each = price(r.id());
            if (each <= 0 && (r.depth() == 0 || r.leaf())) unknown = 1;
            if (r.depth() == 0) buy += missing * each;
            if (r.leaf()) craft += missing * each;
        }
        return new double[]{buy, craft, unknown};
    }

    // ------------------------------------------------------------------------------------------------ drawing

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        hits.clear();
        Sky2MGuiStyle.backdrop(g, width, height);
        int x = panelX(), y = panelY(), w = panelW(), h = panelH();
        Sky2MGuiStyle.panel(g, x, y, w, h, true);
        Sky2MGuiStyle.header(g, font, x, y, w, Sky2MGuiStyle.title("Prep"));
        Sky2MGuiStyle.search(g, searchBox);
        Sky2MGuiStyle.field(g, amountBox);
        if (searchBox.getValue().isEmpty()) g.text(font, "Nucleus Runs, Skeleton Key, Kuudra...", searchBox.getX(), searchBox.getY(), Sky2MGuiStyle.MUTED, false);

        List<Sky2MCraftHelper.PlanRow> all = rows();
        // What it is, and the activity's note.
        String what = preset != null ? preset.name() + ": " + String.format(Locale.US, "%,d", amount) + " " + preset.unit() + (amount == 1 ? "" : "s")
            : itemId != null ? String.format(Locale.US, "%,d", amount) + "x " + Sky2MRecipeCommand.displayName(itemId)
            : "Type an activity or an item, then how many";
        g.text(font, font.plainSubstrByWidth(what, w - 16), x + 8, y + 46, preset != null || itemId != null ? Sky2MGuiStyle.HEADING : Sky2MGuiStyle.MUTED, false);

        List<Component> tooltip = list(g, mouseX, mouseY, all);
        summary(g, all);
        tooltip = buttons(g, mouseX, mouseY, tooltip);

        super.extractRenderState(g, mouseX, mouseY, delta);
        Component[] tip = {null};
        suggestionsBox(g, mouseX, mouseY, tip);
        if (tip[0] == null && tooltip != null) g.setTooltipForNextFrame(font, tooltip, Optional.empty(), mouseX, mouseY);
    }

    private List<Component> list(GuiGraphicsExtractor g, int mouseX, int mouseY, List<Sky2MCraftHelper.PlanRow> all) {
        int x0 = panelX() + 8, x1 = panelX() + panelW() - 8, top = listTop(), bottom = listBottom();
        Sky2MGuiStyle.inset(g, x0, top, x1, bottom);
        int viewTop = top + 2, viewBottom = bottom - 2;
        List<Sky2MCraftHelper.PlanRow> shown = shown(all);
        String none = building ? "Loading recipes..."
            : preset == null && itemId == null ? "Nothing picked yet"
            : preset != null && preset.items().isEmpty() ? "This uses no items, only coins"
            : shown.isEmpty() ? "Loading..." : null;
        if (none != null) {
            g.text(font, none, x0 + (x1 - x0 - font.width(none)) / 2, viewTop + 8, Sky2MGuiStyle.MUTED, false);
            return null;
        }
        int content = shown.size() * ROW + 4, view = viewBottom - viewTop;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, content - view)));
        g.enableScissor(x0 + 1, viewTop, x1 - 1, viewBottom);
        int ry = viewTop + 2 - (int) scroll;
        List<Component> tooltip = null;
        for (Sky2MCraftHelper.PlanRow r : shown) {
            if (ry + ROW > viewTop && ry < viewBottom) {
                boolean hover = !suggestingShown() && mouseX >= x0 + 3 && mouseX < x1 - 9 && mouseY >= Math.max(ry, viewTop) && mouseY < Math.min(ry + ROW, viewBottom);
                if (hover) g.fill(x0 + 3, ry, x1 - 9, ry + ROW, Sky2MGuiStyle.ROW_HOVER);
                boolean done = r.done();
                int missing = Math.max(0, r.need() - r.have());
                double each = price(r.id());
                String right = done ? "" : each > 0 ? ProfitCoins.coins(missing * each) : "?";
                int indent = r.depth() * 10;
                Component line = Component.literal(done ? "✔ " : "✖ ").withStyle(done ? ChatFormatting.GREEN : ChatFormatting.RED)
                    .append(Component.literal(String.format(Locale.US, "%,d/%,d ", Math.min(r.have(), r.need()), r.need()))
                        .withColor(net.minecraft.util.ARGB.srgbLerp(r.need() <= 0 ? 1f : Math.min(1f, r.have() / (float) r.need()), 0xFF5555, 0x55FF55)))
                    .append(Component.literal(Sky2MRecipeCommand.displayName(r.id())).withStyle(colour(r.id(), r.depth())));
                int room = x1 - 14 - font.width(right) - (x0 + 7 + indent);
                g.text(font, Component.literal(font.plainSubstrByWidth(line.getString(), room)).getString().length() < line.getString().length()
                    ? Component.literal(font.plainSubstrByWidth(line.getString(), room)) : line, x0 + 7 + indent, ry + 2, Sky2MGuiStyle.TEXT, false);
                if (!right.isEmpty()) g.text(font, right, x1 - 12 - font.width(right), ry + 2, right.equals("?") ? Sky2MGuiStyle.MUTED : 0xFFFFAA00, false);
                if (hover) tooltip = rowTooltip(r, each, missing);
            }
            ry += ROW;
        }
        g.disableScissor();
        Sky2MGuiStyle.scrollbar(g, x1 - 6, viewTop, viewBottom, (int) scroll, view, content);
        return tooltip;
    }

    private static ChatFormatting colour(String id, int depth) {
        ChatFormatting c = RepoItems.tierColour(RepoItems.tier(id.replace(':', '-')));
        return c == null ? depth == 0 ? ChatFormatting.WHITE : ChatFormatting.GRAY : c;
    }

    private List<Component> rowTooltip(Sky2MCraftHelper.PlanRow r, double each, int missing) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal(Sky2MRecipeCommand.displayName(r.id())).withStyle(colour(r.id(), r.depth())));
        lines.add(Component.literal("§7You have: §f" + String.format(Locale.US, "%,d", r.have()) + " §8(inventory, storage and sacks)"));
        lines.add(Component.literal("§7You need: §f" + String.format(Locale.US, "%,d", r.need())));
        if (each > 0) {
            lines.add(Component.literal("§7Price: §6" + ProfitCoins.coins(each) + " §7each"));
            if (missing > 0) lines.add(Component.literal("§7The " + String.format(Locale.US, "%,d", missing) + " missing: §6" + ProfitCoins.coins(missing * each)));
        } else lines.add(Component.literal("§8No price known"));
        lines.add(Component.literal(r.leaf() ? "§8Not crafted: buy or farm it" : "§8Crafted from the items under it"));
        return lines;
    }

    private void summary(GuiGraphicsExtractor g, List<Sky2MCraftHelper.PlanRow> all) {
        int x = panelX() + 10, y = listBottom() + 4;
        if (plan == null || all.isEmpty()) return;
        double[] costs = costs(all);
        double coins = preset == null ? 0 : preset.coins() * amount;
        String unknown = costs[2] > 0 ? " §8(some prices unknown)" : "";
        if (costs[0] <= 0 && costs[1] <= 0 && costs[2] == 0) {
            g.text(font, Component.literal("You have everything for this!").withStyle(ChatFormatting.GREEN), x, y, 0xFFFFFFFF, false);
        } else {
            g.text(font, Component.literal("§7Buy what you're missing: §6" + ProfitCoins.coins(costs[0]) + unknown), x, y, 0xFFFFFFFF, false);
            g.text(font, Component.literal("§7Or buy the base items and craft: §6" + ProfitCoins.coins(costs[1])), x, y + 10, 0xFFFFFFFF, false);
        }
        if (coins > 0) {
            String c = "§7Plus §6" + ProfitCoins.coins(coins) + " §7coins (" + ProfitCoins.coins(preset.coins()) + " a " + preset.unit() + ")";
            g.text(font, Component.literal(c), panelX() + panelW() - 10 - font.width(Component.literal(c)), y, 0xFFFFFFFF, false);
        }
    }

    private List<Component> buttons(GuiGraphicsExtractor g, int mouseX, int mouseY, List<Component> tooltip) {
        int x = panelX(), w = panelW(), by = panelY() + panelH() - 24, bh = 18;
        List<String> labels = new ArrayList<>();
        List<Runnable> actions = new ArrayList<>();
        List<String> tips = new ArrayList<>();
        labels.add(showDone ? "Showing done" : "Hiding done");
        actions.add(() -> showDone = !showDone);
        tips.add("Items you already have enough of (✔): shown or hidden");
        String single = itemId != null ? itemId : preset != null && preset.items().size() == 1 ? preset.items().keySet().iterator().next() : null;
        if (single != null) {
            labels.add("Track in Craft Helper");
            String id = single;
            actions.add(() -> {
                Sky2MCraftHelper.select(id, wanted().getOrDefault(id, amount), true);
                onClose();
            });
            tips.add("Show this on the Recipe HUD next to your menus");
        }
        if (preset != null && !preset.notes().isEmpty()) {
            labels.add("Notes");
            actions.add(() -> {});
            tips.add(preset.notes());
        }
        labels.add("Done");
        actions.add(this::onClose);
        tips.add(null);
        int gap = 6, total = -gap;
        for (String l : labels) total += Sky2MGuiStyle.buttonWidth(font, l) + gap;
        int bx = x + (w - total) / 2;
        for (int i = 0; i < labels.size(); i++) {
            int bw = Sky2MGuiStyle.buttonWidth(font, labels.get(i));
            boolean hover = !suggestingShown() && mouseX >= bx && mouseX < bx + bw && mouseY >= by && mouseY < by + bh;
            Sky2MGuiStyle.button(g, font, labels.get(i), bx, by, bw, bh, hover);
            hits.add(new Hit(bx, by, bw, bh, actions.get(i)));
            if (hover && tips.get(i) != null) {
                tooltip = new ArrayList<>();
                for (String line : wrap(tips.get(i), 220)) tooltip.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
            }
            bx += bw + gap;
        }
        return tooltip;
    }

    private List<String> wrap(String text, int width) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (!line.isEmpty() && font.width(line + " " + word) > width) {
                out.add(line.toString());
                line.setLength(0);
            }
            if (!line.isEmpty()) line.append(' ');
            line.append(word);
        }
        if (!line.isEmpty()) out.add(line.toString());
        return out;
    }

    private boolean suggestingShown() {
        return suggesting && searchBox != null && searchBox.isFocused() && !suggestions.isEmpty();
    }

    /** The autofill list under the search field. */
    private void suggestionsBox(GuiGraphicsExtractor g, int mouseX, int mouseY, Component[] tip) {
        if (!suggestingShown()) return;
        int x0 = searchBox.getX() - 4, x1 = searchBox.getX() + searchBox.getWidth() + 4, y0 = searchBox.getY() + 12;
        int h = suggestions.size() * ROW + 4;
        g.fill(x0, y0, x1, y0 + h, 0xFF000000);
        g.fill(x0, y0, x1, y0 + 1, Sky2MGuiStyle.LINE);
        g.fill(x0, y0 + h - 1, x1, y0 + h, Sky2MGuiStyle.LINE);
        g.fill(x0, y0, x0 + 1, y0 + h, Sky2MGuiStyle.LINE);
        g.fill(x1 - 1, y0, x1, y0 + h, Sky2MGuiStyle.LINE);
        int ry = y0 + 2;
        for (int i = 0; i < suggestions.size(); i++, ry += ROW) {
            String s = suggestions.get(i);
            boolean hover = mouseX >= x0 && mouseX < x1 && mouseY >= ry && mouseY < ry + ROW;
            if (hover) selected = i;
            if (i == selected) g.fill(x0 + 1, ry, x1 - 1, ry + ROW, Sky2MGuiStyle.ROW_HOVER);
            boolean activity = Sky2MPrep.preset(s) != null;
            String tag = activity ? "activity" : "item";
            g.text(font, font.plainSubstrByWidth(s, x1 - x0 - 14 - font.width(tag)), x0 + 5, ry + 2, activity ? Sky2MGuiStyle.SELECTED : Sky2MGuiStyle.TEXT, false);
            g.text(font, tag, x1 - 5 - font.width(tag), ry + 2, Sky2MGuiStyle.MUTED, false);
            int at = i;
            hits.addFirst(new Hit(x0, ry, x1 - x0, ROW, () -> pick(suggestions.get(at))));
        }
        tip[0] = Component.empty();
    }

    // ------------------------------------------------------------------------------------------------ input

    @Override
    public boolean keyPressed(KeyEvent event) {
        int code = event.key();
        if (suggestingShown()) {
            if (code == InputConstants.KEY_DOWN) {
                selected = Math.min(suggestions.size() - 1, selected + 1);
                return true;
            }
            if (code == InputConstants.KEY_UP) {
                selected = Math.max(0, selected - 1);
                return true;
            }
            if (code == InputConstants.KEY_RETURN || code == InputConstants.KEY_NUMPADENTER || code == InputConstants.KEY_TAB) {
                pick(suggestions.get(Math.clamp(selected, 0, suggestions.size() - 1)));
                return true;
            }
        }
        if (code == InputConstants.KEY_ESCAPE && suggestingShown()) {
            suggesting = false;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            boolean open = suggestingShown();
            for (Hit hit : List.copyOf(hits)) {
                if (event.x() >= hit.x && event.x() < hit.x + hit.w && event.y() >= hit.y && event.y() < hit.y + hit.h) {
                    Sky2MGuiStyle.click();
                    hit.action.run();
                    return true;
                }
            }
            if (Sky2MGuiStyle.inSearch(searchBox, event.x(), event.y())) {
                setFocused(searchBox);
                suggesting = true;
                return super.mouseClicked(event, doubleClick) || true;
            }
            if (Sky2MGuiStyle.inField(amountBox, event.x(), event.y())) {
                setFocused(amountBox);
                return super.mouseClicked(event, doubleClick) || true;
            }
            if (open) suggesting = false;
            setFocused(null);
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll -= scrollY * ROW * 3;
        return true;
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /** Coins as "1.25M", "850.0k", "12". */
    static final class ProfitCoins {
        private ProfitCoins() {}

        static String coins(double value) {
            double v = Math.abs(value);
            String s = v >= 1e9 ? String.format(Locale.US, "%.2fB", v / 1e9)
                : v >= 1e6 ? String.format(Locale.US, "%.2fM", v / 1e6)
                : v >= 1e3 ? String.format(Locale.US, "%.1fk", v / 1e3)
                : String.format(Locale.US, "%,.0f", v);
            return (value < 0 ? "-" : "") + s;
        }
    }
}
