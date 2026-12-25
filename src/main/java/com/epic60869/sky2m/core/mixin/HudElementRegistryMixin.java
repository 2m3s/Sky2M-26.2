package com.epic60869.sky2m.core.mixin;

import com.epic60869.sky2m.core.module.ModuleTracker;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.impl.client.rendering.hud.HudElementRegistryImpl;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Function;

/** Notes the HUD elements the feature module adds or replaces, so unloading it can remove or restore them. */
@Mixin(value = HudElementRegistryImpl.class, remap = false)
public abstract class HudElementRegistryMixin {
    @Inject(method = {"addFirst", "addLast"}, at = @At("HEAD"))
    private static void sky2m$add(Identifier id, HudElement element, CallbackInfo ci) {
        ModuleTracker.onHudAdd(id, element);
    }

    @Inject(method = {"attachElementBefore", "attachElementAfter"}, at = @At("HEAD"))
    private static void sky2m$attach(Identifier anchor, Identifier id, HudElement element, CallbackInfo ci) {
        ModuleTracker.onHudAdd(id, element);
    }

    @ModifyVariable(method = "replaceElement", at = @At("HEAD"), argsOnly = true)
    private static Function<HudElement, HudElement> sky2m$replace(Function<HudElement, HudElement> replacer, Identifier id) {
        return ModuleTracker.onHudReplace(id, replacer);
    }
}
