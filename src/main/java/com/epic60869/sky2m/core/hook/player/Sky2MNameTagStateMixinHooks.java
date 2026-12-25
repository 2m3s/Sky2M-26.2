package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public interface Sky2MNameTagStateMixinHooks {
    HookSlot<Sky2MNameTagStateMixinHooks> SLOT = HookSlot.of(new Sky2MNameTagStateMixinHooks() {});

    default void nickRenderState(EntityRenderState state) {}
}
