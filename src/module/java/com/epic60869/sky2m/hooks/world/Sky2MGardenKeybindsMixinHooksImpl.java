package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MGardenKeybindsMixinHooks;
import com.epic60869.sky2m.features.garden.GardenKeybinds;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Garden > Custom Keybinds and Swap Use Key: remapped key mappings report the custom key's state ({@link GardenKeybinds},
 * {@link com.epic60869.sky2m.features.misc.system.SwapUseKey}).
 */
public final class Sky2MGardenKeybindsMixinHooksImpl implements Sky2MGardenKeybindsMixinHooks {
    @Override
    public void isDown(KeyMapping self, CallbackInfoReturnable<Boolean> cir) {
        if (GardenKeybinds.overrides(self)) cir.setReturnValue(GardenKeybinds.isDown(self));
        else if (com.epic60869.sky2m.features.misc.system.SwapUseKey.overrides(self)) cir.setReturnValue(com.epic60869.sky2m.features.misc.system.SwapUseKey.isDown(self));
    }

    @Override
    public void consumeClick(KeyMapping self, CallbackInfoReturnable<Boolean> cir) {
        if (GardenKeybinds.overrides(self)) cir.setReturnValue(GardenKeybinds.consumeClick(self));
        else if (com.epic60869.sky2m.features.misc.system.SwapUseKey.overrides(self)) cir.setReturnValue(com.epic60869.sky2m.features.misc.system.SwapUseKey.consumeClick(self));
    }
}
