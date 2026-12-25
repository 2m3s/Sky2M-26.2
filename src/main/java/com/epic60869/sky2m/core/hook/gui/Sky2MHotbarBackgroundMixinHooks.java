package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public interface Sky2MHotbarBackgroundMixinHooks {
    HookSlot<Sky2MHotbarBackgroundMixinHooks> SLOT = HookSlot.of(new Sky2MHotbarBackgroundMixinHooks() {});

    /** Before a hotbar item is drawn. */
    default void drawItemBackground(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {}
}
