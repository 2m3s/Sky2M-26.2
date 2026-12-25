package com.epic60869.sky2m.core.hook.items;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

/** Cooldowns, enchanted book labels and slot labels over an item's slot (Sky2MItemCooldownMixin). */
public interface Sky2MItemCooldownMixinHooks {
    HookSlot<Sky2MItemCooldownMixinHooks> SLOT = HookSlot.of(new Sky2MItemCooldownMixinHooks() {});

    default void drawOverlay(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y) {}
}
