package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

public interface Sky2MSlotBackgroundMixinHooks {
    HookSlot<Sky2MSlotBackgroundMixinHooks> SLOT = HookSlot.of(new Sky2MSlotBackgroundMixinHooks() {});

    /** A menu's contents start drawing. */
    default void beginContainer(AbstractContainerScreen<?> screen) {}

    /** Before a slot's item is drawn. */
    default void slotBackground(GuiGraphicsExtractor graphics, Slot slot) {}

    /** After a slot's item is drawn. */
    default void slotForeground(GuiGraphicsExtractor graphics, Slot slot) {}

    /** A menu's contents finished drawing. */
    default void endContainer() {}
}
