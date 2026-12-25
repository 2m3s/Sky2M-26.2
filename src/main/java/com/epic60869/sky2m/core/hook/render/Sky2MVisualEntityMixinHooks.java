package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.world.entity.Entity;

/** Visual Tweaks > Hide Lightning, Hide Dead Entities, Hide Far Entities (Sky2MVisualEntityMixin). */
public interface Sky2MVisualEntityMixinHooks {
    HookSlot<Sky2MVisualEntityMixinHooks> SLOT = HookSlot.of(new Sky2MVisualEntityMixinHooks() {});

    default boolean hideEntity(Entity entity) {
        return false;
    }
}
