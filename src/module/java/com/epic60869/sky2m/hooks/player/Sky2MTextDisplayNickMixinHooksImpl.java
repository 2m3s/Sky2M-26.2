package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MTextDisplayNickMixinHooks;
import com.epic60869.sky2m.features.misc.nick.Sky2MNick;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;

public final class Sky2MTextDisplayNickMixinHooksImpl implements Sky2MTextDisplayNickMixinHooks {
    @Override
    public Component nickText(Display.TextDisplay self, Component original) {
        return self.level().isClientSide() ? Sky2MNick.worldText(original) : original;
    }
}
