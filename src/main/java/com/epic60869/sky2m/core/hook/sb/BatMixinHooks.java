package com.epic60869.sky2m.core.hook.sb;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.world.entity.ambient.Bat;

public interface BatMixinHooks {
    HookSlot<BatMixinHooks> SLOT = HookSlot.of(new BatMixinHooks() {});

    /** A bat was removed on the client (after vanilla's own removal handling). */
    default void onClientRemoval(Bat bat) {}
}
