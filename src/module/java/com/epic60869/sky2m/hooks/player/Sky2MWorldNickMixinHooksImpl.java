package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MWorldNickMixinHooks;
import com.epic60869.sky2m.features.misc.nick.Sky2MNick;
import net.minecraft.network.chat.Component;

public final class Sky2MWorldNickMixinHooksImpl implements Sky2MWorldNickMixinHooks {
    @Override
    public Component nickNameTag(Component original) {
        return Sky2MNick.worldText(original);
    }
}
