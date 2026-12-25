package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.LivingEntity;

public interface Sky2MInventoryOwnNameTagMixinHooks {
    HookSlot<Sky2MInventoryOwnNameTagMixinHooks> SLOT = HookSlot.of(new Sky2MInventoryOwnNameTagMixinHooks() {});

    default EntityRenderState noOwnNameTag(EntityRenderState state, LivingEntity entity) {
        return state;
    }
}
