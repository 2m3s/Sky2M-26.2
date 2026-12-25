package com.epic60869.sky2m.hooks.items;

import com.epic60869.sky2m.core.hook.items.Sky2MSwingSpeedMixinHooks;
import com.epic60869.sky2m.features.helditem.HeldItemSwing;
import net.minecraft.world.entity.LivingEntity;

public final class Sky2MSwingSpeedMixinHooksImpl implements Sky2MSwingSpeedMixinHooks {
    @Override
    public int swingDuration(LivingEntity entity, int original) {
        return HeldItemSwing.duration(entity, original);
    }
}
