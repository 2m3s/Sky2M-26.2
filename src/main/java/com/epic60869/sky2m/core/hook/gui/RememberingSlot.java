package com.epic60869.sky2m.core.hook.gui;

/** Implemented on Slot by Sky2MSlotCoordsMixin: where the slot was before a custom gui moved it. */
public interface RememberingSlot {
    void sky2m$rememberCoords();

    void sky2m$restoreCoords();
}
