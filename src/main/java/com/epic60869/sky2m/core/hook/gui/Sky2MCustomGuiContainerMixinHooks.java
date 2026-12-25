package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public interface Sky2MCustomGuiContainerMixinHooks {
    HookSlot<Sky2MCustomGuiContainerMixinHooks> SLOT = HookSlot.of(new Sky2MCustomGuiContainerMixinHooks() {});

    /** Centres the screen: on its custom gui's first bounds, or (no custom gui) on its own image size. */
    default void fixSize(AbstractContainerScreen<?> screen, int imageWidth, int imageHeight) {
        ((CustomGuiHolder) screen).sky2m$setPos((screen.width - imageWidth) / 2, (screen.height - imageHeight) / 2);
    }

    default void onInit(AbstractContainerScreen<?> screen) {}

    default void aroundSlotRender(AbstractContainerScreen<?> instance, GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, Operation<Void> original) {
        original.call(instance, graphics, slot, mouseX, mouseY);
    }

    /** False: the menu's labels aren't drawn (a custom gui is up). */
    default boolean showLabels(AbstractContainerScreen<?> screen) {
        return true;
    }

    default void isClickOutsideBounds(AbstractContainerScreen<?> screen, double mx, double my, CallbackInfoReturnable<Boolean> cir) {}

    default void isPointWithinBounds(AbstractContainerScreen<?> screen, int left, int top, int w, int h, double xm, double ym, int leftPos, int topPos, CallbackInfoReturnable<Boolean> cir) {}

    default void isPointOverSlot(AbstractContainerScreen<?> screen, Slot slot, double xm, double ym, int leftPos, int topPos, CallbackInfoReturnable<Boolean> cir) {}

    /**
     * Moves the slots where the custom gui wants them, remembering where they were first. Returns whether the slots'
     * coordinates are now remembered; with no custom gui, remembered slots are put back.
     */
    default boolean moveSlots(AbstractContainerScreen<?> screen, AbstractContainerMenu menu, boolean hasRememberedSlots) {
        if (hasRememberedSlots) {
            for (Slot slot : menu.slots) ((RememberingSlot) slot).sky2m$restoreCoords();
        }
        return false;
    }

    default void mouseClicked(AbstractContainerScreen<?> screen, MouseButtonEvent click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {}

    default void mouseReleased(AbstractContainerScreen<?> screen, MouseButtonEvent click, CallbackInfoReturnable<Boolean> cir) {}

    default void mouseDragged(AbstractContainerScreen<?> screen, MouseButtonEvent click, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {}

    default void mouseScrolled(AbstractContainerScreen<?> screen, double mouseX, double mouseY, double h, double v, CallbackInfoReturnable<Boolean> cir) {}

    default void keyPressed(AbstractContainerScreen<?> screen, KeyEvent event, CallbackInfoReturnable<Boolean> cir) {}

    /** A slot was clicked (the storage overlay notes it). */
    default void slotClicked(Slot slot) {}
}
