package com.epic60869.sky2m.features.qol;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.epic60869.sky2m.features.core.Sky2MHuds;
import com.epic60869.sky2m.features.core.Sky2MLocation;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Movable Action Bar (GUI > Custom Stats): the whole action bar as a HUD you move in /s2 gui, instead of above the
 * hotbar. It shows the action bar as it is drawn, so other features that change it (hidden skill XP and so on) still
 * apply. Replaces the split health/defense/mana HUDs.
 */
public final class MovableActionBar {
    private static final String ID = "movable_action_bar";
    /** How long a message stays up, like vanilla's 3 seconds (Hypixel sends a new one about every second). */
    private static final long SHOW_MS = 3_000;

    private static Component last = Component.empty();
    private static long lastAt;

    private MovableActionBar() {}

    static boolean on() {
        Sky2MConfig c = Sky2MConfig.current();
        return c != null && c.gui.statusBars.movableActionBar && Sky2MLocation.onSkyblock();
    }

    public static void init() {
        // GAME runs after every MODIFY_GAME listener, so this is the action bar other features already changed.
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (overlay) seen(message, System.currentTimeMillis());
        });
        HudElementRegistry.replaceElement(VanillaHudElements.OVERLAY_MESSAGE, vanilla -> (graphics, delta) -> {
            if (!on()) vanilla.extractRenderState(graphics, delta);
        });
        Sky2MHuds.setting(ID, () -> {
            Sky2MConfig c = Sky2MConfig.current();
            return c != null && c.gui.statusBars.movableActionBar;
        });
        Sky2MHuds.setSettingsSearch(ID, "Movable Action Bar");
        Sky2MHuds.register(ID, "Action Bar", MovableActionBar::on, () -> lines(System.currentTimeMillis()),
            List.of(Component.literal("§c1,250/1,250❤     §a640❈ Defense     §b800/800✎ Mana")), 20, 200);
    }

    /** Remembers an action bar message. Public for the game tests. */
    public static void seen(Component message, long now) {
        last = message;
        lastAt = now;
    }

    /** What the HUD shows at {@code now}: the last message for 3 seconds, else nothing. Public for the game tests. */
    public static List<Component> lines(long now) {
        if (now - lastAt > SHOW_MS || last.getString().isBlank()) return List.of();
        return List.of(last);
    }
}
