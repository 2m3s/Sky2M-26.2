package com.epic60869.sky2m.features.misc.items;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.FeatureConfigs;
import com.epic60869.sky2m.features.core.BindKeys;
import com.epic60869.sky2m.features.core.Sky2MHuds;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * Inventory HUD: your 27 inventory slots as a HUD, moved and sized in /s2 gui, shown always, while a key is held, or
 * toggled with a key.
 * <p>
 * A dark rounded panel: your character (wearing your armor) on the left, then the inventory as flat slots with thin
 * gaps, and optionally the hotbar a little below it with the held slot outlined in orange. The panel and slots fade
 * with Background Opacity; the items and the character stay solid. Mini draws it all at half size.
 */
public final class InventoryHud {
    private static final int FIRST = 9, ROWS = 3, COLS = 9;
    private static final int PAD = 5, CELL = 18, STEP = 19, GAP = 4, CHARACTER = 38;
    private static boolean toggledOn = true;
    private static boolean keyWasDown;

    private InventoryHud() {}

    private static FeatureConfigs.InventoryHud config() {
        Sky2MConfig config = Sky2MConfig.current();
        return config == null ? null : config.gui.inventoryHud;
    }

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            FeatureConfigs.InventoryHud c = config();
            if (c == null || !c.enabled || c.show != FeatureConfigs.InventoryHud.Show.TOGGLE_KEY) {
                keyWasDown = false;
                return;
            }
            boolean down = BindKeys.down(c.key);
            // Only in game, so typing the key in chat or a sign doesn't flip it.
            if (down && !keyWasDown && mc.gui.screen() == null) toggledOn = !toggledOn;
            keyWasDown = down;
        });
        Sky2MHuds.registerCustom("inventory_hud", "Inventory HUD", () -> {
            FeatureConfigs.InventoryHud c = config();
            return c != null && c.enabled;
        }, new Sky2MHuds.CustomHud() {
            @Override public int width() { return size(config(), true); }
            @Override public int height() { return size(config(), false); }

            @Override
            public boolean visible() {
                FeatureConfigs.InventoryHud c = config();
                Minecraft mc = Minecraft.getInstance();
                if (c == null || mc.player == null) return false;
                if (c.hideInScreens && mc.gui.screen() != null && !(mc.gui.screen() instanceof ChatScreen)) return false;
                if (c.hideWhenEmpty && empty(mc.player.getInventory())) return false;
                return switch (c.show) {
                    case ALWAYS -> true;
                    case TOGGLE_KEY -> toggledOn;
                    case HOLD_KEY -> !(mc.gui.screen() instanceof ChatScreen) && BindKeys.down(c.key);
                };
            }

            @Override
            public void render(GuiGraphicsExtractor graphics, boolean preview) {
                FeatureConfigs.InventoryHud c = config();
                if (c != null) draw(graphics, c);
            }
        }, 4, 60);
    }

    private static boolean empty(Inventory inventory) {
        for (int i = FIRST; i < FIRST + ROWS * COLS; i++) if (!inventory.getItem(i).isEmpty()) return false;
        return true;
    }

    private static int gridLeft(FeatureConfigs.InventoryHud c) {
        return PAD + (c.showCharacter ? CHARACTER + GAP : 0);
    }

    private static int hotbarY() {
        return PAD + ROWS * STEP - 1 + GAP;
    }

    /** The full-size panel; Mini halves it. */
    private static int fullSize(FeatureConfigs.InventoryHud c, boolean width) {
        if (width) return gridLeft(c) + COLS * STEP - 1 + PAD;
        return PAD + ROWS * STEP - 1 + (c.showHotbar ? GAP + CELL : 0) + PAD;
    }

    private static int size(FeatureConfigs.InventoryHud c, boolean width) {
        if (c == null) c = new FeatureConfigs.InventoryHud();
        int full = fullSize(c, width);
        return c.mini ? (full + 1) / 2 : full;
    }

    /** {@code rgb} at {@code alpha} (0 to 255). */
    private static int argb(int alpha, int rgb) {
        return Math.max(0, Math.min(255, alpha)) << 24 | rgb;
    }

    private static void draw(GuiGraphicsExtractor graphics, FeatureConfigs.InventoryHud c) {
        graphics.pose().pushMatrix();
        if (c.mini) graphics.pose().scale(0.5f, 0.5f);
        int w = fullSize(c, true), h = fullSize(c, false);
        float opacity = Math.max(0, Math.min(1, c.opacity));
        int alpha = Math.round(opacity * 255);
        boolean back = c.background != FeatureConfigs.InventoryHud.Background.NONE && alpha > 0;
        if (back) panel(graphics, w, h, argb(alpha, 0x0B1113), argb(Math.round(alpha * 1.15f), 0x26302F));
        Minecraft mc = Minecraft.getInstance();
        int gx = gridLeft(c), hy = hotbarY();
        if (back && c.background == FeatureConfigs.InventoryHud.Background.SLOTS) {
            int slot = argb(Math.round(alpha * 0.9f), 0x18221F);
            for (int row = 0; row < ROWS; row++) for (int col = 0; col < COLS; col++) slot(graphics, gx + col * STEP, PAD + row * STEP, slot);
            if (c.showHotbar) for (int col = 0; col < COLS; col++) slot(graphics, gx + col * STEP, hy, slot);
        }
        int selected = mc.player == null ? -1 : mc.player.getInventory().getSelectedSlot();
        if (c.showHotbar && selected >= 0 && selected < COLS) {
            // The held slot: a tint that fades with the background, and an outline that always shows.
            int sx = gx + selected * STEP;
            graphics.fill(sx + 1, hy + 1, sx + CELL - 1, hy + CELL - 1, argb(Math.round(0x55 * opacity), 0xB0643A));
            graphics.outline(sx, hy, CELL, CELL, 0xFFC0703A);
        }
        if (mc.player != null) {
            Inventory inventory = mc.player.getInventory();
            float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            for (int row = 0; row < ROWS; row++) {
                for (int col = 0; col < COLS; col++) {
                    item(graphics, c, mc, inventory.getItem(FIRST + row * COLS + col), gx + col * STEP + 1, PAD + row * STEP + 1, partial);
                }
            }
            if (c.showHotbar) for (int col = 0; col < COLS; col++) item(graphics, c, mc, inventory.getItem(col), gx + col * STEP + 1, hy + 1, partial);
            if (c.showCharacter) character(graphics, mc, PAD, PAD, CHARACTER, h - PAD * 2);
        }
        graphics.pose().popMatrix();
    }

    /** The panel: corners cut by two pixels, a thin lighter outline and the dark middle. Nothing overlaps, so it fades evenly. */
    private static void panel(GuiGraphicsExtractor graphics, int w, int h, int base, int edge) {
        graphics.fill(2, 0, w - 2, 1, edge);
        graphics.fill(2, h - 1, w - 2, h, edge);
        graphics.fill(0, 2, 1, h - 2, edge);
        graphics.fill(w - 1, 2, w, h - 2, edge);
        graphics.fill(1, 1, 2, 2, edge);
        graphics.fill(w - 2, 1, w - 1, 2, edge);
        graphics.fill(1, h - 2, 2, h - 1, edge);
        graphics.fill(w - 2, h - 2, w - 1, h - 1, edge);
        graphics.fill(2, 1, w - 2, h - 1, base);
        graphics.fill(1, 2, 2, h - 2, base);
        graphics.fill(w - 2, 2, w - 1, h - 2, base);
    }

    /** A flat slot with its corner pixels left out, so it reads as slightly rounded. */
    private static void slot(GuiGraphicsExtractor graphics, int x, int y, int colour) {
        graphics.fill(x + 1, y, x + CELL - 1, y + CELL, colour);
        graphics.fill(x, y + 1, x + 1, y + CELL - 1, colour);
        graphics.fill(x + CELL - 1, y + 1, x + CELL, y + CELL - 1, colour);
    }

    private static void item(GuiGraphicsExtractor graphics, FeatureConfigs.InventoryHud c, Minecraft mc, ItemStack stack, int x, int y, float partial) {
        if (stack.isEmpty()) return;
        if (c.rarityBackground) Sky2MItemBackgrounds.drawRarity(graphics, stack, x, y);
        bounce(graphics, stack, x, y, c.animation ? stack.getPopTime() - partial : 0);
        if (c.showCounts) graphics.itemDecorations(mc.font, stack, x, y);
    }

    /** The hotbar's pickup bounce: squashed and stretched from the bottom middle while the pop time runs down. */
    private static void bounce(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, float pop) {
        if (pop <= 0) {
            graphics.item(stack, x, y);
            return;
        }
        float scale = 1 + pop / 5;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x + 8, y + 12);
        graphics.pose().scale(1 / scale, (scale + 1) / 2);
        graphics.pose().translate(-(x + 8), -(y + 12));
        graphics.item(stack, x, y);
        graphics.pose().popMatrix();
    }

    /**
     * Your character, as in the inventory screen, facing a little to the side. The model is drawn as its own picture
     * at screen coordinates, so the HUD's position and scale are worked out from the current pose.
     */
    private static void character(GuiGraphicsExtractor graphics, Minecraft mc, int x, int y, int w, int h) {
        org.joml.Vector2f a = graphics.pose().transformPosition(x, y, new org.joml.Vector2f());
        org.joml.Vector2f b = graphics.pose().transformPosition(x + w, y + h, new org.joml.Vector2f());
        int x0 = Math.round(a.x), y0 = Math.round(a.y), x1 = Math.round(b.x), y1 = Math.round(b.y);
        if (x1 - x0 < 4 || y1 - y0 < 4) return;
        int size = Math.max(1, Math.round((y1 - y0) * 0.45f));
        // Looking at a point up and to the right of the middle, so it faces a little to the side.
        float lookX = (x0 + x1) / 2f + (x1 - x0) * 0.9f, lookY = y0 + (y1 - y0) * 0.3f;
        InventoryScreen.extractEntityInInventoryFollowsMouse(graphics, x0, y0, x1, y1, size, 0.0625f, lookX, lookY, mc.player);
    }
}
