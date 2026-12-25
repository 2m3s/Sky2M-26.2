package com.epic60869.sky2m.core.module;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.Event;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Everything the feature module registers with Minecraft or Fabric, so it can all be taken back when the module is
 * unloaded: event listeners (Fabric events can't unregister, so they are removed from the event's arrays), HUD
 * elements, replaced vanilla HUD elements and key mappings. Filled by the core's mixins on those registries.
 */
public final class ModuleTracker {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** event -> listeners the module added to it (weak keys: per-screen events go away with their screen). */
    private static final Map<Object, List<Object>> LISTENERS = new WeakHashMap<>();
    private static final List<Identifier> HUD_ELEMENTS = new ArrayList<>();
    /** For each HUD element the module replaced: Fabric's layer object from before its first replacement. */
    private static final Map<Identifier, Object> REPLACED_HUD = new LinkedHashMap<>();
    /** name -> key the player bound it to, kept from one module to the next. */
    private static final Map<String, String> KEYS = new HashMap<>();
    private static final List<KeyMapping> KEY_MAPPINGS = new ArrayList<>();

    private ModuleTracker() {}

    /** True for an object whose class comes from a reloadable module. */
    public static boolean fromModule(Object o) {
        return o != null && o.getClass().getClassLoader() instanceof ModuleClassLoader;
    }

    // ---- events

    public static synchronized void onEventRegister(Object event, Object listener) {
        if (!fromModule(listener)) return;
        LISTENERS.computeIfAbsent(event, e -> new ArrayList<>()).add(listener);
    }

    /** Calls the CLIENT_STARTED listeners a reloaded module registered (the game started long ago). */
    static void replayClientStarted(Minecraft mc) {
        for (Object l : listenersOf(ClientLifecycleEvents.CLIENT_STARTED)) {
            try {
                ((ClientLifecycleEvents.ClientStarted) l).onClientStarted(mc);
            } catch (Throwable t) {
                LOGGER.error("[Sky2M] A CLIENT_STARTED listener failed after the reload", t);
            }
        }
    }

    /** Calls the module's CLIENT_STOPPING listeners, which save its data, before it is unloaded. */
    static void runClientStopping(Minecraft mc) {
        for (Object l : listenersOf(ClientLifecycleEvents.CLIENT_STOPPING)) {
            try {
                ((ClientLifecycleEvents.ClientStopping) l).onClientStopping(mc);
            } catch (Throwable t) {
                LOGGER.error("[Sky2M] A CLIENT_STOPPING listener failed while unloading", t);
            }
        }
    }

    private static synchronized List<Object> listenersOf(Event<?> event) {
        return new ArrayList<>(LISTENERS.getOrDefault(event, List.of()));
    }

    /** How many event listeners of the running module are tracked (the same after every reload, or something leaks). */
    public static synchronized int trackedListeners() {
        int n = 0;
        for (List<Object> l : LISTENERS.values()) n += l.size();
        return n;
    }

    /**
     * Like {@link #trackedListeners()}, without listeners on one screen's own events (Fabric's ScreenEvents.afterRender(screen)
     * and the like): those go away with their screen, so their number depends on how many screens were opened.
     */
    public static synchronized int trackedGlobalListeners() {
        int n = 0;
        for (Map.Entry<Object, List<Object>> e : LISTENERS.entrySet()) {
            if (!screenEvent(e.getKey())) n += e.getValue().size();
        }
        return n;
    }

    private static boolean screenEvent(Object event) {
        if (!(event instanceof Event<?> ev)) return false;
        for (Class<?> c : ev.invoker().getClass().getInterfaces()) {
            if (c.getName().startsWith("net.fabricmc.fabric.api.client.screen.")) return true;
        }
        return false;
    }

    /** The running module's listeners counted by the class that registered them (for finding lost ones). */
    public static synchronized Map<String, Integer> listenerBreakdown() {
        Map<String, Integer> out = new java.util.TreeMap<>();
        for (List<Object> l : LISTENERS.values()) {
            for (Object o : l) {
                String name = o.getClass().getName();
                int cut = name.indexOf("$$");
                out.merge(cut > 0 ? name.substring(0, cut) : name, 1, Integer::sum);
            }
        }
        return out;
    }

    /** How many HUD elements the running module added. */
    public static synchronized int trackedHudElements() {
        return HUD_ELEMENTS.size();
    }

    // ---- HUD

    public static synchronized void onHudAdd(Identifier id, HudElement element) {
        if (fromModule(element)) HUD_ELEMENTS.add(id);
    }

    /**
     * Before a module replaces a HUD element, keeps Fabric's layer as it is, to put that exact layer back on unload:
     * replacing it again would only stack another function on the module's, which keeps the old module in memory.
     */
    public static java.util.function.Function<HudElement, HudElement> onHudReplace(Identifier id,
                                                                                   java.util.function.Function<HudElement, HudElement> replacer) {
        if (!fromModule(replacer)) return replacer;
        synchronized (ModuleTracker.class) {
            if (!REPLACED_HUD.containsKey(id)) {
                for (var root : net.fabricmc.fabric.impl.client.rendering.hud.HudElementRegistryImpl.ROOT_ELEMENTS.values()) {
                    for (var layer : root.layers()) {
                        if (layer.id().equals(id)) REPLACED_HUD.put(id, layer);
                    }
                }
            }
        }
        return replacer;
    }

    // ---- key mappings

    /**
     * A module registers a key mapping after the game's options exist (a reload): put it straight into the options,
     * replacing the previous module's mapping of the same name, with the key the player bound. Returns the mapping.
     */
    public static synchronized KeyMapping registerLate(KeyMapping mapping) {
        Minecraft mc = Minecraft.getInstance();
        String saved = KEYS.remove(mapping.getName());
        if (saved != null) mapping.setKey(InputConstants.getKey(saved));
        KeyMapping[] current = mc.options.keyMappings;
        List<KeyMapping> list = new ArrayList<>(Arrays.asList(current));
        list.removeIf(k -> k.getName().equals(mapping.getName()));
        list.add(mapping);
        setKeyMappings(mc, list.toArray(KeyMapping[]::new));
        KeyMapping.resetMapping();
        return mapping;
    }

    /** A key mapping registered while the module loads belongs to it (the mapping itself is a vanilla class). */
    public static synchronized void onKeyMapping(KeyMapping mapping) {
        if (ModuleManager.loading()) KEY_MAPPINGS.add(mapping);
    }

    private static void setKeyMappings(Minecraft mc, KeyMapping[] mappings) {
        try {
            Field f = mc.options.getClass().getField("keyMappings");
            f.setAccessible(true);
            f.set(mc.options, mappings);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Couldn't update the key mappings", e);
        }
    }

    // ---- unload

    /** Takes back everything the module registered. Called on the render thread. */
    static synchronized void removeAll(Minecraft mc) {
        int listeners = 0;
        for (Map.Entry<Object, List<Object>> e : LISTENERS.entrySet()) listeners += removeListeners(e.getKey(), e.getValue());
        LISTENERS.clear();
        // Fabric's removeElement only marks a layer removed and keeps its id, so adding it again on the next load
        // would throw "already exists": take the module's layers out of the lists instead.
        try {
            for (var root : net.fabricmc.fabric.impl.client.rendering.hud.HudElementRegistryImpl.ROOT_ELEMENTS.values()) {
                root.layers().removeIf(layer -> HUD_ELEMENTS.contains(layer.id()));
            }
        } catch (Throwable t) {
            LOGGER.warn("[Sky2M] Couldn't remove the module's HUD elements", t);
        }
        HUD_ELEMENTS.clear();
        try {
            for (var root : net.fabricmc.fabric.impl.client.rendering.hud.HudElementRegistryImpl.ROOT_ELEMENTS.values()) {
                var it = root.layers().listIterator();
                while (it.hasNext()) {
                    Object saved = REPLACED_HUD.get(it.next().id());
                    if (saved != null) it.set((net.fabricmc.fabric.impl.client.rendering.hud.HudLayer) saved);
                }
            }
        } catch (Throwable t) {
            LOGGER.warn("[Sky2M] Couldn't restore the HUD elements the module replaced", t);
        }
        REPLACED_HUD.clear();
        removeKeyMappings(mc);
        LOGGER.info("[Sky2M] Unloaded the module's {} event listeners", listeners);
    }

    private static void removeKeyMappings(Minecraft mc) {
        if (mc.options == null) return;
        Set<KeyMapping> mine = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        mine.addAll(KEY_MAPPINGS);
        if (mine.isEmpty()) return;
        List<KeyMapping> keep = new ArrayList<>();
        for (KeyMapping k : mc.options.keyMappings) {
            if (mine.contains(k)) KEYS.put(k.getName(), k.saveString());
            else keep.add(k);
        }
        setKeyMappings(mc, keep.toArray(KeyMapping[]::new));
        KEY_MAPPINGS.clear();
        KeyMapping.resetMapping();
    }

    /** Removes {@code remove} from a Fabric ArrayBackedEvent's phases and rebuilds its invoker. Returns how many. */
    @SuppressWarnings("unchecked")
    private static int removeListeners(Object event, List<Object> remove) {
        try {
            Class<?> c = event.getClass();
            Field lockF = field(c, "lock");
            Field phasesF = field(c, "phases");
            Method rebuild = c.getDeclaredMethod("rebuildInvoker", int.class);
            rebuild.setAccessible(true);
            Set<Object> gone = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
            gone.addAll(remove);
            int removed = 0;
            synchronized (lockF.get(event)) {
                Map<Object, Object> phases = (Map<Object, Object>) phasesF.get(event);
                int total = 0;
                for (Object phase : phases.values()) {
                    Field listenersF = field(phase.getClass(), "listeners");
                    Object[] old = (Object[]) listenersF.get(phase);
                    List<Object> keep = new ArrayList<>(old.length);
                    for (Object l : old) {
                        if (gone.contains(l)) removed++;
                        else keep.add(l);
                    }
                    Object[] next = (Object[]) Array.newInstance(old.getClass().getComponentType(), keep.size());
                    listenersF.set(phase, keep.toArray(next));
                    total += keep.size();
                }
                rebuild.invoke(event, total);
                Method update = c.getDeclaredMethod("update");
                update.setAccessible(true);
                update.invoke(event);
            }
            return removed;
        } catch (ReflectiveOperationException | RuntimeException e) {
            LOGGER.error("[Sky2M] Couldn't remove the module's listeners from {}", event, e);
            return 0;
        }
    }

    private static Field field(Class<?> c, String name) throws NoSuchFieldException {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            try {
                Field f = k.getDeclaredField(name);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException ignored) {}
        }
        throw new NoSuchFieldException(name);
    }
}
