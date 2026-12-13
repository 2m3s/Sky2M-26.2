package com.epic60869.sky2m.features.economy;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.custom.util.Compat;
import com.epic60869.sky2m.mixin.gui.Sky2MContainerScreenAccessor;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Path;

/**
 * Misc > Economy: entry point and shared helpers. The features themselves are {@link ValueBreakdown},
 * {@link BazaarExtras}, {@link TradeValue}, {@link Bits} and {@link ReforgeAnvil}.
 */
public final class Economy {
    /** Opens the Value Breakdown window for the hovered item. */
    public static KeyMapping VALUE_BREAKDOWN;
    /** Opens the Price History Graph for the hovered item (unbound by default). */
    public static KeyMapping PRICE_GRAPH;

    private Economy() {}

    public static void init(Path configDir) {
        VALUE_BREAKDOWN = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.sky2m.value_breakdown", InputConstants.Type.KEYSYM, InputConstants.KEY_J,
            com.epic60869.sky2m.input.Sky2MKeyMappings.CATEGORY));
        PRICE_GRAPH = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.sky2m.price_graph", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(),
            com.epic60869.sky2m.input.Sky2MKeyMappings.CATEGORY));

        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            EconomyConfig c = config();
            if (c == null || !Compat.isOnSkyblock()) return;
            ValueBreakdown.tooltip(stack, lines);
            BazaarExtras.tooltip(stack, lines);
            Bits.tooltip(stack, lines);
            ReforgeAnvil.tooltip(stack, lines);
        });

        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (!(screen instanceof AbstractContainerScreen<?> container)) return;
            ScreenEvents.afterExtract(screen).register((s, g, mouseX, mouseY, delta) -> ValueBreakdown.renderPanel(g, container));
            ScreenKeyboardEvents.allowKeyPress(screen).register((s, event) -> {
                EconomyConfig c = config();
                if (PRICE_GRAPH != null && PRICE_GRAPH.matches(event) && Compat.isOnSkyblock()) {
                    Slot over = ((Sky2MContainerScreenAccessor) container).sky2m$getHoveredSlot();
                    String id = over == null || !over.hasItem() ? "" : com.epic60869.sky2m.price.Sky2MPriceTooltip.marketId(over.getItem());
                    if (id.isEmpty()) return true;
                    com.epic60869.sky2m.price.Sky2MRecipeCommand.openPriceGraph(id);
                    return false;
                }
                if (c == null || !ValueBreakdown.priceTooltip().breakdownScreen || VALUE_BREAKDOWN == null || !VALUE_BREAKDOWN.matches(event)) return true;
                Slot hovered = ((Sky2MContainerScreenAccessor) container).sky2m$getHoveredSlot();
                if (hovered == null || !hovered.hasItem() || !Compat.isOnSkyblock()) return true;
                client.gui.setScreen(new ValueBreakdownScreen(container, hovered.getItem()));
                return false;
            });
        });

        BazaarExtras.init(configDir);
        TradeValue.init();
        Bits.init();
        ReforgeAnvil.init();
    }

    static EconomyConfig config() {
        Sky2MConfig c = Sky2MConfig.current();
        return c == null ? null : c.inventory.economy;
    }

    static String screenTitle(net.minecraft.client.gui.screens.Screen screen) {
        String title = ChatFormatting.stripFormatting(screen.getTitle().getString());
        return title == null ? "" : title.trim();
    }

    static boolean shiftDown() {
        var window = Minecraft.getInstance().getWindow();
        if (window == null) return false;
        long handle = window.handle();
        return GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
            || GLFW.glfwGetKey(handle, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS;
    }

    static void message(net.minecraft.network.chat.Component text) {
        var player = Minecraft.getInstance().player;
        if (player != null) player.sendSystemMessage(Compat.PREFIX.get().append(text));
    }
}
