package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.world.inventory.Slot;

public interface Sky2MCroesusSlotMixinHooks {
    HookSlot<Sky2MCroesusSlotMixinHooks> SLOT = HookSlot.of(new Sky2MCroesusSlotMixinHooks() {});

    /** True: the slot isn't drawn. */
    default boolean hideSlot(Slot slot) {
        return false;
    }
}
