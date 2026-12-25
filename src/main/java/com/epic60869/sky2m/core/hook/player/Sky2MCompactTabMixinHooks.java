package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface Sky2MCompactTabMixinHooks {
    HookSlot<Sky2MCompactTabMixinHooks> SLOT = HookSlot.of(new Sky2MCompactTabMixinHooks() {});

    default void compact(GuiGraphicsExtractor graphics, CallbackInfo ci) {}
}
