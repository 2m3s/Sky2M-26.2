package com.epic60869.sky2m.hooks.chat;

import com.epic60869.sky2m.core.hook.chat.Sky2MChatHudMixinHooks;
import com.epic60869.sky2m.features.misc.Sky2MNopoFeatures;
import com.epic60869.sky2m.features.misc.chat.ChatTabs;
import com.epic60869.sky2m.features.misc.chat.Sky2MChatCompactor;
import com.epic60869.sky2m.features.misc.items.ItemEmojis;
import com.epic60869.sky2m.features.misc.nick.Sky2MNick;
import com.epic60869.sky2m.features.misc.social.ScreenshotShare;
import com.epic60869.sky2m.features.sbc.SbcItems;
import com.epic60869.sky2m.mixin.chat.Sky2MChatComponentAccessor;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

public final class Sky2MChatHudMixinHooksImpl implements Sky2MChatHudMixinHooks {
    @Override
    public Component replaceSimpleChat(Component message) {
        return ItemEmojis.replace(Sky2MNopoFeatures.replaceChatEmojis(Sky2MNick.replaceOtherNamesInChat(Sky2MNick.replaceOwnNameInChat(ScreenshotShare.decorate(SbcItems.decoratePublicItems(message))))));
    }

    @Override
    public Component replaceFullChat(Component message) {
        return ChatTabs.timestamp(replaceSimpleChat(message));
    }

    @Override
    public void hideInventoryParts(Component message, CallbackInfo ci) {
        if (SbcItems.recordInventoryParts(message)) ci.cancel();
    }

    @Override
    public void compact(ChatComponent chat) {
        Sky2MChatComponentAccessor access = (Sky2MChatComponentAccessor) chat;
        List<GuiMessage> allMessages = access.sky2m$allMessages();
        if (!Sky2MChatCompactor.enabled() || allMessages.isEmpty()) return;

        // The new message is already present at index 0. Find the most recent
        // matching message anywhere in the visible history instead of requiring
        // it to be directly adjacent.
        if (Sky2MChatCompactor.compact(allMessages)) {
            access.sky2m$refreshTrimmedMessages();
        }
    }
}
