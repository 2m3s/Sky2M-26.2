package com.epic60869.sky2m.core.hook.items;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.world.item.ItemStack;

/** Custom and animated dye colours (Sky2MDyedItemColorMixin). */
public interface Sky2MDyedItemColorMixinHooks {
    HookSlot<Sky2MDyedItemColorMixinHooks> SLOT = HookSlot.of(new Sky2MDyedItemColorMixinHooks() {});

    default int customDyeColor(int originalColor, ItemStack stack) {
        return originalColor;
    }
}
