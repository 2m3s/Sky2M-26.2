package com.epic60869.sky2m.core.mixin;

import com.epic60869.sky2m.core.module.ModuleTracker;
import net.fabricmc.fabric.impl.client.keymapping.KeyMappingRegistryImpl;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fabric only takes key mappings before the game's options exist. A reloaded module registers its mappings again
 * after that, so they go straight into the options (keeping the keys the player bound) instead of failing.
 */
@Mixin(value = KeyMappingRegistryImpl.class, remap = false)
public abstract class KeyMappingRegistryMixin {
    @Inject(method = "registerKeyMapping", at = @At("HEAD"), cancellable = true)
    private static void sky2m$late(KeyMapping mapping, CallbackInfoReturnable<KeyMapping> cir) {
        ModuleTracker.onKeyMapping(mapping);
        Minecraft mc = Minecraft.getInstance();
        if (mc != null && mc.options != null) cir.setReturnValue(ModuleTracker.registerLate(mapping));
    }
}
