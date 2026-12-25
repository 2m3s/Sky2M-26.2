package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MLeapMenuMixinHooks;
import com.epic60869.sky2m.features.dungeons.LeapMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Sky2MLeapMenuMixinHooksImpl implements Sky2MLeapMenuMixinHooks {
    @Override
    public void render(AbstractContainerScreen<?> screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (!LeapMenu.isActive(screen)) return;
        LeapMenu.render(graphics, mouseX, mouseY);
        ci.cancel();
    }

    @Override
    public void mouseClicked(AbstractContainerScreen<?> screen, MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        if (!LeapMenu.isActive(screen)) return;
        LeapMenu.click(screen, event.x(), event.y());
        cir.setReturnValue(true);
    }
}
