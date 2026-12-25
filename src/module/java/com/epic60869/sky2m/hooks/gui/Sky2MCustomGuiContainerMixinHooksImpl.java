package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.CustomGuiHolder;
import com.epic60869.sky2m.core.hook.gui.RememberingSlot;
import com.epic60869.sky2m.core.hook.gui.Sky2MCustomGuiContainerMixinHooks;
import com.epic60869.sky2m.features.misc.storage.CustomGui;
import com.epic60869.sky2m.features.misc.storage.StorageOverlay;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Sky2MCustomGuiContainerMixinHooksImpl implements Sky2MCustomGuiContainerMixinHooks {
    @Override
    public void fixSize(AbstractContainerScreen<?> screen, int imageWidth, int imageHeight) {
        CustomGui override = CustomGui.get(screen);
        int width = override != null ? override.getBounds().getFirst().width() : imageWidth;
        int height = override != null ? override.getBounds().getFirst().height() : imageHeight;
        ((CustomGuiHolder) screen).sky2m$setPos((screen.width - width) / 2, (screen.height - height) / 2);
    }

    @Override
    public void onInit(AbstractContainerScreen<?> screen) {
        CustomGui override = CustomGui.get(screen);
        if (override != null) override.onInit();
    }

    @Override
    public void aroundSlotRender(AbstractContainerScreen<?> instance, GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, Operation<Void> original) {
        CustomGui override = CustomGui.get(instance);
        if (override != null) override.beforeSlotRender(graphics, slot);
        original.call(instance, graphics, slot, mouseX, mouseY);
        if (override != null) override.afterSlotRender(graphics, slot);
    }

    @Override
    public boolean showLabels(AbstractContainerScreen<?> screen) {
        return CustomGui.get(screen) == null;
    }

    @Override
    public void isClickOutsideBounds(AbstractContainerScreen<?> screen, double mx, double my, CallbackInfoReturnable<Boolean> cir) {
        CustomGui override = CustomGui.get(screen);
        if (override != null) cir.setReturnValue(override.isClickOutsideBounds(mx, my));
    }

    @Override
    public void isPointWithinBounds(AbstractContainerScreen<?> screen, int left, int top, int w, int h, double xm, double ym, int leftPos, int topPos, CallbackInfoReturnable<Boolean> cir) {
        CustomGui override = CustomGui.get(screen);
        if (override != null) cir.setReturnValue(override.isPointWithinBounds(left + leftPos, top + topPos, w, h, xm, ym));
    }

    @Override
    public void isPointOverSlot(AbstractContainerScreen<?> screen, Slot slot, double xm, double ym, int leftPos, int topPos, CallbackInfoReturnable<Boolean> cir) {
        CustomGui override = CustomGui.get(screen);
        if (override != null) cir.setReturnValue(override.isPointOverSlot(slot, leftPos, topPos, xm, ym));
    }

    @Override
    public boolean moveSlots(AbstractContainerScreen<?> screen, AbstractContainerMenu menu, boolean hasRememberedSlots) {
        CustomGui override = CustomGui.get(screen);
        if (override != null) {
            for (Slot slot : menu.slots) {
                if (!hasRememberedSlots) ((RememberingSlot) slot).sky2m$rememberCoords();
                override.moveSlot(slot);
            }
            return true;
        }
        if (hasRememberedSlots) {
            for (Slot slot : menu.slots) ((RememberingSlot) slot).sky2m$restoreCoords();
        }
        return false;
    }

    @Override
    public void mouseClicked(AbstractContainerScreen<?> screen, MouseButtonEvent click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        CustomGui override = CustomGui.get(screen);
        if (override != null && override.mouseClick(click, doubled)) cir.setReturnValue(true);
    }

    @Override
    public void mouseReleased(AbstractContainerScreen<?> screen, MouseButtonEvent click, CallbackInfoReturnable<Boolean> cir) {
        CustomGui override = CustomGui.get(screen);
        if (override != null && override.mouseReleased(click)) cir.setReturnValue(true);
    }

    @Override
    public void mouseDragged(AbstractContainerScreen<?> screen, MouseButtonEvent click, double dx, double dy, CallbackInfoReturnable<Boolean> cir) {
        CustomGui override = CustomGui.get(screen);
        if (override != null && override.mouseDragged(click, dx, dy)) cir.setReturnValue(true);
    }

    @Override
    public void mouseScrolled(AbstractContainerScreen<?> screen, double mouseX, double mouseY, double h, double v, CallbackInfoReturnable<Boolean> cir) {
        CustomGui override = CustomGui.get(screen);
        if (override != null && override.mouseScrolled(mouseX, mouseY, h, v)) cir.setReturnValue(true);
    }

    @Override
    public void keyPressed(AbstractContainerScreen<?> screen, KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        CustomGui override = CustomGui.get(screen);
        if (override != null && override.keyPressed(event)) cir.setReturnValue(true);
    }

    @Override
    public void slotClicked(Slot slot) {
        if (slot != null) StorageOverlay.onSlotClick(slot);
    }
}
