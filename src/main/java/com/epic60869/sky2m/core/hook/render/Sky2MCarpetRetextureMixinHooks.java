package com.epic60869.sky2m.core.hook.render;

import com.epic60869.sky2m.core.hook.HookSlot;

/** Red Dwarven Mines Carpets (Sky2MCarpetRetextureMixin). */
public interface Sky2MCarpetRetextureMixinHooks {
    HookSlot<Sky2MCarpetRetextureMixinHooks> SLOT = HookSlot.of(new Sky2MCarpetRetextureMixinHooks() {});

    /** Whether gray, light gray and light blue carpets should use the red carpet's model right now. */
    default boolean redCarpets() {
        return false;
    }
}
