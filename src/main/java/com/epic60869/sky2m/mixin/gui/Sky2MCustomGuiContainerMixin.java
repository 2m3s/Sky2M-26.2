// Ported from Firmament (https://github.com/FirmamentMC/Firmament), mixins/customgui/PatchHandledScreen.java, plus the
// input hooks Firmament adds with its HandledScreenRiser.
// SPDX-FileCopyrightText: Linnea Gräf <nea@nea.moe>, Firmament Contributors
// SPDX-License-Identifier: GPL-3.0-or-later
package com.epic60869.sky2m.mixin.gui;

import com.epic60869.sky2m.core.hook.gui.CustomGuiHolder;
import com.epic60869.sky2m.core.hook.gui.Sky2MCustomGuiContainerMixinHooks;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class Sky2MCustomGuiContainerMixin<T extends AbstractContainerMenu> implements CustomGuiHolder {
    @Shadow @Final protected T menu;
    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow @Final protected int imageWidth;
    @Shadow @Final protected int imageHeight;

    @Unique private boolean sky2m$hasRememberedSlots;

    @Unique
    private AbstractContainerScreen<?> sky2m$self() {
        return (AbstractContainerScreen<?>) (Object) this;
    }

    @Override
    public void sky2m$fixSize() {
        Sky2MCustomGuiContainerMixinHooks.SLOT.get().fixSize(sky2m$self(), imageWidth, imageHeight);
    }

    /** Where the storage overlay puts the screen (its slots are placed relative to this). */
    @Override
    public void sky2m$setPos(int x, int y) {
        this.leftPos = x;
        this.topPos = y;
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void sky2m$onInit(CallbackInfo ci) {
        sky2m$fixSize();
        Sky2MCustomGuiContainerMixinHooks.SLOT.get().onInit(sky2m$self());
    }

    @WrapOperation(method = "extractSlots", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractSlot(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/world/inventory/Slot;II)V"))
    private void sky2m$aroundSlotRender(AbstractContainerScreen<?> instance, GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, Operation<Void> original) {
        Sky2MCustomGuiContainerMixinHooks.SLOT.get().aroundSlotRender(instance, graphics, slot, mouseX, mouseY, original);
    }

    @WrapWithCondition(method = "extractContents", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;extractLabels(Lnet/minecraft/client/gui/GuiGraphicsExtractor;II)V"))
    private boolean sky2m$hideLabels(AbstractContainerScreen<T> instance, GuiGraphicsExtractor graphics, int xm, int ym) {
        return Sky2MCustomGuiContainerMixinHooks.SLOT.get().showLabels(sky2m$self());
    }

    @Inject(method = "hasClickedOutside", at = @At("HEAD"), cancellable = true)
    private void sky2m$isClickOutsideBounds(double mx, double my, int xo, int yo, CallbackInfoReturnable<Boolean> cir) {
        Sky2MCustomGuiContainerMixinHooks.SLOT.get().isClickOutsideBounds(sky2m$self(), mx, my, cir);
    }

    @Inject(method = "isHovering(IIIIDD)Z", at = @At("HEAD"), cancellable = true)
    private void sky2m$isPointWithinBounds(int left, int top, int w, int h, double xm, double ym, CallbackInfoReturnable<Boolean> cir) {
        Sky2MCustomGuiContainerMixinHooks.SLOT.get().isPointWithinBounds(sky2m$self(), left, top, w, h, xm, ym, this.leftPos, this.topPos, cir);
    }

    @Inject(method = "isHovering(Lnet/minecraft/world/inventory/Slot;DD)Z", at = @At("HEAD"), cancellable = true)
    private void sky2m$isPointOverSlot(Slot slot, double xm, double ym, CallbackInfoReturnable<Boolean> cir) {
        Sky2MCustomGuiContainerMixinHooks.SLOT.get().isPointOverSlot(sky2m$self(), slot, xm, ym, this.leftPos, this.topPos, cir);
    }

    @Inject(method = "extractContents", at = @At("HEAD"))
    private void sky2m$moveSlots(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
        sky2m$hasRememberedSlots = Sky2MCustomGuiContainerMixinHooks.SLOT.get().moveSlots(sky2m$self(), menu, sky2m$hasRememberedSlots);
    }

    // ---------------------------------------------------------------- input (Firmament adds these with a class riser)

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void sky2m$mouseClicked(MouseButtonEvent click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        Sky2MCustomGuiContainerMixinHooks.SLOT.get().mouseClicked(sky2m$self(), click, doubled, cir);
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void sky2m$mouseReleased(MouseButtonEvent click, CallbackInfoReturnable<Boolean> cir) {
        Sky2MCustomGuiContainerMixinHooks.SLOT.get().mouseReleased(sky2m$self(), click, cir);
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void sky2m$mouseDragged(MouseButtonEvent click, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        Sky2MCustomGuiContainerMixinHooks.SLOT.get().mouseDragged(sky2m$self(), click, dx, dy, cir);
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void sky2m$mouseScrolled(double mouseX, double mouseY, double h, double v, CallbackInfoReturnable<Boolean> cir) {
        Sky2MCustomGuiContainerMixinHooks.SLOT.get().mouseScrolled(sky2m$self(), mouseX, mouseY, h, v, cir);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void sky2m$keyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        Sky2MCustomGuiContainerMixinHooks.SLOT.get().keyPressed(sky2m$self(), event, cir);
    }

    @Inject(method = "slotClicked", at = @At("HEAD"))
    private void sky2m$slotClicked(Slot slot, int slotId, int button, ContainerInput input, CallbackInfo ci) {
        Sky2MCustomGuiContainerMixinHooks.SLOT.get().slotClicked(slot);
    }
}
