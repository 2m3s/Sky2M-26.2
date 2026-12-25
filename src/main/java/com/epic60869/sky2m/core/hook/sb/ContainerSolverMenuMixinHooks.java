package com.epic60869.sky2m.core.hook.sb;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;

public interface ContainerSolverMenuMixinHooks {
    HookSlot<ContainerSolverMenuMixinHooks> SLOT = HookSlot.of(new ContainerSolverMenuMixinHooks() {});

    /** After {@code setItem} put a stack in {@code slot}. */
    default void onSetItem(AbstractContainerMenu menu, int slot) {}

    /** After {@code initializeContents} filled the whole menu. */
    default void onInitializeContents(AbstractContainerMenu menu) {}
}
