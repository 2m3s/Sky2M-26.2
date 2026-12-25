// Ported from Firmament (https://github.com/FirmamentMC/Firmament), mixins/customgui/PatchGenericScreen.java.
// SPDX-FileCopyrightText: Linnea Gräf <nea@nea.moe>, Firmament Contributors
// SPDX-License-Identifier: GPL-3.0-or-later
package com.epic60869.sky2m.mixin.gui;

import com.epic60869.sky2m.core.hook.gui.CustomGuiHolder;
import com.epic60869.sky2m.core.hook.gui.Sky2MCustomGuiScreenMixinHooks;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Custom GUIs (the storage overlay): drawn first, the screen's own background skipped, and asked before closing. */
@Mixin(Screen.class)
public abstract class Sky2MCustomGuiScreenMixin implements CustomGuiHolder {
    @Shadow @Final protected Minecraft minecraft;

    @Shadow public abstract boolean isInGameUi();

    @Shadow public abstract void extractTransparentBackground(GuiGraphicsExtractor graphics);

    @Shadow protected abstract void extractPanorama(GuiGraphicsExtractor graphics, float a);

    @Shadow protected abstract void extractBlurredBackground(GuiGraphicsExtractor graphics);

    @Shadow protected abstract void extractMenuBackground(GuiGraphicsExtractor graphics);

    /** The feature module's CustomGui (Object: the core doesn't name module classes). */
    @Unique private Object sky2m$customGui;

    @Override
    public Object sky2m$getCustomGui() {
        return sky2m$customGui;
    }

    @Override
    public void sky2m$setCustomGui(Object gui) {
        this.sky2m$customGui = gui;
    }

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void sky2m$renderCustomGui(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
        if (sky2m$customGui != null) Sky2MCustomGuiScreenMixinHooks.SLOT.get().render((Screen) (Object) this, graphics, mouseX, mouseY, a);
    }

    @WrapWithCondition(method = "extractRenderStateWithTooltipAndSubtitles", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/screens/Screen;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;IIF)V"))
    private boolean sky2m$replaceBackground(Screen instance, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        if (sky2m$customGui != null && Sky2MCustomGuiScreenMixinHooks.SLOT.get().replacesBackground((Screen) (Object) this)) {
            sky2m$extractBackgroundCopy(graphics, a);
            return false;
        }
        return true;
    }

    /** Copy of Screen#extractBackground, so a container's own background (the chest texture) isn't drawn. */
    @Unique
    private void sky2m$extractBackgroundCopy(GuiGraphicsExtractor graphics, float a) {
        if (this.isInGameUi()) {
            this.extractTransparentBackground(graphics);
        } else {
            if (this.minecraft.level == null) this.extractPanorama(graphics, a);
            this.extractBlurredBackground(graphics);
            this.extractMenuBackground(graphics);
        }
        this.minecraft.gui.hud.extractDeferredSubtitles();
    }

    @Inject(method = "onClose", at = @At("HEAD"), cancellable = true)
    private void sky2m$onVoluntaryExit(CallbackInfo ci) {
        if (sky2m$customGui != null) Sky2MCustomGuiScreenMixinHooks.SLOT.get().onClose((Screen) (Object) this, ci);
    }
}
