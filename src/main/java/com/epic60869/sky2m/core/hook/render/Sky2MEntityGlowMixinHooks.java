package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.world.entity.Entity;

/** Entities a feature highlights get the glowing outline (Sky2MEntityGlowMixin). */
public interface Sky2MEntityGlowMixinHooks {
    HookSlot<Sky2MEntityGlowMixinHooks> SLOT = HookSlot.of(new Sky2MEntityGlowMixinHooks() {});

    default boolean glowing(Entity entity) {
        return false;
    }
}
