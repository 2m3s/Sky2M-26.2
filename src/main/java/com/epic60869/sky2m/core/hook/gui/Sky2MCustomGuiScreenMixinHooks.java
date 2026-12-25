package com.epic60869.sky2m.core.hook.gui;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface Sky2MCustomGuiScreenMixinHooks {
    HookSlot<Sky2MCustomGuiScreenMixinHooks> SLOT = HookSlot.of(new Sky2MCustomGuiScreenMixinHooks() {});

    /** Draws the screen's custom gui, first. */
    default void render(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {}

    /** True: the screen has a custom gui, so its own background (the chest texture) isn't drawn. */
    default boolean replacesBackground(Screen screen) {
        return false;
    }

    /** Escape / close: the custom gui may keep the screen open. */
    default void onClose(Screen screen, CallbackInfo ci) {}
}
