package com.epic60869.sky2m.core.hook.items;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

/** Storage search highlight around matching items (Sky2MItemHighlightMixin). */
public interface Sky2MItemHighlightMixinHooks {
    HookSlot<Sky2MItemHighlightMixinHooks> SLOT = HookSlot.of(new Sky2MItemHighlightMixinHooks() {});

    default void drawHighlight(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {}
}
