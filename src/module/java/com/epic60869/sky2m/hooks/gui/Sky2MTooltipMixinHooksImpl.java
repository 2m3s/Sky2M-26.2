package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MTooltipMixinHooks;
import com.epic60869.sky2m.features.misc.system.ScrollableTooltips;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;

import java.util.List;

public final class Sky2MTooltipMixinHooksImpl implements Sky2MTooltipMixinHooks {
    @Override
    public ClientTooltipPositioner positioner(List<ClientTooltipComponent> lines, int x, int y, ClientTooltipPositioner positioner) {
        try {
            return ScrollableTooltips.decorate(lines, x, y, positioner);
        } catch (Throwable t) {
            System.err.println("[Sky2M] Tooltip scroll failed: " + t);
            return positioner;
        }
    }
}
