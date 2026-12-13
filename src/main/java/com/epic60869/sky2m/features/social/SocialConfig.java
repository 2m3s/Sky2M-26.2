package com.epic60869.sky2m.features.social;

import com.epic60869.sky2m.config.Sky2MConfig;
import com.google.gson.annotations.Expose;
import io.github.notenoughupdates.moulconfig.annotations.ConfigEditorBoolean;
import io.github.notenoughupdates.moulconfig.annotations.ConfigOption;

/**
 * Chat > Social Tools: party shortcut commands (/rp, /pa, /pback, /pkick), waypoints from coordinates in any chat,
 * and profile mode icons on chat names.
 */
public final class SocialConfig {

    @Expose
    @ConfigOption(name = "Profile Icons In Chat", desc = "Show a player's profile icon (Ironman, Stranded or Bingo) next to their name in chat messages that don't already show it, when the tab list showed it for them.")
    @ConfigEditorBoolean
    public boolean profileIcons = true;

    public static SocialConfig current() {
        Sky2MConfig c = Sky2MConfig.current();
        return c == null ? null : c.chat.social;
    }
}
