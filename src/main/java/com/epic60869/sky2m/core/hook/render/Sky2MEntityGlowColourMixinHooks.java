package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.world.entity.Entity;

/** The outline colour of an entity a feature highlights (Sky2MEntityGlowColourMixin). */
public interface Sky2MEntityGlowColourMixinHooks {
    HookSlot<Sky2MEntityGlowColourMixinHooks> SLOT = HookSlot.of(new Sky2MEntityGlowColourMixinHooks() {});

    /** The glow colour, or -1 when no feature highlights the entity. */
    default int colour(Entity entity) {
        return -1;
    }
}
