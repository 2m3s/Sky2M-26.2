package com.epic60869.sky2m.core.hook;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Where a core mixin finds the feature code it calls. The core (the jar Fabric loads, with every mixin) never names a
 * feature class: each mixin calls {@code SomeHooks.SLOT.get().method(...)}, and the feature module puts its
 * implementation in the slot when it loads. Unloading the module puts every slot back to its default (which does what
 * the game does without Sky2M), so a reload swaps all feature code without touching the mixins.
 */
public final class HookSlot<T> {
    private static final List<HookSlot<?>> ALL = new CopyOnWriteArrayList<>();

    private final T fallback;
    private volatile T impl;

    private HookSlot(T fallback) {
        this.fallback = fallback;
        this.impl = fallback;
    }

    /** A slot whose default is {@code fallback} (an implementation that changes nothing). */
    public static <T> HookSlot<T> of(T fallback) {
        HookSlot<T> slot = new HookSlot<>(fallback);
        ALL.add(slot);
        return slot;
    }

    public T get() {
        return impl;
    }

    /** Called by the feature module while it loads. */
    public void set(T impl) {
        this.impl = impl == null ? fallback : impl;
    }

    public boolean installed() {
        return impl != fallback;
    }

    /** Every slot back to its default: the module is being unloaded. */
    public static void resetAll() {
        for (HookSlot<?> slot : ALL) slot.reset();
    }

    private void reset() {
        impl = fallback;
    }

    public static int count() {
        return ALL.size();
    }

    public static int installedCount() {
        int n = 0;
        for (HookSlot<?> slot : ALL) if (slot.installed()) n++;
        return n;
    }
}
