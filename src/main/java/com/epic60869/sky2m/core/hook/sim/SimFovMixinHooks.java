package com.epic60869.sky2m.core.hook.sim;

import com.epic60869.sky2m.core.hook.HookSlot;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public interface SimFovMixinHooks {
    HookSlot<SimFovMixinHooks> SLOT = HookSlot.of(new SimFovMixinHooks() {});

    /** No movement FOV change while a sim runs (returns 1). */
    default void flatFovInTheSim(CallbackInfoReturnable<Float> cir) {}
}
