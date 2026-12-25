package com.epic60869.sky2m.core.hook.chat;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.TextFieldHelper;

/** What the sign hooks need from {@code AbstractSignEditScreen}'s private members; {@code Sky2MSignEditMixin} implements it. */
public interface Sky2MSignEditAccess {
    String[] sky2m$messages();

    TextFieldHelper sky2m$signField();

    void sky2m$setMessage(String message);

    void sky2m$onDone();

    Font sky2m$font();
}
