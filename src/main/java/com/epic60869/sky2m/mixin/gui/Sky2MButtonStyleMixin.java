package com.epic60869.sky2m.mixin.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MButtonStyleMixinHooks;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Plain buttons (Button.builder's) in Sky2M's own screens are drawn as Sky2M's dark button (Sky2MGuiStyle#button),
 * so every Sky2M screen matches /s2. Other screens, and buttons with their own look, keep Minecraft's.
 */
@Mixin(AbstractButton.class)
public abstract class Sky2MButtonStyleMixin {
    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"), cancellable = true)
    private void sky2m$settingsStyle(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        Sky2MButtonStyleMixinHooks.SLOT.get().settingsStyle((AbstractButton) (Object) this, graphics, ci);
    }
}
