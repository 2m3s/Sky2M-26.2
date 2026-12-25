package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public interface Sky2MDropMixinHooks {
    HookSlot<Sky2MDropMixinHooks> SLOT = HookSlot.of(new Sky2MDropMixinHooks() {});

    default void lockedDrop(CallbackInfoReturnable<Boolean> cir) {}
}
