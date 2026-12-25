package com.epic60869.sky2m.hooks.items;

import com.epic60869.sky2m.core.hook.items.Sky2MDyedItemColorMixinHooks;
import com.epic60869.sky2m.custom.CustomArmorAnimatedDyes;
import com.epic60869.sky2m.custom.CustomConfigManager;
import com.epic60869.sky2m.custom.util.Compat;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;

/** Ported from Skyblocker's DyedItemColorMixin (LGPL-3.0). */
public final class Sky2MDyedItemColorMixinHooksImpl implements Sky2MDyedItemColorMixinHooks {
    @Override
    public int customDyeColor(int originalColor, ItemStack stack) {
        CustomConfigManager.GeneralConfig general = CustomConfigManager.get().general;
        // Asked for every dyed item drawn: with nothing recoloured there is nothing to look up.
        if (general.customAnimatedDyes.isEmpty() && general.customDyeColors.isEmpty()) return originalColor;
        if (Compat.isOnSkyblock()) {
            String itemUuid = Compat.uuid(stack);

            if (general.customAnimatedDyes.containsKey(itemUuid)) {
                return ARGB.opaque(CustomArmorAnimatedDyes.animateColorTransition(general.customAnimatedDyes.get(itemUuid)));
            }

            if (general.customDyeColors.containsKey(itemUuid)) {
                return ARGB.opaque(general.customDyeColors.getInt(itemUuid));
            }
        }

        return originalColor;
    }
}
