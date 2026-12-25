package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MNameTagStateMixinHooks;
import com.epic60869.sky2m.features.misc.nick.Sky2MNick;
import net.minecraft.client.renderer.entity.state.EntityRenderState;

public final class Sky2MNameTagStateMixinHooksImpl implements Sky2MNameTagStateMixinHooks {
    @Override
    public void nickRenderState(EntityRenderState state) {
        if (state.nameTag != null) state.nameTag = Sky2MNick.worldText(state.nameTag);
    }
}
