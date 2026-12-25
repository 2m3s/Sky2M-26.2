package com.epic60869.sky2m.hooks.world;

import com.epic60869.sky2m.core.hook.world.Sky2MFishingHookMixinHooks;
import com.epic60869.sky2m.features.fishing.FishingVisuals;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

/** Fishing > Visuals > Fix Bobber (SkyOcean's FishingHookMixin): lava counts as a liquid for the bobber, and Hypixel's timer stand is not taken for the hooked entity. */
public final class Sky2MFishingHookMixinHooksImpl implements Sky2MFishingHookMixinHooks {
    @Override
    public boolean lavaBobber(FluidState instance, TagKey<Fluid> tag, Operation<Boolean> original) {
        return original.call(instance, tag) || (FishingVisuals.fixBobber() && instance.is(FluidTags.LAVA));
    }

    @Override
    public Entity bobberHook(int hookId, Level instance, int id, Operation<Entity> original) {
        Entity entity = original.call(instance, id);
        return FishingVisuals.fixBobber() && entity instanceof ArmorStand stand && stand.getId() == hookId + 1 ? null : entity;
    }
}
