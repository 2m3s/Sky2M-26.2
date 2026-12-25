package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MHideMenuMixinHooks;
import com.epic60869.sky2m.features.dungeons.CaseOpening;
import com.epic60869.sky2m.features.dungeons.OdinTerminals;
import com.epic60869.sky2m.sb.mixins.accessors.AbstractContainerScreenAccessor;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class Sky2MHideMenuMixinHooksImpl implements Sky2MHideMenuMixinHooks {
    @Override
    public void hideMenu(AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (CaseOpening.hidesMenu(screen)) {
            ci.cancel();
            return;
        }
        if (!OdinTerminals.hidesMenu(screen)) return;
        AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) screen;
        OdinTerminals.renderOwn(graphics, screen, accessor.getX(), accessor.getY());
        ci.cancel();
    }
}
