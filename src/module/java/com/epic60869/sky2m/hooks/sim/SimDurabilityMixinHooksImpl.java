package com.epic60869.sky2m.hooks.sim;

import com.epic60869.sky2m.core.hook.sim.SimDurabilityMixinHooks;
import com.epic60869.sky2m.sim.roomsim.SimState;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class SimDurabilityMixinHooksImpl implements SimDurabilityMixinHooks {
    @Override
    public void noWearInSim(ServerPlayer player, CallbackInfoReturnable<Integer> cir) {
        if (player != null && SimState.isActive()) {
            cir.setReturnValue(0);
        }
    }
}
