package com.epic60869.sky2m.hooks.sim;

import com.epic60869.sky2m.core.hook.sim.SimFluidMixinHooks;
import com.epic60869.sky2m.sim.roomsim.SimState;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public final class SimFluidMixinHooksImpl implements SimFluidMixinHooks {
    @Override
    public void noFlowInSim(CallbackInfo ci) {
        if (SimState.isActive()) {
            ci.cancel();
        }
    }
}
