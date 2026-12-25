package com.epic60869.sky2m.core.hook.chat;

import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Style;

/** What the chat hooks need from {@code ChatScreen}'s private members; {@code Sky2MChatScreenMixin} implements it. */
public interface Sky2MChatScreenAccess {
    EditBox sky2m$input();

    ChatComponent.DisplayMode sky2m$displayMode();

    boolean sky2m$insertionClickMode();

    boolean sky2m$handleComponentClicked(Style style, boolean insert);
}
