package com.epic60869.sky2m.core.hook.items;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.core.component.DataComponentType;

/** Custom armour trims, helmet textures, glint and item models (Sky2MDataComponentHolderMixin). */
public interface Sky2MDataComponentHolderMixinHooks {
    HookSlot<Sky2MDataComponentHolderMixinHooks> SLOT = HookSlot.of(new Sky2MDataComponentHolderMixinHooks() {});

    /** {@code self} is the component holder; only TRIM, PROFILE, ENCHANTMENT_GLINT_OVERRIDE and ITEM_MODEL reach this. */
    default <T> T customComponents(Object self, T original, DataComponentType<? extends T> type) {
        return original;
    }
}
