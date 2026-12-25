package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MAvatarNameTagMixinHooks;
import com.epic60869.sky2m.features.misc.nick.Sky2MNick;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;

public final class Sky2MAvatarNameTagMixinHooksImpl implements Sky2MAvatarNameTagMixinHooks {
    @Override
    public void nickNameTag(Avatar entity, AvatarRenderState state) {
        if (state.nameTag == null || !(entity instanceof Player player)) return;
        // By UUID first, then by username (for Sky2M users whose nick is only known by name).
        state.nameTag = Sky2MNick.worldText(Sky2MNick.nameTag(state.nameTag, player.getUUID(), player.getGameProfile().name()));
    }
}
