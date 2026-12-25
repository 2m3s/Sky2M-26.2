package com.epic60869.sky2m.core.hook.player;

import com.epic60869.sky2m.core.hook.HookSlot;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

public interface Sky2MPlayerSizeMixinHooks {
    HookSlot<Sky2MPlayerSizeMixinHooks> SLOT = HookSlot.of(new Sky2MPlayerSizeMixinHooks() {});

    default void playerSize(AvatarRenderState state, PoseStack pose) {}
}
