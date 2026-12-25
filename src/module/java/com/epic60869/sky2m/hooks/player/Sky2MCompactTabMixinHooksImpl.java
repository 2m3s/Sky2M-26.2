package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MCompactTabMixinHooks;
import com.epic60869.sky2m.features.qol.CompactTabList;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class Sky2MCompactTabMixinHooksImpl implements Sky2MCompactTabMixinHooks {
    @Override
    public void compact(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (!CompactTabList.enabled()) return;
        CompactTabList.renderHeld(graphics);
        ci.cancel();
    }
}
