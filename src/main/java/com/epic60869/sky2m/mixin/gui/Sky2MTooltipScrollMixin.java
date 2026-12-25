package com.epic60869.sky2m.mixin.gui;

import com.epic60869.sky2m.core.hook.gui.Sky2MTooltipScrollMixinHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Mouse wheel over a screen. Misc > Tooltip Scroll: the wheel pans a visible tooltip (ScrollableTooltips decides
 * whether before or after the screen). The storage overlay gets the wheel directly, ahead of other mods' scroll
 * hooks: an item list panel under it (SkyBlock Item List) would otherwise cancel the scroll.
 */
@Mixin(MouseHandler.class)
public class Sky2MTooltipScrollMixin {
    @WrapOperation(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;mouseScrolled(DDDD)Z"))
    private boolean sky2m$scrollTooltip(Screen screen, double mouseX, double mouseY, double horizontal, double vertical, Operation<Boolean> original) {
        return Sky2MTooltipScrollMixinHooks.SLOT.get().mouseScrolled(screen, mouseX, mouseY, horizontal, vertical, original);
    }
}
