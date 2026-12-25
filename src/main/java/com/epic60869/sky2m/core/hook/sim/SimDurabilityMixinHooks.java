package com.epic60869.sky2m.core.hook.sim;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public interface SimDurabilityMixinHooks {
    HookSlot<SimDurabilityMixinHooks> SLOT = HookSlot.of(new SimDurabilityMixinHooks() {});

    /** No durability loss for a player while a sim runs (sets the change to 0). */
    default void noWearInSim(ServerPlayer player, CallbackInfoReturnable<Integer> cir) {}
}
