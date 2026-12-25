package com.epic60869.sky2m.hooks.items;

import com.epic60869.sky2m.core.hook.items.Sky2MHeldItemTextureMixinHooks;
import com.epic60869.sky2m.features.helditem.HeldItemTextures;
import net.minecraft.world.item.ItemStack;

public final class Sky2MHeldItemTextureMixinHooksImpl implements Sky2MHeldItemTextureMixinHooks {
    @Override
    public ItemStack replaceItemTexture(ItemStack stack) {
        try {
            return HeldItemTextures.renderStack(stack);
        } catch (Throwable e) {
            return stack;
        }
    }
}
