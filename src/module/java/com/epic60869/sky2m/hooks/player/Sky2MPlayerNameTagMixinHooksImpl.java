package com.epic60869.sky2m.hooks.player;

import com.epic60869.sky2m.core.hook.player.Sky2MPlayerNameTagMixinHooks;
import com.epic60869.sky2m.features.misc.nick.Sky2MNick;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public final class Sky2MPlayerNameTagMixinHooksImpl implements Sky2MPlayerNameTagMixinHooks {
    @Override
    public Component nickNameTag(Player self, Component original) {
        if (!self.level().isClientSide()) return original;
        return Sky2MNick.nameTag(original, self.getUUID(), self.getGameProfile().name());
    }
}
