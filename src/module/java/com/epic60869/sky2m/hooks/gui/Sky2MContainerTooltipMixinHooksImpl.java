package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MContainerTooltipMixinHooks;
import com.epic60869.sky2m.features.misc.tools.Sky2MDateCalculator;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class Sky2MContainerTooltipMixinHooksImpl implements Sky2MContainerTooltipMixinHooks {
    @Override
    public List<Component> tooltip(List<Component> lines, ItemStack stack) {
        try {
            return Sky2MDateCalculator.addDates(stack, lines);
        } catch (Throwable t) {
            return lines;
        }
    }
}
