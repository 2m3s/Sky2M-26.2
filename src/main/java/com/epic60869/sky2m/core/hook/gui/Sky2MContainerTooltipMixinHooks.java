package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface Sky2MContainerTooltipMixinHooks {
    HookSlot<Sky2MContainerTooltipMixinHooks> SLOT = HookSlot.of(new Sky2MContainerTooltipMixinHooks() {});

    /** A menu item's tooltip lines. */
    default List<Component> tooltip(List<Component> lines, ItemStack stack) {
        return lines;
    }
}
