package com.epic60869.sky2m.hooks.sim;

import com.epic60869.sky2m.core.hook.sim.SimFovMixinHooks;
import com.epic60869.sky2m.sim.roomsim.SimState;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class SimFovMixinHooksImpl implements SimFovMixinHooks {
    @Override
    public void flatFovInTheSim(CallbackInfoReturnable<Float> cir) {
        if (SimState.isActive()) {
            cir.setReturnValue(1.0f);
        }
    }
}
