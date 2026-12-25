package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MCroesusSlotMixinHooks;
import com.epic60869.sky2m.features.dungeons.extras.CroesusOverlay;
import net.minecraft.world.inventory.Slot;

public final class Sky2MCroesusSlotMixinHooksImpl implements Sky2MCroesusSlotMixinHooks {
    @Override
    public boolean hideSlot(Slot slot) {
        return CroesusOverlay.hideSlot(slot);
    }
}
