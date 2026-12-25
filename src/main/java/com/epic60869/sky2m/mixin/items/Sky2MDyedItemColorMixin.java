package com.epic60869.sky2m.mixin.items;

import com.epic60869.sky2m.core.hook.items.Sky2MDyedItemColorMixinHooks;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Ported from Skyblocker's DyedItemColorMixin (LGPL-3.0). */
@Mixin(DyedItemColor.class)
public class Sky2MDyedItemColorMixin {

    @ModifyReturnValue(method = "getOrDefault", at = @At("RETURN"))
    private static int sky2m$customDyeColor(int originalColor, ItemStack stack, int defaultColor) {
        return Sky2MDyedItemColorMixinHooks.SLOT.get().customDyeColor(originalColor, stack);
    }
}
