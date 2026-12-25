package com.epic60869.sky2m.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;

import java.util.ArrayList;
import java.util.List;
import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.misc.hud.Sky2MCommissionHud;
import com.epic60869.sky2m.features.misc.hud.Sky2MRngHud;
import com.epic60869.sky2m.features.misc.Sky2MNopoFeatures;

public final class Sky2MHudEditorScreen extends Screen {
    /** GLFW key code for the keypad minus key. */
    private static final int KEYPAD_MINUS = 333;
    private static final int TOP_MARGIN = 6, BUTTON_HEIGHT = 20, BUTTON_GAP = 4;
    private static final String HELP = "Drag to move • Scroll to resize • Right-click opens its settings • Middle-click toggles background • Arrow keys move • Hold Alt to drag without snapping";
    /** Where the top button rows end; the title and help text go under them. */
    private int buttonsBottom;
    private final Screen parent;
    private final List<EditableHud> elements = new ArrayList<>();
    private EditableHud selected;
    private String categoryFilter = "All";
    /**
     * Like SkyHanni's editor, only HUDs that were on screen in the last 10 seconds are listed, measured from when this
     * screen opened (nothing draws while it is up). "Show All" lists every HUD that is turned on.
     */
    private final long openedAt = com.epic60869.sky2m.features.core.Sky2MHuds.lastLive();
    private boolean showAll;
    private int dragOffsetX;
    private int dragOffsetY;
    /** Snap guide lines shown while dragging (screen coordinates, -1 for none). */
    private int guideX = -1, guideY = -1;
    private static final int SNAP_DISTANCE = 4;

    public Sky2MHudEditorScreen(Screen parent) {
        super(Component.literal("Sky2M Position Editor"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        clearWidgets();
        List<Button> buttons = new ArrayList<>();
        String[] categories = {"All", "Mining", "Dungeons", "Combat", "Pets", "Trackers", "Other"};
        for (String category : categories) {
            int buttonWidth = category.equals("Dungeons") || category.equals("Trackers") ? 76 : 62;
            buttons.add(Button.builder(Component.literal((category.equals(categoryFilter) ? "• " : "") + category), b -> {
                categoryFilter = category;
                selected = null;
                init();
            }).size(buttonWidth, BUTTON_HEIGHT).build());
        }
        buttons.add(Button.builder(Component.literal(showAll ? "Show: All" : "Show: On screen"), b -> {
            showAll = !showAll;
            selected = null;
            init();
        }).size(96, BUTTON_HEIGHT).build());
        buttons.add(Button.builder(Component.literal("Done"), b -> onClose()).size(70, BUTTON_HEIGHT).build());
        buttonsBottom = layoutTopCentre(buttons);
        for (Button button : buttons) addRenderableWidget(button);
        rebuildElements();
    }

    /**
     * Lays the buttons out in rows centred at the top of the screen, wrapping onto another row (and shrinking a button
     * wider than the screen) when the window is narrow. Returns the y just below the last row.
     */
    private int layoutTopCentre(List<Button> buttons) {
        int maxRowWidth = Math.max(20, width - 2 * BUTTON_GAP);
        int y = TOP_MARGIN;
        int i = 0;
        while (i < buttons.size()) {
            int end = i, rowWidth = 0;
            while (end < buttons.size()) {
                int w = Math.min(buttons.get(end).getWidth(), maxRowWidth);
                int next = rowWidth == 0 ? w : rowWidth + BUTTON_GAP + w;
                if (next > maxRowWidth && end > i) break;
                rowWidth = next;
                end++;
            }
            int x = (width - rowWidth) / 2;
            for (int j = i; j < end; j++) {
                Button button = buttons.get(j);
                button.setWidth(Math.min(button.getWidth(), maxRowWidth));
                button.setPosition(x, y);
                x += button.getWidth() + BUTTON_GAP;
            }
            y += BUTTON_HEIGHT + BUTTON_GAP;
            i = end;
        }
        return y - BUTTON_GAP;
    }

    /** True over one of the buttons: they take clicks (and hover) before any HUD box underneath them. */
    private boolean overButton(double mouseX, double mouseY) {
        for (var child : children()) if (child.isMouseOver(mouseX, mouseY)) return true;
        return false;
    }

    /** {@code text} split into lines that fit {@code maxWidth}, breaking between words. */
    private List<String> wrap(String text, int maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate = line.isEmpty() ? word : line + " " + word;
            if (font.width(candidate) > maxWidth && !line.isEmpty()) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (!line.isEmpty()) lines.add(line.toString());
        return lines;
    }

    private void rebuildElements() {
        elements.clear();
        // Only HUDs whose feature is turned on; turn one on in /s2 to place it.
        Sky2MConfig config = Sky2MConfig.current();
        if (config != null && config.misc.rngHud.enabled) {
            elements.add(new EditableHud("RNG HUD", Sky2MRngHud::x, Sky2MRngHud::y,
                Sky2MRngHud::setPosition, Sky2MRngHud::width, Sky2MRngHud::height,
                Sky2MRngHud::renderPreview, "rng"));
        }
        if (config != null && config.mining.commissions.enabled) {
            elements.add(new EditableHud("Mining Commissions", Sky2MCommissionHud::x, Sky2MCommissionHud::y,
                Sky2MCommissionHud::setPosition, Sky2MCommissionHud::width, Sky2MCommissionHud::height,
                Sky2MCommissionHud::renderPreview, "commissions"));
        }

        if (config != null && config.misc.pets.display.enabled) {
            elements.add(new EditableHud("Pet Display", () -> config.misc.pets.display.x, () -> config.misc.pets.display.y,
                (x, y) -> { config.misc.pets.display.x = Math.max(0, x); config.misc.pets.display.y = Math.max(0, y); },
                Sky2MNopoFeatures::petHudWidth, Sky2MNopoFeatures::petHudHeight, Sky2MNopoFeatures::renderPetHudPreview, "pet"));
        }
        if (config != null && config.dungeons.map.enabled) {
            var map = config.dungeons.map;
            elements.add(new EditableHud("Dungeon Map", () -> map.x, () -> map.y,
                (x, y) -> { map.x = Math.max(0, x); map.y = Math.max(0, y); },
                () -> Math.round(com.epic60869.sky2m.features.dungeons.mapstyle.DungeonMapStyles.width() * map.scale), () -> Math.round(com.epic60869.sky2m.features.dungeons.mapstyle.DungeonMapStyles.height() * map.scale),
                (g, x, y) -> {
                    int size = Math.round(com.epic60869.sky2m.features.dungeons.mapstyle.DungeonMapStyles.width() * map.scale);
                    g.fill(x, y, x + size, y + Math.round(com.epic60869.sky2m.features.dungeons.mapstyle.DungeonMapStyles.height() * map.scale), 0x80202020);
                    g.centeredText(font, Component.literal("Dungeon Map"), x + size / 2, y + size / 2 - 4, 0xFFFFFFFF);
                }, "dmap"));
        }

        for (var hud : com.epic60869.sky2m.features.core.Sky2MHuds.elements()) {
            // Only HUDs whose feature is turned on; turn one on in /s2 to place it.
            if (!com.epic60869.sky2m.features.core.Sky2MHuds.turnedOn(hud)) continue;
            if (!showAll && !com.epic60869.sky2m.features.core.Sky2MHuds.drawnRecently(hud.id(), openedAt)) continue;
            // Looked up each time: with HUD Layouts Per Area on, it's the layout of the area you're in, and a HUD only gets
            // its own place in that layout once it really moves.
            elements.add(new EditableHud(hud.name(), () -> com.epic60869.sky2m.features.core.Sky2MHuds.placement(hud.id()).x,
                () -> com.epic60869.sky2m.features.core.Sky2MHuds.placement(hud.id()).y,
                (x, y) -> {
                    int nx = Math.max(0, x), ny = Math.max(0, y);
                    var current = com.epic60869.sky2m.features.core.Sky2MHuds.placement(hud.id());
                    if (current.x == nx && current.y == ny) return;
                    var edit = com.epic60869.sky2m.features.core.Sky2MHuds.editPlacement(hud.id());
                    edit.x = nx;
                    edit.y = ny;
                },
                () -> com.epic60869.sky2m.features.core.Sky2MHuds.editorWidth(hud),
                () -> com.epic60869.sky2m.features.core.Sky2MHuds.editorHeight(hud),
                (g, x, y) -> {
                    // A custom HUD that throws would otherwise take the whole editor screen down with it.
                    if (hud.custom() != null) {
                        try {
                            com.epic60869.sky2m.features.core.Sky2MHuds.renderCustom(g, hud, true);
                        } catch (Exception ex) {
                            com.epic60869.sky2m.features.core.Sky2MErrors.caught(hud.name(), ex);
                        }
                    } else {
                        var placement = com.epic60869.sky2m.features.core.Sky2MHuds.placement(hud.id());
                        com.epic60869.sky2m.features.core.Sky2MHuds.render(g, com.epic60869.sky2m.features.core.Sky2MHuds.editorLines(hud), x, y, placement.scale, placement.background);
                    }
                }, "hud:" + hud.id()));
        }
        // In an area's layout the screen-size change is applied to every layout first, so the loop below only pulls
        // off-screen HUDs back in and doesn't give every HUD a position of its own in this layout.
        if (!com.epic60869.sky2m.features.core.Sky2MHuds.layoutGroup().equals(com.epic60869.sky2m.features.core.Sky2MHuds.LAYOUT_DEFAULT)) {
            com.epic60869.sky2m.features.core.Sky2MHuds.setReferenceToScreen();
        }
        // Move every HUD to where it is drawn on this screen (GUI scale / window size may have changed since it
        // was placed), pulling anything off screen back into view so it can be grabbed.
        for (EditableHud e : elements) e.setClamped(com.epic60869.sky2m.features.core.Sky2MHuds.mapX(e.x(), e.width()), com.epic60869.sky2m.features.core.Sky2MHuds.mapY(e.y(), e.height()));
        com.epic60869.sky2m.features.core.Sky2MHuds.setReferenceToScreen();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x00000000);
        g.fill(width / 2 - 1, 0, width / 2 + 1, height, 0x18FFFFFF);
        g.fill(0, height / 2 - 1, width, height / 2 + 1, 0x18FFFFFF);

        int textY = buttonsBottom + 6;
        g.centeredText(font, Component.literal("Sky2M Position Editor"), width / 2, textY, 0xFFFFFFFF);
        textY += 12;
        Sky2MConfig layoutConfig = Sky2MConfig.current();
        if (layoutConfig != null && layoutConfig.general.hudLayoutsPerArea) {
            String layoutLine = "Editing the " + com.epic60869.sky2m.features.core.Sky2MHuds.layoutGroup() + " layout. Dungeon Map, RNG, Commissions and Pet Display are shared by all layouts.";
            for (String line : wrap(layoutLine, Math.max(40, width - 16))) {
                g.centeredText(font, Component.literal(line), width / 2, textY, 0xFF55FFFF);
                textY += 10;
            }
            textY += 2;
        }
        for (String line : wrap(HELP, Math.max(40, width - 16))) {
            g.centeredText(font, Component.literal(line), width / 2, textY, 0xFFB8BEC9);
            textY += 10;
        }
        if (elements.isEmpty()) {
            g.centeredText(font, Component.literal(showAll ? "No HUDs are turned on. Turn one on in /s2 to place it here." : "No HUDs were on screen just now. Press Show to list every HUD that is turned on."), width / 2, height / 2 - 20, 0xFFB8BEC9);
        } else if (visibleElements().isEmpty()) {
            g.centeredText(font, Component.literal("No enabled HUDs in " + categoryFilter + ". Choose All or enable a feature."), width / 2, height / 2 - 20, 0xFFB8BEC9);
        }

        if (guideX >= 0) g.fill(guideX, 0, guideX + 1, height, 0xAA55FFFF);
        if (guideY >= 0) g.fill(0, guideY, width, guideY + 1, 0xAA55FFFF);

        EditableHud hovered = null;
        boolean onButton = overButton(mouseX, mouseY);
        List<EditableHud> visibleElements = visibleElements();
        for (int i = visibleElements.size() - 1; i >= 0; i--) {
            EditableHud e = visibleElements.get(i);
            int x = e.x(), y = e.y(), w = Math.max(1, e.width()), h = Math.max(1, e.height());
            boolean hover = !onButton && inside(mouseX, mouseY, x, y, w, h);
            if (hover && hovered == null) hovered = e;

            // The box is exactly the HUD's drawn bounds, so what you see is what snaps to the edges.
            int border = e == selected ? 0xFFE8EAED : (hover ? 0xFF8F98A6 : 0x664B515B);
            int fill = e == selected ? 0x28FFFFFF : (hover ? 0x18FFFFFF : 0x10000000);
            g.fill(x, y, x + w, y + h, fill);
            e.preview().render(g, x, y);
            g.fill(x, y, x + w, y + 1, border);
            g.fill(x, y + h - 1, x + w, y + h, border);
            g.fill(x, y, x + 1, y + h, border);
            g.fill(x + w - 1, y, x + w, y + h, border);

            if (e == selected || hover) {
                int labelY = y >= 12 ? y - 11 : y + h + 2;
                int labelX = Math.min(x, width - font.width(e.name()) - 2);
                g.text(font, Component.literal(e.name()), labelX, labelY, 0xFFFFFFFF, true);
            }
        }

        if (hovered != null) {
            int tx = Math.min(mouseX + 12, width - 235);
            int ty = Math.min(mouseY + 12, height - 110);
            g.fill(tx, ty, tx + 225, ty + 108, 0xF0101115);
            g.text(font, Component.literal(hovered.name()), tx + 8, ty + 8, 0xFFFFFFFF, true);
            g.text(font, Component.literal("x: " + hovered.x() + ", y: " + hovered.y()), tx + 8, ty + 23, 0xFFD0D5DC, false);
            g.text(font, Component.literal("Left-click + drag to move"), tx + 8, ty + 37, 0xFF9EA5B1, false);
            g.text(font, Component.literal("Scroll to resize"), tx + 8, ty + 51, 0xFF9EA5B1, false);
            g.text(font, Component.literal("Right-click to open its settings"), tx + 8, ty + 65, 0xFF9EA5B1, false);
            g.text(font, Component.literal("Middle-click: background " + (hovered.background() ? "ON" : "OFF")), tx + 8, ty + 79, 0xFF9EA5B1, false);
            g.text(font, Component.literal("Anchor: " + anchorName(hovered)), tx + 8, ty + 93, 0xFF9EA5B1, false);
        } else if (selected == null) {
            g.text(font, Component.literal("Sky2M Position Editor"), 18, height - 42, 0xFF9097A3, true);
            g.text(font, Component.literal("Select a HUD element to edit its position and scale."), 18, height - 26, 0xFF707783, false);
        }

        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int mx = (int) event.x(), my = (int) event.y();
        if (overButton(event.x(), event.y())) {
            // Buttons sit over the top of the screen, where HUDs can be too: the button wins, and nothing stays
            // selected, so a drag starting on it can't move a HUD.
            selected = null;
            return super.mouseClicked(event, doubleClick);
        }
        boolean right = event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT;
        boolean middle = event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_MIDDLE;
        if (right || middle) {
            EditableHud hovered = findHovered(mx, my);
            if (hovered != null) {
                // Like SkyHanni's GUI editor: right-click jumps to the HUD's settings. Middle-click (or shift and
                // right-click) toggles its background.
                if (middle || event.hasShiftDown()) {
                    hovered.toggleBackground();
                    save();
                } else {
                    save();
                    Sky2MConfig.openGui(hovered.settingsSearch());
                }
                return true;
            }
        }
        if (event.button() != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(event, doubleClick);

        EditableHud hovered = findHovered(mx, my);
        if (hovered == null) {
            selected = null;
            return super.mouseClicked(event, doubleClick);
        }

        selected = hovered;
        dragOffsetX = mx - hovered.x();
        dragOffsetY = my - hovered.y();
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (selected == null || event.button() != com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) return super.mouseDragged(event, dx, dy);

        int nx = (int) event.x() - dragOffsetX, ny = (int) event.y() - dragOffsetY;
        guideX = -1;
        guideY = -1;
        if (!event.hasAltDown()) {
            int w = selected.width(), h = selected.height();
            // Candidate lines on each axis: screen edges and centre, then every other HUD's edges and centre.
            List<int[]> xs = new ArrayList<>(), ys = new ArrayList<>();
            xs.add(new int[]{0}); xs.add(new int[]{width - w}); xs.add(new int[]{(width - w) / 2});
            ys.add(new int[]{0}); ys.add(new int[]{height - h}); ys.add(new int[]{(height - h) / 2});
            for (EditableHud o : visibleElements()) {
                if (o == selected) continue;
                xs.add(new int[]{o.x() - w, o.x()});
                xs.add(new int[]{o.x(), o.x()});
                xs.add(new int[]{o.x() + o.width() - w, o.x() + o.width()});
                xs.add(new int[]{o.x() + o.width(), o.x() + o.width()});
                xs.add(new int[]{o.x() + (o.width() - w) / 2, o.x() + o.width() / 2});
                ys.add(new int[]{o.y() - h, o.y()});
                ys.add(new int[]{o.y(), o.y()});
                ys.add(new int[]{o.y() + o.height() - h, o.y() + o.height()});
                ys.add(new int[]{o.y() + o.height(), o.y() + o.height()});
                ys.add(new int[]{o.y() + (o.height() - h) / 2, o.y() + o.height() / 2});
            }
            int bestX = SNAP_DISTANCE + 1, bestY = SNAP_DISTANCE + 1, rawX = nx, rawY = ny;
            for (int[] c : xs) {
                int dist = Math.abs(c[0] - rawX);
                if (dist < bestX) { bestX = dist; nx = c[0]; guideX = c.length > 1 ? c[1] : (c[0] == 0 ? 0 : c[0] == width - w ? width - 1 : width / 2); }
            }
            for (int[] c : ys) {
                int dist = Math.abs(c[0] - rawY);
                if (dist < bestY) { bestY = dist; ny = c[0]; guideY = c.length > 1 ? c[1] : (c[0] == 0 ? 0 : c[0] == height - h ? height - 1 : height / 2); }
            }
            if (bestX > SNAP_DISTANCE) guideX = -1;
            if (bestY > SNAP_DISTANCE) guideY = -1;
        }
        selected.setClamped(nx, ny);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT) {
            guideX = -1;
            guideY = -1;
            save();
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        EditableHud hovered = selected != null ? selected : findHovered((int) mouseX, (int) mouseY);
        if (hovered != null && scrollY != 0) {
            hovered.changeScale(scrollY > 0 ? 0.1f : -0.1f);
            save();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (selected == null) return super.keyPressed(event);
        int keyCode = event.key();
        int d = event.hasShiftDown() ? 10 : 1;
        switch (keyCode) {
            case InputConstants.KEY_LEFT -> selected.move(-d, 0);
            case InputConstants.KEY_RIGHT -> selected.move(d, 0);
            case InputConstants.KEY_UP -> selected.move(0, -d);
            case InputConstants.KEY_DOWN -> selected.move(0, d);
            case InputConstants.KEY_MINUS, KEYPAD_MINUS -> selected.changeScale(-0.1f);
            case InputConstants.KEY_EQUALS, InputConstants.KEY_ADD -> selected.changeScale(0.1f);
            default -> { return super.keyPressed(event); }
        }
        save();
        return true;
    }

    private List<EditableHud> visibleElements() {
        if ("All".equals(categoryFilter)) return elements;
        return elements.stream().filter(e -> {
            String n = e.name().toLowerCase(java.util.Locale.ROOT);
            return switch (categoryFilter) {
                case "Mining" -> containsAny(n, "mining", "commission", "pristine", "gemstone", "scatha", "drill", "pickaxe", "powder");
                case "Dungeons" -> containsAny(n, "dungeon", "terminal", "storm", "spirit", "bonzo", "necron", "secret", "rag", "mage");
                case "Combat" -> containsAny(n, "slayer", "combat", "boss", "damage", "zealot", "diana", "mob", "rng");
                case "Pets" -> containsAny(n, "pet");
                case "Trackers" -> containsAny(n, "tracker", "profit", "session", "counter", "history", "rng");
                default -> !containsAny(n, "mining", "commission", "pristine", "gemstone", "scatha", "drill", "pickaxe", "powder",
                    "dungeon", "terminal", "storm", "spirit", "bonzo", "necron", "secret", "rag", "mage",
                    "slayer", "combat", "boss", "damage", "zealot", "diana", "mob", "pet", "tracker", "profit", "session", "counter", "history", "rng");
            };
        }).toList();
    }

    private static boolean containsAny(String value, String... terms) {
        for (String term : terms) if (value.contains(term)) return true;
        return false;
    }

    private EditableHud findHovered(int mx, int my) {
        List<EditableHud> visibleElements = visibleElements();
        for (int i = visibleElements.size() - 1; i >= 0; i--) {
            EditableHud e = visibleElements.get(i);
            if (inside(mx, my, e.x(), e.y(), e.width(), e.height())) return e;
        }
        return null;
    }

    /** Which part of the screen the HUD is nearest to, e.g. "Top Left" or "Centre"; HUDs are stored as screen fractions. */
    private String anchorName(EditableHud e) {
        double cx = (e.x() + e.width() / 2.0) / Math.max(1, width), cy = (e.y() + e.height() / 2.0) / Math.max(1, height);
        String v = cy < 0.34 ? "Top" : cy > 0.66 ? "Bottom" : "Middle";
        String h = cx < 0.34 ? "Left" : cx > 0.66 ? "Right" : "Centre";
        if (v.equals("Middle") && h.equals("Centre")) return "Centre";
        return v + " " + h;
    }

    private static boolean inside(int x, int y, int l, int t, int w, int h) {
        return x >= l && x <= l + w && y >= t && y <= t + h;
    }

    private void save() {
        Sky2MConfig config = Sky2MConfig.current();
        if (config != null) Sky2MConfig.saveCurrent(config);
        com.epic60869.sky2m.features.core.Sky2MHuds.save();
    }

    @Override
    public void onClose() {
        save();
        if (minecraft != null) minecraft.gui.setScreen(parent);
    }

    @FunctionalInterface
    private interface Preview { void render(GuiGraphicsExtractor g, int x, int y); }

    @FunctionalInterface
    private interface PositionSetter { void set(int x, int y); }

    private final class EditableHud {
        private final String name, type;
        private final IntSupplier x, y, width, height;
        private final PositionSetter setter;
        private final Preview preview;

        EditableHud(String name, IntSupplier x, IntSupplier y, PositionSetter setter,
                    IntSupplier width, IntSupplier height, Preview preview, String type) {
            this.name = name; this.x = x; this.y = y; this.setter = setter;
            this.width = width; this.height = height; this.preview = preview; this.type = type;
        }

        String name() { return name; }
        int x() { return x.getAsInt(); }
        int y() { return y.getAsInt(); }
        int width() { return width.getAsInt(); }
        int height() { return height.getAsInt(); }
        Preview preview() { return preview; }

        void setPosition(int x, int y) { setter.set(x, y); }

        /** Keeps the whole element on screen; it may touch but not cross any edge. */
        void setClamped(int x, int y) {
            int maxX = Math.max(0, Sky2MHudEditorScreen.this.width - width());
            int maxY = Math.max(0, Sky2MHudEditorScreen.this.height - height());
            setPosition(Math.max(0, Math.min(maxX, x)), Math.max(0, Math.min(maxY, y)));
        }

        void move(int dx, int dy) { setClamped(x() + dx, y() + dy); }

        void changeScale(float d) {
            Sky2MConfig c = Sky2MConfig.current();
            if (c == null) return;
            switch (type) {
                case "rng" -> c.misc.rngHud.scale = clamp(c.misc.rngHud.scale + d);
                case "commissions" -> c.mining.commissions.scale = clamp(c.mining.commissions.scale + d);
                case "pet" -> c.misc.pets.display.scale = clamp(c.misc.pets.display.scale + d);
                case "dmap" -> c.dungeons.map.scale = clamp(c.dungeons.map.scale + d);
                default -> {
                    if (type.startsWith("hud:")) com.epic60869.sky2m.features.core.Sky2MHuds.changeScale(type.substring(4), d);
                }
            }
            // Growing an element near an edge must not push it off screen.
            setClamped(x(), y());
        }

        boolean background() {
            Sky2MConfig c = Sky2MConfig.current();
            if (c == null) return true;
            return switch (type) {
                case "rng" -> c.misc.rngHud.background;
                case "commissions" -> c.mining.commissions.background;
                case "pet" -> c.misc.pets.display.background;
                case "dmap" -> c.dungeons.map.background;
                default -> !type.startsWith("hud:") || com.epic60869.sky2m.features.core.Sky2MHuds.placement(type.substring(4)).background;
            };
        }

        /** What to search the settings for to find this HUD's options. */
        String settingsSearch() {
            return switch (type) {
                case "rng" -> "RNG HUD";
                case "commissions" -> "Mining Commissions";
                case "pet" -> "Pets Display";
                case "dmap" -> "Dungeon Map";
                default -> type.startsWith("hud:") ? com.epic60869.sky2m.features.core.Sky2MHuds.settingsSearch(type.substring(4), name()) : name();
            };
        }

        void toggleBackground() {
            Sky2MConfig c = Sky2MConfig.current();
            if (c == null) return;
            switch (type) {
                case "rng" -> c.misc.rngHud.background = !c.misc.rngHud.background;
                case "commissions" -> c.mining.commissions.background = !c.mining.commissions.background;
                case "pet" -> c.misc.pets.display.background = !c.misc.pets.display.background;
                case "dmap" -> c.dungeons.map.background = !c.dungeons.map.background;
                default -> {
                    if (type.startsWith("hud:")) com.epic60869.sky2m.features.core.Sky2MHuds.toggleBackground(type.substring(4));
                }
            }
        }

        private float clamp(float v) { return Math.max(0.5f, Math.min(3.0f, Math.round(v * 10f) / 10f)); }
    }

    @FunctionalInterface
    private interface IntSupplier { int getAsInt(); }
}
