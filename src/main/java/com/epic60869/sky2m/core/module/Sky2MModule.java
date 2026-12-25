package com.epic60869.sky2m.core.module;

/**
 * The feature module's entry point ({@code com.epic60869.sky2m.Sky2MMod}). The core creates one each time it loads the
 * module: at startup and after every "Update" or reload.
 */
public interface Sky2MModule {
    /** Before Minecraft starts (only for the module present at launch): config file migrations. */
    default void preLaunch() {}

    /**
     * Starts every feature. {@code reload} is true when this replaces a module that was already running (the game is on
     * the title screen, its options and resources are already loaded).
     */
    void load(boolean reload);

    /** Saves and stops everything before the module is dropped. Listeners and registrations are removed by the core. */
    default void unload() {}
}
