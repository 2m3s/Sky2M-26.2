package com.epic60869.sky2m.hooks.sim;

import com.epic60869.sky2m.core.hook.sim.SimDurabilityMixinHooks;
import com.epic60869.sky2m.core.hook.sim.SimFluidMixinHooks;
import com.epic60869.sky2m.core.hook.sim.SimFovMixinHooks;
import com.epic60869.sky2m.core.hook.sim.SimHypixelPacketMixinHooks;

/** Puts the Dungeon Sim mixins' feature code ({@code sim/roomsim/mixin}) into their hook slots. */
public final class SimHookInstaller {
    private SimHookInstaller() {}

    public static void install() {
        SimDurabilityMixinHooks.SLOT.set(new SimDurabilityMixinHooksImpl());
        SimFluidMixinHooks.SLOT.set(new SimFluidMixinHooksImpl());
        SimFovMixinHooks.SLOT.set(new SimFovMixinHooksImpl());
        SimHypixelPacketMixinHooks.SLOT.set(new SimHypixelPacketMixinHooksImpl());
    }
}
