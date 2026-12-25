package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public interface Sky2MGardenKeybindsMixinHooks {
    HookSlot<Sky2MGardenKeybindsMixinHooks> SLOT = HookSlot.of(new Sky2MGardenKeybindsMixinHooks() {});

    default void isDown(KeyMapping self, CallbackInfoReturnable<Boolean> cir) {}

    default void consumeClick(KeyMapping self, CallbackInfoReturnable<Boolean> cir) {}
}
