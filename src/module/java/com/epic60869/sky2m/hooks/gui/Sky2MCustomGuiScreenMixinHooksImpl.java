package com.epic60869.sky2m.hooks.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MCustomGuiScreenMixinHooks;
import com.epic60869.sky2m.features.misc.storage.CustomGui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class Sky2MCustomGuiScreenMixinHooksImpl implements Sky2MCustomGuiScreenMixinHooks {
    @Override
    public void render(Screen screen, GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        CustomGui gui = CustomGui.get(screen);
        if (gui != null) gui.render(graphics, a, mouseX, mouseY);
    }

    @Override
    public boolean replacesBackground(Screen screen) {
        return CustomGui.get(screen) != null;
    }

    @Override
    public void onClose(Screen screen, CallbackInfo ci) {
        CustomGui gui = CustomGui.get(screen);
        if (gui != null && !gui.onVoluntaryExit()) ci.cancel();
    }
}
