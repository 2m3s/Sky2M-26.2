package com.epic60869.sky2m.mixin.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MLeapMenuMixinHooks;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Draws Sky2M's leap menu instead of the Spirit Leap chest and handles its clicks. */
@Mixin(AbstractContainerScreen.class)
public abstract class Sky2MLeapMenuMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void sky2m$renderLeapMenu(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Sky2MLeapMenuMixinHooks.SLOT.get().render((AbstractContainerScreen<?>) (Object) this, graphics, mouseX, mouseY, ci);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void sky2m$clickLeapMenu(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        Sky2MLeapMenuMixinHooks.SLOT.get().mouseClicked((AbstractContainerScreen<?>) (Object) this, event, cir);
    }
}
