package com.epic60869.sky2m.core.hook.gui;

/**
 * Implemented on Screen by Sky2MCustomGuiScreenMixin (and on container screens by Sky2MCustomGuiContainerMixin): the
 * screen's custom gui (the feature module's CustomGui, kept as Object so the core needn't name it).
 */
public interface CustomGuiHolder {
    Object sky2m$getCustomGui();

    void sky2m$setCustomGui(Object gui);

    /** Centres the screen on the custom gui's first bounds (container screens only). */
    default void sky2m$fixSize() {}

    /** Moves a container screen's origin (leftPos, topPos); its slots are placed relative to it. */
    default void sky2m$setPos(int x, int y) {}
}
