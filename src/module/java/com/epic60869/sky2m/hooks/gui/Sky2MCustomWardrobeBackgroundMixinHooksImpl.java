package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MCustomWardrobeBackgroundMixinHooks;
import com.epic60869.sky2m.features.misc.items.CustomWardrobe;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;

public final class Sky2MCustomWardrobeBackgroundMixinHooksImpl implements Sky2MCustomWardrobeBackgroundMixinHooks {
    @Override
    public boolean hideBackground(ContainerScreen screen) {
        return CustomWardrobe.isActive(screen);
    }
}
