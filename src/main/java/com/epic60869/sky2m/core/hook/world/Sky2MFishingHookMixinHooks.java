package com.epic60869.sky2m.core.hook.world;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

public interface Sky2MFishingHookMixinHooks {
    HookSlot<Sky2MFishingHookMixinHooks> SLOT = HookSlot.of(new Sky2MFishingHookMixinHooks() {});

    default boolean lavaBobber(FluidState instance, TagKey<Fluid> tag, Operation<Boolean> original) {
        return original.call(instance, tag);
    }

    /** {@code hookId} is the bobber's own entity id. */
    default Entity bobberHook(int hookId, Level instance, int id, Operation<Entity> original) {
        return original.call(instance, id);
    }
}
