package com.epic60869.sky2m.core.hook.items;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.world.item.ItemStack;

/** Items drawn with their vanilla texture (Sky2MHeldItemTextureMixin). */
public interface Sky2MHeldItemTextureMixinHooks {
    HookSlot<Sky2MHeldItemTextureMixinHooks> SLOT = HookSlot.of(new Sky2MHeldItemTextureMixinHooks() {});

    default ItemStack replaceItemTexture(ItemStack stack) {
        return stack;
    }
}
