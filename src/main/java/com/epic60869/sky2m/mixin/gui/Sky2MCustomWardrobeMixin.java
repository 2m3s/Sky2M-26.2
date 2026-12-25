package com.epic60869.sky2m.mixin.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MCustomWardrobeMixinHooks;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Draws Sky2M's Custom Wardrobe instead of the Wardrobe chest and handles its clicks, and the regular Wardrobe's toggle button. */
@Mixin(AbstractContainerScreen.class)
public abstract class Sky2MCustomWardrobeMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void sky2m$renderWardrobe(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Sky2MCustomWardrobeMixinHooks.SLOT.get().render((AbstractContainerScreen<?>) (Object) this, graphics, mouseX, mouseY, ci);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void sky2m$clickWardrobe(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        Sky2MCustomWardrobeMixinHooks.SLOT.get().mouseClicked((AbstractContainerScreen<?>) (Object) this, event, cir);
    }

    /** No slot is under the mouse in the custom wardrobe, so releases and drags do nothing either. */
    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void sky2m$releaseWardrobe(MouseButtonEvent event, CallbackInfoReturnable<Boolean> cir) {
        Sky2MCustomWardrobeMixinHooks.SLOT.get().mouseReleased((AbstractContainerScreen<?>) (Object) this, cir);
    }
}
