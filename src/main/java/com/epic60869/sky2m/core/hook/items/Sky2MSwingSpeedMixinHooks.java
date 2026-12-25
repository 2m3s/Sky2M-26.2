package com.epic60869.sky2m.core.hook.items;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.world.entity.LivingEntity;

/** Your own swing duration (Sky2MSwingSpeedMixin). */
public interface Sky2MSwingSpeedMixinHooks {
    HookSlot<Sky2MSwingSpeedMixinHooks> SLOT = HookSlot.of(new Sky2MSwingSpeedMixinHooks() {});

    default int swingDuration(LivingEntity entity, int original) {
        return original;
    }
}
