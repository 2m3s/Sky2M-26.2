package com.epic60869.sky2m.core.hook.sb;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface ContainerSolverScreenMixinHooks {
    HookSlot<ContainerSolverScreenMixinHooks> SLOT = HookSlot.of(new ContainerSolverScreenMixinHooks() {});

    /** Right after the slots are drawn (the pose is translated to the container). */
    default void drawSolverHighlights(GuiGraphicsExtractor graphics, AbstractContainerScreen<?> screen) {}

    /** Before a slot click is handled; cancelling {@code ci} drops the click. */
    default void onSlotClicked(AbstractContainerScreen<?> screen, Slot slot, int slotId, int button, ContainerInput input, CallbackInfo ci) {}

    /** The stack a slot shows (drawn item, decorations and tooltip). */
    default ItemStack displayStack(AbstractContainerScreen<?> screen, Slot slot, ItemStack stack) {
        return stack;
    }
}
