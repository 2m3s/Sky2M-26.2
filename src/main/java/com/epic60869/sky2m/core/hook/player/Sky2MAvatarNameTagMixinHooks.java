package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;

public interface Sky2MAvatarNameTagMixinHooks {
    HookSlot<Sky2MAvatarNameTagMixinHooks> SLOT = HookSlot.of(new Sky2MAvatarNameTagMixinHooks() {});

    default void nickNameTag(Avatar entity, AvatarRenderState state) {}
}
