package com.epic60869.sky2m.mixin.items;

import com.epic60869.sky2m.core.hook.items.Sky2MItemStackMixinHooks;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Custom item names, as in Skyblocker's ItemStackMixin (LGPL-3.0). */
@Mixin(ItemStack.class)
public abstract class Sky2MItemStackMixin {
    @ModifyReturnValue(method = "getHoverName", at = @At("RETURN"))
    private Component sky2m$customItemNames(Component original) {
        return Sky2MItemStackMixinHooks.SLOT.get().customItemNames((ItemStack) (Object) this, original);
    }
}
