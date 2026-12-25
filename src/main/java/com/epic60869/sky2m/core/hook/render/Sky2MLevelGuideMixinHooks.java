package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.Slot;

/** SkyBlock Level Guide slot highlight (Sky2MLevelGuideMixin). */
public interface Sky2MLevelGuideMixinHooks {
    HookSlot<Sky2MLevelGuideMixinHooks> SLOT = HookSlot.of(new Sky2MLevelGuideMixinHooks() {});

    default void renderSlot(GuiGraphicsExtractor graphics, Slot slot) {}
}
