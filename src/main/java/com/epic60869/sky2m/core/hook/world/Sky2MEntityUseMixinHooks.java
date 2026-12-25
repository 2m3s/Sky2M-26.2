package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface Sky2MEntityUseMixinHooks {
    HookSlot<Sky2MEntityUseMixinHooks> SLOT = HookSlot.of(new Sky2MEntityUseMixinHooks() {});

    /** true = a left click with a leap item opens the leap menu instead: the mixin uses the item and cancels the attack. */
    default boolean leftClickLeap() {
        return false;
    }

    default void blockEntityUse(HitResult hitResult, CallbackInfo ci) {}
}
