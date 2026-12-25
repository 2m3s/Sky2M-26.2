package com.epic60869.sky2m.mixin.items;

import com.epic60869.sky2m.core.hook.items.Sky2MDataComponentHolderMixinHooks;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Ported from Skyblocker's DataComponentHolderMixin (LGPL-3.0). */
@Mixin(DataComponentHolder.class)
public interface Sky2MDataComponentHolderMixin {

    @ModifyReturnValue(method = "get", at = @At("RETURN"))
    private <T> T sky2m$customComponents(T original, DataComponentType<? extends T> dataComponentType) {
        // Check the type before reading the UUID: the UUID lookup itself reads CUSTOM_DATA through this method.
        if (dataComponentType != DataComponents.TRIM && dataComponentType != DataComponents.PROFILE
                && dataComponentType != DataComponents.ENCHANTMENT_GLINT_OVERRIDE && dataComponentType != DataComponents.ITEM_MODEL) {
            return original;
        }
        return Sky2MDataComponentHolderMixinHooks.SLOT.get().customComponents(this, original, dataComponentType);
    }
}
