package com.epic60869.sky2m.core.hook.items;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

/** Rarity backgrounds under items in inventory screens (Sky2MItemDrawBackgroundMixin). */
public interface Sky2MItemDrawBackgroundMixinHooks {
    HookSlot<Sky2MItemDrawBackgroundMixinHooks> SLOT = HookSlot.of(new Sky2MItemDrawBackgroundMixinHooks() {});

    default void drawRarityBackground(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {}
}
