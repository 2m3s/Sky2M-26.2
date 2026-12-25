package com.epic60869.sky2m.core.hook.sim;

import com.epic60869.sky2m.core.hook.HookSlot;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface SimFluidMixinHooks {
    HookSlot<SimFluidMixinHooks> SLOT = HookSlot.of(new SimFluidMixinHooks() {});

    /** No flowing water or lava while a sim runs (cancels the fluid tick). */
    default void noFlowInSim(CallbackInfo ci) {}
}
