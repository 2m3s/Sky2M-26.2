package com.epic60869.sky2m.core.mixin;

import com.epic60869.sky2m.core.module.ModuleTracker;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Notes every Fabric event listener the feature module adds, so unloading the module can take them all back. */
@Mixin(targets = "net.fabricmc.fabric.impl.base.event.ArrayBackedEvent", remap = false)
public abstract class ArrayBackedEventMixin {
    @Inject(method = "register(Lnet/minecraft/resources/Identifier;Ljava/lang/Object;)V", at = @At("HEAD"))
    private void sky2m$track(Identifier phase, Object listener, CallbackInfo ci) {
        ModuleTracker.onEventRegister(this, listener);
    }
}
