package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MInventoryOwnNameTagMixinHooks;
import com.epic60869.sky2m.features.misc.visual.OwnNameTag;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.LivingEntity;

public final class Sky2MInventoryOwnNameTagMixinHooksImpl implements Sky2MInventoryOwnNameTagMixinHooks {
    @Override
    public EntityRenderState noOwnNameTag(EntityRenderState state, LivingEntity entity) {
        if (entity == Minecraft.getInstance().player) {
            state.nameTag = null;
            state.setData(OwnNameTag.LINE, null);
            state.setData(OwnNameTag.BOARD_LINE, null);
        }
        return state;
    }
}
