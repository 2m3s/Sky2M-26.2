package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MCustomWardrobeMixinHooks;
import com.epic60869.sky2m.features.misc.items.CustomWardrobe;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Sky2MCustomWardrobeMixinHooksImpl implements Sky2MCustomWardrobeMixinHooks {
    @Override
    public void render(AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (!CustomWardrobe.isActive(screen)) return;
        CustomWardrobe.render(screen, graphics, mouseX, mouseY);
        ci.cancel();
    }

    @Override
    public void mouseClicked(AbstractContainerScreen<?> screen, MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (event.button() == 0 && CustomWardrobe.clickToggle(screen, event.x(), event.y())) {
            cir.setReturnValue(true);
            return;
        }
        if (!CustomWardrobe.isActive(screen)) return;
        if (event.button() == 0) CustomWardrobe.click(screen, event.x(), event.y());
        cir.setReturnValue(true);
    }

    @Override
    public void mouseReleased(AbstractContainerScreen<?> screen, CallbackInfoReturnable<Boolean> cir) {
        if (CustomWardrobe.isActive(screen)) cir.setReturnValue(true);
    }
}
