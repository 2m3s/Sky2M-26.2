package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MDropMixinHooks;
import com.epic60869.sky2m.features.misc.items.SlotLocking;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class Sky2MDropMixinHooksImpl implements Sky2MDropMixinHooks {
    @Override
    public void lockedDrop(CallbackInfoReturnable<Boolean> cir) {
        if (SlotLocking.blockDrop()) cir.setReturnValue(false);
    }
}
