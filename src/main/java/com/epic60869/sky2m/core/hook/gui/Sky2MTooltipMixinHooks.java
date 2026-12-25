package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;

import java.util.List;

public interface Sky2MTooltipMixinHooks {
    HookSlot<Sky2MTooltipMixinHooks> SLOT = HookSlot.of(new Sky2MTooltipMixinHooks() {});

    /** The positioner a tooltip is placed with. */
    default ClientTooltipPositioner positioner(List<ClientTooltipComponent> lines, int x, int y, ClientTooltipPositioner positioner) {
        return positioner;
    }
}
